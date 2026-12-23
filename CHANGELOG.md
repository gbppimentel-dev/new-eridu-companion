# changelog

## 2.13.20 · Quick Nav, Coffee Recovery and Farming

- Search across Quick Nav columns when a tracked quest opens the map away from Failume Heights. Verify the border below the shortcut name so yellow artwork cannot select the coffee booth.
- Prioritize the 80 Battery receipt while waiting for menus or dialogue. Confirm only a fresh matching receipt, then check the Coffee errand before continuing.
- Read both lines of the active material preset and both reward columns. W-Engine EXP requires Energy Module and Power Supply.
- Verify the Angels preset through pulsing controller highlights and check the deployment names and cost before starting a battle.
- See the [preview notes](docs/releases/v2.13.20.md) for the Drive Disc optimizer, updated combat display, YouTube focus and Solo Snake Duel features added since v2.7.14.

## 2.13.13 · Snake Duel Rival Prediction

- Predict yellow’s next turn from its heading, the available lanes and our position. Recalculate the following turn for each possible move we make.
- Prefer an open crossing when yellow and another rival approach. Accelerate only with a clear braking lane and space to turn after the crossing.
- Compare escape routes against red and black snakes that can change course. Leave a broad bend earlier if a pink or purple snake can close it.
- Keep tracking a moving bomb through a yellow flash when the whole square matches its expected position.

## 2.13.12 · Snake Duel Corner Exits

- Check for a turn back into a tight bend near the edge. Prefer a wider side lane when two clear steps and enough distance from approaching rivals are visible.
- Keep immediate pickups, active stars, yellow pursuits and blind turns under their existing rules.
- Recheck the tail after a large clash. Release the extra space only after five shorter readings and a clear view of the four additional tiles.

## 2.13.11 · Snake Duel Turn Timing

- Check where recent segments will still be when a route reaches a bend. Favor paths that leave room for a second turn.
- Keep the requested button duration for High Score and update the status before taking the next screenshot. Skip redundant focus changes when starting a verified boost.

## 2.13.10 · Snake Duel Movement And Survival

- Check how many paths stay open through the next six moves. Steer out of a closing bend before a long tail blocks the way.
- Keep two exits when drawing yellow toward another snake. Turn aside before the two opponents close the lane and avoid following a yellow turn into a corner.
- Extend the star chase while the rainbow is visible. Allow time to clear opponents before it expires.
- Use short boosts to stay ahead of fast pursuers in later waves. Check the speed again after releasing A to avoid overshooting a turn.

## 2.13.9 · Snake Duel Pursuit And Final Score

- Cross a red or black snake's lane earlier when its movement is confirmed, the wall is approaching and the turn leaves a clear route. Recheck the route on each frame.
- Compare two readings of Your Result after High Score finishes. Keep the live estimate if either reading is unclear or the two scores disagree.

## 2.13.8 · Snake Duel Interceptions And Survival

- Check the straight lane for a yellow interception before ruling out a boost. Leave space for other snakes already closing in on yellow.
- Track a moving bomb across flashes and bounces. Verify that its predicted location is safe before approaching.
- Correct turns that land one lane early and recheck exits after the star hides the eyes. Watch for rivals that advance two cells between observations.
- Avoid forcing pickups in crowded corners. Watch for a closing spiral earlier and leave room to clear a rival after cutting across its path.

## 2.13.7 · Snake Duel Tracking And Escape Routes

- Use short boosts on clear straights and check how much of the board stays reachable before committing to an outer lane.
- Check the leading edge of nearby snakes and their next turn. Favor yellow interceptions where the opponent has fewer ways out.
- Track blue and green star transitions, reject score popups and verify the rainbow trail before turning away from the wall.
- Wait for consistent movement before switching out of speed mode. Resume looking for food when normal movement returns after a star.

## 2.13.6 · Snake Duel Survival

- Look for several escape routes before entering a corner. Check the winding trail, enemy crossings and the space needed to turn out after a boost.
- Recheck the head position after contact. Look for the orange neck and a visible rainbow trail when a popup covers the eyes.
- Aim for the moving diamond's future square. Avoid confusing a folded yellow rival with a star or beans.
- Keep Item Collection separate from these High Score changes.

## 2.13.5 · Snake Duel Escape Routes

- Check the return path to open ground when other snakes approach the rim. Keep the wall interception available while pursuing yellow.
- When a small yellow snake approaches in the next lane, favor lining up beside it while an exit remains clear. Drop that preference if the tip disappears or the exit closes.

## 2.13.4 · Yellow Snake Turns

- Watch the leading edge of a moving yellow snake for a change of direction. A partial sighting can cancel a risky approach. Only a confirmed head can authorize contact.
- Turn inward earlier during a star. Hold a direction slightly longer when approaching the outer wall at normal speed with a clear view.

## 2.13.3 · Yellow Snake Approaches

