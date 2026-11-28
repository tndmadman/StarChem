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
