package com.tndmadman.rts;

final class PeerClientSide {
    private static final long HEARTBEAT_MS = 1000;
    private static final long JOIN_TIMEOUT_MS = 25_000;
    private static final long INITIAL_SYNC_TIMEOUT_MS = 45_000;
    private static final long INITIAL_SYNC_RETRY_MS = 7_000;
    private static final long READY_ACK_RETRY_MS = 2_000;
    private static final long SERVER_SILENCE_MS = 15_000;
    private static final long RECONNECT_TIMEOUT_MS = 55_000;
    final Config config;
    final World world;
    final PeerTransport transport;
    private final ObserverSessions.ClientRequest observerRequest;
    private ConnectionState state;
    private long attemptStarted;
    private long lastHandshake;
    private long lastPing;
    private long lastServerPacket;
    private long lastSnapshotSequence;
    private long nextViewRevision = 1;
    private long pendingViewRevision;
    private boolean connectedOnce;
    private boolean devApproved;
    private boolean syncingResume;
    private boolean viewSnapshotMode;
    private boolean viewRequestPending;
    private boolean viewRequestFallbackMode;
    private String viewRequestFallbackSystemId = "";
    private String localPlayerId = "SOLO";
    private String sessionToken = "";
    private String passwordVerifier = "";
    private String scopedPasswordVerifier = "";
    private String authChallengeSalt = "";
    private String authScopedSalt = "";
    private String authServerFingerprint = "";
    private String authChallengeNonce = "";
    private String sessionChallengeNonce = "";
    private boolean authRegistrationRequested;
    private boolean derivedScopedCredential;
    private boolean rememberScopedCredential;
    private String viewedSystemId = "";
    private String failureMessage = "";
    private String lastTransportFailure = "";
    private String pendingReadyName = "";
    private ConnectionId welcomeConnection = ConnectionId.NONE;
    private long lastSyncRetry;
    private long lastReadySend;
    private boolean readyAcknowledged;
    private int syncTransitions;
    private int handshakeRetries;
    private boolean discardNextInitialViewForTest;

    PeerClientSide(Config config, World world, PeerTransport transport) {
        this.config = config;
        this.world = world;
        this.transport = transport;
        this.observerRequest = ObserverSessions.clientRequest(config);
        PlayerRegistry.activate(world);
        long now = System.currentTimeMillis();
        attemptStarted = now;
        lastServerPacket = now;
        SessionTokenStore.StoredSession stored = SessionTokenStore.load(config);
        passwordVerifier = stored.authDigest();
        if (passwordVerifier.isBlank()) passwordVerifier = SessionTokenStore.authDigest(config);
        SessionTokenStore.ScopedCredential scoped = SessionTokenStore.scopedCredential(config);
        if (scoped.valid()) {
            scopedPasswordVerifier = scoped.verifier();
            authScopedSalt = scoped.scopedSalt();
            authServerFingerprint = scoped.serverFingerprint();
        }
        if (stored.valid()) {
            localPlayerId = stored.playerId();
            sessionToken = stored.token();
            state = ConnectionState.RECONNECTING;
            world.status = "Resuming saved multiplayer session as " + localPlayerId + ".";
        } else {
            state = ConnectionState.JOINING;
        }
    }

    String statusLine() {
        String label = switch (state) {
            case JOINING -> "joining";
            case SYNCING -> "syncing " + localPlayerId;
            case CONNECTED -> localPlayerId;
            case RECONNECTING -> "reconnecting " + localPlayerId;
            case DISCONNECTED -> "disconnected";
            case FAILED -> "failed";
        };
        String observer = ObserverSessions.clientObserver(world)
                ? " | observer " + ObserverSessions.clientMode(world).name() : "";
        return "CLIENT " + label + " -> " + config.serverAddress + " | " + world.activeSystemId()
                + " | " + SkirmishRuntime.settings(world).statusLabel()
                + " | queued " + transport.queuedCount() + (devApproved ? " | dev" : "") + observer;
    }

    String localPlayerId() { return localPlayerId; }
    boolean connectionFailed() { return state == ConnectionState.FAILED; }
    boolean devToolsAllowed() { return state == ConnectionState.CONNECTED && devApproved && !ObserverSessions.clientObserver(world); }
    String failureMessage() { return failureMessage.isBlank() ? "Connection failed." : failureMessage; }
    static long serverSilenceMs() { return SERVER_SILENCE_MS; }
    boolean reconnecting() { return state == ConnectionState.RECONNECTING || state == ConnectionState.SYNCING && syncingResume; }
    boolean connectedState() { return state == ConnectionState.CONNECTED; }
    boolean readyState() { return state == ConnectionState.CONNECTED; }
    long lastSnapshotSequence() { return lastSnapshotSequence; }
    int syncTransitions() { return syncTransitions; }
    void discardNextInitialViewForTest() { discardNextInitialViewForTest = true; }
    void duplicateHandshakeForTest() {
        if (state == ConnectionState.CONNECTED || state == ConnectionState.SYNCING) {
            sendControlToServer(joinMessage());
            if (!sessionToken.isBlank()) sendControlToServer(resumeMessage());
        }
    }
    /** Deterministic handler replay for the isolated lifecycle validator. */
    void replayAcceptedWelcomeForTest() {
        if (state != ConnectionState.CONNECTED || sessionToken.isBlank()) {
            throw new IllegalStateException("WELCOME replay requires an authenticated READY client.");
        }
        readWelcome(new String[] {"WELCOME", localPlayerId, config.playerName, "0", "SESSION", sessionToken});
    }
    String viewedSystemId() { return viewedSystemId; }
    long pendingViewRevision() { return pendingViewRevision; }
    boolean viewSwitchPending() { return viewRequestPending; }
    boolean serverCertificateTrustRequired() { return transport.serverCertificateTrustRequired(); }
    boolean serverCertificateFirstUseTrustRequired() {
        TlsIdentity.FingerprintChange change = transport.pendingServerFingerprintChange();
        return change != null && change.valid() && change.firstUse();
    }
    String serverCertificateTrustPrompt() {
        TlsIdentity.FingerprintChange change = transport.pendingServerFingerprintChange();
        if (change == null || !change.valid()) return "No pending server certificate trust request.";
        if (change.firstUse()) {
            return "The server at " + config.serverAddress + " has not been trusted before.\n\n"
                    + "Presented TLS fingerprint:\n" + change.presented() + "\n\n"
                    + "Verify this fingerprint with the server owner before trusting it. "
                    + "If you cannot verify it, choose No.";
        }
        return "The server at " + config.serverAddress + " presented a different TLS certificate.\n\n"
                + "Previously trusted fingerprint:\n" + change.expected() + "\n\n"
                + "Newly presented fingerprint:\n" + change.presented() + "\n\n"
                + "Only trust it if you expected the server identity to change or verified it with the server owner.";
    }
    boolean trustServerCertificate() {
        boolean firstUse = serverCertificateFirstUseTrustRequired();
        if (!transport.trustPendingServerCertificate()) return false;
        long now = System.currentTimeMillis();
        failureMessage = "";
        lastTransportFailure = "";
        attemptStarted = now;
        lastHandshake = 0;
        lastPing = 0;
        lastServerPacket = now;
        syncingResume = !sessionToken.isBlank();
        state = sessionToken.isBlank() ? ConnectionState.JOINING : ConnectionState.RECONNECTING;
        world.status = (firstUse ? "Trusted the server certificate. " : "Trusted the replacement server certificate. ")
                + "Reconnecting to " + config.serverAddress + ".";
        return true;
    }
    boolean trustChangedServerCertificate() { return trustServerCertificate(); }

