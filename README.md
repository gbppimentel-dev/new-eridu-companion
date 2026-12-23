# New Eridu Companion

<img src="res/drawable/icon.png" alt="Companion app icon" width="112">

[![preview](https://img.shields.io/github/v/release/gbppimentel-dev/new-eridu-companion?include_prereleases)](https://github.com/gbppimentel-dev/new-eridu-companion/releases)
[![checks](https://github.com/gbppimentel-dev/new-eridu-companion/actions/workflows/ci.yml/badge.svg)](https://github.com/gbppimentel-dev/new-eridu-companion/actions/workflows/ci.yml)
[![license: MIT](https://img.shields.io/badge/code-MIT-blue.svg)](LICENSE)

**A second-screen companion for Zenless Zone Zero on AYN Thor.** Keep the game on top and use the lower screen for daily affairs, agents, builds, challenges, events and account records, with ZZZ artwork and controller feedback.

[download the preview](https://github.com/gbppimentel-dev/new-eridu-companion/releases/tag/v2.13.20) · [setup](docs/SETUP.md) · [compatibility](docs/COMPATIBILITY.md) · [report a bug](https://github.com/gbppimentel-dev/new-eridu-companion/issues/new/choose)

**[Preview v2.13.20](docs/releases/v2.13.20.md)** fixes the route to Failume Heights when a quest opens Quick Nav on another page. The companion recognizes a pending coffee receipt during navigation, verifies the errand in the Handbook and checks that both W-Engine EXP rewards match the selected target.

**[Drive Discs](docs/OPTIMIZER.md)** lets you scan upgraded discs, compare six-slot builds locally, protect gear used by other agents and track a build after equipping it in ZZZ. Start with **Agents → Drive Discs**. See [build priority](docs/OPTIMIZER.md#build-in-priority-order) and [missing build explanations](docs/OPTIMIZER.md#when-a-build-cannot-be-made). [Compiler](docs/OPTIMIZER.md#compiler-team-builds) is an optional separate web tool.

**[Farming](docs/COMBAT-ROTATION.md#angels-of-delusion-farming)** verifies the saved **Angels** preset, checks Sunna, Aria and Nangong Yu on the deployment screen and reads the Battery cost. Weekly bosses keep their own squad. See the [daily routine](docs/DAILY-ROUTINE.md) and [device checks](docs/validation-v2.13.20.json).

## What It Does

- **Today:** Battery Charge, activity, scratch card, video store, weekly tasks, Hollow Zero and expiring events. incomplete values stay white, completed/okay values turn green, and full Battery Charge turns red.
- **Automation:** opt-in daily errands, mandatory reward checks, material/Disc/Expert farming and one exact final-batch Backup Charge top-up. Suibian Temple is excluded from daily automation. Do Weeklies adds Ridu/Hunt claims and free weekly bosses, with the required Koleda / Rina / Claret squad and no Battery spending.
- **Agents & Bangboo:** a compact roster, original cutouts, rarity art, equipment and skill details.
- **Drive Discs** lets you scan upgraded discs on demand, pick teammates and compare six-slot builds against current gear. The open-source calculator runs locally without ads. ZOOD export is optional.
- **Guide:** completion progress, automatic next steps and available official build recommendations.
- **Challenges:** recorded clears, teams, scores and cycle summaries when supplied by the service.
- **Calendar:** events, reward progress and featured agent/W-Engine channels.
- **Earnings & Signals:** available income records, balances, channel progress and retained pull history.
- **visible game context:** local HUD classification and portrait comparison, a three-agent encounter layout with the confirmed on-field agent centered, and an encounter clock that survives short interruptions.
- **Thor telemetry:** actual presented-frame FPS when measurable, recorded playtime and passive controller feedback.
- **Snake Duel** on Today offers two solo modes. Pause a controller game or leave the results screen up. Tap Stop or hold both stick buttons for one second to release automated input. The game can continue moving after Stop. Both modes leave your daily and weekly history alone.
  - **Item Collection** plays 1, 5 or 10 short rounds. The companion steers toward early pickups and finishes each round in a straight line. Check Omnivorous in ZZZ for the exact item count.
  - **High Score** plays one round. It uses D-pad turns and short A boosts to grow, escape pursuers and move ahead of the yellow snake. It checks the moving tail and escape lanes before a turn. Today shows the current steering decision, estimated score and peak length. At the end of a run, the companion reads Your Result twice. It keeps its live estimate if the readings disagree or the digits are unclear. After two completed score rounds, open High Score to check the median, lowest score and number reaching 30M across the last ten rounds in this session. ZZZ records the final result. Reaching 30M consistently remains unverified.
- **Second Screen** opens YouTube or another installed app on the companion display. [YouTube Focus](docs/SETUP.md#youtube-focus) returns control to ZZZ after four seconds without input. Swipe back from Today or use Leave Companion to return to the previous app. Reopen the companion from Recents. Cocoon pairing is unchanged.
- **paired sessions:** Home preserves the companion task. optional [Paired Home](extras/paired-home/README.md) coordinates two-screen Home and repairs incomplete resumes.

**data timing:** HUD/controller observations use a local adaptive loop. account sections have a five-second minimum request interval, additional source-specific intervals, and verification/rate-limit backoff. a fast local observer does not make HoYoLAB records instantaneous.

**connection:** sign in through the official HoYoLAB web flow inside the app. the separate HoYoLAB app does not share its login automatically. account services require internet; bundled art/catalog and saved records have local fallbacks.

## Screenshots

These are **synthetic UI previews**, rendered at the Thor lower-screen viewport (538×468). Values and account state are illustrative; they are not live recognition evidence or a real player's account.

<table>
<tr><td width="50%"><a href="docs/images/today.png"><img src="docs/images/today.png" width="460" alt="Daily Affairs preview"></a><br><b>daily affairs</b> · charge, tasks and status</td><td width="50%"><a href="docs/images/combat.png"><img src="docs/images/combat.png" width="460" alt="Combat Support preview with three agents"></a><br><b>combat support</b> · centered on-field agent</td></tr>
<tr><td><a href="docs/images/agents.png"><img src="docs/images/agents.png" width="460" alt="Agent archive preview"></a><br><b>agents</b> · original character art</td><td><a href="docs/images/calendar.png"><img src="docs/images/calendar.png" width="460" alt="Calendar channel artwork preview"></a><br><b>calendar</b> · events and channels</td></tr>
<tr><td><a href="docs/images/challenges.png"><img src="docs/images/challenges.png" width="460" alt="Challenges preview"></a><br><b>challenges</b> · recorded progress</td><td><a href="docs/images/earnings.png"><img src="docs/images/earnings.png" width="460" alt="Earnings preview"></a><br><b>earnings</b> · available income records</td></tr>
<tr><td><a href="docs/images/signals.png"><img src="docs/images/signals.png" width="460" alt="Signal Search preview"></a><br><b>signals</b> · channel progress and history</td><td><a href="docs/images/waiting.png"><img src="docs/images/waiting.png" width="460" alt="Pre-login waiting state"></a><br><b>before login</b> · empty session state</td></tr>
<tr><td><a href="docs/images/daily-plan.png"><img src="docs/images/daily-plan.png" width="460" alt="Daily errands planner"></a><br><b>daily routine</b> · select errands and farming</td><td><a href="docs/images/disc-sets.png"><img src="docs/images/disc-sets.png" width="460" alt="Drive Disc set selection"></a><br><b>disc farming</b> · paired artwork and set names</td></tr>
</table>

## Install

1. **install ZZZ** and use your own HoYoLAB account.
2. **install the signed preview APK** from [releases](https://github.com/gbppimentel-dev/new-eridu-companion/releases/tag/v2.13.20).
3. **connect the account** from the companion's Account screen and select the correct game role/region. enable the needed Battle Records visibility in HoYoLAB.
4. **pair in Cocoon:** open the ZZZ entry's options → companion app → New Eridu Companion → lower display.
5. **launch through Cocoon.** the dashboard waits for a matching visible game UID instead of treating old saved data as a live session.

**optional two-screen Home:** install Paired Home, then assign Wayfinder's Home tap to open it on the lower screen. retain Cocoon as the default launcher. see [paired sessions](docs/SETUP.md#paired-sessions).

## Tested Scope & Limits

| component | development evidence |
| --- | --- |
| **device** | one AYN Thor, primary Android user, Android 13 |
| **displays** | game on logical 0; companion on logical 4; 538×468 lower-screen CSS viewport |
| **firmware access** | existing privileged AYN `PServerBinder` service |
| **launcher** | Cocoon 3.11; optional Wayfinder 1.4.1 Home binding |
| **game context** | captured-HUD checks and limited physical-device observations |
| **v2.13.20 preview** | Signed update installed on Thor. A fresh coffee order with a pinned quest and fresh-account onboarding still need verification. |

**[Combat recognition](docs/COMBAT-ROTATION.md#live-combat-portraits)** compares the visible HUD against the bundled portrait library. A guest, costume or transformation may be unidentified. The on-field tag waits for repeated agreement.

**enemies:** no exact enemy census is available. the old health-bar-derived total was removed. names are shown only when screen text can identify them.

**account records:** availability, history coverage, publishing delays, verification and service changes can affect individual sections. cached data is timestamped. no game-memory access, game-file patches, save editing are used. Daily gameplay automation is opt-in; [validation is still in progress](docs/DAILY-ROUTINE.md).

[compatibility matrix](docs/COMPATIBILITY.md) · [validation record](docs/validation-v2.13.20.json) · [open tasks](TASKS.md)

## Docs & Development

- **[setup](docs/SETUP.md):** account connection, Cocoon pairing, Home/Resume/Quit and recovery.
- **[architecture](docs/ARCHITECTURE.md):** account requests, local observation and session coordination.
- **[privacy](docs/PRIVACY.md):** credentials, screen processing and local storage.
- **[building](docs/BUILDING.md):** portable builds, signing, checks and release packaging.
- **[release notes](docs/releases/v2.13.20.md)** · **[changelog](CHANGELOG.md)** · **[contributing](CONTRIBUTING.md)**

```sh
node tests/ui-state.cjs
python3 tests/native-checks.py
python3 tests/publication-audit.py
python3 build.py
```

Set `JAVA_HOME` to JDK 21 and `ANDROID_HOME` to an Android SDK with platform 36 and build-tools 36.0.0. builds are unsigned unless an external keystore and signing environment are supplied. CI has no signing key or account credentials.

## Credits & License

**made by:** [gbppimentel-dev](https://github.com/gbppimentel-dev).

Original code is [MIT](LICENSE). HoYoverse artwork, fonts, branding and derived catalogs retain their separate rights. [Third-party notices](THIRD_PARTY_NOTICES.md) cover game assets, OCR libraries and adapted Underworld Companion interaction code.

This is an unofficial fan companion, independent of HoYoverse, AYN, Cocoon, Wayfinder and Enka.Network. Their services and products have their own terms and behavior.

## Artwork Updates

**Icon refresh:** [details](docs/ICON_REFRESH.md). Original game artwork with a rounded teal frame and bottom-left document badge.

## Repository Guide

| Path | Purpose |
| --- | --- |
| [src/](src/) | Native Android host |
| [assets/](assets/) | Bundled companion interface and catalogs |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Architecture and data flow |
| [docs/PRIVACY.md](docs/PRIVACY.md) | Account handling and permissions |
| [docs/BUILDING.md](docs/BUILDING.md) | Local builds and packaging |

## AI-Assisted Development

I use AI agents and coding assistants to help build, debug, and document parts of this project. My workflow includes setting requirements, providing context and prompts, reviewing changes, and iterating on the results. Existing upstream and third-party credits still apply.
