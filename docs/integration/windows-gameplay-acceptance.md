# Windows gameplay acceptance — 2026-11-28

**BLOCKED — graphical Windows environment unavailable.** Evidence checkpoint: `7eb2f8955edf0eb8c9625e8205c54910438f305e` (2026-11-18); these results do not certify a later commit.

[Release archive validation](https://github.com/tndmadman/StarChem/actions/runs/44216080295) passed its automated Windows launcher checksum/verification job; publication was skipped (correct for PR validation). [Game Swing UI Validation](https://github.com/tndmadman/StarChem/actions/runs/44216079920) passed. Neither establishes physical Windows gameplay.

Manual worksheet (record actual hardware, Windows build, Java, DPI, resolution, exact commit, package checksum, screenshot/log and PASS/FAIL for each):
- Extract validated package in a path with spaces; launch as non-admin, verify Java discovery and missing-Java error, dedicated server launcher.
- Resize 760→740→760→740→760→640→760; 900×720, 1920×1080, 2560×1440; fullscreen/maximize/restore; 100/125/150/200% DPI.
- Fresh custom campaigns with 1/10/15/50 Prospectors and Tier 1 radar; invalid values.
- Station popup dismissal for manufacturing, resource catalog, codex, tutorial, narration, Escape/settings/save/load/quit; repeat on campaign switching.
- Radar T1/T2/T3 selection limits, independent stations, moving indicators, depletion/respawn, empty selection, save/load, minimap agreement, AREA/WORMHOLES.
- Solo and two-client actual gameplay, visual/audio checks, 60-minute representative sessions, memory/CPU/frame-time evidence.

No manual case was executed here. Run the worksheet on the intended Windows machine and preserve exact-head evidence.

## Windows execution checkpoint — 2026-11-28

NOT READY — acceptance remains incomplete. Actual Windows 10 Home build 19045 testing is now available: Threadripper 3960X (24 cores / 48 threads), 34,242,519,040 bytes RAM, RTX 3090 (driver 32.0.15.9636), Java 17.0.6 and Gradle 8.10.2. Existing checkout and normal saves were retained; tests use a separate integration worktree and isolated client home/save paths.

Starting source: a59db6ee5ccb7948c79046df437e1b96ad198b89. The six focused gameplay/persistence validators and 20/64-system save benchmark passed. Full 900-second TCP soak passed in a 15m20s Gradle run (seed 1511506142, 69974 iterations, maxQueuedBytes=0). This is starting-build evidence, not final-repair-head certification.

Observed graphical execution: menu, genuine Guided Start, 15 ships / 2 bases, fleet box selection, normal mining/delivery, tutorial reaching Queue a Deployer, resource/manufacturing catalogs, autosave rotation, campaign reload, minimap navigation, and clean Save & Exit from a fixed package copy. First Hauler, full two-client graphical acceptance, display/DPI matrix, full corruption matrix, and sustained gameplay/performance remain NOT RUN or incomplete.

Repairs from Windows evidence: owner-only developer-token test fixture; event validator headless execution; station inspector moved into the game layer stack below consoles; explicit System.Security assembly load for Windows DPAPI with a real native encrypted roundtrip test; isolated snapshot-validator session storage; draining pre-pause snapshots in the slow-client fixture without weakening its assertions; Git Bash native classpath conversion for the real v1.7.0 migration fixture. Focused token/event/station/snapshot/slow-client/native-vault checks passed. Final-head full regression/soak/CI and graphical inspector recheck remain required.

Test setup exclusion: an early client used a JAR that was subsequently rebuilt, causing class-loading errors. Its delayed manufacturing/exit errors are invalid acceptance evidence. A fixed package copy subsequently reloaded the saved campaign and completed Save & Exit normally. No application repair was made for that setup error.

Local evidence root on the authorized PC: StarChem-Acceptance-20261128 (logs, reports, packages, and disposable campaign data). Historical branch reconciliation remains open; this execution does not close the outstanding semantic dispositions. No merge, release, tag change, or threshold relaxation.
