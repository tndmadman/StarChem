# Omission and regression report — 2026-11-28

| Defect ID | System | Expected | Observed | Root cause | Repair | Test | Status |
|---|---|---|---|---|---|---|---|
| AUDIT-001 | Branch enumeration | Count real remote branches only | 297 entries for 296 refs; phantom origin entry | Git shortened origin/HEAD to origin; string exclusion missed it | Full ref names and explicit symbolic-ref exclusion | scripts/test-audit-branches.py | PASS on 650cdd513958f21a6566e0bdb15d6f6244748590 |

Corrected structural audit: [`46167944662`](https://github.com/tndmadman/StarChem/actions/runs/46167944662) on `650cdd513958f21a6566e0bdb15d6f6244748590` (2026-11-28), 296 refs, 152 INTEGRATED, 143 BLOCKED, 1 BASELINE. Local isolated regression failed before the fix and passed afterward; CI also passed the regression and full structural audit.

Repair commit: `650cdd513958f21a6566e0bdb15d6f6244748590`. Files: scripts/audit-branches.py, scripts/test-audit-branches.py, .github/workflows/branch-structural-audit.yml. No gameplay code changed.

The incomplete semantic branch review is a blocker, not evidence of absence of other defects. No other defect is claimed repaired.

## JOIN-RADAR-001 — duplicate WELCOME clears radar projection

Source inspection at `974895ef961a360b5aefcaa92f57b68566b3dcb4`: PeerClientSide.readWelcome cleared RadarBeltTrackingSystem before validation and its existing same-generation idempotence check. Clearing removes client views, so a legitimate duplicate WELCOME discards the current authoritative radar data until a subsequent update.

Repair: move the cache reset after validation and the accepted JOINING/RECONNECTING state gate. Retain the existing trusted-session checks. TcpJoinLifecycleValidator now seeds a real server radar projection and checks the view immediately after replaying the already-accepted WELCOME handler on both clients; this avoids a periodic refresh hiding the defect. Existing real TCP duplicate-handshake checks remain. Java execution pending CI; do not claim PASS until the new exact-head run succeeds.

The structural audit also now emits exact matched/unmatched net changed paths and unique patch SHAs for every branch, including deleted/renamed paths. This is evidence for semantic review, not automatic feature approval.

## Windows execution checkpoint — 2026-11-28

NOT READY — acceptance remains incomplete. Actual Windows 10 Home build 19045 testing is now available: Threadripper 3960X (24 cores / 48 threads), 34,242,519,040 bytes RAM, RTX 3090 (driver 32.0.15.9636), Java 17.0.6 and Gradle 8.10.2. Existing checkout and normal saves were retained; tests use a separate integration worktree and isolated client home/save paths.

Starting source: a59db6ee5ccb7948c79046df437e1b96ad198b89. The six focused gameplay/persistence validators and 20/64-system save benchmark passed. Full 900-second TCP soak passed in a 15m20s Gradle run (seed 1511506142, 69974 iterations, maxQueuedBytes=0). This is starting-build evidence, not final-repair-head certification.

Observed graphical execution: menu, genuine Guided Start, 15 ships / 2 bases, fleet box selection, normal mining/delivery, tutorial reaching Queue a Deployer, resource/manufacturing catalogs, autosave rotation, campaign reload, minimap navigation, and clean Save & Exit from a fixed package copy. First Hauler, full two-client graphical acceptance, display/DPI matrix, full corruption matrix, and sustained gameplay/performance remain NOT RUN or incomplete.

Repairs from Windows evidence: owner-only developer-token test fixture; event validator headless execution; station inspector moved into the game layer stack below consoles; explicit System.Security assembly load for Windows DPAPI with a real native encrypted roundtrip test; isolated snapshot-validator session storage; draining pre-pause snapshots in the slow-client fixture without weakening its assertions; Git Bash native classpath conversion for the real v1.7.0 migration fixture. Focused token/event/station/snapshot/slow-client/native-vault checks passed. Final-head full regression/soak/CI and graphical inspector recheck remain required.

Test setup exclusion: an early client used a JAR that was subsequently rebuilt, causing class-loading errors. Its delayed manufacturing/exit errors are invalid acceptance evidence. A fixed package copy subsequently reloaded the saved campaign and completed Save & Exit normally. No application repair was made for that setup error.

Local evidence root on the authorized PC: StarChem-Acceptance-20261128 (logs, reports, packages, and disposable campaign data). Historical branch reconciliation remains open; this execution does not close the outstanding semantic dispositions. No merge, release, tag change, or threshold relaxation.
