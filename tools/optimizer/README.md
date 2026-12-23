# Offline Zenless Optimizer Worker

The APK includes a standalone calculation engine built from [Zenless Optimizer 1.15.0+zo](https://github.com/frzyc/genshin-optimizer/tree/2c13fc40c4694fd8beae513493c4c8a7537173c6), revision `2c13fc40c4694fd8beae513493c4c8a7537173c6`. Its MIT license is embedded in the Worker. The app can run the bundled engine offline. No optimizer website, analytics, ads, or storage layer is bundled.

## Build and verify

The generated file is tracked in `assets/optimizer-engine.js`. A normal Android build uses that file directly. Run the synthetic tests from the project root with Node.js 22 or newer.

```sh
node tools/optimizer/test.mjs
node tools/optimizer/benchmark.mjs
```

To regenerate the bundle, use Git and npm with the lockfile in this folder.

```sh
cd tools/optimizer
npm ci --ignore-scripts
npm run build
npm test
```

The first rebuild needs network access for dependencies and the public Git checkout. The script creates a sparse checkout in the ignored `build/optimizer-source` directory. Set `OPTIMIZER_SOURCE` to an existing clean checkout at the pinned commit to reuse it. The script verifies the revision, extracts the upstream stat-filter conversion, bundles the relevant modules, and rejects any external imports or emitted npm dependency code. The esbuild and fflate packages are build dependencies only. No application account, device, or inventory is needed for a rebuild or the test suite.

## Calculation model

- `worker.ts` uses the upstream ZZZ character, equipment, enemy, team and formula entries. It applies the website's default level 80 enemy with 953 DEF, its 150% stun multiplier setting and average critical hits. Optional buffs remain at their default values. Combat rotations, timing and encounter-specific uptime are outside these scores.
- The primary agent and up to two teammates keep their supplied W-Engines. Teammates also keep their equipped discs. An absent weapon supplies no weapon stats. The caller decides which scanned discs may be reassigned.
- Standard formula targets are per instance. Individual skill hit targets use upstream ability entries marked experimental because the website excludes them from its production list. A hit score represents one formula entry and does not sum the whole attack.
- **Quick** initially keeps up to ten candidates per slot. The upstream graph estimates each disc's contribution to the objective, stat minimums and set bonuses. The shortlist reserves candidates for a feasible arrangement of requested sets. If the shortlist finds no match, Quick automatically retries Full when the original search fits within 500,000 combinations. Complete set layouts count only legal combinations for this budget. The retry keeps all filters. Larger searches can still miss a feasible minimum and successful Quick searches can miss a better build. Try Full or narrow filters when that happens.
- **Full** considers all eligible discs. Unrestricted and partial-set searches use the upstream branch-and-bound solver. A large inventory may take substantial time. Terminating the Worker cancels the search.
- Both modes enforce stat minimums and set requirements. For complete `[4, 2]` and `[2, 2, 2]` layouts, `partition.ts` groups the six slots into 15 disjoint arrangements and assigns a distinct set to each group. It applies the upstream range checks, disables cross-set dominance pruning, and compiles one Pando evaluator for all legal builds. Every returned score is checked by evaluating the selected six discs again with the character calculator.

## Messages

The host sends a request with `type`, `id`, a normalized `agent`, optional `team`, and an optional `objective` key. A `prepare` request returns `ready` with the objective list, recommended target, stat metadata and current equipment score. A `run` request also takes eligible ZOOD `discs`, `mode`, `limit`, `minimum`, `sets` and `pattern`. Stat percentage values use displayed units, so `{"crit_":50}` means 50% CRIT Rate. The optional `sets` object pins names to groups, for example `{"SoulRock":4}` with `[4,2]` leaves the two-piece bonus open.

A search posts `progress` updates followed by a `result` with score-ranked builds, disc IDs in slot order, and calculated stats. In a result, `original` is the eligible Cartesian product and `total` is the product submitted after any shortlisting. For complete set layouts, progress counts only legal work remaining after partitioning and range pruning. An `error` reply includes a message for the host. All responses carry the request ID.

When `retriedFull` is true, the result counts describe the final pass. A failed search with stat minimums can return `shortfall`. These diagnostics use the original eligible inventory, team and set requirements. No diagnostic result is offered as a build.

- `reason: "minimum"` gives the requested `key`, `required` value and maximum `attainable` value for that stat independently of other stat minimums. Percentages are in display units, so 50 means 50%.
- `reason: "conflict"` means the targets can be achieved individually. When changing one minimum would suffice, `attainable` is the maximum for that key while retaining the others. If several changes are necessary, `multiple` is true and there is no numerical recommendation.
- Diagnostic passes share a budget of 500,000 combinations and check a 600 ms deadline before starting each pass. `reason: "limit"` with `exact: false` indicates no ceiling was established. Only completed searches can report an exact bound.

## Performance checks

`benchmark.mjs` times six named and wildcard layout searches on fabricated 78-disc and 164-disc inventories. Each uses Claret's default target with Rina and Koleda. Pass the path to a trusted earlier Worker bundle as the first argument to compare its top five scores on the 78-disc cases. The benchmark excludes Worker startup. The regular tests also compare each layout against an independently enumerated grid scored by the character calculator.