    ClientConnectionProgress connectionProgress() {
        long elapsed = Math.max(0, System.currentTimeMillis() - attemptStarted);
        if (serverCertificateTrustRequired()) {
            boolean firstUse = serverCertificateFirstUseTrustRequired();
            return new ClientConnectionProgress(ConnectionPhase.CONNECTING,
                    firstUse ? "VERIFY SERVER CERTIFICATE" : "SERVER CERTIFICATE CHANGED",
                    firstUse
                            ? "Connection paused before login. Verify the server TLS fingerprint, then explicitly trust it to continue."
                            : "Reconnect blocked before login because the pinned TLS identity changed. Verify both fingerprints before trusting the replacement.",
                    1, 4, elapsed);
        }
        return switch (state) {
            case JOINING -> transport.connected()
                    ? new ClientConnectionProgress(ConnectionPhase.HANDSHAKING, "NEGOTIATING CONNECTION",
                    "TCP connected. Waiting for server approval and compatibility checks.", 2, 4, elapsed)
                    : new ClientConnectionProgress(ConnectionPhase.CONNECTING, "CONNECTING TO SERVER",
                    transportDetail("Opening TCP connection to " + config.serverAddress + "."), 1, 4, elapsed);
            case SYNCING -> new ClientConnectionProgress(ConnectionPhase.SYNCHRONIZING,
                    syncingResume ? "RESTORING SESSION" : ObserverSessions.clientObserver(world) ? "SYNCHRONIZING OBSERVER" : "SYNCHRONIZING FLEET",
                    syncingResume ? "Receiving authoritative state for the saved session."
                            : ObserverSessions.clientObserver(world) ? "Receiving the permitted read-only observer view."
                            : "Receiving and validating authoritative galaxy and fleet state.",
                    3, 4, elapsed);
            case CONNECTED -> new ClientConnectionProgress(ConnectionPhase.READY, "READY",
                    ObserverSessions.clientObserver(world) ? "Read-only observer state loaded." : "Authoritative state loaded.", 4, 4, elapsed);
            case RECONNECTING -> transport.connected()
                    ? new ClientConnectionProgress(ConnectionPhase.HANDSHAKING, "RECONNECTING",
                    "TCP restored. Requesting the saved session from the server.", 2, 4, elapsed)
                    : new ClientConnectionProgress(ConnectionPhase.RECONNECTING, "CONNECTION INTERRUPTED",
                    transportDetail("Opening a new TCP connection without dropping player state."), 1, 4, elapsed);
            case FAILED -> new ClientConnectionProgress(ConnectionPhase.FAILED, "CONNECTION FAILED",
                    failureMessage(), 0, 4, elapsed);
            case DISCONNECTED -> new ClientConnectionProgress(ConnectionPhase.DISCONNECTED, "DISCONNECTED",
                    "The multiplayer session is closed.", 0, 4, elapsed);
        };
    }

    void tick(long now) {
        PlayerRegistry.activate(world);
        String transportFailure = transport.consumeClientConnectFailure();
        if (!transportFailure.isBlank()) lastTransportFailure = transportFailure;
        if (serverCertificateTrustRequired()) {
            world.status = serverCertificateFirstUseTrustRequired()
                    ? "Connection paused before login until the server TLS fingerprint is verified."
                    : "Server TLS identity changed. Login is blocked until the replacement fingerprint is verified.";
            return;
        }
        boolean connectionDropped = transport.consumeClientDisconnect();
        if ((state == ConnectionState.CONNECTED || state == ConnectionState.SYNCING) && connectionDropped) {
            beginReconnect(now);
        }
        switch (state) {
            case FAILED, DISCONNECTED -> { return; }
            case CONNECTED -> {
                if (now - lastServerPacket >= SERVER_SILENCE_MS) {
                    System.err.println("[CONNECTION][RECONNECT_START] phase=READY player=" + localPlayerId
                            + " connection=" + transport.clientConnectionId() + " reason=SERVER_SILENCE"
                            + " idleMs=" + (now - lastServerPacket));
                    beginReconnect(now);
                    return;
                }
                if (now - lastPing >= HEARTBEAT_MS) {
                    sendControlToServer("PING|" + localPlayerId);
                    lastPing = now;
                }
                if (!readyAcknowledged && now - lastReadySend >= READY_ACK_RETRY_MS) sendClientReady(now);
            }
            case SYNCING -> {
                if (now - attemptStarted >= INITIAL_SYNC_TIMEOUT_MS) {
                    System.err.println("[CONNECTION][RECONNECT_START] phase=SYNCING player=" + localPlayerId
                            + " connection=" + transport.clientConnectionId() + " reason=INITIAL_SYNC_TIMEOUT"
                            + " elapsedMs=" + (now - attemptStarted));
                    beginReconnect(now);
                    return;
                }
                if (now - lastPing >= HEARTBEAT_MS) {
                    sendControlToServer("PING|" + localPlayerId);
                    lastPing = now;
                }
                if (now - attemptStarted >= INITIAL_SYNC_RETRY_MS
                        && now - lastSyncRetry >= INITIAL_SYNC_RETRY_MS) {
                    lastSyncRetry = now;
                    sendControlToServer("SYNC_RETRY|" + localPlayerId);
                    System.out.println("[CONNECTION][INITIAL_SYNC_RETRY] player=" + localPlayerId
                            + " connection=" + transport.clientConnectionId() + " elapsedMs=" + (now - attemptStarted));
                }
            }
            case JOINING -> {
                if (now - attemptStarted >= JOIN_TIMEOUT_MS) {
                    failConnection(transportDetail("Connection failed: no response from server at " + config.serverAddress + "."));
                    return;
                }
                if (now - lastHandshake >= HEARTBEAT_MS) {
                    sendControlToServer(joinMessage());
                    lastHandshake = now;
                    handshakeRetries++;
                }
            }
            case RECONNECTING -> {
                if (sessionToken.isBlank()) {
                    failConnection("Connection lost and no resumable session is available.");
                    return;
                }
                if (now - attemptStarted >= RECONNECT_TIMEOUT_MS) {
                    failConnection(transportDetail("Connection failed: the saved session could not be resumed."));
                    return;
                }
                if (now - lastHandshake >= HEARTBEAT_MS) {
                    sendControlToServer(resumeMessage());
                    lastHandshake = now;
                    handshakeRetries++;
                }
            }
        }
    }

