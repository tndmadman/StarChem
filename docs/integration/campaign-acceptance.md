# Campaign acceptance — 2026-11-28

**BLOCKED for full acceptance.** Evidence checkpoint: `7eb2f8955edf0eb8c9625e8205c54910438f305e` (2026-11-18); these results do not certify a later commit.

[Previously successful solo save/load workflow](https://github.com/tndmadman/StarChem/actions/runs/44216080250): full Gradle checks, independent solo validator and supported 20-/64-system save/load measurement steps succeeded. This is automated evidence only.

The documented catalog reachability checks reported the first-Hauler budget; no actual mined-Iron-to-first-Hauler progression was demonstrated by this session. Remaining: independent A/B/C campaigns; A-B-A switching; save, Save As, autosave, rename/delete, backup, interrupted writes; ten corruption categories and post-world-construction rollback; genuine historical fixtures; actual first-Hauler gameplay through production and research without grants; NPC on/off and save/resume. Record authoritative before/after state and logs; mark unexecuted cases NOT RUN.

## Windows execution checkpoint — 2026-11-28

NOT READY — acceptance remains incomplete. Actual Windows 10 Home build 19045 testing is now available: Threadripper 3960X (24 cores / 48 threads), 34,242,519,040 bytes RAM, RTX 3090 (driver 32.0.15.9636), Java 17.0.6 and Gradle 8.10.2. Existing checkout and normal saves were retained; tests use a separate integration worktree and isolated client home/save paths.

Starting source: a59db6ee5ccb7948c79046df437e1b96ad198b89. The six focused gameplay/persistence validators and 20/64-system save benchmark passed. Full 900-second TCP soak passed in a 15m20s Gradle run (seed 1511506142, 69974 iterations, maxQueuedBytes=0). This is starting-build evidence, not final-repair-head certification.

Observed graphical execution: menu, genuine Guided Start, 15 ships / 2 bases, fleet box selection, normal mining/delivery, tutorial reaching Queue a Deployer, resource/manufacturing catalogs, autosave rotation, campaign reload, minimap navigation, and clean Save & Exit from a fixed package copy. First Hauler, full two-client graphical acceptance, display/DPI matrix, full corruption matrix, and sustained gameplay/performance remain NOT RUN or incomplete.

Repairs from Windows evidence: owner-only developer-token test fixture; event validator headless execution; station inspector moved into the game layer stack below consoles; explicit System.Security assembly load for Windows DPAPI with a real native encrypted roundtrip test; isolated snapshot-validator session storage; draining pre-pause snapshots in the slow-client fixture without weakening its assertions; Git Bash native classpath conversion for the real v1.7.0 migration fixture. Focused token/event/station/snapshot/slow-client/native-vault checks passed. Final-head full regression/soak/CI and graphical inspector recheck remain required.

Test setup exclusion: an early client used a JAR that was subsequently rebuilt, causing class-loading errors. Its delayed manufacturing/exit errors are invalid acceptance evidence. A fixed package copy subsequently reloaded the saved campaign and completed Save & Exit normally. No application repair was made for that setup error.

Local evidence root on the authorized PC: StarChem-Acceptance-20261128 (logs, reports, packages, and disposable campaign data). Historical branch reconciliation remains open; this execution does not close the outstanding semantic dispositions. No merge, release, tag change, or threshold relaxation.
