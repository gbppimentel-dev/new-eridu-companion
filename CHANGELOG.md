# changelog

## 2.7.14 — Second Screen App Switcher

- Add a header shortcut and Companion Options entry for Second Screen: YouTube, Choose App and Leave Companion.
- Show installed launchable apps with local icons and searchable names. Open the selected app on the companion's current display; leave Cocoon pairing unchanged.
- Fix Back navigation: close a panel first, return other tabs to Today, then leave the companion from Today. Keep its task available in Recents.
- Stop automation and local observation when handing over the screen. Game tasks and account preferences are retained.


## 2.7.13 — Failume Heights Coffee Recovery

- Use Quick Nav → Failume Heights → Tin Master's Coffee instead of the daily errand warp into changing Tin Master conversations.
- Read wrapped Quick Nav area captions, including Failume Heights, within each tile.
- Verify the coffee errand before travel and again when the interaction returns to the city. An already completed coffee no longer causes another conversation or order.
- Advance only verified Tin Master dialogue, with limits on unchanged dialogue and total inputs. Never press A from the city to restart a finished interaction.
- Recognize both possessive and plain Tin Master Special captions and verify the bounded Denny/free price before ordering.
- Preserve controller inputs, exact 80-Battery receipt checks and currency/session/Stop guards.


## 2.7.12 — 2026-12-07

- Restore input focus to the already-visible ZZZ instance once when starting controller automation, without changing screen placement.

- Require gamepad buttons and stick axes when selecting the controller, excluding Odin Station Virtual Mouse despite its matching name prefix.

- Recognize both Video Store opening messages and their different popup text/button positions.
- Keep Confirm gated by a recognized Store opening message; verify the in-game errand before recording completion.
- Resume an interrupted opening confirmation using the existing account and daily checkpoints.

## 2.7.11 - Automatic Controller Layout Setup

- Check ZZZ's layout after the linked-account check and before a user-requested routine. Leave an already-enabled Controller city session unchanged.
- When Touch is selected, follow the verified city menu → Options → Input → UI Layout → Controller route, then return to the city before errands start.
- Limit setup touches to five fixed, screen-verified settings controls. Errands, battles and the return route continue using the physical controller; no settings change occurs just from opening the companion.
- Preserve pending receipt recovery, Stop/session guards and all currency restrictions. Unknown setup screens receive no speculative input.

## 2.7.10 - Combat HUD Across Farming Arenas

- Apply the existing controller-HUD fast path to daily farming as well as weekly bosses. A different arena background must not force slow menu OCR while the combat HUD is visible.
- Drive the rotation from a visible controller HUD and confirmed required squad even when the background classifier says Unknown. Portrait freshness, repeated observations, swap confirmation and target/progress guards remain required.
- Add bounded active-agent and frame-age evidence to private routine diagnostics to distinguish slow recognition from controller or squad failures.

## 2.7.9 - Verify Farming Squad Before Deployment

- Verify Koleda → Rina → Claret for every farming target and stage, using the existing saved-preset selector when a stage remembers another team.
- Re-read the actual deployment squad and Battery cost after selecting a preset. Missing, unreadable or incorrect squads stop before deployment; battle rotation guards remain intact.
- Share preset selection with weekly bosses while saving daily and weekly history separately. Enable the squad reader only during farming preparation.
- Add deployment safety coverage for 40/60/100 Battery stages with wrong squads, insufficient Battery and changed costs.

## 2.7.8 - Final Battery Top-Up Menu Recognition

- Fix footer OCR regions for Options, Storage and Agents. The old regions clipped the labels and read neighboring captions, so the final Backup Battery Charge top-up stopped at the game menu after otherwise successful farming.
- Preserve complete-label verification, controller inputs, one final reserve filler, exact extraction quantity checks and the blocks on Polychrome/Ether Battery spending.
- Add regression checks for the observed clipped captions and the 41/42-to-60 disc-farming remainder.

## 2.7.7 - Remove Temple Automation

- Remove Suibian Temple travel, management, revenue claims and retry recovery from daily automation.
- Remove its plan switch, strip it from old saved plans and exclude it from daily completion requirements, ETA and progress totals. Coffee, Daily Draw, Video Store and closing daily reward claims remain in the route.
- Replace the homepage and combat mini Bangboo card with Expiring Events: nearest active pending event, remaining time and supplied Polychrome rewards. Open Calendar from the card; distinguish unavailable data, unknown reward totals and fully claimed Polychromes.
- Retain passive Temple account information in Daily Affairs details.

## 2.7.6 - Backup Menu Caption Fix