    void shutdown() {
        PlayerRegistry.activate(world);
        if (state == ConnectionState.CONNECTED || state == ConnectionState.SYNCING) {
            sendControlToServer("LEAVE|" + localPlayerId);
        }
        state = ConnectionState.DISCONNECTED;
        devApproved = false;
        syncingResume = false;
        world.setDevFreeBuild(localPlayerId, false);
        ObserverSessions.clearClient(world);
    }

    void handle(NetPacket packet, String message) {
        if (!fromConfiguredServer(packet)) return;
        PlayerRegistry.activate(world);
        lastServerPacket = System.currentTimeMillis();
        if (message != null && message.startsWith("READY_ACK|")) {
            if (state == ConnectionState.CONNECTED && message.substring("READY_ACK|".length()).equals(localPlayerId)) {
                readyAcknowledged = true;
            }
            return;
        }
        if (UnitQueueWire.readState(world, message, localPlayerId)) return;
        if (ObserverSessions.applyClientState(world, message)) {
            if (ObserverSessions.clientObserver(world)) {
                devApproved = false;
                viewSnapshotMode = true;
                world.setDevFreeBuild(localPlayerId, false);
            }
            return;
        }
        if (readWorldInfo(message) || readGalaxy(message) || readLeaderboard(message)
                || readDevStatus(message) || readViewDenied(message) || readObserverDenied(message)) return;
        if (!readAuthRequired(message) && !readAuthChallenge(message) && !readSessionChallenge(message)
                && !readJoinDenied(message) && !readSessionBusy(message) && !readSessionDenied(message)
                && !readSystemDelete(message)) ClientPackets.handle(this, message);
    }

    void handle(String message) {
        handle(new NetPacket(message, config.serverAddress.getAddress(), config.serverAddress.getPort()), message);
    }

    void rejectPacket(RuntimeException ex) {
        if (ex instanceof SnapshotDecodeException snapshotError) {
            rejectSnapshot(snapshotError);
            return;
        }
        String detail = ex == null ? "" : ex.getMessage();
        world.status = detail == null || detail.isBlank()
                ? "Rejected malformed server packet."
                : "Rejected malformed server packet: " + detail.trim();
        System.err.println(world.status + " [" + (ex == null ? "RuntimeException" : ex.getClass().getSimpleName()) + "]");
    }

    void queue(UnitQueueMutation mutation) { sendCommandToServer(UnitQueueWire.mutationPacket(mutation)); }
    void move(MoveCommand command) { sendCommandToServer("MOVE|" + command.playerId() + "|" + command.unitId() + "|" + Calc.round(command.x()) + "|" + Calc.round(command.y())); }
    void work(HarvestCommand command) { ResourceNetDebug.clientWorkSend(world, command); sendCommandToServer("WORK|" + command.playerId() + "|" + command.unitId() + "|" + command.resourceId()); }
    void attack(AttackCommand command) { sendCommandToServer("ATTACK|" + command.playerId() + "|" + command.unitId() + "|" + command.targetKey()); }
    void order(UnitOrderCommand command) {
        sendCommandToServer("ORDER|" + command.playerId() + "|" + command.unitId() + "|" + command.type().name() + "|"
                + Calc.round(command.x1()) + "|" + Calc.round(command.y1()) + "|" + Calc.round(command.x2()) + "|" + Calc.round(command.y2()) + "|"
                + Calc.round(command.radius()) + "|" + cleanPacketPart(command.targetKey()) + "|" + command.phase());
    }
    void respawn(String playerId) { sendCommandToServer("RESPAWN|" + playerId); }
    void build(String playerId, String baseId, String shipTypeId) { sendCommandToServer("BUILD|" + playerId + "|" + baseId + "|" + shipTypeId); }
    void basePackage(String playerId, String mode, String baseOrUnitId, String packageType) { sendCommandToServer("PACK|" + playerId + "|" + mode + "|" + baseOrUnitId + "|" + packageType); }
    void production(String playerId, String action, String baseId, String value, String extra) {
        if ("CONTROL".equalsIgnoreCase(action) && value != null && value.startsWith("RADAR_BELT_")) {
            sendCommandToServer("RADAR_BELT_CMD|" + cleanPacketPart(playerId) + "|"
                    + cleanPacketPart(world.activeSystemId()) + "|" + cleanPacketPart(baseId) + "|"
                    + cleanPacketPart(value) + "|" + cleanPacketPart(extra));
            return;
        }
        sendCommandToServer("PROD|" + cleanPacketPart(playerId) + "|" + cleanPacketPart(action) + "|"
                + cleanPacketPart(baseId) + "|" + cleanPacketPart(value) + "|" + cleanPacketPart(extra));
    }
    void extraction(String playerId, String systemId, String bodyId) {
        sendCommandToServer(CelestialExtractionCommand.packet(playerId, systemId, bodyId));
    }
    void fleet(String packet) { if (packet != null && packet.startsWith("FLEET|") && packet.length() <= 16 * 1024) sendCommandToServer(packet); }
    void devSetFreeCrafting(String playerId, boolean enabled) { sendCommandToServer("DEVFREE|" + cleanPacketPart(playerId) + "|" + (enabled ? "1" : "0")); }
    void devAddHangarResource(String playerId, String baseId, Material material, double amount) {
        if (material == null || amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) return;
        sendCommandToServer("DEVHANGAR|" + cleanPacketPart(playerId) + "|" + cleanPacketPart(baseId) + "|" + material.name() + "|" + Calc.round(amount));
    }
    void devAiCommand(String playerId, String command) { sendCommandToServer("DEVAI|" + cleanPacketPart(playerId) + "|" + cleanPacketPart(command)); }
    void requestObserverConversion(String playerId) {
        if (ObserverSessions.clientObserver(world)) return;
        sendCommandToServer("OBSERVER_CONVERT|" + cleanPacketPart(playerId));
    }
    void jump(String playerId, double x, double y) { viewSystem(playerId, world.wormholeTargetAt(x, y)); }
    void jump(String playerId, String targetSystemId, double x, double y) { viewSystem(playerId, targetSystemId); }

    void viewSystem(String playerId, String targetSystemId) {
        if (!canIssueViewCommands()) { blockCommand(); return; }
        String requestedSystem = cleanSystemId(targetSystemId);
        if (invalidSystemId(requestedSystem)) {
            world.status = "Unable to request that galaxy system.";
            return;
        }
        if (!viewRequestPending) {
            viewRequestFallbackSystemId = world.activeSystemId();
            viewRequestFallbackMode = viewSnapshotMode;
        }
        viewSnapshotMode = true;
        viewRequestPending = true;
        viewedSystemId = requestedSystem;
        pendingViewRevision = nextViewRevision++;
        world.status = "Requesting view of " + requestedSystem + " from the server.";
        sendReadOnlyToServer("VIEW_SYSTEM|" + playerId + "|" + requestedSystem + "|" + pendingViewRevision);
    }
    void wormholeTouch(String playerId) { sendCommandToServer("WHTOUCH|" + playerId); }
    void wormholeTouch(WormholeTouchRequest request) { if (request != null && request.valid()) sendCommandToServer(request.packet()); }

