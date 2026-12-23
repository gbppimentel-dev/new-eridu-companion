# Drive Disc Scanning And Export

Use the [built-in optimizer](OPTIMIZER.md) directly from the saved scan. An optional ZOOD v1 JSON export supports manual import into [Zenless Optimizer](https://frzyc.github.io/zenless-optimizer/#/settings). The file contains disc stats and equipment metadata only. It omits account identifiers, credentials, screenshots, characters, W-Engines, and team settings.

## Scan On Thor

1. In ZZZ, stand in the city with English text and controller mode active on the main display. Close dialogs and wait for the companion to show Connected.
2. On the lower screen, open **Agents → Drive Discs → Start Scan**. The controller opens Storage, clears temporary disc filters and sorts by level. Keep the game and companion visible. Tap **Stop Scan** or hold **L3 + R3** for one second to take over.
3. Review the saved list. The scanner includes equipped and unequipped discs from +1 up, including locked and discard-marked items. It does not assign wearers. The export preserves lock and discard flags. Check those filters in the optimizer if a disc is missing from your build candidates.
4. Choose **Optimize** to work locally. For a separate copy, select **Export JSON → Save To Downloads**. The filename starts with `ZZZ-Discs-`. Transfer the file manually if you want to import on another device.

Scans run only when requested. Farming never changes this list. A verified pass replaces the local snapshot for the linked account, keeping duplicate items separate. A partial pass lists omissions in **Issues** and exports only validated rows. A stopped or failed pass preserves the last saved list. Once the scanner finishes reading, it saves the list before attempting to restore the sort order and return to the city.

The reader uses the English Storage layout on a 1920 × 1080 controller capture. It checks the highlighted slot, level, lock and trash badges against the selected details, validates substat values and legal upgrade rolls, and ends at a confirmed level-zero card. Layout changes, new sets and unusual lower-rank gear may require another scan or reader support. Starting a new scan from Storage is unsupported. Return to the city first.

## Compiler ZOD

[Compiler](OPTIMIZER.md#compiler-team-builds) accepts ZOD v1. Its importer rejects the ZOOD identifier used by the standard export. Use **Compiler → Import Scan** or **Compiler → Save ZOD**. The adapter validates the inventory and leaves every location empty. Compiler retains the imported bag and filters to max-level S-rank discs for optimization.

## Import

1. Open **Settings** in Zenless Optimizer. Start with an unused database, or **Download** a backup of your existing one.
2. Select **Upload** on the destination database, then **Open** the JSON file.
3. Leave **Detect Updates/Dupes** enabled. **Turn off “Delete items not in import”** on every import. This setting defaults to deleting missing discs, including any level-zero discs you already have in the optimizer.
4. Check the disc counts and confirm no removals before selecting **Update Database**.

## Scanner Contract

`DiscFormat.validate(row)` returns a reason for rejecting a row, or `null` when it passes. `DiscFormat.export(rows)` validates all rows and returns a disc-only JSON object. It rejects empty snapshots, invalid rows, and duplicate equipped slots. Equal stats on separate discs are allowed.

```json
{
  "set": "Woodpecker Electro",
  "slot": 1,
  "rarity": "S",
  "level": 15,
  "main": "HP",
  "subs": [
    {"key": "CRIT Rate", "value": 4.8},
    {"key": "CRIT DMG", "value": 14.4},
    {"key": "ATK%", "value": 6},
    {"key": "PEN", "value": 9}
  ]
}
```

Use numeric values in displayed units. Distinguish `HP%`, `ATK%`, and `DEF%` from their flat equivalents. The exporter converts each value into total rolls, including the first roll. For example, S-rank CRIT Rate at 4.8% exports as `{"key":"crit_","upgrades":2}`. An optional input `upgrades` count must agree with the displayed value. Rarity, level, slot, main stat, unique substats, roll increments, and total rolls must all agree.

Optional `locked` and `trash` flags default to false. Use `location` only for verified agent keys. Omit locations throughout a scan when equipment cannot be verified. A single populated location makes the optimizer treat all other empty locations as unequipped. The optimizer assigns its own IDs on import.

## Compatibility

Verified against [Zenless Optimizer 1.15.0+zo](https://github.com/frzyc/genshin-optimizer/tree/2c13fc40c4694fd8beae513493c4c8a7537173c6/libs/zzz). The [disc constants](https://github.com/frzyc/genshin-optimizer/blob/2c13fc40c4694fd8beae513493c4c8a7537173c6/libs/zzz/consts/src/disc.ts), [ZOOD schema](https://github.com/frzyc/genshin-optimizer/blob/2c13fc40c4694fd8beae513493c4c8a7537173c6/libs/zzz/zood/src/schemas/zood-format.ts), and [merge logic](https://github.com/frzyc/genshin-optimizer/blob/2c13fc40c4694fd8beae513493c4c8a7537173c6/libs/zzz/db/src/Database/DataManagers/DiscDataManager.ts) define the supported fields. Unknown sets are rejected to avoid the optimizer silently choosing its default set.

After running the [native checks](BUILDING.md#checks), generate a synthetic example for an empty test database.

```sh
java -cp build/native-tests:reference/json-test.jar dev.gbppimentel.zzz.DiscFormatTest --sample > build/sample-discs.json
```

The sample covers all 30 supported sets and all six slots. A live import and download preserved every disc field except transient IDs. A second import reported 30 unchanged discs and no additions.
