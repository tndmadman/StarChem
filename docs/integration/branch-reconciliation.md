# Historical branch reconciliation — 2026-11-28

**INCOMPLETE — 143 refs require semantic disposition.**

Main: `0c16204cf835bacb25449ee58af016b2e786f3a5`. Audited candidate: `650cdd513958f21a6566e0bdb15d6f6244748590`.

Corrected structural audit: [`46167944662`](https://github.com/tndmadman/StarChem/actions/runs/46167944662) on `650cdd513958f21a6566e0bdb15d6f6244748590` (2026-11-28), 296 refs, 152 INTEGRATED, 143 BLOCKED, 1 BASELINE. Local isolated regression failed before the fix and passed afterward; CI also passed the regression and full structural audit.

All nine exact source PR heads #453–#461 were rechecked against the audited candidate using GitHub compare: each is zero ahead, with the source SHA equal to its merge base. Ancestry is not proof of behavioral preservation.

The 143 blocked refs represent 138 unique head SHAs. Duplicate refs remain individually inventoried. The existing audit artifact contains full Git tree SHAs, patch counts, merge bases, and file lists. It is structural evidence, not a completed semantic audit.

## Priority source-tree triage

For the ten priority divergent branches, the complete recursive branch and candidate trees were compared against the changed paths in each branch's merge-base comparison. Exact matching blob identities (or matching absence for deleted paths) are evidence for those paths only. All ten remain BLOCKED for whole-feature semantic review.

| Branch | Historical changed paths | Exact matching paths | Differing paths |
|---|---:|---:|---:|
| agent/fix-corsair-remote-view | 75 | 31 | 44 |
| automation/ai-lifecycle-fix | 65 | 20 | 45 |
| graphics-388-foundation-overhaul | 79 | 53 | 26 |
| feature/centralized-manufacturing-ui | 16 | 6 | 10 |
| feature/issue-384-scenario-framework | 22 | 11 | 11 |
| agent/issue-69-fog-implementation | 39 | 8 | 31 |
| agent/issue-69-authoritative-fog | 24 | 5 | 19 |
| agent/issue-290-control-groups | 23 | 6 | 17 |
| issue-383-procedural-galaxy | 20 | 12 | 8 |
| hotfix/v1.8.2-multiplayer-join | 6 | 3 | 3 |

Key preservation evidence: the candidate retains exact copies of NpcFactionScopedRuntimeReset, ManufacturingPolicyPanel, ControlGroupValidator and ControlGroupTcpValidator, GalaxyGenerationSettings, GalaxyMapWireValidator from their respective historical branches. Later implementations in the remaining paths require behavioral comparison; do not import old files wholesale.

## Complete observed branch inventory

This table records structural classification on the audited SHA, not semantic approval. BLOCKED means review remains open. INTEGRATED means ancestry only. Main is the baseline.

| Branch | Head SHA | Structural disposition |
|---|---|---|
| `agent/add-in-game-codex` | `bbce7f6d79ee5f441e7df6dcaff4acc6875336cb` | INTEGRATED |
| `agent/add-proprietary-license` | `d9225beb0f3bef41521e85fee6bf5d3dfe038044` | INTEGRATED |
| `agent/add-tactical-minimap` | `c904a4df197e273d2b52020c8c3c9a6921cd8d04` | BLOCKED |
| `agent/authorize-remote-dev-access` | `6dc1c5daee2e9b6a6838acdb098cc550daf41d8e` | INTEGRATED |
| `agent/bound-activity-journal-load` | `69cf147dde4185f4f64ccc7f9568cdf64365a83b` | BLOCKED |
| `agent/bound-inbound-processing-195` | `b18343f3dcd30b103abbe9e9bb23feb5b9719ce7` | BLOCKED |
| `agent/bound-save-json-resource-usage` | `75d3fe434ca72372ab763d0d22aef5601fe6cd55` | BLOCKED |
| `agent/cache-leaderboard-aggregation` | `fe0cb87f7ec4bd088acc223bcc84bdf8c20ea51f` | BLOCKED |
| `agent/canonical-server-identity` | `5a5c12f8bc0ae28663dc352ba4df6adf69e266b7` | BLOCKED |
| `agent/centralize-dev-world-cleanup` | `690ec4cb58ec4ffca6f4a20235e6a30372f20fd7` | BLOCKED |
| `agent/clarify-login-account-flow` | `5b5221e7c2c775f2d66c28f040bb6b9969167459` | INTEGRATED |
| `agent/compact-production-menu-previews` | `1b255e979e1685629d29e96ab0bd09782d6d05bb` | BLOCKED |
| `agent/coordinate-client-session-store` | `1118852b74fe4080a9102d365ceef23c276954bd` | BLOCKED |
| `agent/debug-local-host-connect` | `e7302b301e5bdbfbc0ddcace4b8d39e82541c3c8` | BLOCKED |
| `agent/finish-live-diplomacy` | `99b3dd4ff312bad7828aece352ad24e245bb339c` | BLOCKED |
| `agent/finish-npc-budget-frame` | `193640a3d665c2f8b176d931b0c8aced2850e65b` | INTEGRATED |
| `agent/fix-activity-journal-clear` | `6f125637db77b2274f446f6bc58fad89b2f846c0` | BLOCKED |
| `agent/fix-activity-journal-rollover` | `0a0ee626c4068f1fbcf4a6688ed1162acc6c7683` | BLOCKED |
| `agent/fix-activity-journal-rollover-tests` | `3f582883c1051bbb4512470fa9ef840c11753827` | INTEGRATED |
| `agent/fix-admission-recording` | `f5d638adaae398c6bba0ba1e7b1fa358f203d349` | BLOCKED |
| `agent/fix-auth-enumeration-220` | `97fbce13c7d4e4b2829f5de1314599022aa600f6` | BLOCKED |
| `agent/fix-auto-production-allocation` | `93acbcef9ae1f9fa49a0a1b740a82a4782eae117` | INTEGRATED |
| `agent/fix-backup-filename-collisions` | `440fe944327341cd0c816af919c674f99590e3c8` | BLOCKED |
| `agent/fix-backup-prefix-isolation` | `a375b7476d374fb57611969a29ddf29fd10ed10a` | INTEGRATED |
| `agent/fix-client-initial-sync-loading` | `95ce6215c9818ef63c6ae7862924b3279fe233c3` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-actual` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-final` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-implementation` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-patch` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-stop` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-use-this` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-v2` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-v3` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-client-initial-sync-loading-working` | `6a1d5ea4ea0c340324f8439e242f1c0d1878b597` | INTEGRATED |
| `agent/fix-companion-state-recovery` | `be4f9e00f7bf01022356665dc535345324d368c4` | BLOCKED |
| `agent/fix-corsair-remote-view` | `0d7450e7d21c55e6436f687c68073d78a6f50553` | BLOCKED |
| `agent/fix-dedicated-server-failure-exit` | `b17cb8dbbfe8cd00877c19e0cf4ed9a954ea137e` | BLOCKED |
| `agent/fix-dev-access-request-state` | `7ac63eea65dd47e7ca02060fc903f83bcda43195` | BLOCKED |
| `agent/fix-dev-session-state` | `60f701d7e9aed635540666811d90ba0ba4ae0580` | BLOCKED |
| `agent/fix-final-save-shutdown` | `b15fa58d704cc9d4c91a8cf67b5a84506044100e` | BLOCKED |
| `agent/fix-fow-persistence` | `55f69333b47b31658940493c2183eedee303fb62` | BLOCKED |
| `agent/fix-game-audio-events` | `43e686a51f79d004b26702e13d7ebd50be83ba9d` | INTEGRATED |
| `agent/fix-graphical-host-identity` | `955597c7e154adcd173b76a5699ae49e16a8f272` | BLOCKED |
| `agent/fix-host-dev-tools` | `701beb35b25157014a083b1603ca483eade9351a` | INTEGRATED |
| `agent/fix-host-ghost-mining` | `ddfa07b49769b395a994511397dc279e42042096` | BLOCKED |
| `agent/fix-immediate-system-wake` | `2543dcb22b0a0fb37a0f7e6805d66e897873fd18` | INTEGRATED |
| `agent/fix-lobby-name-field` | `1eb4c2a9f397b9a2698ae838de7c0794acd7630e` | INTEGRATED |
| `agent/fix-local-host-duplicate-home` | `dd007e1cfffe2ded8380e91a63068af5dcf25fe0` | INTEGRATED |
| `agent/fix-macos-keychain-argv` | `9724c3477c984aeb1963eb9a30035300ec489aca` | INTEGRATED |
| `agent/fix-moderation-entry-ids` | `bc0953cc6779b2a61766461808a43f2bf3d3722c` | BLOCKED |
| `agent/fix-multi-batch-recipe-funding` | `964b23f7685eb0e2535d719a3d2b480398fcdb1f` | INTEGRATED |
| `agent/fix-narration-process-output` | `9abda58d9840105e12c040c1ef100f0a8caf4175` | BLOCKED |
| `agent/fix-notification-registry-lifecycle` | `aaaf1ff9545f2bf78fc38b9300f1fd7dc476bf0b` | BLOCKED |
| `agent/fix-npc-resource-budget` | `14fd8d9f92654e2e6c1ac34b70e7eb57dbc201ab` | INTEGRATED |
| `agent/fix-npc-system-state-95` | `f930d597d78777c35c1c3a287b29112d381deb9b` | INTEGRATED |
| `agent/fix-numeric-command-validation-194` | `c60c37a2e347e59c4fe7834f443d433aa7717819` | BLOCKED |
| `agent/fix-previous-token-proof-reconnect` | `c19966bcd6642b3b1a910af184d9d07b2a311b67` | BLOCKED |
| `agent/fix-production-recipe-selection` | `7ec1b0747bcdb564fb95d1d3d2158d9bf0a2674f` | BLOCKED |
| `agent/fix-research-lab-fuel-supply` | `feed2c224bc254b36105f1b07014cf00ae336e84` | BLOCKED |
| `agent/fix-research-progression-deadlocks` | `cf80375970b3caf02d5a78faae7721279dc45bd4` | INTEGRATED |
| `agent/fix-salvager-idle-unload-range` | `0a687bbd2338ae9ac2b2a5c175b06db785a278d9` | BLOCKED |
| `agent/fix-save-auth-keys` | `073062f8efd610fcaee2b650899da4c8ac455747` | BLOCKED |
| `agent/fix-solo-wormhole-graph-97` | `5617e37dec6dccefbec971ddacf63b48dd38adb7` | INTEGRATED |
| `agent/fix-viewed-system-resource-desync` | `87da5516ad7350232edc960d6c8f78beaaa142b5` | BLOCKED |
| `agent/fix-windows-default-storage` | `e60ec00f1fa020dcf466e5dba102ab60068358b3` | INTEGRATED |
| `agent/fix-windows-observation-acl` | `d445848fef6ebc6680d673639c3bfe8cfb846907` | INTEGRATED |
| `agent/fix-windows-private-file-acls` | `4a048e189962dfcefad1872cac7480d2e19ff95e` | BLOCKED |
| `agent/fix-wormhole-audio-scheduler` | `c026af1c1cec4d4ade2dc1258a57f58a43743906` | BLOCKED |
| `agent/fow-performance` | `1f1a3fc2b561221618df11663a6723cc4634ca47` | BLOCKED |
| `agent/game-styled-scrollbars-tooltips` | `3eb2762721b09965b6721c26bc6accb5cd4794fd` | BLOCKED |
| `agent/harden-tls-identity` | `ca8ad04b5b7b6197f271a6cc191ede74972016e2` | BLOCKED |
| `agent/headless-linux-server` | `a6efa55aea0f6f7de988f0df72b49ff042d49976` | BLOCKED |
| `agent/hotfix-shipyard-scroll` | `eb21c8496a834fbc73e6987998ce394a94fd5d01` | BLOCKED |
| `agent/immutable-whitelist-identities` | `c3ae533142ce1a6e322d7f23269361fc75879ea2` | BLOCKED |
| `agent/integrate-launcher-wormhole-fixes` | `773d5ea80e4d075ef04c5cd2000fa3d29384a0f4` | INTEGRATED |
| `agent/integrate-linux-and-crafting` | `75fbe9fda433fee9fe53c85820705ce591eb99d7` | INTEGRATED |
| `agent/intermediate-crafting` | `c1f51cb0b7806f9fe7d5eca153bc97b83c482929` | INTEGRATED |
| `agent/issue-62-first-run-tutorial` | `1566ade7ae6de6263887a2669a48bf0b48ed30ff` | INTEGRATED |
| `agent/issue-62-first-run-tutorial-sync` | `015ff36ccf5764d83745dd297e1e16a66be127bb` | INTEGRATED |
| `agent/issue-66-match-objectives` | `a80e14ab973d4edcd0eaea4b1c1555810fd223a8` | BLOCKED |
| `agent/issue-69-authoritative-fog` | `b9cfaf54a41c9deeb4b17f8d7e7c3212d85ac5a1` | BLOCKED |
| `agent/issue-69-fog-implementation` | `3c4973f17797af6c5ac9dca68cbee6ef1475afa1` | BLOCKED |
| `agent/issue-73-diplomacy` | `cb3b6d93bedea3032e748f3371f21f9c0c4f52ce` | INTEGRATED |
| `agent/issue-96-session-recovery` | `8aef1c3cc0907778ae35d40ec38a3b85f46e1a5b` | INTEGRATED |
| `agent/issue-100-build-identity` | `4dd5635152370bf57c0ae242ec129a8ab621cab4` | INTEGRATED |
| `agent/issue-101-multiplayer-compatibility` | `063fe68050356d13c022f8a0e39a552167e69a04` | INTEGRATED |
| `agent/issue-214-device-id-case-match` | `8d501479164b532866b06e3a5152cdb11c9fce0a` | BLOCKED |
| `agent/issue-289-completion-staging` | `2df123c1d7afa9002e49575003192f70e62e90b6` | INTEGRATED |
| `agent/issue-289-final-hardening` | `085463c5bbf48cf4eb6fc9f25d7c9f2334e1b27c` | BLOCKED |
| `agent/issue-289-final-isolation` | `56a570eb2f64ac8069bc9fbe43756377a48fce68` | INTEGRATED |
| `agent/issue-289-fow-restart` | `36c2a6b67a3c8e9770792831a597a85b0a432063` | BLOCKED |
| `agent/issue-289-fow-restart-v2` | `c4162d2e33e6df388589b3304a9136fcabd58f4a` | INTEGRATED |
| `agent/issue-289-loadouts` | `4ffd9132b909cc7c38a2cccf7c89f4ec54b0f9f0` | INTEGRATED |
| `agent/issue-289-source-export-base` | `0eeeb43b644bf1ee760c30aac9c2aa32d470126b` | BLOCKED |
| `agent/issue-290-control-groups` | `d09693cc283af77ad58e425be487a2047a9026c1` | BLOCKED |
| `agent/issue-290-main-baseline` | `f148cc27623dbf03015146ea1f4f37b5ef15e8d2` | BLOCKED |
| `agent/issue-291-command-queues` | `dd11f0aa9202be8fda01644902682afc1ed4f07b` | BLOCKED |
| `agent/issue-292-combat-policies` | `40e2440b5ea5a2ccd2793cada8e9ebafec98490a` | BLOCKED |
| `agent/issue-293-completion` | `9da4fd112d710dbe5f6c9918cfef0e75d213826e` | INTEGRATED |
| `agent/issue-293-convoy-hardening` | `ee53d8195cf4392b235b7005ff21008d8eb9c82e` | INTEGRATED |
| `agent/issue-293-logistics-routes` | `c861deacf46babd91576a14ebac272fda40f0383` | BLOCKED |
| `agent/issue-294-production-policies` | `9042a5d2c8c9869e842f98dfd3a8616f4417974f` | BLOCKED |
| `agent/issue-295-comms` | `1b6e704acd2a1e69f74be529ad8fa1ff5ef12ddf` | BLOCKED |
| `agent/lan-discovery-recent-servers` | `ed9e308e6ecb904e782abd7833b93dfe1034ad2e` | BLOCKED |
| `agent/live-diplomacy` | `1a86fd9677bf4ed8de05c62f0b59cb2d0ac00cca` | INTEGRATED |
| `agent/move-persistence-off-tick` | `6fae5606d4f8de16384bf9b8bbe3e476bf01ff5b` | BLOCKED |
| `agent/native-production-menu-validation` | `b5c685aadbf709db832b99ca39b72ba9ed5b3a9a` | BLOCKED |
| `agent/observation-retention-controls` | `a93c44c1b9a66c89f15a41632aa1179f03f7579b` | BLOCKED |
| `agent/persist-logistics-production-queue-combined` | `150edd389c5ec7ed8f14d110e0a70f97ecf47d88` | INTEGRATED |
| `agent/persist-pruned-state-199` | `19d25f2370ac6fa5207ee97f5d817cfd992c9f6a` | BLOCKED |
| `agent/preauth-connection-limits` | `495bf888256c201a22ca51f0e6bc11d932acfa27` | BLOCKED |
| `agent/prepare-0.1.5-release` | `91333633f662f0818ab172b3410564e2da6161a3` | BLOCKED |
| `agent/prepare-v1.7.0-release` | `c3a0c69b854b2efccb4d49da8973950297b6faff` | INTEGRATED |
| `agent/prevent-active-session-takeover-20260711` | `d50d64b6c116ffdfb32810b97018c438c9e01957` | BLOCKED |
| `agent/production-queues` | `d2d3c290b39e2b27672f931225ef2e83fc297337` | INTEGRATED |
| `agent/protected-dev-token-input` | `4d35cc63b5131274a1478a2f09d8b1c6016e8f90` | BLOCKED |
| `agent/radar-dispatch-caps` | `d1ff92db5ff052db9102b49262b65c844925c9e2` | BLOCKED |
| `agent/recover-stale-client-signin` | `ca62414f795b3af90d786a30c9fe78993e8ef042` | INTEGRATED |
| `agent/redact-malformed-packet-logs` | `d722c7e66fe96906b00e3c7cf695938d551aea44` | BLOCKED |
| `agent/reject-malformed-production-queues` | `d85d0d22ed2b5df86423bc69f4e9618aceafc0c1` | INTEGRATED |
| `agent/reject-unknown-rule-ids` | `19c29ba7c2d239eea9b217e4a8e8de5ad70f5cae` | INTEGRATED |
| `agent/release-v1.5.4-connectivity-fix` | `247006d9166c0f3c600f78ee8195bb1a8a630468` | INTEGRATED |
| `agent/release-v1.5.6-tls-identity` | `ae79a1d281e42aa14f13577bc3bdd1f83fc5340c` | INTEGRATED |
| `agent/release-v1.5.7-loopback-tls` | `b5957650c197532a618257b8fbc9e9235b5906ec` | INTEGRATED |
| `agent/release-v1.5.7-loopback-tls-control` | `b5957650c197532a618257b8fbc9e9235b5906ec` | INTEGRATED |
| `agent/remove-graphical-host` | `dceaab6564da1fd22063d7c679c55b090c5f698e` | INTEGRATED |
| `agent/remove-redundant-launchers-113` | `791a5b8fda9766af12029ceed6900e0bd6d32d95` | INTEGRATED |
| `agent/remove-white-ui-frames` | `7a47bfb74a5eacd373d25b5d7f56adcf42a0ae01` | BLOCKED |
| `agent/resource-catalog-tabs-search` | `cc80ac336951daad30ccbd2f7629fffed1192464` | INTEGRATED |
| `agent/resource-system-catalog` | `1074d08b8ffa1efb6d33a9bdfc70bd3da8e8ad47` | INTEGRATED |
| `agent/retained-identity-lifecycle` | `73fc2950c10f0d4054b76bcc7fad73e29d9a13d6` | BLOCKED |
| `agent/sanitize-terminal-player-text` | `f3f4bdace6e5b01036dd18bf54bcea3fa67f9043` | BLOCKED |
| `agent/schedule-inactive-systems` | `fefc3fbb410d1d5ac0361908b82d6b07c1670acf` | BLOCKED |
| `agent/secure-client-credentials` | `e5a5425f0dfb2a17ffe139657eeed62fa6382bf5` | BLOCKED |
| `agent/secure-remote-client-launcher` | `cc75c3de13c621095ecc0d4a0692ec68a5a6c95d` | INTEGRATED |
| `agent/separate-server-storage` | `f35292b864ddf2c4af25d2395ceede06f03ad910` | INTEGRATED |
| `agent/server-auto-production-narration` | `42937a297ad50aa424c803a66ab03a233e09b2b4` | INTEGRATED |
| `agent/server-console-commands` | `40e439351b3ba24386bab2118554dcd5a32d05e8` | BLOCKED |
| `agent/server-scoped-password-verifiers` | `59f15dc793b39a3d1c1c12638c7b675dc2c756fb` | BLOCKED |
| `agent/skirmish-presets` | `130c64608765bd79d92672271d6881220f665df9` | BLOCKED |
| `agent/static-galaxy-territory-expansion` | `11d0d2915f7af9c7598dd82c5b5a7365a3ca577c` | INTEGRATED |
| `agent/station-control-menus` | `25c09f8dc99a2077243c3c1e9ea7f2a6a48beb58` | BLOCKED |
| `agent/strict-save-schema` | `4e62bc4d2575feca96db714999a81b65d4d80d17` | BLOCKED |
| `agent/tcp-network-refactor` | `38e1318eb48351da854bf5a0947f1895973762ae` | INTEGRATED |
| `agent/trigger-player-save-hotfix` | `46fc797a5c1b468a036eab607e418febddc57ad2` | BLOCKED |
| `agent/validate-v160-upgrade` | `af72f5c0eee6d42cabc9aa48b019a1a82df1dbe8` | INTEGRATED |
| `agent/verify-activity-journal-rollover` | `27499b8e985f6aaa00404cf6e6fe9eda00e262d2` | BLOCKED |
| `audit/2026-09-11-complete-source-omissions` | `eeb73796af8e3f563aadaf6b40e64c6ee76e1820` | INTEGRATED |
| `auto-distribution-logistics` | `80eccb8badacec00287350b1c4ddaaf71ec0d86f` | INTEGRATED |
| `automation/ai-lifecycle-fix` | `c0ff8e18a04cb8fad37e34ec6b112606264ace5c` | BLOCKED |
| `backup/pr-300-release` | `5d3557ffca6be601134915f972acffce6f8441d5` | BLOCKED |
| `client-dev-mode-handshake` | `3436ff9d1fa6d8004bef75d8b8de52fc6f70cf44` | INTEGRATED |
| `codex-server-save-state` | `6df1123c863ab39fe6c439c1cfb96aba4aebc13d` | INTEGRATED |
| `design/grounded-visual-palette` | `8e8504b4fc74ee2c6bc40ade36781f1d973c915f` | INTEGRATED |
| `devmode-hybrid-crafting` | `bf5cac30b9aca7962987fc313162fe4030b14b9f` | INTEGRATED |
| `feat/dev-perf-overlay-75` | `ff3e20c9b878e0e41ac64165620573ead8163796` | INTEGRATED |
| `feat/unit-orders-74` | `94668ed089d8adf4c52c630725b6ca2c58248afd` | INTEGRATED |
| `feature/celestial-gameplay` | `3aa168f1205cd98739c44c04f9069c1a0518b3b2` | INTEGRATED |
| `feature/centralized-manufacturing-ui` | `8b1528a8b301b94cd764c7997234039b2f005ccc` | BLOCKED |
| `feature/dynamic-galaxy-events` | `6747e83fdc63005e245b90b79595e5df63b16fb3` | INTEGRATED |
| `feature/dynamic-star-systems` | `63a355f824919bd55112a7a3a0865a4764bcc247` | INTEGRATED |
| `feature/game-menu` | `33d0b3b7b4e8b6745db444a6d3142e2caea03e6c` | BLOCKED |
| `feature/issue-296-observer-sessions` | `c7a575d34a7a1ab30efecab35b40ec484fc50e44` | BLOCKED |
| `feature/issue-298-empire-overview` | `60ea4177e7d4987af198b57683894b1faeae1b13` | BLOCKED |
| `feature/issue-384-scenario-framework` | `9a5165c3dcfd55c7c58ca71c082b97ea5fbc6db7` | BLOCKED |
| `feature/json-galaxy-events-v3` | `f16c4b4173c9c4a5699c9d54798efc2dcab7764e` | INTEGRATED |
| `feature/lab-manufacturing-fuel` | `48e866dc54f18c55840029a2a4bf65bc542a722e` | INTEGRATED |
| `feature/live-ship-explosions` | `f9d1aabf4858a0cae20d2746cf8bd4b52fc3aef7` | INTEGRATED |
| `feature/local-miner-ai` | `525d9153a79b21ac7f57e5e15ab21c243762c753` | INTEGRATED |
| `feature/manufacturing-procedural-icons` | `ca020df59631d102c7dc96ddb373db6c8a695622` | INTEGRATED |
| `feature/multiplayer-chat-and-tactical-map-pings` | `58c382f6092fde329c795b6c787a93a51cb7633d` | INTEGRATED |
| `feature/new-player-progression-guided-start-20261105` | `a1691ea8a5d85643102eaf69ebafc3e473be8684` | INTEGRATED |
| `feature/phase-one-npcs` | `21748fd4a31a71b90e2c9d5fa9c460d11b56a667` | INTEGRATED |
| `feature/radar-orbital-belt-tracking-20261106` | `8a09e80af8ccffd00987671d714b4d84d3845788` | INTEGRATED |
| `feature/research-unlocks` | `bb27d7d39bb30f5f7c9e5e9044ba1863ea5a9d69` | INTEGRATED |
| `feature/solo-save-load` | `b547f79270bb066178bf3f1618c5102cacb61d81` | INTEGRATED |
| `feature/world-lifecycle-resource-performance-20261021` | `035a8e8eec20bafa453eec012f833e09a92d8ee0` | INTEGRATED |
| `feature/world-loot-salvage` | `7fd77ddee839385213d1316a16a85de7270f8c7d` | INTEGRATED |
| `finish/2026-09-10-acceptance-gaps` | `13d66f533857670e382a6491a25b615b23560aa2` | INTEGRATED |
| `fix/audio-system-scope` | `fa7eb19f03009a8d05f7a030629e21e87989963b` | INTEGRATED |
| `fix/background-system-simulation` | `d4b057a7f50eb30eddee48ab486cb6be2c25974b` | INTEGRATED |
| `fix/celestial-extraction-refire-sync-vfx` | `40de9369492009c0cbd7f88b8f7aca66a2b6f9f1` | INTEGRATED |
| `fix/ci-checks-57` | `ac054407e3a542c0623303f2324b228be63f4584` | INTEGRATED |
| `fix/cross-system-production-logistics` | `5bb7ef0ba871a67a573ab4bfa5bd11a3123ca724` | BLOCKED |
| `fix/dedicated-server-storage` | `c9b0b87f9b1d14c95ad538c50ff9b20a365d12a4` | INTEGRATED |
| `fix/deployer-package-selection-13` | `56604276a913ac594a86b99b9016e553b70fe437` | INTEGRATED |
| `fix/duplicate-player-names` | `f0e6a5e91455c34e9e1faaeac1a7f5202d02b6f4` | INTEGRATED |
| `fix/formation-arrival-stability` | `8ba3893aebc838a74ddbbe119fdae42150866d36` | INTEGRATED |
| `fix/idle-miner-station-self-dispatch-16` | `a92a3815e8eae74380897ef02549bc11a9625429` | INTEGRATED |
| `fix/instance-player-registry-59` | `d53221753188f957c594ce10812ea9f2a2e72da2` | INTEGRATED |
| `fix/issue-28-spawn-spacing` | `67af33eca7c8a3fe129cea96306212a376ba4f3b` | INTEGRATED |
| `fix/issue-34-double-click-type-select` | `24015411833e94ef300231453e059cf79c8e775d` | INTEGRATED |
| `fix/issue-36-balanced-miner-dispatch` | `67f061415cba8892b254bccc6885fe9e1a81b4d6` | INTEGRATED |
| `fix/issue-36-spread-miners` | `7c36318e3eeb3ac9b4084dff01fda63d5ef35553` | INTEGRATED |
| `fix/issue-47-miner-anchor-return` | `04811b7cca1fab4f24f4c8cb536f15913f37ad3b` | INTEGRATED |
| `fix/issue-319-queued-deployer-package` | `706fe64dd90178588a1db178bb0b3a817c63491b` | BLOCKED |
| `fix/issue-320-radar-wormhole-search` | `48f3fe252dcc8adf5dcda7908e61132bd592a27a` | BLOCKED |
| `fix/issue-320-remembered-wormhole-rendering` | `eb7d7bfd4ed1cbd7a95e95076892f9613cf682ec` | INTEGRATED |
| `fix/issue-371-production-policy-sync` | `72b4fc9db212606bed493fcc2da44efcddd114df` | BLOCKED |
| `fix/issue-372-fog-performance` | `0b1dad7a5c626ef9344ccc7797ca2902c1c513c3` | INTEGRATED |
| `fix/issue-395-respawn-authority` | `8cd64fe96278c87c53cdf020395606847f72d2cb` | INTEGRATED |
| `fix/issue-400-session-resume-proof` | `46580cb76a89227769e5298747dc7c1e9b8c40b9` | BLOCKED |
| `fix/issue-402-auth-source-address` | `7b80fd9d3fe8d3a40c446931f42a80c22e09ebf2` | BLOCKED |
| `fix/issue-404-preauth-handshake-hardening` | `78dc7993d11284d549119379744d96f7be3906ca` | BLOCKED |
| `fix/issue-406-tls-first-use` | `1eb6466eb430e73ed68439ee230130a9e872b0d8` | BLOCKED |
| `fix/issues-98-99-network-hardening` | `d4fedf597fd0f0258da929415c440e06c667319b` | INTEGRATED |
| `fix/menu-text-horizontal-overflow` | `996272c0a64cd3282d22f4b9756706c6173c0234` | BLOCKED |
| `fix/miner-range-toggle` | `f6f1411ad50ad40d8bfd2bb912a920387f187e23` | INTEGRATED |
| `fix/multiplayer-join-reconnect-stability-20261106` | `e0f6206924cc521b39f7d745f5598680099cff3c` | INTEGRATED |
| `fix/packet-chunks-instance-safe` | `22a33f79f8e9b8dbdb4d4876d6912c173a4ca9c2` | INTEGRATED |
| `fix/planet-station-orbit-anchoring` | `92f01826597a63724d9fb744b3066ed96883f30f` | INTEGRATED |
| `fix/player-ship-colors` | `96886f8f50a77715def87f9ccff721fa1f1533ac` | INTEGRATED |
| `fix/rules-validator-76` | `16019558ec88bca1f27c17a92b18745eb373b3a1` | INTEGRATED |
| `fix/ship-visual-facing` | `006cd7bd63165921f5c1cc0b2d685b39f933cf61` | INTEGRATED |
| `fix/shipyard-station-packages` | `1829f54e92c8a2359d29d0d939b3bf74a9cc679c` | INTEGRATED |
| `fix/stabilization-validation-20261105` | `c2afdda582a200bf07274082ed9e05c902c29693` | INTEGRATED |
| `fix/station-deploy-no-explosion` | `adbbb636c16849d0423b0338e5ee27ed5b2c0098` | INTEGRATED |
| `fix/tts-backend-detection` | `27260d92483381f25a85a802f2d028fe8feb0e3c` | BLOCKED |
| `fix/v1.8-phase3-auth-docs` | `c449c14fd0eeca11039127410ad3f3aaa74feb4d` | INTEGRATED |
| `fix/398-contextual-station-overlays` | `313b1c17ac6e6975ebb0d8ac36f494ef820808bf` | BLOCKED |
| `fix/398-contextual-station-overlays-current` | `b206258711a5d25d10fd437aa72938cad2b50506` | BLOCKED |
| `fix/2026-09-10-complete-acceptance-audit` | `2c3d457ff8f034623d9b705b5716056679f2cc9a` | INTEGRATED |
| `fix/2026-09-10-issue-389-style-contract` | `ff322148b3372df7229d96f1d1b5103b7568314a` | INTEGRATED |
| `fix-issue-19-deployer-idle-range` | `37f1cbc83b0efaba1901b09377a0ead5331df1aa` | INTEGRATED |
| `fix-issue-45-dev-research-bypass` | `586d246088f5efdd1416643ab107a149be662f4f` | INTEGRATED |
| `fix-respawn-camera-31` | `7dad384cffb7e823209514ce183d4f8f12809486` | INTEGRATED |
| `fleet-formations` | `90f7a57634d3b2d241607ace3c409eb84c402e6c` | INTEGRATED |
| `graphics/issue-392-celestial-rendering` | `b825aac64cc0b5c8060cb5717f19429309b0f9db` | INTEGRATED |
| `graphics-388-final-integration` | `182d80bdaec18caca55316cf147b8188cbf49521` | BLOCKED |
| `graphics-388-foundation-overhaul` | `dac9801764ff47e1c92ae2479149a64f83d1b8ac` | BLOCKED |
| `graphics-388-pre392-safety` | `566c8e43530f0085bafb7dc2001eba2e790ea117` | BLOCKED |
| `graphics-388-prototype-integration-backup` | `0dad13ff1f530b735237257260a1e4e6a9588b37` | BLOCKED |
| `graphics-388-testbase` | `566c8e43530f0085bafb7dc2001eba2e790ea117` | BLOCKED |
| `graphics-392-onto-388-test` | `1218a0b32c9a4ffbfa10559eea156dc2e941f8ba` | BLOCKED |
| `hotfix/v1.8.2-multiplayer-join` | `b110d2ec39e46ca00dcf6ab1b7eae4ced241d46c` | BLOCKED |
| `integration/four-branch-20261105` | `6aab3eb7733ac6aeead4029d6594cfca2788ddcb` | INTEGRATED |
| `integration/four-plus-orbital-radar-20261106` | `4a3d37615744a5b9776a977cba8c20eed5c3d0ca` | INTEGRATED |
| `integration/four-plus-radar-plus-multiplayer-stability-20261107` | `371b5a51fb4be8df3bdb47c4245c660c1c66fb0f` | INTEGRATED |
| `integration/starchem-all-ready-20261117` | `650cdd513958f21a6566e0bdb15d6f6244748590` | INTEGRATED |
| `integration/starchem-functional-2026-08-27` | `a08f6c08518dc516ba8c5089109ed66c610b697d` | INTEGRATED |
| `integration/2026-09-09-features` | `ec2cc8edbb06880c37c3ba721db9e842b88514a9` | INTEGRATED |
| `integration/2026-09-09-final` | `6a21395e25090b56d4b3a81a2ad8c8db47842e27` | INTEGRATED |
| `integration/2026-09-09-graphics` | `9ec1907b15f1243e792571c894e84c808bf9efd7` | INTEGRATED |
| `integration/2026-09-09-security` | `ed0d8a4e55099557228501bc4b93b4c1388f6469` | INTEGRATED |
| `integration-392-temp` | `566c8e43530f0085bafb7dc2001eba2e790ea117` | BLOCKED |
| `issue-380-persistent-fleets` | `266d37b04f1e3a79dc2eea363853bd6e4c3d23b2` | BLOCKED |
| `issue-380-persistent-fleets-finish` | `218e701134c491bd35bf60d9650f632239a8b02c` | BLOCKED |
| `issue-381-system-control-v2` | `4ddde683a1136d712e9d39bec37541c7ccaf9b9c` | BLOCKED |
| `issue-382-research-tech-tree` | `260fc68c50de55a5564856a984aa7b64963adc36` | BLOCKED |
| `issue-382-research-tech-tree-refresh` | `cd3f057182224bb96b49fcdc48b3975c7fc2aaa3` | BLOCKED |
| `issue-383-procedural-galaxy` | `6cefd0acc818132d34f51fcc1bd7f1b44fb2ef09` | BLOCKED |
| `issue-385-rich-visuals` | `8ca7f383d6bd2e7fa44172fad4fea6e4316f6e7a` | BLOCKED |
| `issue-385-rich-visuals-v2` | `f401b55b9ac655089ee667b866d988ef1015eb35` | INTEGRATED |
| `issue-385-visual-definition-finish` | `7a9103baf93bf180b1390f266681264d2f9f82b1` | BLOCKED |
| `issue-386-formation-v2` | `a6ee2c3d789c25d369b877301b83fe09d53be35f` | BLOCKED |
| `issue-387-production-diagnostics` | `7b3d54ea36ce7200c8bb843a134dca1cee1d7e20` | BLOCKED |
| `issue-389-visual-design-language` | `a29a5f8aee34665bc867c62feab2db77ac1376e0` | BLOCKED |
| `issue-390-visual-content-architecture` | `a9f1e69150f6bce3b0a85f56072af91293715d4d` | BLOCKED |
| `issue-391-space-backgrounds` | `67cfb5bf5ced2c9e01431fb5040b04547de628d2` | BLOCKED |
| `issue-393-authored-ship-hulls` | `f4f79f208b31b2195578e5f7f1df6536e3386e9e` | INTEGRATED |
| `issue-394-ship-materials` | `ba19e50cd7c47578acfa8d68fa91181e10d63915` | INTEGRATED |
| `issue-396-station-architecture` | `115e86f567905e715b538d284a8d6e7a184b1bdf` | BLOCKED |
| `issue-399-resource-environments` | `40d6532870e76c34aab6118835c4698be0471695` | BLOCKED |
| `issue-401-art-asset-pipeline` | `0c7e1038a4e6c18004e4824dd4f25e4810421f33` | BLOCKED |
| `issue-403-combat-vfx` | `4417bfa0d0a04c326d8a8580f2a02858313cc1e5` | INTEGRATED |
| `issue-405-destruction-effects` | `82011c98747e536c0443a64b0d92f5d7e04a0062` | BLOCKED |
| `issue-407-nebula-expanse-vertical-slice` | `e4848553afdf2e857508818fb206e7276cfe7eda` | BLOCKED |
| `issue-408-render-performance` | `d4d886d72452eb281e7bd91400ffc440937dc201` | INTEGRATED |
| `issue-409-ambient-environment` | `4d8d97230eebc28fbe5c1a7a16aa15f235d17ecb` | INTEGRATED |
| `issue-409-renderer-core` | `f401b55b9ac655089ee667b866d988ef1015eb35` | INTEGRATED |
| `main` | `0c16204cf835bacb25449ee58af016b2e786f3a5` | BASELINE |
| `perf/procedural-sprite-preload` | `e97a391a381a1029fdadac34ef456df6880793ce` | INTEGRATED |
| `perf/salvage-fow-331` | `70a1fca5a53e22dc1618181258ba7e3e86ee8e15` | BLOCKED |
| `procedural-audio` | `fd100d4ac0ac155684a6487d8ad6c56b74bed7a9` | INTEGRATED |
| `release/v1.1.0-alpha` | `81075c4618bed69dca7a0e53f6d8ca4628683384` | BLOCKED |
| `release/v1.1.0-alpha.1` | `1ff69fbb312185c336685376bc8881d98086f407` | BLOCKED |
| `release/v1.2.0` | `2b39c05ea509f57de7595828b79a577771712385` | BLOCKED |
| `release/v1.3.0` | `ded8c9d2543fbfc85f07ef315a8482d583d90038` | BLOCKED |
| `release/v1.3.1` | `be5d00c98825875baf94812923135de086a0a23f` | BLOCKED |
| `release/v1.4.0` | `0a43229efdf4e36a23fc8066dddbf7ec91c395a4` | BLOCKED |
| `release/v1.8.0-phase1-hardening` | `868ed7aa4f437cb028d443f7f0724f18764cd93e` | BLOCKED |
| `release/v1.8.0-phase2-version-prep` | `05218ce00eb69d8b925f9a860479036681a70f27` | BLOCKED |
| `release/v1.8.0-phase3-docs-readiness` | `606477550e3efdeda6380017be3431a1f179bd34` | BLOCKED |
| `release/v1.8.0-phase4-rc` | `247af96892794cb640826ff4d75a83248596d261` | BLOCKED |
| `release/v1.8.0-tag-publisher` | `3ec41375157c0674a29f01903c147cfcf53ce79e` | BLOCKED |
| `release/v1.8.1` | `8850fbbe621ca8dec2976997a5584fdafb10ca37` | BLOCKED |
| `release-publish/v1.8.1` | `f5eba6a0232cc6a90678eb16be4449cb5eab3242` | BLOCKED |
| `release-publish/v1.8.2` | `4c13d7ebb56e9ff7aaf542bd4bd5fcf065a0fef6` | BLOCKED |
| `resource-size-variety` | `e0103710978491bde4b12dfd16c285454db82b57` | INTEGRATED |
| `salvager-tractor-beams` | `4bc006a0b0d51a82025d78b66e5060c987873cc4` | INTEGRATED |
| `security/issue-397-observer-conversion` | `2c065142e81c11df3f1530ac1938aabaaa9d8732` | INTEGRATED |
| `seeded-ship-variety` | `3ce562c29b75cb490199716e5cf1a311f7a48d81` | INTEGRATED |
| `tmp/2026-09-10-fleet-lifecycle-merge` | `eeb73796af8e3f563aadaf6b40e64c6ee76e1820` | INTEGRATED |
| `tmp-392-import-checkpoint` | `566c8e43530f0085bafb7dc2001eba2e790ea117` | BLOCKED |
| `tmp-392-import-checkpoint2` | `566c8e43530f0085bafb7dc2001eba2e790ea117` | BLOCKED |
| `tmp-392-import-checkpoint3` | `566c8e43530f0085bafb7dc2001eba2e790ea117` | BLOCKED |

No additional application feature has been proven missing or repaired in this checkpoint. The only confirmed defect repaired is audit tooling; see omission-and-regression-report.md. Do not merge.

## Windows execution checkpoint — 2026-11-28

NOT READY — acceptance remains incomplete. Actual Windows 10 Home build 19045 testing is now available: Threadripper 3960X (24 cores / 48 threads), 34,242,519,040 bytes RAM, RTX 3090 (driver 32.0.15.9636), Java 17.0.6 and Gradle 8.10.2. Existing checkout and normal saves were retained; tests use a separate integration worktree and isolated client home/save paths.

Starting source: a59db6ee5ccb7948c79046df437e1b96ad198b89. The six focused gameplay/persistence validators and 20/64-system save benchmark passed. Full 900-second TCP soak passed in a 15m20s Gradle run (seed 1511506142, 69974 iterations, maxQueuedBytes=0). This is starting-build evidence, not final-repair-head certification.

Observed graphical execution: menu, genuine Guided Start, 15 ships / 2 bases, fleet box selection, normal mining/delivery, tutorial reaching Queue a Deployer, resource/manufacturing catalogs, autosave rotation, campaign reload, minimap navigation, and clean Save & Exit from a fixed package copy. First Hauler, full two-client graphical acceptance, display/DPI matrix, full corruption matrix, and sustained gameplay/performance remain NOT RUN or incomplete.

Repairs from Windows evidence: owner-only developer-token test fixture; event validator headless execution; station inspector moved into the game layer stack below consoles; explicit System.Security assembly load for Windows DPAPI with a real native encrypted roundtrip test; isolated snapshot-validator session storage; draining pre-pause snapshots in the slow-client fixture without weakening its assertions; Git Bash native classpath conversion for the real v1.7.0 migration fixture. Focused token/event/station/snapshot/slow-client/native-vault checks passed. Final-head full regression/soak/CI and graphical inspector recheck remain required.

Test setup exclusion: an early client used a JAR that was subsequently rebuilt, causing class-loading errors. Its delayed manufacturing/exit errors are invalid acceptance evidence. A fixed package copy subsequently reloaded the saved campaign and completed Save & Exit normally. No application repair was made for that setup error.

Local evidence root on the authorized PC: StarChem-Acceptance-20261128 (logs, reports, packages, and disposable campaign data). Historical branch reconciliation remains open; this execution does not close the outstanding semantic dispositions. No merge, release, tag change, or threshold relaxation.