    void readEnv(String[] parts) { if (parts.length >= 4) syncEnv(parts[1], parts[2], parts[3]); else if (parts.length >= 3) syncEnv(world.systemId(), parts[1], parts[2]); }
    void readSeed(String seed) { try { world.useSystemSeed(Long.parseLong(seed)); } catch (NumberFormatException ignored) { } }
    void readWelcome(String[] parts) {
        if (parts.length < 4) return;
        int rgb;
        try { rgb = Integer.parseInt(parts[3]); }
        catch (NumberFormatException ex) { throw new SnapshotDecodeException("Malformed WELCOME packet: player color is not numeric."); }
        if (parts[1].isBlank() || parts[1].length() > 64 || parts[2].isBlank() || parts[2].length() > 128) {
            throw new SnapshotDecodeException("Malformed WELCOME packet: invalid player identity.");
        }
        // A password reclaim after a lost rotation must never silently register
        // a different player and discard the in-game identity or world progress.
        if (connectedOnce && !localPlayerId.equals(parts[1])) {
            failConnection("Server returned a different player identity during recovery.");
            return;
        }
        String newSessionToken = markerValue(parts, "SESSION");
        if (!validSessionToken(newSessionToken)) {
            throw new SnapshotDecodeException("Malformed WELCOME packet: missing or invalid session token.");
        }
        ConnectionId currentConnection = transport.clientConnectionId();
        if (state == ConnectionState.CONNECTED || state == ConnectionState.SYNCING) {
            if (welcomeConnection.equals(currentConnection) && localPlayerId.equals(parts[1])) {
                if (sessionToken.equals(newSessionToken)) return; // idempotent replay
                failConnection("Conflicting session token on the same authenticated TCP generation.");
                return;
            }
            // An active authenticated generation must not be replaced by an unsolicited WELCOME.
            failConnection("Conflicting player identity or connection generation in WELCOME.");
            return;
        }
        if (state != ConnectionState.JOINING && state != ConnectionState.RECONNECTING) return;
        // Only a newly accepted generation invalidates the previous radar projection.
        RadarBeltTrackingSystem.clear(world);
        RadarBeltTrackingSystem.markClient(world);
        ConnectionState previousState = state;
        if (derivedScopedCredential && PasswordAuth.validVerifier(authServerFingerprint)
                && PasswordAuth.decodeHex(authScopedSalt).length == 16
                && PasswordAuth.validVerifier(scopedPasswordVerifier)) {
            if (rememberScopedCredential) {
                SessionTokenStore.saveScopedCredential(config, authServerFingerprint, authScopedSalt, scopedPasswordVerifier);
            } else {
                SessionTokenStore.clearLegacyAuthDigest(config);
            }
        }
        authChallengeSalt = "";
        authChallengeNonce = "";
        sessionChallengeNonce = "";
        authRegistrationRequested = false;
        localPlayerId = parts[1];
        sessionToken = newSessionToken;
        welcomeConnection = currentConnection;
        lastSnapshotSequence = 0; // new TCP generation may have an earlier server snapshot sequence
        readyAcknowledged = false;
        lastReadySend = 0;
        lastSyncRetry = System.currentTimeMillis();
        syncTransitions++;
        state = ConnectionState.SYNCING;
        syncingResume = previousState == ConnectionState.RECONNECTING || connectedOnce;
        pendingReadyName = parts[2];
        failureMessage = "";
        lastTransportFailure = "";
        transport.clearOutbound();
        long now = System.currentTimeMillis();
        attemptStarted = now;
        lastServerPacket = now;
        lastPing = now;
        lastHandshake = 0;
        if (parts.length >= 7) syncEnv(parts[4], parts[5], parts[6]); else if (parts.length >= 6) syncEnv(world.systemId(), parts[4], parts[5]); else if (parts.length >= 5) readSeed(parts[4]);
        PlayerRegistry.register(localPlayerId, parts[2], rgb, true);
        boolean observerJoin = observerRequest.requested() || ObserverSessions.clientObserver(world);
        if (!observerJoin) {
            world.ensurePlayerHome(localPlayerId, WorldNetAccess.usesPrimaryHome(localPlayerId));
            world.activateSystem(world.playerHomeSystemId(localPlayerId));
        }
        viewedSystemId = world.activeSystemId();
        viewSnapshotMode = observerJoin;
        viewRequestPending = false;
        viewRequestFallbackMode = false;
        viewRequestFallbackSystemId = "";
        pendingViewRevision = 0;
        devApproved = !observerJoin && flag(markerValue(parts, "DEV"));
        world.setDevFreeBuild(localPlayerId, devApproved);
        SessionTokenStore.save(config, localPlayerId, sessionToken);
        world.status = syncingResume
                ? "Session resumed. Receiving authoritative state for " + pendingReadyName + "."
                : "Server accepted " + pendingReadyName + ". Receiving authoritative state.";
        System.out.println("[CONNECTION][WELCOME] player=" + localPlayerId
                + " connection=" + welcomeConnection + " phase=SYNCING retries=" + handshakeRetries);
    }

    void readSnapshot(String message) {
        // The INITIAL VIEW_SYNC is the authoritative readiness barrier. Applying regular
        // snapshots first can make the initial frame look stale and prevent readiness.
        if (state == ConnectionState.SYNCING) return;
        try {
            Snapshot snapshot = SnapshotReader.read(message);
            ResourceNetDebug.clientReceive("REGULAR", snapshot, lastSnapshotSequence, viewSnapshotMode);
            if (holdingDifferentView(snapshot)) return;
            if (stale(snapshot, "REGULAR")) return;
            boolean applyAsView = shouldApplyAsView(snapshot);
            if (applyAsView) WorldNetAccess.applyView(world, snapshot);
            else WorldNetAccess.apply(world, snapshot);
            acceptSnapshot(snapshot);
            updateViewModeFromRegularSnapshot(snapshot);
        } catch (SnapshotDecodeException ex) {
            rejectSnapshot(ex);
        }
    }

