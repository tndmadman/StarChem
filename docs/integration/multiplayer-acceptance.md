# Multiplayer acceptance — 2026-11-28

**BLOCKED for full acceptance.** Evidence checkpoint: `7eb2f8955edf0eb8c9625e8205c54910438f305e` (2026-11-18); these results do not certify a later commit.

- [JOIN lifecycle verification](https://github.com/tndmadman/StarChem/actions/runs/44216079765): completed successfully; compile, focused network/security/session validators, and complete Gradle verification passed.
- [Java CI](https://github.com/tndmadman/StarChem/actions/runs/44216080284): fleet control groups over TCP, resource replication, and authoritative fog persistence passed.
- [Release candidate](https://github.com/tndmadman/StarChem/actions/runs/44216079725): 30-second TCP soak passed. Normal check includes a six-second smoke soak. Neither is a 900-second soak.
- Existing `tcpSoak` Gradle task accepts `-PsoakSeconds=900`; the dedicated workflow previously had only schedule and manual triggers. Candidate-specific PR triggering and exact-head checkout are added to collect full-duration evidence.

Outstanding: inspect the new 900-second soak run and its logs; two independent graphical clients, distinct identities, authentication and READY timing, live gameplay and fog/ownership acceptance, disconnect/reconnect with active production, server restart/persistence, real LAN/WAN where available, protocol mismatch and state preservation. Do not substitute automated loopback or a short soak for the full required acceptance. No physical multiplayer test was executed here.