- Correct the controller-menu Options crop, which was reading Mail in the live layout. Read the lower caption row to avoid the large navigation icons.
- Accept at most two stray OCR characters beside each exact Options, Storage and Agents caption. All three remain required; unrelated phrases and missing labels are rejected.
- This fixes recognition before the one-time Backup top-up. Exact quantity checks, reserve policy and purchase guards remain unchanged.

## 2.7.5 - Depleted Enemy Bar Recognition

- Recognize thin gold stagger rails when an active enemy’s health fill is depleted or translucent. Require contrast on both sides of the narrow rail, and reject broad orange surfaces and lower-floor lines.
- Retain the existing squad/HUD, progress watchdog, bounded recovery and deliberate Stop guards. No-target detection no longer depends solely on green health fill.
- Include the health/stagger cue type in allowlisted diagnostics to distinguish missed cues from genuine missing targets.
- Recovered the actual paused December 1 Disc encounter with the revised production reader/rotation and verified S-rank 1/1 results. No repeat or Backup extraction was started.

## 2.7.4 - Deliberate Controller Stop

- Ignore ordinary physical button presses, trigger bumps and stick motion for routine cancellation. Hold L3 + R3 together for one second to stop daily, weekly and stage-scan runs.
- Keep the companion Stop button and game/session guards unchanged. The hold is checked throughout injected inputs and releases held automation buttons on cancellation.
- Ignore injected events, disarm at each new run and clear pending stick clicks after dropped input events. Physical inputs still reach the game.
- Update routine hints to describe the deliberate stop gesture. Host checks cover accidental sustained inputs, short overlap, genuine holds, resets and release of held EX inputs. Live Thor testing remains pending.

## 2.7.3 - Local Battery And Combat Recovery

- Read the game menu from fixed Options, Storage and Agents captions; retry START only from verified city controls, with bounded waits before Backup extraction.
- Recognize split Battery Charge receipt labels and controller Confirm captions; verify the coffee errand is actually complete after dismissal. Settle a confirmed Backup award before returning to farming.
- Add a separate visual target/progress watchdog so sending attacks cannot keep a wall-facing rotation alive indefinitely. Use short controller camera/reposition pulses, then pause if recovery fails. Fresh HUD and the expected three-agent squad remain required.
- Retain bounded, allowlisted local routine diagnostics across retries without saving screenshots, raw OCR or account credentials.
- Prepared locally for the next daily reset. No gameplay tests were performed for this candidate; fresh receipt and target-recovery verification remain pending.

## 2.7.2 - Local farming repeat fix

- Verify result-screen Battery cost and the available local budget before repeating a cleared farm battle.
- Retry an unaccepted repeat input at most three times, five seconds apart, only while the completed result and repeat control remain visible. Require loading or combat before beginning the next rotation.
- Read the Disc result balance from a numeral-only crop, excluding the Battery icon; bright-label preprocessing avoids the captured 199-to-499 misread.
- The requested Disc run earned five clears across recovery (300 Battery), including two automatic repeats with the fix. One exact 39-Backup refill funded the last batch; the final reward check passed, leaving 2 newly regenerated Battery. No Polychromes, Ether Batteries or Auto Combat tickets were used.

## 2.7.1 - Local Handbook and coffee recovery fix

- Recognize the Handbook from its selected tab and fixed header labels, including Tactics when sparse OCR misses Primer. A Handbook page can no longer be treated as the city in that case.
- Select Errands by the shortest verified tab route; opening on Primer now uses R1 instead of wrapping left through Tactics.
- Confirm a verified 80-Battery coffee receipt with bounded controller A retries, wait for dismissal, and avoid reordering while the previous order is pending.
- Recover an already-earned coffee receipt even when coffee is skipped on retry; require the matching linked account, exact reward and Confirm caption. Known reward receipts are excluded from city detection.
- 519 native checks and 83 UI checks pass. The coffee-skipped retry completed Daily Draw, fresh Video Store opening, Temple and final rewards on Thor in 5m54s with no Battery or reserve use. A fresh coffee receipt still needs the next daily reset because today's reward was already claimed.

## 2.7.0 — 2026-11-28 development preview