    void readFullView(String message) {
        if (discardNextInitialViewForTest && state == ConnectionState.SYNCING
                && !SyncFrame.isResourceCorrection(message)) {
            discardNextInitialViewForTest = false;
            System.out.println("[CONNECTION][FAULT_INJECTION] discarded first initial VIEW_SYNC");
            return;
        }
        try {
            Snapshot snapshot = SyncFrame.read(message);
            if (SyncFrame.isResourceCorrection(message)) {
                ResourceNetDebug.clientReceive("FULL_CORRECTION", snapshot, lastSnapshotSequence, viewSnapshotMode);
                if (holdingDifferentView(snapshot)) return;
                if (stale(snapshot, "FULL_CORRECTION")) return;
                boolean applyAsView = shouldApplyAsView(snapshot);
                WorldNetAccess.applyResourceCorrection(world, snapshot, applyAsView);
                acceptSnapshot(snapshot);
                updateViewModeFromRegularSnapshot(snapshot);
                return;
            }

            long frameViewRevision = SyncFrame.viewRevision(message);
            boolean requestedView = viewRequestPending;
            if (requestedView && frameViewRevision != pendingViewRevision) {
                ResourceNetDebug.ignoredSnapshot(world, snapshot, "obsolete view revision " + frameViewRevision
                        + " while waiting for " + pendingViewRevision);
                return;
            }
            ResourceNetDebug.clientReceive("FULL_VIEW", snapshot, lastSnapshotSequence, viewSnapshotMode);
            if (holdingDifferentView(snapshot)) return;
            if (stale(snapshot, "FULL_VIEW")) return;
            WorldNetAccess.applyFullView(world, snapshot);
            acceptSnapshot(snapshot);
            acceptAuthoritativeView(snapshot);
            if (requestedView) {
                viewRequestPending = false;
                viewRequestFallbackSystemId = "";
                viewRequestFallbackMode = false;
            }
            completeInitialSync();
        } catch (SnapshotDecodeException ex) {
            rejectSnapshot(ex);
        }
    }

    private void completeInitialSync() {
        if (state != ConnectionState.SYNCING) return;
        boolean resumed = syncingResume;
        String playerName = pendingReadyName.isBlank() ? PlayerRegistry.name(localPlayerId) : pendingReadyName;
        state = ConnectionState.CONNECTED;
        connectedOnce = true;
        syncingResume = false;
        pendingReadyName = "";
        long now = System.currentTimeMillis();
        attemptStarted = now;
        lastServerPacket = now;
        lastPing = now;
        sendClientReady(now);
        System.out.println("[CONNECTION][INITIAL_SYNC_RECEIVED] player=" + localPlayerId
                + " connection=" + welcomeConnection + " phase=READY elapsedMs=" + (now - lastSyncRetry)
                + " sequence=" + lastSnapshotSequence);
        if (ObserverSessions.clientObserver(world)) {
            world.status = (resumed ? "Reconnected" : "Joined") + " as read-only " + ObserverSessions.clientWatermark(world) + ".";
        } else {
            world.status = (resumed ? "Reconnected " : "Joined ") + world.activeSystemId() + " as " + playerName + devStatus(devApproved);
        }
    }

    private boolean readWorldInfo(String message) {
        if (message == null || !message.startsWith("WORLDINFO|")) return false;
        try {
            SkirmishRuntime.bind(world, SkirmishSettings.fromPacket(message));
        } catch (IllegalArgumentException ex) {
            failConnection("Server sent invalid skirmish settings.");
        }
        return true;
    }

    private boolean readGalaxy(String message) {
        if (message == null || !message.startsWith("GALAXY|")) return false;
        GalaxyMapWire.Decoded decoded = GalaxyMapWire.decode(message);
        if (decoded.ownerProjection().present()) {
            String ownerId = decoded.ownerProjection().ownerId();
            boolean localAssigned = localPlayerId != null && !localPlayerId.isBlank()
                    && !"WAIT".equals(localPlayerId) && !"SOLO".equals(localPlayerId);
            if (!localAssigned) {
                System.err.println("Ignored owner-scoped GALAXY packet before local player assignment: " + ownerId + ".");
                return true;
            }
            if (!localPlayerId.equals(ownerId)) {
                System.err.println("Ignored stale GALAXY packet for owner " + ownerId
                        + " while local player is " + localPlayerId + ".");
                return true;
            }
        }
        world.configureGalaxyCopies(decoded.copiesPerTemplate());
        if (decoded.ownerProjection().present()) {
            OwnerFleetLocationRegistry.replace(world, decoded.ownerProjection().ownerId(), decoded.ownerUnitLocations());
            if (decoded.strategicSummary() != null) {
                StrategicSummaryRegistry.replace(world, decoded.strategicSummary());
            }
        }
        world.applyRemoteGalaxyMapSnapshot(decoded.snapshot());
        return true;
    }

    private boolean readLeaderboard(String message) {
        if (message == null || !message.startsWith("LEADER|")) return false;
        GlobalLeaderboard.set(world, GlobalLeaderboard.decode(message));
        return true;
    }

    private boolean readDevStatus(String message) {
        if (message == null || !message.startsWith("DEVSTATUS|")) return false;
        String[] parts = message.split("\\|", -1);
        devApproved = !ObserverSessions.clientObserver(world) && parts.length > 1 && flag(parts[1]);
        world.setDevFreeBuild(localPlayerId, devApproved);
        world.status = ObserverSessions.clientObserver(world) ? "Observer sessions cannot use developer access."
                : "Dev access " + (devApproved ? "granted by host." : "revoked by host.");
        return true;
    }

    private boolean readViewDenied(String message) {
        if (message == null || !message.startsWith("VIEW_DENIED|")) return false;
        String[] parts = message.split("\\|", 4);
        long deniedRevision = 0;
        if (parts.length > 1) {
            try { deniedRevision = Math.max(0, Long.parseLong(parts[1])); }
            catch (NumberFormatException ignored) { }
        }
        boolean currentRequest = !viewRequestPending || deniedRevision == 0 || deniedRevision == pendingViewRevision;
        if (currentRequest) {
            String retainedView = parts.length > 2 ? cleanSystemId(parts[2]) : "";
            if (!invalidSystemId(retainedView)) {
                viewedSystemId = retainedView;
                viewSnapshotMode = true;
                viewRequestPending = true;
                pendingViewRevision = deniedRevision;
            } else {
                viewRequestPending = false;
                viewSnapshotMode = viewRequestFallbackMode;
                pendingViewRevision = 0;
                viewedSystemId = viewRequestFallbackSystemId == null || viewRequestFallbackSystemId.isBlank()
                        ? world.activeSystemId() : viewRequestFallbackSystemId;
                viewRequestFallbackSystemId = "";
                viewRequestFallbackMode = false;
            }
        }
        String reason = parts.length > 3 ? parts[3].trim() : "The server rejected that system view.";
        world.status = reason.isBlank() ? "The server rejected that system view." : reason;
        return true;
    }

    private boolean readObserverDenied(String message) {
        if (message == null || !message.startsWith("OBSERVER_DENIED|")) return false;
        String[] parts = message.split("\\|", 3);
        String reason = parts.length > 2 ? parts[2].trim() : "Observer request was rejected by the server.";
        world.status = reason.isBlank() ? "Observer request was rejected by the server." : reason;
        return true;
    }