- Account for the time it takes both snakes to reach the turn. Favor a lane where yellow has fewer ways to turn away. Drop an interception's bonus when the route changes.
- Leave room for red or black snakes crossing yellow's path, including when the player is too short to fight. Distinguish a nearby bean from a bend in the yellow snake.
- Plan a way out before eating at the edge. Check for closing rivals during score popups and avoid passages that end against a fresh section of the player's trail.
- Use the visible rainbow trail to help steer through star effects. Item Collection is unchanged.

## 2.13.2 · Snake Duel Interception

- High Score moves toward open central lanes before the first yellow wave. It follows the visible head and looks for a safe approach from the opposite direction.
- Use short A presses to get ahead on clear straights. A wall turn needs a five-tile lead and a visible barrier. The planner can also leave an open lane between an approaching red snake and yellow.
- Check when the tail will move, account for growth and avoid tight turns near fading stars. Resume steering after changes in speed.
- Keep Item Collection separate. High Score still plays a single round, and the game decides the final score.

## 2.13.1 · Snake Duel Routes

- Check which exits a faster rival can close before steering toward food. Keep alternative turns available during the 13-step search.
- Track the yellow snake’s heading and speed. Compare visible lengths before attempting a head-on clash. Reassess after a turn or a lost sighting.
- Follow a short, previously checked route while points obscure the eyes. Adjust turn timing after a green pickup.
- See the current steering decision on Today. After two finished score rounds the High Score panel shows the median, low score and 30M count for up to ten recent rounds in this session. Scores are estimates. The 30M target remains experimental.

## 2.13.0 · Solo Snake Duel

- Start a short item session in Today → Snake Duel. Choose 1, 5 or 10 rounds from the solo results screen or a paused solo game.
- Check completed rounds and estimated pickups in the activity strip. ZZZ tracks the actual Omnivorous achievement total.
- Choose High Score for one full round. The planner looks ahead for food, diamonds, stars and bombs. It tracks approaching rivals and checks escape routes after growth. The strip shows elapsed time, estimated score and peak length.
- Stop from the companion or hold L3 and R3 together for a second. Sessions end on a changed task or account. No screen captures are saved.

## 2.12.5 · YouTube Focus

- Interact with YouTube on the lower screen. The companion returns focus to the existing ZZZ task after four quiet seconds, including after later interactions.
- Wait through a held touch, recent scrolling, keyboard use and pending input. Respect a lower-screen focus lock and end the session if the original task pair changes.
- Run this check separately while HUD capture, OCR and automation are paused.

## 2.12.4 · Second Screen and Memory

- Open YouTube directly without loading the installed app gallery. Release app icons when the picker closes.
- Keep ZZZ on its existing task. The observer can request focus once after confirming that both apps are visible, then stop capture and controller monitoring.
- Reuse HUD pixel buffers, keep sampled motion history and release each capture on errors. Pause the hidden WebView and let Android reclaim its renderer.
- Record bounded local memory readings and Android memory warnings for troubleshooting.

## 2.12.3 · Post-Battle Rewards

- Recognize the two-button event receipt after the last farming result. The controller can dismiss the reward when Confirm is highlighted and Go is inactive.
- Require two consecutive readings and limit confirmation attempts. Keep waiting if focus is unclear.

## 2.12.2 · Handbook Battery

- Follow the Battery counter when adjacent balances shift its position. Read the whole amount, including balances above 240 after coffee.
- Check the normal and high-contrast readings. Wait if the capacity is unreadable or the two valid amounts disagree.

## 2.12.1 · Coffee Receipt

- Read the 80 Battery Charge amount separately from its two-line label. Keep the checkmark and button edges out of the Confirm text.
- Recheck the receipt before each controller input. If the popup closes during verification, check Coffee in the handbook without attempting another order.

## 2.12.0 · Hollow Zero Rest Area

- Switch Today to a dedicated Eous screen when Hollow Zero shows the Bangboo portrait and three compact squad panels.
- Show confirmed agents in HUD order, a separate rest timer and synced Bounty Commission progress. Keep all six daily cards accessible.
- Clear the previous target and on-field marker while resting. Start a fresh combat timer when battle resumes.

## 2.11.6 · Matching Combat Portraits

- Use the same slanted frame, dimensions and alignment for all three combat portraits. The center card keeps its yellow border and On Field tag when agents switch.
- Keep the frames aligned when automation progress appears. Crop square portraits inside the shared frame.

## 2.11.5 · Combat Card Framing

- Call the base form Eldreda in combat even when account data labels her Sunbringer. Keep Lindverne and Dracaene on their corresponding cards.
- Frame the original Lindverne and Dracaene portraits like the other slanted HUD strips. Center the picture and name when automation progress is visible.

## 2.11.4 · Sunbringer Combat Portraits

- Recognize Lindverne on field and in reserve. Display her name and portrait beside the other squad members.
- Update the card when the HUD shows Eldreda, Lindverne or Dracaene. Keep one Sunbringer roster entry and the same encounter timer through a form change.

## 2.11.3 · Angels Preset Selection

- Read all six visible preset names and isolate Angels from the pencil and controller prompt. Move directly to the matching card.
- Shorten directional taps, wait for a confirmed change in focus and move back if a repeated input passes the target. Stop if movement or the full 3/3 preset cannot be verified.
- Read the short Sunna label on a highlighted card separately from the longer Nangong Yu label. Keep the squad and Battery checks before deployment.

