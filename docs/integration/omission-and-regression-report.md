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
