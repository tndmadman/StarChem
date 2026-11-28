# Omission and regression report — 2026-11-28

| Defect ID | System | Expected | Observed | Root cause | Repair | Test | Status |
|---|---|---|---|---|---|---|---|
| AUDIT-001 | Branch enumeration | Count real remote branches only | 297 entries for 296 refs; phantom origin entry | Git shortened origin/HEAD to origin; string exclusion missed it | Full ref names and explicit symbolic-ref exclusion | scripts/test-audit-branches.py | PASS on 650cdd513958f21a6566e0bdb15d6f6244748590 |

Corrected structural audit: [`46167944662`](https://github.com/tndmadman/StarChem/actions/runs/46167944662) on `650cdd513958f21a6566e0bdb15d6f6244748590` (2026-11-28), 296 refs, 152 INTEGRATED, 143 BLOCKED, 1 BASELINE. Local isolated regression failed before the fix and passed afterward; CI also passed the regression and full structural audit.

Repair commit: `650cdd513958f21a6566e0bdb15d6f6244748590`. Files: scripts/audit-branches.py, scripts/test-audit-branches.py, .github/workflows/branch-structural-audit.yml. No gameplay code changed.

The incomplete semantic branch review is a blocker, not evidence of absence of other defects. No other defect is claimed repaired.