    private boolean readJoinDenied(String message) {
        if (message == null || !message.startsWith("JOIN_DENIED|")) return false;
        if (state == ConnectionState.SYNCING || state == ConnectionState.CONNECTED) return true;
        String reason = message.length() > 12 ? message.substring(12).trim() : "Join refused by server.";
        if (reason.toLowerCase(java.util.Locale.ROOT).contains("password")) {
            SessionTokenStore.clear(config);
            sessionToken = "";
            passwordVerifier = "";
            scopedPasswordVerifier = "";
            authChallengeSalt = "";
            authScopedSalt = "";
            authServerFingerprint = "";
            authChallengeNonce = "";
            sessionChallengeNonce = "";
            authRegistrationRequested = false;
            derivedScopedCredential = false;
            rememberScopedCredential = false;
        }
        failConnection(reason.isBlank() ? "Join refused by server." : reason);
        return true;
    }

    private boolean readAuthRequired(String message) {
        if (message == null || !message.startsWith("AUTH_REQUIRED|")) return false;
        if (state != ConnectionState.JOINING) return true;
        String[] parts = message.split("\\|", -1);
        if (parts.length < 3 || PasswordAuth.decodeHex(parts[2]).length != 16
                || !preparePasswordMaterial(parts[2])) {
            if (state != ConnectionState.FAILED) failConnection("Server sent an invalid registration challenge.");
            return true;
        }
        boolean changed = !authRegistrationRequested || !parts[2].equals(authScopedSalt);
        authRegistrationRequested = true;
        authChallengeSalt = "";
        authChallengeNonce = "";
        state = ConnectionState.JOINING;
        if (changed) {
            sendControlToServer(joinMessage());
            lastHandshake = System.currentTimeMillis();
        }
        world.status = "Registering a server-scoped player credential for " + config.playerName + ".";
        return true;
    }

    private boolean readAuthChallenge(String message) {
        if (message == null || !message.startsWith("AUTH_CHALLENGE|")) return false;
        if (state != ConnectionState.JOINING) return true;
        String[] parts = message.split("\\|", -1);
        PasswordAuth.ChallengeSalts salts = parts.length < 4
                ? PasswordAuth.ChallengeSalts.EMPTY : PasswordAuth.decodeChallengeSalts(parts[2]);
        if (!salts.valid() || !PasswordAuth.validNonce(parts[3])) {
            failConnection("Server sent an invalid password challenge.");
            return true;
        }
        String scopedSalt = PasswordAuth.encodeVerifier(salts.scopedSalt());
        if (!preparePasswordMaterial(scopedSalt)) return true;
        boolean changed = !parts[3].equals(authChallengeNonce);
        authRegistrationRequested = false;
        authChallengeSalt = PasswordAuth.encodeVerifier(salts.currentSalt());
        authScopedSalt = scopedSalt;
        authChallengeNonce = parts[3];
        state = ConnectionState.JOINING;
        if (changed) {
            sendControlToServer(joinMessage());
            lastHandshake = System.currentTimeMillis();
        }
        world.status = "Answering server-scoped password challenge for " + config.playerName + ".";
        return true;
    }

    private boolean readSessionBusy(String message) {
        if (message == null || !message.startsWith("SESSION_BUSY|")) return false;
        if (state != ConnectionState.RECONNECTING) return true;
        String reason = message.length() > 13 ? message.substring(13).trim() : "Saved session is already active.";
        sessionChallengeNonce = "";
        // Busy is a valid terminal owner conflict for this socket, not an immediate retry trigger.
        lastHandshake = System.currentTimeMillis() + 1_000;
        world.status = (reason.isBlank() ? "Saved session is already active." : reason) + " Waiting to resume.";
        return true;
    }

    private boolean readSessionChallenge(String message) {
        if (message == null || !message.startsWith("SESSION_CHALLENGE|")) return false;
        if (state != ConnectionState.RECONNECTING) return true;
        String[] parts = message.split("\\|", -1);
        if (parts.length < 3 || !parts[1].equals(localPlayerId) || !PasswordAuth.validNonce(parts[2])) {
            failConnection("Server sent an invalid resume challenge.");
            return true;
        }
        boolean changed = !parts[2].equals(sessionChallengeNonce);
        sessionChallengeNonce = parts[2];
        state = ConnectionState.RECONNECTING;
        if (changed) {
            sendControlToServer(resumeMessage());
            lastHandshake = System.currentTimeMillis();
        }
        world.status = "Answering saved session challenge for " + localPlayerId + ".";
        return true;
    }

    private boolean readSessionDenied(String message) {
        if (message == null || !message.startsWith("SESSION_DENIED|")) return false;
        // A delayed denial from an earlier handshake must not evict a session
        // that already accepted WELCOME and authoritative state.
        if (state != ConnectionState.RECONNECTING) return true;
        String reason = message.length() > 15 ? message.substring(15).trim() : "Saved session was rejected.";
        boolean reclaimSamePlayer = connectedOnce;
        boolean hasReclaimCredential = PasswordAuth.validVerifier(scopedPasswordVerifier)
                || config.localHostClientMode() && PasswordAuth.validVerifier(passwordVerifier);
        if (reclaimSamePlayer && hasReclaimCredential) {
            SessionTokenStore.clearRejectedSessionToken(config);
        } else {
            SessionTokenStore.clear(config);
        }
        sessionToken = "";
        sessionChallengeNonce = "";
        transport.clearOutbound();
        if (reclaimSamePlayer && !hasReclaimCredential) {
            failConnection("Session resume expired and the player credential is unavailable. Sign in again.");
            return true;
        }
        // Resume rotations can be lost repeatedly under a broken connection.
        // Re-authenticate with the scoped password credential instead of treating
        // the old session token as permanent authority or losing the player ID.
        if (!reclaimSamePlayer) localPlayerId = "SOLO";
        state = ConnectionState.JOINING;
        attemptStarted = System.currentTimeMillis();
        lastHandshake = 0;
        authChallengeSalt = "";
        authChallengeNonce = "";
        authRegistrationRequested = false;
        world.status = reclaimSamePlayer
                ? "Session resume token expired. Reclaiming the existing player with password authentication."
                : (reason.isBlank() ? "Saved session was rejected." : reason)
                    + (observerRequest.requested() ? " Rejoining with observer permission." : " Signing in again.");
        return true;
    }

