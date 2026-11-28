# Final performance validation — 2026-11-28

**Automated prior-head render gates PASS; final-head and sustained gameplay gates outstanding.**

Evidence checkpoint: `7eb2f8955edf0eb8c9625e8205c54910438f305e` (2026-11-18); these results do not certify a later commit.

- [Render Performance](https://github.com/tndmadman/StarChem/actions/runs/44216079961): job log states five baseline and five candidate measurements across all 33 scenarios; all meet unchanged 20% limit.
- [Graphics Integration Validation](https://github.com/tndmadman/StarChem/actions/runs/44216080357): sustained render regression gate passed at unchanged 20% threshold.
- [Solo save/load](https://github.com/tndmadman/StarChem/actions/runs/44216080250): 20- and 64-system measurement step succeeded.
- No raw numeric CSV analysis, Windows CPU/GPU/frame-time/heap measurement, or 60-minute gameplay stress was executed in this session. Existing raw render reports are available through the linked workflow artifacts subject to retention.

Re-run both render gates on final SHA; collect raw CSV and matching settings, five independent paired runs, median/p95/p99 and sustained p50, actual memory/GC/CPU data, 20/64 systems, four inactive-system scheduling budget and disposal-cycle evidence. Do not relax thresholds.