- Add Do Weeklies beside Do Dailies and on the Weekly Tasks card. Choose Claims Only or Claims + Bosses, with a paged list read from the game.
- Add Ridu Weekly completed-task and point-milestone claims, plus Notorious Hunt Weekly Challenge claims, before and after the boss route. Claims remain repeatable as the week progresses.
- Use the shared controller, session checks, Stop control and reserved progress deck. Track weekly history per account and reset the displayed quota Monday at 4 AM Asia.
- Verify the free Notorious Hunt quota and selected boss before deployment, reject resource-cost screens, and require the quota to decrease before another attempt. No Battery or Backup extraction is part of this route.
- Enforce Koleda → Rina → Claret for every boss; verify applied preset members and recheck the free quota after squad changes.
- Enter staging through a matched waypoint ring and bounded controller-stick pulses, then hand over only after the boss health bar appears.
- Handle wrapped bingo navigation, pulsing Claim colors, wrapped boss-list focus and the native boss-selection return menu.
- Include menu travel, squad verification, staging and quota read-back in weekly ETA, refining it from completed boss cycles.
- Smooth the staging-marker glyph before matching to tolerate subpixel antialiasing; require completed 1/1 result evidence and a readable Complete/Exit footer.
- Recognize exhausted boss details despite the No Reward Mode footer; support safe Back-only recovery before claims. Accept the active yellow Hunt Claim All caption.
- Thor testing earned all three free Butcher rewards, including two consecutive unattended clears with the staging fix. Quota read-back, result exit, zero-quota recovery, Hunt claim receipts and both closing reward checks passed. Final signed APK installed locally.

## 2.6.6 — local development, not released

- **Video Store:** recognise the opening confirmation from its fixed caption independently of sparse page OCR, accept supported split-text readings, and verify dismissal with bounded controller retries before returning to the Handbook.
- **Suibian Temple:** use the verified tab/receipt state to finish travel and enter management; recognise Claim Revenue independently of generic whole-page text. Read two-line Cloud Crest receipt labels separately, then confirm actual running management.
- **Combat:** start the no-input watchdog after arrival in combat, and reset it during loading. Long transitions no longer exhaust HUD-confirmation time before the first action.
- **Swaps:** retry a swallowed R1 at most twice, only while fresh repeated portrait readings still show the original agent. Pause after a bounded failure.
- **Defense:** add recovery dodges after held basic finishers and reactive dodges when the visible health indicator falls. Pause a failed combat check or persistently incomplete squad rather than leaving idle agents taking damage or cycling supports.

## 2.6.5 — local development, not released

- Replace the farming button loop with an observed-HUD rotation for Koleda, Rina and Claret. Supports use ready EX skills and swap; Claret gets basic combos, third-hit holds and alternating tap/held enhancements. Ready Ultimates take priority.
- Recognize Claret’s red Sharpness-ready icon separately from the supports’ purple EX icon. Inputs require the expected squad and a repeatedly observed active portrait.
- Prefer Claret in labelled controller chain choices; skip unrecognized options. Verify swaps through portraits rather than advancing an assumed agent counter.
- Allow bounded EX/basic holds with Stop, physical-input, session and foreground checks throughout; always release the held button on interruption.
- Built locally only. No live combat tests, installation or publication for this change.

## 2.6.4 — 2026-11-27

- **Temple navigation:** detect the selected Business Log / Auto-Manage tab through verified header labels and active-tab color; use RB and verify Auto-Manage before acting.
- **False receipt:** Total Obtained on Business Log no longer triggers repeated A presses. Only the verified Temple reward popup can be acknowledged.
- **Management:** read the actual Start / Stop control and confirm management is running before saving completion. A full Omnicoin period cap alone does not complete the task; Auto-Sell can still run.
- **Handbook input:** focus the game once per controller chord, allow the modifier to settle before A, and recover a leftover shortcut wheel before opening the Handbook.
- **Receipts:** accept verified Cloud Crest rewards as well as Omnicoin while retaining the required reward title and Confirm control.

## 2.6.3 — local development, not released

- **Video Store:** handle the prosperous-store-opening congratulations popup through a verified Confirm shortcut. Read the exact opening message, ending and button label before acting.
- **Verification:** save Store completion only after its focused in-game errand reads 1/1; initiating Open or returning to the city is insufficient.
- **Recovery:** allow a selected, unfinished Video Store errand to resume its known opening confirmation on the exact linked account. Continue through the normal reward checks.

## 2.6.2 — local development, not released

- **Temple:** recognize the completed-management panel using fixed labels and claim revenue through its verified controller X shortcut. Detect and acknowledge the custom Obtain Rewards receipt.
- **Recovery:** resume an unfinished Temple claim or receipt only when that errand is selected and the exact linked account is confirmed. Pending revenue is processed before running/period-limit completion.
- **Transitions:** wait briefly for exact identity re-verification before sending further inputs, and use agreeing complete-field readings with a paired numeral-only fallback for bright backgrounds, avoiding the former thresholded UID misread.

## 2.6.1 — 2026-11-25

- Remove Clear Alerts, its Mail claim option, and the supporting native automation route. Daily errands, farming and daily reward checks remain available.

## 2.6.0 — local development, not released