    private boolean readSystemDelete(String message) {
        if (message == null || !message.startsWith("SYSDEL|")) return false;
        boolean deletedViewedSystem = false;
        boolean deletedActiveSystem = false;
        String body = message.length() > 7 ? message.substring(7) : "";
        for (String raw : body.split(";")) {
            String systemId = cleanSystemId(raw);
            if (systemId.isBlank()) continue;
            deletedViewedSystem |= systemId.equals(viewedSystemId);
            deletedActiveSystem |= systemId.equals(world.activeSystemId());
            String owner = ownerFromHomeSystem(systemId);
            if (owner.isBlank() || owner.equals(localPlayerId)) continue;
            PlayerRegistry.remove(owner);
            world.removePlayerAndPruneEmptySystems(owner);
        }
        if (deletedViewedSystem || deletedActiveSystem) {
            viewSnapshotMode = ObserverSessions.clientObserver(world);
            viewRequestPending = false;
            viewRequestFallbackMode = false;
            viewRequestFallbackSystemId = "";
            pendingViewRevision = 0;
            if (!ObserverSessions.clientObserver(world)) {
                world.ensurePlayerHome(localPlayerId);
                world.activateSystem(world.playerHomeSystemId(localPlayerId));
            }
            viewedSystemId = world.activeSystemId();
        }
        world.status = "Removed abandoned system from galaxy map.";
        return true;
    }

    private String ownerFromHomeSystem(String systemId) {
        String prefix = StarSystems.PLAYER_HOME_SYSTEM_ID + "_";
        return systemId != null && systemId.startsWith(prefix) ? systemId.substring(prefix.length()) : "";
    }

    private boolean shouldApplyAsView(Snapshot snapshot) {
        return ObserverSessions.clientObserver(world) || viewSnapshotMode || currentViewSnapshot(snapshot)
                && !WorldNetAccess.hasPlayerAssets(snapshot, localPlayerId);
    }

    private void updateViewModeFromRegularSnapshot(Snapshot snapshot) {
        if (!currentViewSnapshot(snapshot)) return;
        viewedSystemId = snapshot.systemId();
        viewSnapshotMode = ObserverSessions.clientObserver(world) || !WorldNetAccess.hasPlayerAssets(snapshot, localPlayerId);
    }

    private void acceptAuthoritativeView(Snapshot snapshot) {
        if (snapshot == null || snapshot.systemId() == null || snapshot.systemId().isBlank()) return;
        viewedSystemId = snapshot.systemId();
        viewSnapshotMode = ObserverSessions.clientObserver(world) || !WorldNetAccess.hasPlayerAssets(snapshot, localPlayerId);
    }

    private boolean currentViewSnapshot(Snapshot snapshot) {
        if (snapshot == null || snapshot.systemId() == null || snapshot.systemId().isBlank()) return false;
        return snapshot.systemId().equals(viewedSystemId)
                || snapshot.systemId().equals(world.activeSystemId());
    }

    private boolean holdingDifferentView(Snapshot snapshot) {
        if (!viewSnapshotMode || viewedSystemId == null || viewedSystemId.isBlank()) return false;
        if (invalidSystemId(viewedSystemId)) { viewSnapshotMode = ObserverSessions.clientObserver(world); viewedSystemId = world.activeSystemId(); return false; }
        String systemId = snapshot.systemId();
        if (systemId == null || systemId.isBlank() || systemId.equals(viewedSystemId)) return false;
        ResourceNetDebug.ignoredSnapshot(world, snapshot, "holding requested view " + viewedSystemId);
        return true;
    }

    private boolean stale(Snapshot snapshot, String kind) {
        long snapshotSequence = snapshot.sequence();
        if (snapshotSequence <= 0) return false;
        if (snapshotSequence <= lastSnapshotSequence) {
            ResourceNetDebug.staleSnapshot(kind, snapshot, lastSnapshotSequence);
            return true;
        }
        return false;
    }

    private void acceptSnapshot(Snapshot snapshot) {
        if (snapshot.sequence() > lastSnapshotSequence) lastSnapshotSequence = snapshot.sequence();
    }

    private void rejectSnapshot(SnapshotDecodeException ex) {
        transport.recordSnapshotRejected();
        String message = ex.getMessage();
        world.status = message == null || message.isBlank()
                ? "Snapshot rejected: incompatible or corrupted state."
                : message;
        System.err.println(world.status);
    }

    private void beginReconnect(long now) {
        if (state != ConnectionState.CONNECTED && state != ConnectionState.SYNCING) return;
        if (sessionToken.isBlank()) {
            failConnection("Connection lost and no resumable session is available.");
            return;
        }
        state = ConnectionState.RECONNECTING;
        syncingResume = true;
        pendingReadyName = "";
        sessionChallengeNonce = "";
        welcomeConnection = ConnectionId.NONE;
        readyAcknowledged = false;
        attemptStarted = now;
        lastHandshake = 0;
        handshakeRetries = 0;
        devApproved = false;
        world.setDevFreeBuild(localPlayerId, false);
        transport.clearOutbound();
        transport.reconnectClient();
        world.status = "Connection interrupted. Reconnecting to " + config.serverAddress + " without dropping player state.";
    }

    private void sendClientReady(long now) {
        if (state != ConnectionState.CONNECTED || lastSnapshotSequence <= 0) return;
        sendControlToServer("CLIENT_READY|" + localPlayerId + "|" + lastSnapshotSequence);
        lastReadySend = now;
    }

    private String transportDetail(String message) {
        if (lastTransportFailure.isBlank()) return message;
        return message + " Last transport error: " + lastTransportFailure;
    }

    private void failConnection(String message) {
        state = ConnectionState.FAILED;
        devApproved = false;
        syncingResume = false;
        pendingReadyName = "";
        world.setDevFreeBuild(localPlayerId, false);
        failureMessage = message;
        transport.clearOutbound();
        world.status = failureMessage;
    }

    private boolean fromConfiguredServer(NetPacket packet) {
        if (packet == null || config.serverAddress == null || config.serverAddress.getAddress() == null
                || config.serverAddress.getPort() != packet.port()
                || !config.serverAddress.getAddress().equals(packet.address())) return false;
        ConnectionId current = transport.clientConnectionId();
        ConnectionId incoming = packet.connectionId();
        return current == null || !current.valid() || incoming == null || !incoming.valid() || current.equals(incoming);
    }

    private String joinMessage() {
        boolean observer = observerRequest.requested();
        String request = !observer && config.devMode ? "DEV" : "NODEV";
        String token = !observer && config.devMode ? config.devToken : "";
        String message = "JOIN|" + cleanPacketPart(config.playerName) + "|" + request + "|" + token
                + (observer ? "|OBSERVER|1" : "");
        if (!authChallengeNonce.isBlank() && !authChallengeSalt.isBlank()) {
            String credential = scopedPasswordVerifier;
            if (!passwordVerifier.isBlank() && !credential.isBlank()) credential += ":" + passwordVerifier;
            return message + (credential.isBlank() ? "" : "|AUTH_REGISTER|" + cleanPacketPart(credential))
                    + "|AUTH_PROOF_NONCE|" + cleanPacketPart(authChallengeNonce);
        }
        if (authRegistrationRequested && !scopedPasswordVerifier.isBlank()) {
            return message + "|AUTH_REGISTER|" + cleanPacketPart(scopedPasswordVerifier);
        }
        return message;
    }