## 2.11.2 · Drive Disc Stage Verification

- Follow the highlighted Handbook row across scrolls and recheck its exact name before opening Area Patrol.
- Read the active heading and outlined disc card twice before moving on to the squad. Correct a mismatch one controller step at a time and stop if the stage cannot be confirmed.
- Reject stale and partial picker matches. Keep newly scanned stages available before local artwork arrives.

## 2.11.1 · Live Combat Portraits

- Search for **Angels** first when farming needs to switch teams. Keep the existing order and verify all three deployed agents.
- Expand bundled combat recognition from 36 to 65 agents. Recognize unowned trials, story guests and mixed teams independently of the farming and weekly presets.
- Confirm each slot separately, remove stale On Field tags during swaps and retry narrow reserve portraits. Merge downloaded roster references without counting duplicate images.

## 2.11.0 · Angels Of Delusion Farming

- Use Sunna, Aria and Nangong Yu in every Battery farming mode. Select a saved preset if needed, check the actual agents and direction, and verify the deployment cost. Keep the weekly boss squad separate.
- Add controller sequences for Ether Veil, Perfect Pitch and charged stun attacks. Show tap and hold feedback and the latest move on the progress display.
- Require a verified combat HUD before a repeat. Bound the wait for incomplete portrait readings and keep the original input timestamp when checking for stale frames.
- Add both disc covers for Attendant and Bodyguard and keep the resource warning clear of the Start button.

## 2.10.4 · Drive Disc Stat Highlights

- Highlight the selected agent's recommended stats in Tracked Build and Ranked Builds. Show each substat's upgrade count in orange and its total in white.
- Use saved disc data so existing tracked builds work without rescanning. Give long owner names space beneath the set and main stat.

## 2.10.3 · Disc Borrowing And Missing Builds

- Explain borrowing in terms of who can lend discs. Highlight affected agents in results and conflicts in tracked builds.
- Check all six slots together and show which set, owner, level or filter prevents a build. Offer a compatible adjustment without weakening protection.
- Retry small empty Quick searches in Full. Report exact stat gaps when the solver can verify a maximum.
- Restore tracked builds before saving account updates and retain reservations when optional history fills local storage.

## 2.10.2 · Agent Profiles And Disc Protection

- Show six slanted portraits per row on Thor. Use the same official profile icons in agent details, the optimizer and both pickers.
- Add **Gear Protection** to Disc Filters. Keep **All Known** as the default, choose **Verified Builds** to build agents in priority order, or use **Team Only** for the previous opt-out behavior.
- Reserve one copy per verified slot across rescans and stale wearer records. Reject old recommendations if their discs become reserved during a search.

## 2.10.1 · Agent Portraits And Compiler Import

- Show close-ups in slanted frames in Agents, Choose Agent and Teammates. Keep names, levels, Mindscapes, specialties, elements and ranks visible.
- Fix the ZOD file read error on Thor. Compiler can now reopen the same read-only file throughout a confirmed import.

## 2.10.0 · Team Builds And Gear Checks

- Use compact portraits in Agents, Choose Agent and Teammates. Keep the large artwork on individual builds.
- Track one local recommendation per agent. Verify all six slots against a fresh HoYoLAB response, show unmatched pieces and save verified builds in History.
- Add Sync Gear for equipment changes made independently of the local optimizer. Resolve conflicting owners of identical scanned gear using the newest available agent details.
- Open Compiler in a separate WebView with a dedicated ZOD file adapter. Offer only the saved disc list after confirmation, with no UID, cookies, credentials or automatic public profile lookup.

## 2.9.1 · Suggested Optimizer Goals

- Show three explained goals per agent. Keep existing choices and distinguish the current selection from the recommendation.
- Group detailed options into Skill Hits, Stats and Formulas. Hide unsupported stats and defensive assists with no damage multiplier.
- Use Title Case in the target picker. Give long labels room to wrap in skill, set and stat lists. Improve spacing for teammates, large scores and disc names.

## 2.9.0 · On-Device Disc Optimizer

- Search upgraded discs from the Agent Build page or Drive Discs. Choose a target and up to two teammates, with the current W-Engine fixed.
- Rank up to five builds using the bundled MIT-licensed Zenless Optimizer calculator. Compare six slots and stat changes on the lower display.
- Add Quick and Full searches, flexible and fixed set layouts, main stat choices, stat minimums and gear filters. Fixed layouts skip incompatible combinations before scoring.
- Remember each agent's plan and the latest matching results on this device. Keep the optimizer independent of game inputs, ads and website sessions.

## 2.8.0 · Drive Disc Scanner

- Start a controller scan from Agents → Drive Discs. The scanner checks only upgraded gear, preserves identical copies and stays independent of farming.
- Review validated discs, see unreadable card positions and stop on the lower screen or by holding both stick buttons.
- Save a disc-only ZOOD file to Downloads for optional manual import. The companion never uploads the inventory.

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
