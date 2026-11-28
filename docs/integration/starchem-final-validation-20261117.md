# StarChem — final validation matrix (working document)

Date: 2026-11-17. **Merge validation NOT COMPLETE.**

Original integration SHA: `371b5a51fb4be8df3bdb47c4245c660c1c66fb0f`. Final candidate branch: `integration/starchem-all-ready-20261117` (the SHA will change when these documents are committed).

## Evidence from previous head only

GitHub Actions lookup for `371b5a51fb4be8df3bdb47c4245c660c1c66fb0f` returned 26 pull-request-triggered workflow runs, 26 completed successfully. These are previous-head evidence and MUST NOT be recycled as checks on the new candidate documentation commit.

| Workflow | Run | Result on previous head |
|---|---|---|
| Research validation | [42397666546](https://github.com/tndmadman/StarChem/actions/runs/42397666546) | completed/success |
| Visual Content Validation | [42397666622](https://github.com/tndmadman/StarChem/actions/runs/42397666622) | completed/success |
| Station Visual Validation | [42397666513](https://github.com/tndmadman/StarChem/actions/runs/42397666513) | completed/success |
| Scenario Validation | [42397666545](https://github.com/tndmadman/StarChem/actions/runs/42397666545) | completed/success |
| Game Swing UI Validation | [42397666575](https://github.com/tndmadman/StarChem/actions/runs/42397666575) | completed/success |
| Ship Visual Validation | [42397666582](https://github.com/tndmadman/StarChem/actions/runs/42397666582) | completed/success |
| AI Validation | [42397666499](https://github.com/tndmadman/StarChem/actions/runs/42397666499) | completed/success |
| Galaxy Event Validation | [42397666632](https://github.com/tndmadman/StarChem/actions/runs/42397666632) | completed/success |
| AI Stress | [42397666492](https://github.com/tndmadman/StarChem/actions/runs/42397666492) | completed/success |
| TLS identity and private storage validation | [42397666520](https://github.com/tndmadman/StarChem/actions/runs/42397666520) | completed/success |
| Security Integration Validation | [42397666617](https://github.com/tndmadman/StarChem/actions/runs/42397666617) | completed/success |
| Observer Session Validation | [42397666556](https://github.com/tndmadman/StarChem/actions/runs/42397666556) | completed/success |
| Diplomacy Validation | [42397666614](https://github.com/tndmadman/StarChem/actions/runs/42397666614) | completed/success |
| Ambient Graphics Validation | [42397666568](https://github.com/tndmadman/StarChem/actions/runs/42397666568) | completed/success |
| Windows Observation Store | [42397666602](https://github.com/tndmadman/StarChem/actions/runs/42397666602) | completed/success |
| StarChem v1.8 Release Candidate | [42397666510](https://github.com/tndmadman/StarChem/actions/runs/42397666510) | completed/success |
| Feature Rollup Validation | [42397666525](https://github.com/tndmadman/StarChem/actions/runs/42397666525) | completed/success |
| Solo Save Load Validation | [42397666534](https://github.com/tndmadman/StarChem/actions/runs/42397666534) | completed/success |
| Celestial Gameplay Validation | [42397666569](https://github.com/tndmadman/StarChem/actions/runs/42397666569) | completed/success |
| Graphics Integration Validation | [42397666629](https://github.com/tndmadman/StarChem/actions/runs/42397666629) | completed/success |
| Release StarChem | [42397666616](https://github.com/tndmadman/StarChem/actions/runs/42397666616) | completed/success |
| Orbital Resource Belt Radar Validation | [42397666600](https://github.com/tndmadman/StarChem/actions/runs/42397666600) | completed/success |
| CI | [42397666613](https://github.com/tndmadman/StarChem/actions/runs/42397666613) | completed/success |
| Multiplayer JOIN lifecycle verification | [42397666612](https://github.com/tndmadman/StarChem/actions/runs/42397666612) | completed/success |
| Java CI | [42397666615](https://github.com/tndmadman/StarChem/actions/runs/42397666615) | completed/success |
| Render Performance | [42397666580](https://github.com/tndmadman/StarChem/actions/runs/42397666580) | completed/success |

## Required verification on final candidate

| Gate | Exact requirement | Status | Evidence / blocker |
|---|---|---|---|
| Java canonical | Java 17; Gradle 8.10.2; `gradle clean check jar --no-daemon` | NOT RUN | No executable Git checkout/build agent in the connected repository tools |
| Focused Gradle validators | `validateTcpJoinLifecycle validateRadarBeltTracking validateSoloSaveLoad validateStartingFleet validateWorldLifecycle validateResourceRingPlacement` | NOT RUN | No command execution against repository |
| Canonical regressions | `validation/run-release-regressions.sh` | NOT RUN | No command execution against repository |
| Release candidate | `validation/run-v180-rc-acceptance.sh` | NOT RUN | No command execution against repository |
| TCP soak | `gradle tcpSoak -PsoakSeconds=900` | NOT RUN | No command execution against repository |
| Render benchmark | 33 scene/zoom conditions, five base/head pairs, 20% p95 ceiling | NOT RUN | Previous-head CI success cannot stand in for new candidate |
| Windows UI | 900×720, resize, fullscreen, DPI, campaign UI, overlays and packaged launchers | NOT RUN | No Windows game client or physical interaction access |
| Two-client multiplayer | Dedicated server, two clients, reconnect/restart, identity, fog, radar, protocol-17 rejection | NOT RUN | No physical/independent clients |
| Guided Start to Hauler | Real mining, production, lab, research, shipyard, save and resume | NOT RUN | No game-running acceptance environment |
| Corrupt save rollback | At least ten failures, including after world construction | NOT RUN | No game-running acceptance environment |
| Final head CI | Full workflows after candidate commit/PR | PENDING | Must inspect exact final SHA after PR exists |

All missing acceptance evidence is merge-blocking. Do not report PASS for any test not executed on the candidate SHA. CI checks on the previous branch are historical evidence, not final sign-off.

## Follow-up evidence checkpoint (2026-11-17, after audit tooling commits)

This section adds evidence without changing any earlier NOT RUN into PASS.

- Source review on candidate cdda4db33792beebf3e0662258abdd94747b2b86:
  MultiplayerCompatibility.PROTOCOL_VERSION = 18;
  config/starchem.json rulesVersion = 27;
  ServerSaveStore.SAVE_FORMAT_VERSION = 6.
  These are static code/configuration findings, not migration or protocol acceptance.
- scripts/audit-branches.py passed Python compilation and a synthetic three-branch
  Git smoke test. This is a tooling test, **not** a StarChem repository audit.
- The new Branch Structural Audit workflow was added to PR #462. It requires a
  completed run and review of generated CSV/JSON evidence before structural
  classification can be counted as checked.
- Graphics Integration Validation on the earlier candidate
  cc26b3a0f4db26837873a6ffb2fc2d1b04fe1373 FAILED:
  default background at zoom 0.45 had p50 9.988 -> 12.302 ms (+23.2%);
  multi-large-station at zoom 1.00 had p50 14.801 -> 17.951 ms (+21.3%).
  The workflow's sustained-p50 gate allows at most 20% regression.
  [Failure run](https://github.com/tndmadman/StarChem/actions/runs/44214893774).
  Do not assume it is reproduced on the final head without reviewing that run.
- The separate Render Performance workflow performs five paired runs with
  33 scene/zoom combinations and a 20% p95 regression contract; it is separate
  from the graphics integration workflow's p50 check.
- Final-head Java, graphics, render, and structural-audit workflows remain
  **PENDING / NOT VERIFIED** until the exact last commit finishes its checks.
- Actual Windows GUI, 900-second TCP soak, two-client dedicated-server acceptance,
  ten corrupted-load tests, and actual first-Hauler progression remain NOT RUN.

Do not merge from a static source review or partial workflow results.


## 2026-11-28 evidence checkpoint

Evidence checkpoint: `7eb2f8955edf0eb8c9625e8205c54910438f305e` (2026-11-18); these results do not certify a later commit.

| Workflow | Run | Result |
|---|---|---|
| Game Swing UI Validation | [44216079920](https://github.com/tndmadman/StarChem/actions/runs/44216079920) | success |
| AI Stress | [44216080339](https://github.com/tndmadman/StarChem/actions/runs/44216080339) | success |
| Branch Structural Audit | [44216080188](https://github.com/tndmadman/StarChem/actions/runs/44216080188) | success |
| Graphics Integration Validation | [44216080357](https://github.com/tndmadman/StarChem/actions/runs/44216080357) | success |
| Research validation | [44216080176](https://github.com/tndmadman/StarChem/actions/runs/44216080176) | success |
| TLS identity and private storage validation | [44216079881](https://github.com/tndmadman/StarChem/actions/runs/44216079881) | success |
| Ship Visual Validation | [44216080315](https://github.com/tndmadman/StarChem/actions/runs/44216080315) | success |
| Security Integration Validation | [44216080322](https://github.com/tndmadman/StarChem/actions/runs/44216080322) | success |
| Diplomacy Validation | [44216080333](https://github.com/tndmadman/StarChem/actions/runs/44216080333) | success |
| Ambient Graphics Validation | [44216080383](https://github.com/tndmadman/StarChem/actions/runs/44216080383) | success |
| Visual Content Validation | [44216079819](https://github.com/tndmadman/StarChem/actions/runs/44216079819) | success |
| AI Validation | [44216080167](https://github.com/tndmadman/StarChem/actions/runs/44216080167) | success |
| Solo Save Load Validation | [44216080250](https://github.com/tndmadman/StarChem/actions/runs/44216080250) | success |
| Feature Rollup Validation | [44216080228](https://github.com/tndmadman/StarChem/actions/runs/44216080228) | success |
| Galaxy Event Validation | [44216080249](https://github.com/tndmadman/StarChem/actions/runs/44216080249) | success |
| StarChem v1.8 Release Candidate | [44216079725](https://github.com/tndmadman/StarChem/actions/runs/44216079725) | success |
| Observer Session Validation | [44216080462](https://github.com/tndmadman/StarChem/actions/runs/44216080462) | success |
| Station Visual Validation | [44216079785](https://github.com/tndmadman/StarChem/actions/runs/44216079785) | success |
| Scenario Validation | [44216080224](https://github.com/tndmadman/StarChem/actions/runs/44216080224) | success |
| Windows Observation Store | [44216080304](https://github.com/tndmadman/StarChem/actions/runs/44216080304) | success |
| Orbital Resource Belt Radar Validation | [44216080201](https://github.com/tndmadman/StarChem/actions/runs/44216080201) | success |
| Celestial Gameplay Validation | [44216080254](https://github.com/tndmadman/StarChem/actions/runs/44216080254) | success |
| Release StarChem | [44216080295](https://github.com/tndmadman/StarChem/actions/runs/44216080295) | success |
| Java CI | [44216080284](https://github.com/tndmadman/StarChem/actions/runs/44216080284) | success |
| CI | [44216079777](https://github.com/tndmadman/StarChem/actions/runs/44216079777) | success |
| Multiplayer JOIN lifecycle verification | [44216079765](https://github.com/tndmadman/StarChem/actions/runs/44216079765) | success |
| Render Performance | [44216079961](https://github.com/tndmadman/StarChem/actions/runs/44216079961) | success |

Corrected structural audit: [`46167944662`](https://github.com/tndmadman/StarChem/actions/runs/46167944662) on `650cdd513958f21a6566e0bdb15d6f6244748590` (2026-11-28), 296 refs, 152 INTEGRATED, 143 BLOCKED, 1 BASELINE. Local isolated regression failed before the fix and passed afterward; CI also passed the regression and full structural audit.

| Acceptance gate | Result | Evidence |
|---|---|---|
| Canonical build and regression wall (prior head) | PASS | CI and release workflows above |
| Paired 33-scene render gate (prior head) | PASS | Render Performance logs confirm five pairs, unchanged threshold |
| Sustained p50 graphics gate (prior head) | PASS | Graphics Integration Validation logs |
| Automated solo and network validators (prior head) | PASS | Solo Save Load and JOIN lifecycle logs |
| Full 900-second TCP soak | NOT RUN in inspected results | 6-second smoke and 30-second RC soak only; candidate PR trigger added |
| Historical semantic audit | BLOCKED | 143 refs remain; branch-reconciliation.md |
| Windows graphical, independent clients, actual Hauler progression, full save corruption/migration, 60-minute stress | BLOCKED | No runnable local full checkout or physical Windows environment |
| New exact-head CI | NOT YET VERIFIED | Check PR #462 after this documentation/soak-trigger commit; no prior-head result is a final-head pass |

## Windows execution checkpoint — 2026-11-28

NOT READY — acceptance remains incomplete. Actual Windows 10 Home build 19045 testing is now available: Threadripper 3960X (24 cores / 48 threads), 34,242,519,040 bytes RAM, RTX 3090 (driver 32.0.15.9636), Java 17.0.6 and Gradle 8.10.2. Existing checkout and normal saves were retained; tests use a separate integration worktree and isolated client home/save paths.

Starting source: a59db6ee5ccb7948c79046df437e1b96ad198b89. The six focused gameplay/persistence validators and 20/64-system save benchmark passed. Full 900-second TCP soak passed in a 15m20s Gradle run (seed 1511506142, 69974 iterations, maxQueuedBytes=0). This is starting-build evidence, not final-repair-head certification.

Observed graphical execution: menu, genuine Guided Start, 15 ships / 2 bases, fleet box selection, normal mining/delivery, tutorial reaching Queue a Deployer, resource/manufacturing catalogs, autosave rotation, campaign reload, minimap navigation, and clean Save & Exit from a fixed package copy. First Hauler, full two-client graphical acceptance, display/DPI matrix, full corruption matrix, and sustained gameplay/performance remain NOT RUN or incomplete.

Repairs from Windows evidence: owner-only developer-token test fixture; event validator headless execution; station inspector moved into the game layer stack below consoles; explicit System.Security assembly load for Windows DPAPI with a real native encrypted roundtrip test; isolated snapshot-validator session storage; draining pre-pause snapshots in the slow-client fixture without weakening its assertions; Git Bash native classpath conversion for the real v1.7.0 migration fixture. Focused token/event/station/snapshot/slow-client/native-vault checks passed. Final-head full regression/soak/CI and graphical inspector recheck remain required.

Test setup exclusion: an early client used a JAR that was subsequently rebuilt, causing class-loading errors. Its delayed manufacturing/exit errors are invalid acceptance evidence. A fixed package copy subsequently reloaded the saved campaign and completed Save & Exit normally. No application repair was made for that setup error.

Local evidence root on the authorized PC: StarChem-Acceptance-20261128 (logs, reports, packages, and disposable campaign data). Historical branch reconciliation remains open; this execution does not close the outstanding semantic dispositions. No merge, release, tag change, or threshold relaxation.
