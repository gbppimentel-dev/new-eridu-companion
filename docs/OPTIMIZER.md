# Disc Optimizer

Use the lower display to compare builds while ZZZ stays on the main display. The companion runs [Zenless Optimizer's calculator](https://github.com/frzyc/genshin-optimizer/tree/2c13fc40c4694fd8beae513493c4c8a7537173c6/libs/zzz) locally. It needs no optimizer account, browser tab or upload.

<table>
<tr><td width="50%"><img src="images/disc-optimizer.png" alt="Local Claret optimizer plan"></td><td width="50%"><img src="images/ranked-builds.png" alt="Six Drive Disc slots in the highest ranked build"></td></tr>
</table>

These screens use an offline test with synthetic equipment.

## Find A Build

1. Open **Agents → Drive Discs**. If you have no saved inventory, run a [controller scan](DISC-FORMAT.md) in the city. It keeps upgraded discs, including duplicates. Scan again whenever you want to include newly upgraded gear. Farming leaves your snapshot alone.
2. Choose **Optimize** or open an individual agent's **Build → Optimize Discs**. Pick the agent and up to two teammates. The search changes only the primary agent's six disc slots in the calculation. W-Engines and teammate gear stay fixed.
3. Tap **Optimize For** to choose a stat or a damage target. Check the suggested target before searching. An **Experimental Hit** estimates the named hit in isolation. Other hits, animation time, buff uptime and the rest of a rotation can change which build performs best.
4. Choose **Flexible**, **4 + 2** or **2 + 2 + 2**. Use **Any Set** to let the calculator choose sets. **Main Stats** covers slots 4–6. **Minimum Stats** filters the resulting build, including equipped weapon and applicable passive bonuses. Enter percentages in displayed units, such as 60 for 60%.
5. Tap **Find Builds**. Compare the five highest-ranked matches available and use **Compare Stats** to check differences against current gear or another result. A disc number refers to its position in the saved scan. Match the set, slot, main stat and rolls in ZZZ before equipping anything manually.

The companion remembers plans by agent. **Last Builds** reopens the most recent matching results after a restart. Changing the scan, plan, relevant gear, teammates or engine version invalidates that comparison. A canceled search stops the calculation. Searching and comparing never send game inputs.

## Keeping Builds Current

1. **Scan** once under **Agents → Drive Discs** to record upgraded discs. Keep that scan when you move pieces between agents.
2. **Choose** a result in the local optimizer. Tap **Track Build** to pin the six slots on the agent's Build page. You can change the tracked goal by tracking a different result. Untracking leaves saved history intact.
3. **Equip** the pieces yourself in ZZZ. Each green check identifies a matching set, slot, rarity, level, main stat and substat rolls. Identical copies are indistinguishable.
4. **Check Gear** asks HoYoLAB for the tracked agent's current equipment. A fresh six-slot match records the verified build in **History**. For a partial match wait for account records to catch up, then try again. A stale or failed request never confirms a change.
5. **Sync Gear** on any other agent whose gear changed, including donors. With no tracked plan, this refreshes current gear and records a snapshot. If an old tracked build is still active, open **View Build → Untrack** before syncing an unrelated build.

New history entries appear only when the saved comparison data changes. Each agent retains the latest 30 entries. Rescan when you want newly upgraded pieces, level changes, dismantles or lock/discard changes reflected in the candidate pool. Farming never triggers a scan. A new scan can reorder your discs. Tracked builds use the piece stats, so their identity does not depend on the old scan order.

## Reading Disc Stats

**Tracked Build** and **Ranked Builds** highlight the selected agent's recommended stats in orange. The colors follow the agent's built-in priorities even when you choose a different optimizer goal. Flat ATK and ATK% are separate stats.

An orange **+2** means the substat improved twice after its first roll. The white number already includes both improvements. A white label can still have an orange **+2**. If two discs look alike, compare all four values and the **+** counts. Existing tracked builds show these details without a new scan.

## Build In Priority Order

Keep your agents equipped and start with one scan. In the local optimizer, open **Disc Filters → Borrow Discs** for each agent. The setting is saved per agent.

1. Start with your highest-priority agent, for example Alice. Choose **Unverified Only** to consider pieces worn by other agents whose builds you haven't verified. Selected teammates keep their matched discs.
2. Tap **Find Builds → Track Build** on the result you want. Equip those six pieces in ZZZ. Tap **Check Gear** and wait for **Verified · 6/6 Matched**. If HoYoLAB is behind, wait and check again before starting the next agent.
3. Keep Alice's build tracked. Select **Unverified Only** for Aria and repeat. When you then build Nangong Yu, the optimizer reserves both earlier builds. Use **Never** when you also want to protect equipment from agents you haven't verified.

The **Reserved** count includes protected pieces before level and stat filters. **Candidates** counts discs that pass the filters. If every set is specified, the count excludes unrelated sets. Each slot must still be filled separately. The optimizer reserves one matching copy per verified slot using the set, slot, rarity, level, main stat and substat rolls. A spare identical copy can still appear. In ZZZ, choose the spare. The scan can't distinguish identical copies by an item ID.

**Sync Gear** updates the agent record. It does not pin a priority build by itself. Untracking a build, replacing it with a different target or getting a mismatch on a new gear check ends its verified reservation. If you change the discs' levels or rolls, rescan and verify the new build.

## Compiler Team Builds

1. Choose **Compiler** on the agent's Build page or under **Agents → Drive Discs**. **Import Scan** opens the [Compiler import page](https://compiler.moe/#import) on the lower screen. It uses an online service with its own saved bag.
2. Select the right Compiler profile. Under **ZOD File** tap **Choose A File** and confirm **Use Scan**. This replaces that Compiler bag. Save a backup first if you need to keep an existing bag. **Save ZOD** is available separately for importing in an external browser.
3. Open **Teams** and search for a supported recorded lineup. Check the team's Mindscapes and W-Engines. Compiler's scoring inventory uses S-rank +15 discs. The local optimizer can also consider lower levels and lineups without a recorded run.
4. Equip the chosen pieces in the game. Return via **Companion** and tap **Sync Gear** on each changed agent. Compiler keeps its loadouts separately. The companion sees equipped changes through HoYoLAB. It cannot verify a Compiler target against its own local plans.

On future visits, **Teams** reopens the site with its existing bag. Import again after a new scan to update it. Check **Bag** for the total and S-rank +15 counts. This disc-only file omits agent records and wearer assignments. A bag with **0 Agents** can still contain the full disc inventory. Check for gear you want to keep on other agents. Skip **Enka UID** to avoid publishing showcase details to Compiler's leaderboard.

## Disc Filters

| Option | Effect |
| --- | --- |
| Quick | Scores a shortlist of up to ten discs per slot. It can miss a better or feasible build. |
| Full | Considers all eligible discs. Fixed set layouts skip impossible arrangements. Flexible searches on large inventories can take minutes. |
| Minimum Disc Level | Restricts candidates to the chosen upgrade level or higher. |
| Borrow Discs → Never | Default. Use this agent's own discs and pieces without a known wearer. Formerly All Known. |
| Borrow Discs → Unverified Only | Allow borrowing from agents without verified builds. Teammates keep their gear. Formerly Verified Builds. |
| Borrow Discs → Even Verified | Allow borrowing from agents outside the team, including their verified builds. Formerly Team Only. |
| Skip Locked Discs | Off by default. When enabled, exclude discs locked at scan time. |
| Skip Discarded Discs | On by default. Exclude discs marked for dismantling at scan time. |

The filters use the available account records. Sync recently changed agents before searching. Orange pieces show a known owner or a verified claim. Review borrowed discs before tracking. Tracking saves a plan, and only equipping pieces in ZZZ moves gear. An older tracked plan can conflict with another verified build even after you change filters. Run a fresh search and track the replacement to change that plan.

## When A Build Cannot Be Made

- Check the missing slot and the set cards. A 4 + 2 plan requires six distinct slots. Extra slot 1 pieces cannot fill slot 2.
- The app identifies matching pieces blocked by another agent, main stat, upgrade level, lock or discard status. It can offer a specific adjustment that restores a six-slot layout. Stat minimums still apply. Tap the adjustment to update the plan, then **Find Builds** to recalculate.
- Quick retries a failed shortlist with all eligible pieces when the extra search is small. For larger searches, try Full. When a minimum blocks the result, the app shows the required value, attainable maximum and shortfall if it can verify them within its calculation budget. Some minimums can be reached individually but conflict when combined.

## Choosing A Goal

Open **Optimize For → Suggested** to see three choices for the selected agent. **Recommended** marks the starting point for a new plan. The checkmark shows the active choice. A saved goal stays selected until you change it.

| Agent | Starting Goal | When To Change It |
| --- | --- | --- |
| Claret | **Enhanced Basic Damage** uses Starforging hit 3 for a build focused on repeated basic attacks. | Pick **Ultimate Damage** for Trial After Trial hit 1 or **EX Special Damage** for Secret Forging Techniques hit 1. |
| Koleda | **Daze** includes Impact and Daze bonuses in a stun estimate. | Choose **Energy Per Second** to prioritize more frequent EX Specials. |
| Rina | **PEN Ratio** raises the personal stat behind her sharing effect. | Choose **Energy Per Second** for faster recovery. Her personal PEN Ratio is distinct from the buff received by the team. |

**Skill Hits** lists individual attack estimates. **Stats** maximizes one personal value. **Formulas** contains general effects such as Disorder and Daze. The general Standard DMG formula scales with ATK. Claret's suggested Starforging hit uses DEF.

Keep the goal on your main priority and set any secondary requirements under **Minimum Stats**. For example, optimize for Daze with a minimum energy recovery requirement. Scores for different goals use different units. Compare builds within one target.

## Reading The Numbers

- The calculator uses the selected hit or stat, the bundled enemy settings, average critical hits and upstream default conditional effects. The score is an estimate for that target, never a measured DPS value.
- The comparison shows total CRIT Rate. [Claret's core](https://github.com/frzyc/genshin-optimizer/blob/2c13fc40c4694fd8beae513493c4c8a7537173c6/libs/zzz/formula/src/data/char/sheets/Claret.ts) converts CRIT DMG into CRIT Rate. The [damage formulas](https://github.com/frzyc/genshin-optimizer/blob/2c13fc40c4694fd8beae513493c4c8a7537173c6/libs/zzz/formula/src/data/common/dmg.ts) cap standard critical chance and use the excess above 100% in the Laceration calculation.
- **Preview** means at least one agent has incomplete saved details. The app uses available levels and base stats, with a level 60 default for agents outside the roster. Open an owned agent online to refresh details before relying on a comparison.
- The scanner sees stats and flags. It cannot identify every wearer. The companion matches known gear from cached agent details by set, slot, level, rarity, main stat and rolls. Identical copies and stale account records can make ownership uncertain. Check in ZZZ before moving gear.

## Open Source

The [worker sources and rebuild instructions](../tools/optimizer/README.md) include the upstream revision, search algorithm and accuracy checks. See the [MIT notice](../assets/Zenless-Optimizer-MIT.txt), [privacy notes](PRIVACY.md) and optional [ZOOD export](DISC-FORMAT.md).