- **Today:** Bangboo moves beside Video Store; Weekly Tasks moves to the lower right. Verified Temple work is green and reads Done; active business reads Running. Inactive services read Closed / Idle; actionable states read Collect / Attention.
- **Progress:** a detailed run deck shows the task, status, progress, elapsed/remaining time, actual controller input and Stop. Fullscreen progress is removed. Today compresses to keep every card visible.
- **Daily Plan:** a two-step Errands/Farming flow with compact lists, game assets and paged reward choices. Disc rows show both set artworks and names. Update Stage List explains its controller-driven handbook scan before starting. No scrolling is required.
- **Combat Names:** reserve portrait/name/tag rows during automation and allow names to wrap without clipping.
- **Drive Discs:** prominent 60-Battery farming and an exact one-time final-batch Backup Charge top-up. Missing stage selection is resolved before Start. Static return-screen labels remain readable when low Battery disables Next.
- **Claims:** available daily rewards are always checked before and after farming, including Farm Only. Full daily completion also requires the reward checkpoint.

## 2.5.1 — local development, not released

- **Consistency:** on-device Battery accounting drives battle repeats; HoYoLAB notes never gate execution or completion. Menu presses are slower and transitions are checked twice.
- **Checkpoints:** task progress is read from the selected game card. The engagement cap is separate from 0/1 errand completion, and verified steps survive retries within the same reset cycle.
- **Reward Claims:** bank available engagement rewards before errands and before farming; persist verified errand completion before combat.
- **Current services:** Beckford Video Store dialogue through Ninne, controller Recommended Tapes/Open shortcuts, surprise-box Continue/Confirm animations, and explicit running Temple management detection.
- **Farming Screens:** separate Disc/Expert returns, selected-row stage scanning, and a verified exit from Expert Burnout when it conflicts with the40-Battery plan.
- **Reconnect:** verify the observed server-timeout dialog and its Reconnect button, then re-check the linked session before continuing.
- **Compact UI:** the live timer shares the existing footer without moving main content; farming targets use a scrollable modal picker that fits Thor.
- **Live testing:** a private, durable Stored Battery allowance is checked before any reserve confirmation. Premium refreshes and consumable tickets remain excluded.

## 2.5.0 — local development, not released

- **Daily routine:** opt-in route and farming plan, controller-event input, visible task progress, elapsed time, approximate ETA and manual stop/override.
- **Daily availability:** account-scoped trigger history and Asia's 4 AM reset; Battery farming follows the actual in-game balance independently of daily eligibility.
- **Battery plan:** material, Drive Disc and Expert targets, optional one-time final-batch Backup Charge top-off; Polychrome refreshes, Ether Batteries and Auto Combat tickets excluded.
- **Validation:** controller navigation, 80 Battery coffee and manual override verified on Thor. Full-route, reserve extraction and farming verification remain in development; see [routine status](docs/DAILY-ROUTINE.md).

## 2.4.4 — unreleased

- **game detection:** isolate the visible UID numeral strip from adjacent network icons, reject conflicting readings, and recognize the Touch city-menu HUD alongside controller layouts.

- **account recovery:** restore a single previously connected account from its scoped local cache when upgrading from development builds that never persisted their default selection. Requires the existing encrypted session; explicit selections and fresh installations remain unchanged. Multiple or inconsistent account caches require a manual selection.

## [2.4.3] — 2026-11-18

- **credits:** simple developer attribution for gbppimentel-dev in Companion Options and a compact Credits page, with third-party acknowledgements expandable below.

## [2.4.2] — 2026-11-16

First public source backup and development preview.

- **publication:** Hades-style repository documentation, synthetic gallery, issue forms, task checklist, CI, compatibility record and release packaging.
- **privacy:** removed developer UID defaults and private fixture/signing dependencies from the public export.
- **build:** portable SDK/JDK discovery, unsigned CI builds and external environment-based signing.
- **snapshot:** retains the 2.4.1 UI/runtime line and includes optional Paired Home 1.2 source separately.

The public build is a new source-built candidate. It is not presented as the exact device-tested APK, and the Thor installation is unchanged by this backup.

## 2.4.1 — 2026-11-16

- **Home:** preserve the companion task for Cocoon resume; re-arm visibility on return.

## 2.4 — 2026-11-16

- **recognition:** shared public portrait registration, retained three-agent membership and centered on-field presentation.
- **visuals:** restored ZZZ typography, centered face-button vector glyphs and separated Calendar channel artwork.

## 2.3 — 2026-11-16

- **session:** hidden UID/capture interruptions no longer immediately erase a verified session; encounter timers survive short HUD interruptions.
- **daily UI:** clear task colors, full-charge warning, spacing, rank art and adjusted cutouts.
- **accuracy:** removed misleading health-bar-derived enemy totals.

[2.4.2]: https://github.com/gbppimentel-dev/new-eridu-companion/releases/tag/v2.4.2