    private boolean preparePasswordMaterial(String scopedSalt) {
        if (config.localHostClientMode()) {
            if (!PasswordAuth.validVerifier(passwordVerifier)
                    || PasswordAuth.decodeHex(scopedSalt).length != 16) {
                failConnection("The graphical HOST credential is unavailable.");
                return false;
            }
            scopedPasswordVerifier = passwordVerifier;
            authScopedSalt = scopedSalt.toLowerCase(java.util.Locale.ROOT);
            derivedScopedCredential = false;
            rememberScopedCredential = false;
            return true;
        }
        String fingerprint = SessionTokenStore.serverFingerprint(config);
        if (!PasswordAuth.validVerifier(fingerprint) || PasswordAuth.decodeHex(scopedSalt).length != 16) {
            failConnection("The verified TLS server identity is unavailable; refusing to derive a login credential.");
            return false;
        }
        String normalizedFingerprint = fingerprint.toLowerCase(java.util.Locale.ROOT);
        String normalizedScopedSalt = scopedSalt.toLowerCase(java.util.Locale.ROOT);
        if (PasswordAuth.validVerifier(scopedPasswordVerifier)
                && normalizedFingerprint.equals(authServerFingerprint)
                && normalizedScopedSalt.equals(authScopedSalt)) {
            return true;
        }
        SessionTokenStore.ScopedCredential stored = SessionTokenStore.scopedCredential(config);
        if (stored.matches(fingerprint, scopedSalt)) {
            scopedPasswordVerifier = stored.verifier();
            authServerFingerprint = fingerprint.toLowerCase(java.util.Locale.ROOT);
            authScopedSalt = scopedSalt.toLowerCase(java.util.Locale.ROOT);
            derivedScopedCredential = false;
            rememberScopedCredential = false;
            return true;
        }
        if (stored.valid()) SessionTokenStore.clearScopedCredential(config);
        PendingPlayerPassword.Entry pending = PendingPlayerPassword.take(config);
        if (pending == null) {
            failConnection("Re-enter the player password for this verified server identity.");
            return false;
        }
        char[] password = pending.password();
        try {
            passwordVerifier = PasswordAuth.verifier(config.playerName, password);
            scopedPasswordVerifier = PasswordAuth.scopedVerifier(config.playerName, password, fingerprint,
                    PasswordAuth.decodeHex(scopedSalt));
            authServerFingerprint = fingerprint.toLowerCase(java.util.Locale.ROOT);
            authScopedSalt = scopedSalt.toLowerCase(java.util.Locale.ROOT);
            derivedScopedCredential = PasswordAuth.validVerifier(scopedPasswordVerifier);
            rememberScopedCredential = pending.rememberCredential();
            if (!derivedScopedCredential) {
                failConnection("Could not derive the server-scoped player credential.");
                return false;
            }
            return true;
        } finally {
            java.util.Arrays.fill(password, '\0');
            pending.close();
        }
    }

    private String resumeMessage() {
        boolean observer = observerRequest.requested() || ObserverSessions.clientObserver(world);
        String request = !observer && config.devMode ? "DEV" : "NODEV";
        String devToken = !observer && config.devMode ? config.devToken : "";
        byte[] tokenDigest = PasswordAuth.tokenDigest(sessionToken);
        try {
            String reference = PasswordAuth.sessionReference(tokenDigest);
            String message = "RESUME|" + cleanPacketPart(localPlayerId) + "|" + cleanPacketPart(reference)
                    + "|" + request + "|" + devToken + (observer ? "|OBSERVER|1" : "");
            if (!PasswordAuth.validNonce(sessionChallengeNonce)) return message;

            String proof = PasswordAuth.sessionProof(tokenDigest, localPlayerId, sessionChallengeNonce);
            if (!PasswordAuth.validVerifier(proof)) return message;
            return message + "|SESSION_PROOF_NONCE|" + cleanPacketPart(sessionChallengeNonce)
                    + "|SESSION_PROOF|" + cleanPacketPart(proof);
        } finally {
            java.util.Arrays.fill(tokenDigest, (byte)0);
        }
    }

    private boolean canIssueCommands() {
        return state == ConnectionState.CONNECTED && !ObserverSessions.clientObserver(world);
    }

    private boolean canIssueViewCommands() { return state == ConnectionState.CONNECTED; }

    private void blockCommand() {
        world.status = switch (state) {
            case RECONNECTING -> "Command blocked while reconnecting.";
            case JOINING -> "Command blocked until the server accepts the connection.";
            case SYNCING -> "Command blocked until authoritative state finishes loading.";
            case DISCONNECTED -> "Command blocked because the client is disconnected.";
            case FAILED -> "Command blocked because the connection failed.";
            case CONNECTED -> ObserverSessions.clientObserver(world) ? "Observer session is read-only." : world.status;
        };
    }

    private void sendCommandToServer(String payload) {
        if (!canIssueCommands()) { blockCommand(); return; }
        if (canSendControl()) transport.sendOrdered(payload, config.serverAddress.getAddress(), config.serverAddress.getPort());
    }

    private void sendReadOnlyToServer(String payload) {
        if (!canIssueViewCommands()) { blockCommand(); return; }
        if (canSendControl()) transport.sendOrdered(payload, config.serverAddress.getAddress(), config.serverAddress.getPort());
    }

    private void sendControlToServer(String message) {
        if (canSendControl()) transport.send(message, config.serverAddress.getAddress(), config.serverAddress.getPort());
    }

    private boolean canSendControl() {
        return config.serverAddress != null && config.serverAddress.getAddress() != null;
    }

    private String markerValue(String[] parts, String marker) {
        if (parts == null || marker == null) return "";
        for (int i = 0; i + 1 < parts.length; i++) if (marker.equals(parts[i])) return parts[i + 1];
        return "";
    }

    private boolean validSessionToken(String value) {
        if (value == null || value.length() < 32 || value.length() > 256) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '-' && c != '_') return false;
        }
        return true;
    }

    private String cleanPacketPart(String value) { return value == null ? "" : value.replace("|", "").trim(); }
    private String cleanSystemId(String value) { return value == null ? "" : value.replace("|", "").trim(); }
    private boolean invalidSystemId(String value) { return value == null || value.isBlank() || value.contains("WAIT"); }
    private void syncEnv(String systemId, String seed, String time) { try { world.syncEnvironment(systemId, Long.parseLong(seed), Double.parseDouble(time)); } catch (NumberFormatException ignored) { } }
    private boolean flag(String value) { return "1".equals(value) || "true".equalsIgnoreCase(value) || "DEV".equalsIgnoreCase(value) || "YES".equalsIgnoreCase(value); }
    private String devStatus(boolean allowed) { if (allowed) return " (dev mode enabled by host)"; return config.devMode ? " (dev mode denied by host)" : ""; }

    private enum ConnectionState { JOINING, SYNCING, CONNECTED, RECONNECTING, DISCONNECTED, FAILED }
}
