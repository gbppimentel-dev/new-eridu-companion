# tasks & validation

## Preview v2.13.20

- [x] Verify horizontal Quick Nav from the quest-selected page, including the difference between focused shortcut borders and yellow coffee artwork.
- [x] Recover an existing coffee receipt and confirm the completed Handbook errand during the v2.13.14 recovery.
- [x] Switch to Angels, verify W-Engine EXP, complete two battles and check rewards after returning to the city on [v2.13.18](docs/validation-v2.13.18-local.json).
- [x] Check the signed [v2.13.20 APK](docs/validation-v2.13.20.json) against the installation on Thor and the previous preview certificate.
- [ ] Test an uninterrupted daily run from Coffee 0/1 with a pinned quest after reset. Check the coffee award and final rewards on the same build.

## Local v2.13.13 Snake Duel

- [x] Compare yellow turns on 450 moves across eight held-out games. Direction matches improved from 283 to 302. The gain at a distance of one to three cells was only one turn in 76.
- [x] Compare forecasts during nine controller trials. Across 205 readable one-cell moves, the new predictor matched 140 and the earlier rule matched 127. Test escape from a closing bend and the crossing between parallel yellow and a second opponent.
- [x] Verify 560 yellow reaction, 896 pursuit, 978 acceleration, 945 moving bomb and 552 escape reserve checks. Complete the native and UI suites, install in place and compare the checksum on Thor.
- [x] Check five consecutive games from the installed High Score button against ZZZ. All five scores matched. Median 1,289,100 and best 4,158,200. The first summary also included a score from the prior build. See the [five individual scores](docs/validation-v2.13.13-local.json).
- [ ] Reach 30 million in at least four of five consecutive games. None of the five reached 30 million.

## Local v2.13.12 Snake Duel

- [x] Check earlier exits from tight bends near the rim. Across 36,899 replayed decisions, 24 matched baseline moves changed. Reachable space increased in 21, stayed the same in two and fell in one. Three had fewer than eight observations left.
- [x] Guard length recovery after a large clash. Wait for five shorter readings and confirm the additional four tail positions are clear. Verify 280 escape reserve checks, 375 lane and length checks and the full native and UI suites.
- [x] Install the signed build in place on Thor, verify the APK checksum and compare five consecutive High Score results with ZZZ. All five matched, with a median of 494,500 and a best of 2,860,300. See the [local validation record](docs/validation-v2.13.12-local.json).
- [ ] Reach 30 million in at least four of five consecutive games on one build. The measured pass count was 0 of five.

## Local v2.13.11 Snake Duel

- [x] Check steering decisions against 27,514 recorded positions. Of 858 changed moves that matched the recorded baseline and had eight later observations, 636 left more room, 188 less and 34 the same.
- [x] Verify High Score button durations, focus handling and status publication timing. Verify the signature and installed checksum on Thor.
- [x] Compare five consecutive installed games with ZZZ. All five scores matched. The median was 537,500 and the best was 3,202,600. See the [local validation record](docs/validation-v2.13.11-local.json).
- [ ] Reach 30 million in at least four of five consecutive games on one build. None of these five games reached 30 million.

## Local v2.13.10 Snake Duel

- [x] Compare exits against moving opponents, with extra checks for a closing bend, a rival on the flank and a late sprint.
- [x] Use fresh rainbow observations before extending the star chase. Verify the speed fallback on the recorded northbound sprint from 95856-2.
- [x] Verify the APK signature, update in place and match the checksum of the installed APK on Thor.
- [x] Compare five consecutive installed games with ZZZ. All scores matched, with a median of 255,900 and a high of 388,100. See the [local validation record](docs/validation-v2.13.10-local.json).
- [ ] Reach 30 million in at least four of five consecutive games on one build.

## Local v2.13.9 Snake Duel

- [x] Replay earlier crossings against 89 recorded games. Three decisions changed. Each crossing had four clear tiles in the recorded path.
- [x] Compare the final-score reader with 22 calibration screens, including the 35,500 game. Reject all 167 unrelated frames.
- [x] Install the signed update over wireless ADB and verify the installed APK checksum while Thor is asleep.
- [x] Check the result reader after charging. ZZZ and the installed companion both displayed 3,031,500. The three separate diagnostic runs are in the following version's validation record.

## Local v2.13.8 Snake Duel

- [x] Replay an early Down turn, a star flash at the wall and the leading edge of a pink rival. Check that stale frames cannot authorize an exit or invent a second rival.
- [x] Check the moving bomb against 2,268 recorded pairs. The predicted footprint overlapped the later reading by 86.5% on average.
- [x] Run seven tuning rounds. The best was 2,293,300. Test the signed update from the High Score panel. ZZZ reported 2,016,000 and 35,500 in two consecutive games.
- [x] Compare the last score with the result screen. The second game was underestimated by 2,000. Addressed in v2.13.9, pending live verification.
- [ ] The two-game trial ended at low battery. The previous record remains 6,763,100. Verify at least four scores of 30 million or more in five consecutive games on one build.

## Local v2.13.7 Snake Duel

- [x] Compare five consecutive installed games with the 18 tuning games. The installed scores matched ZZZ, with a median of 493,100 and best of 5,529,600. The tuning games peaked at 5,528,600.
- [ ] Confirm repeated 30 million scores in consecutive Solo games.

## Local v2.13.6 Snake Duel

- [x] Compare the installed High Score routine with diagnostic play on Thor. The 24 tuning games reached 2,646,800 at best. In five separate installed games the best was 1,622,300 and the median was 531,500.
- [ ] Confirm repeated 30 million scores in consecutive Solo games.

## Local v2.13.5 Snake Duel

- [x] Test routes from crowded outer lanes to the interior, with the return preference disabled while chasing yellow.
- [x] Cover the adjacent approach from all four directions. Drop it on a blocked exit or lost sighting.
- [x] Run five consecutive games from the installed companion. All five score estimates matched ZZZ. The median was 3,431,100 and the new best was 6,763,100.
- [ ] Sustain a run through multiple yellow encounters and verify repeatable high-value clashes.
- [ ] Verify at least four scores of 30 million or more in five consecutive games on one version. The first five games on this build reached the threshold zero times.

## Local v2.13.4 Snake Duel

- [x] Test early direction changes against yellow head and neck positions. The next reading confirmed all seven in one observed round.
- [x] Check extended rim turns only on early, visible pivots at normal speed. Keep the original timing for Item Collection.
- [x] Compare installed High Score estimates with ZZZ. Both matched at 466,800 and 38,000.
- [ ] Verify at least four scores of 30 million or more in five consecutive games on one version.

## Local v2.13.3 Snake Duel

- [x] Check yellow travel time, obstructed lanes and short-player routes through rival crossings.
- [x] Test wall pickups in all four directions, a star obscured by points and a five-tile passage with no exit.
- [x] Test ambiguous yellow pixels beside a bean and paths that become unsafe during a pickup.
- [x] Compare ZZZ and the installed High Score build on Thor. Both rounds matched at 439,000 and 2,130,600.
- [ ] Verify at least four scores of 30 million or more in five consecutive games on one version.

## Local v2.13.2 Snake Duel

- [x] Stage for yellow, track changes of direction and check the outer lane before a wall turn.
- [x] Test the acceleration and braking logic with clear lanes, blocked lanes, missed inputs and changed speed.
- [x] Test the predicted tail opening, a competing red snake, and safe exits after the star fades.
- [x] Compare High Score with ZZZ results on the installed build. The first two results matched at 1,248,000 and 530,000.
- [ ] Verify at least four scores of 30 million or more in five consecutive games on one version.

## Local v2.13.1 Snake Duel

- [x] Verify solo pause and results entry, a complete five-round item session, and Stop in v2.13.0.
- [x] Add deterministic tests for closing lanes, head-on encounters, moving rivals, missed inputs and covered eyes.
- [x] Reject score samples from other accounts, incomplete rounds and repeat status messages.
- [x] Verify the improved High Score planner and current decision strip in the installed APK.
- [x] Check the two-round median, low score and 30M count against the ZZZ results on both screens.
- [ ] Verify repeatable 30 million scores on Thor.
- [ ] Verify a full ten-round item session.

## Local v2.12.5 YouTube Focus

- [x] Reuse the visible game task after four seconds of idle time, including after later YouTube interactions.
- [x] Verify idle timing, active touches, keyboard state and task changes with local checks.
- [x] Verify the installation, retained game process and return of input focus on Thor.
- [x] Check that returning to the companion stops the helper and resumes HUD observation.
- [ ] Check the keyboard and the lower-screen focus lock during a live session.
- [ ] Compare long gameplay sessions with active video playback against the earlier low-memory exits.

## Local v2.12.4 Second Screen and Memory

- [x] Confirm Android reported low-memory exits and identify the game launch request in the old switcher.
- [x] Isolate the YouTube shortcut, release picker icons and pause the hidden interface.
- [x] Reuse live capture buffers and test HUD detection, controller behavior and lifecycle changes.
- [x] Verify memory record rotation, privacy limits, handoff samples and resumed detection.
- [x] Verify two YouTube handoffs on Thor with the same game task, visible YouTube and input focus on display 0.
- [ ] Compare long sessions under sustained gameplay and video load with the prior low-memory exit history.

## Local v2.12.3 Post-Battle Rewards

- [x] Reproduce the two-button reward interrupting the return from farming.
- [x] Verify the new reader against all three captures, a Coffee receipt and a handbook screen.
- [x] Check installed checksum, observer, game display, companion display and completed routine after reopening.
- [ ] Observe the next live two-button receipt after a full run.

## Local v2.12.2 Handbook Battery

- [x] Reproduce the clipped final digit on the stopped handbook and replay the same capture on Thor with the corrected reader.
- [x] Check shifted positions, different digit counts, conflicting amounts, invalid capacities and nearby balances.
- [x] Verify the installed APK checksum and lower-screen launch.
- [x] Verify four live patrols, regular Battery accounting, return to the city and final rewards. The two-button event receipt required one manual confirmation on v2.12.2.

## Local v2.12.1 Coffee Receipt

- [x] Reproduce the stopped receipt using the previous Android reader.
- [x] Verify both captured 80 Battery Charge receipts and reject an unrelated reward on Thor.
- [x] Test unreadable amounts, mismatched amounts, backup items, stale frames, delayed city return and bounded retries.
- [x] Verify the installed version, single controller confirmation, handbook credit, Daily Draw, Video Store and all four reward tiers.

## Local v2.12.0 Hollow Zero Rest Area

- [x] Check the Eous HUD against two real captures, combat frames, a brief occlusion and a simulated return to battle.
- [x] Check 65 agents across the three smaller portrait slots with and without the account overlay.
- [x] Install and verify the rest area UI with Eous, Eldreda, Robin, Claret and the linked bounty progress on Thor.
- [ ] Observe additional rest layouts and a live transition back to combat.

## Local v2.11.6 Matching Combat Portraits

- [x] Check all three portrait frames for identical outlines, sizes and alignment with Lindverne in the center and in reserve.
- [x] Verify the installed update and the live Robin, Lindverne and Claret cards on Thor.

## Local v2.11.5 Combat Card Framing

- [x] Check all three form names in both positions, including an account label of Sunbringer.
- [x] Verify the combat card widths and centering with the automation progress bar visible.
- [x] Verify the signed update on Thor, including Lindverne centered between Robin and Claret.

## Local v2.11.4 Sunbringer Combat Portraits

- [x] Reproduce Lindverne's missing name and portrait on field and in reserve. Replay both HUD sizes with Robin and Claret.
- [x] Check the active card, reserve card and a form change with no switch. Confirm that a single misread cannot replace a confirmed form.
- [x] Install and reopen on the lower display. Verify Lindverne in reserve and on field during the same live ZZZ encounter.
- [ ] Verify a live transformation and check Dracaene in reserve if a visible reserve portrait becomes available.

## Local v2.11.3 Angels Preset Selection

- [x] Reproduce the incorrect Angels title and missing Sunna label with the Android reader.
- [x] Simulate all 20 locations, jumps, stalled movement, delayed frames and ambiguous scrollbars.
- [x] Replay the real neighboring cards, highlighted Angels and the deployed squad screen. Check direction, card application, all three labels and Battery cost.
- [x] Verify the v2.11.3 install and reopen the connected companion on the lower screen.
- [ ] Verify the route with live controller input in a user-started run.

## Local v2.11.2 Drive Disc Stage Verification

- [x] Confirm the requested disc pair and wrong active stage on Thor.
- [x] Replay the captured screen through Android OCR and verify the decision to move left without deploying.
- [x] Verify the installed package and Connected state on display 4.
- [ ] Verify Handbook navigation, horizontal correction and the final active heading during a live farming run.

## Local v2.11.1 Live Combat Portraits

- [x] Check that the exact Angels preset takes priority when a switch is necessary.
- [x] Replay 65 standard HUD portraits and 33 alternate forms in all three positions. Check partial teams, account cache overlays, corrections, occlusion and stale matches.
- [x] Verify the installed package, new observer, Connected state and both screen locations on Thor.
- [ ] Check solo guests, unusual transformations and rapid swaps in live play.

## Local v2.11.0 Angels Of Delusion Farming

- [x] Exercise all six orders, both bumper directions and the independent weekly boss requirement.
- [x] Check two-frame confirmation, stale inputs, chain selection, missed swaps, unexpected assists and incomplete portraits offline.
- [x] Review the farming plan, live controller feedback and both new stage covers at the Thor screen size.
- [ ] Verify the saved Angels preset and deployment labels in ZZZ on Thor.
- [ ] Confirm EX detection, assist timing, charged attacks, results and return to the city in a live farming run.

## Local v2.10.4 Drive Disc Stat Highlights

- [x] Compare the game and companion screens for a matching slot with different substat rolls.
- [x] Test agent-specific priorities, flat and percentage stats, rarity-specific rolls and invalid values.
- [x] Check all six rows, long owner names, conflicts and independently colored bonuses at the Thor viewport.
- [x] Verify the signed APK and its packaged assets against the local build.
- [x] Verify the installed version and APK checksum on Thor after the in-place update.
- [ ] Confirm stat colors on Thor after installation.

## Local v2.10.3 Disc Borrowing And Missing Builds

- [x] Compare the three protection settings on the previous Thor installation and restore its original selection.
- [x] Check blocked sets, alternative layouts, borrowing warnings, missing stat explanations and tracked conflicts in the offline build.
- [x] Verify account-specific restoration, oversized state handling, Quick retry limits and cached result eligibility.
- [x] Verify the installed APK version on Thor through Android Package Manager.
- [ ] Check the new borrowing and missing slot screens in the installed app.

## Local v2.10.2 Agent Profiles And Disc Protection

- [x] Check the six-column grid, all 62 profile icons and matching profile art on the agent page and in the optimizer.
- [x] Test agent-specific protection, migration, stale ownership, reordered scans, identical copies and interrupted searches.
- [x] Verify that the gear protection controls and reserved count fit the lower-screen viewport.

## Local v2.10.1 Agent Portraits And Compiler Import

- [x] Check the slanted portraits, labels and badges in the roster and both optimizer pickers.
- [x] Test repeated reads of the same ZOD file, separate reader positions, expiry and replacement.
- [x] Import a saved inventory on Thor and verify total and eligible counts. Reopen Teams and confirm the bag persists.

## Local v2.10.0 Team Builds And Gear Checks

- [x] Verify the compact agent list, optimizer picker and teammate selection at the lower-screen viewport.
- [x] Validate synthetic Compiler ZOD through the live importer and check its S-rank +15 rules.
- [x] Open Compiler on the lower display, verify the confirmation and cancel without sharing the real inventory.
- [x] Sync an owned agent on Thor. Exercise matching, mismatched rolls, timeouts, repeated checks and account changes using synthetic builds.
- [ ] Verify a complete equipment swap after the player chooses and equips a new build.

## Local v2.9.1 Suggested Optimizer Goals

- [x] Test three distinct, scored targets for all 62 supported agents using synthetic data.
- [x] Exercise all four goal tabs and reject overflowing option buttons at the Thor viewport.
- [x] Verify that a saved Ultimate selection stays separate from Claret's recommended Enhanced Basic goal.

## Local v2.9.0 Disc Optimizer

- [x] Bundle the open-source Zenless Optimizer calculator, license, original adapter and reproducible build instructions.
- [x] Exercise the packaged calculator in an offline browser with synthetic gear.
- [x] Compare fixed layouts against small exhaustive searches. Verify known gear protection, duplicate copies and cancellation.
- [x] Verify Quick and Full searches, the six-slot results view and current gear comparison on Thor.
- [x] Reopen the latest matching results after restarting the signed companion.
- [ ] Validate additional individual hit estimates against combat recordings.

## Local v2.8.0 Drive Disc Scanner

- [x] Isolate the on-demand scan from daily and weekly tasks and prevent concurrent runs.
- [x] Match selected card positions, substat numbers and upgrade counts against local screen samples.
- [x] Verify ZOOD v1 import, export and duplicate detection using synthetic data in an isolated optimizer database.
- [x] Check compact progress, review, interrupted scans and export guidance at Thor viewport size.
- [x] Verify a signed live scan, manual stop with saved inventory intact and Downloads export on Thor.
- [ ] Validate live lower-rank equipment and additional client languages.

## Local v2.7.11 Automatic Controller Layout

- [x] Diagnose December 7 early-session failures: Touch layout active, zero routine inputs/spending.
- [x] Verify five fixed Touch setup targets and exact Options/Input/UI Layout captions.
- [x] Live isolated Touch → Controller → city test passed in 43.5 seconds without errands or resources.
- [x] Live already-enabled Controller city test passed with inputAt=0 and no inputs.
- [x] 807 native checks and 96 UI checks, publication audit and whitespace checks passed.
- [x] Verify original signing certificate, install v2.7.11/code35 over USB and restore companion on display 4.
- [ ] Validate the next full daily routine from Touch mode.

## Local v2.7.10 Alternate-Arena Combat

- [x] Read v2.7.9 logs: required squad selected correctly; swap-confirmation timeout followed repeated Unknown background frames with a visible controller HUD.
- [x] Apply the existing weekly HUD fast path and verified-squad dispatch to daily combat.
- [x] Resume the existing disc encounter with production code; verify S-rank 1/1 results, no repeat and no reserves.
- [x] Verify 784 native checks, 96 UI checks, publication audit, signed certificate and USB installation of v2.7.10/code34.
- [ ] Validate a fresh uninterrupted route through deployment, farming and final claims with this version.

## Local v2.7.9 Farming Squad Verification

- [x] Confirm v2.7.8 extracted 17 Backup Charge and reached the selected disc battle.
- [x] Inspect the paused encounter: live portrait reader identifies Ellen/Lycaon/Soukaku; requested combat team is Koleda/Rina/Claret.
- [x] Add shared preset selection before every farming deployment and recheck Battery cost afterward.
- [x] Preserve exact squad gating and separate daily/weekly history.
- [x] Install signed v2.7.9/code33 over USB and reopen the companion on display 4.
- [ ] Validate alternate-stage preset correction and battle end to end in a new live run.

## Local v2.7.8 Final Battery Top-Up

- [x] Read current Thor logs over wired ADB: six successful disc battles, 41 Battery left, zero reserves used, stopped at game-menu recognition.
- [x] Reproduce all three clipped captions and verify complete replacements in three read-only live samples.
- [x] Correct caption regions without loosening menu or spending guards.
- [x] Add observed-caption and 41/42-to-60 reserve arithmetic regressions.
- [x] Verify signed candidate's full menu reader on Thor in six read-only live frames and install v2.7.8/code32 over USB.
- [ ] Verify the next extraction, final farming battle and closing reward claims end to end.

## source backup and publication

- [x] Export current ZZZ code/assets without account snapshots, private captures or keys.
- [x] Match the Underworld repository's README/gallery/docs/credits structure.
- [x] Add issue/PR forms, compatibility labels and read-only CI.
- [x] Make public builds portable and unsigned by default.
- [x] Add synthetic public UI fixtures and reproducible host checks.
- [x] Include optional Paired Home source, setup and privacy notes.
- [x] Package source-linked APK/ZIP/compatibility/manifest/checksum release assets.

## implemented development behavior

- [x] Title-case labels, original game typography/art and compact lower-screen layouts.
- [x] Passive controller feedback and centered ABXY vector outlines.
- [x] Three-agent display with the repeatedly confirmed on-field member centered.
- [x] Preserve the companion task on Home and support paired resume repair.
- [x] Keep stale/missing account sections explicit and respect service backoff.
- [x] Remove the unverified exact enemy counter.

## local daily routine development

- [x] Select errands, farming target and Backup Charge policy before starting.
- [x] Show current task, elapsed time, estimated time remaining and local trigger history.
- [x] Model the 4 AM Asia reset independently of Battery farming; test the 3 AM / 5 AM case.
- [x] Send real controller events and verify manual override on Thor.
- [x] Verify 80-Battery coffee and read charge overflow above 240 in game.
- [x] Verify automated Dennies reward/cost guards and controller deployment into combat.
- [x] Restore Thor USB access.
- [x] Verify successful controller battle completion and local Battery accounting.
- [x] Verify native battle repeat without a HoYoLAB/results Battery refresh.
- [x] Verify final exit through menu-to-city fade in an end-to-end Expert run.
- [ ] Complete an unattended full route and measure its actual duration.
- [x] Validate exact controller-based Backup Charge extraction and deployment into the funded battle.
- [x] Verify funded battle result handling and local Battery accounting.
- [x] Validate the selected-row scan across 15 Disc and 16 Expert stages.
- [ ] Validate every supported farming category.
- [ ] Validate alternate daily draw locations and loading/reconnection variations.
- [x] Publish v2.6.1 source and development-preview artifacts after confirmation.

## local 2.6 improvements

- [x] Remove Clear Alerts, optional Mail claims and their native command route in 2.6.1.

- [x] Swap Bangboo and Weekly Tasks on Today.
- [x] Add detailed main-screen progress while keeping Today visible; remove fullscreen progress.
- [x] Keep combat agent names visible with a dedicated two-line label area during automation.
- [x] Replace scrolling daily dialogs with a two-step planner and paged target/stage lists.
- [x] Show Disc set pairs with local artwork; explain Update Stage List before starting.
- [x] Use Done / Closed / Idle and explicit collection/attention states.
- [x] Surface Drive Disc stages and the exact one-time final-run top-up rule.
- [x] Require reward evidence for full daily completion and check claims after farming.
- [x] Verify a Disc top-up, low-Battery results exit and post-farm reward check on Thor.

## local 2.6.2 Temple fix

- [x] Reproduce the fresh-reset unclaimed Temple panel and missed controller shortcut.
- [x] Add fixed claim/receipt recognition and exact-account retry guards.
- [x] Verify live receipt recovery and current-reset completion on Thor.
- [x] Install and verify the signed local 2.6.2 patch.

## local 2.6.3 Video Store fix

- [x] Preserve and diagnose the untouched opening-congratulations screen.
- [x] Add message/ending/button confirmation checks and guarded retry recovery.
- [x] Require the Store errand 1/1 before persisting completion.
- [x] Verify live recovery, final reward checks and the installed signed patch.

## local 2.6.4 Temple tab fix

- [x] Reproduce Business Log Total Obtained being misclassified as a receipt.
- [x] Verify RB changes to Auto-Manage and X starts management on Thor.
- [x] Classify five captured Temple states, including idle management at the full currency cap.
- [x] Require actual running management instead of period-cap-only completion.
- [x] Verify automatic RB navigation from Business Log and actual running-state checkpoint.
- [ ] Verify the final signed build and updated Handbook chord on Thor; testing stopped at user request.
- [x] Publish the latest signed v2.6.4 preview and source after explicit user instruction.

## remaining validation and known limits

- [ ] Validate a clean installation, first account connection and UID selection on a second Thor/account.
- [ ] Verify portrait matching across the available roster, costumes, animations and arbitrary team changes in live play.
- [ ] Validate actual paired Quit on-device without risking an active user's session; automated lifecycle/task-policy checks cover the guard logic only.
- [ ] Recheck Signals authentication/history against a fresh account and verification challenge.
- [ ] Extend the portrait bank when reliable public assets are available; unavailable identities remain unknown.
- [ ] Verify other firmware versions, display arrangements and long suspend/resume sessions.

These unchecked items are not implied complete by a passing build or a synthetic screenshot. Runtime development tasks are tracked in [GitHub Issues](https://github.com/gbppimentel-dev/new-eridu-companion/issues).

- [Roster recognition and portrait coverage — #1](https://github.com/gbppimentel-dev/new-eridu-companion/issues/1)
- [Clean onboarding and Signals recovery — #2](https://github.com/gbppimentel-dev/new-eridu-companion/issues/2)
- [Paired Quit and suspend — #3](https://github.com/gbppimentel-dev/new-eridu-companion/issues/3)
- [Firmware and display compatibility — #4](https://github.com/gbppimentel-dev/new-eridu-companion/issues/4)

## Local v2.6.5 team rotation

- [x] Wait for the existing daily run to finish before inspecting Thor.
- [x] Read the saved Koleda → Rina → Claret preset and Claret’s relevant skills; restore the city without squad edits.
- [x] Replace generic combat inputs with observed agent-specific actions, ready-skill checks and Claret chain preference.
- [x] Add bounded long holds with interruption/release coverage.
- [ ] Validate live readiness, chain overlays and rotation timing when the user is ready for combat testing.
- [ ] Install/publish the new candidate only when requested; Thor is in use for other projects.

## Local v2.6.6 routine regressions

- [x] Reproduce Temple destination handoff waiting despite a recognised Auto-Manage tab.
- [x] Remove the separate sparse-text requirement for arrival and revenue detection.
- [x] Reproduce the split Cloud Crest receipt and verify separate Cloud / Crest label readings.
- [x] Complete the live Temple receipt → restart → final rewards retry.
- [x] Recognise the captured Store opening confirmation without relying on sparse full-page OCR.
- [x] Implement bounded known-Store confirmation retries and require disappearance before verification.
- [x] Reproduce combat idling after a long load despite correct fresh portrait matches; exclude loading from its inactivity watchdog.
- [x] Clear three consecutive disc battles with the final candidate, finish its reward check, and install signed v2.6.6 on Thor.
- [ ] Observe a fresh-day Video Store opening from start to finish with the revised reader.


## Weekly Routine — v2.7.0 Local

- [x] Add compact Do Weeklies plan, claims-only mode and boss selection.
- [x] Reuse controller feedback, Stop, elapsed time, ETA and reserved progress layout.
- [x] Add account-scoped weekly history and Monday 4 AM Asia reset.
- [x] Read free Notorious Hunt quota; reject paid/resource-cost deployment and confirm quota decrement before repeats.
- [x] Implement Ridu Weekly task/milestone and Hunt Weekly Challenge claims before and after bosses.
- [x] Verify saved screenshot readers and host/UI regressions; build locally.
- [x] Validate actual weekly claim receipts, nine-tile navigation and active milestone Claim controls.
- [x] Validate 11-boss discovery, required-squad deployment, completed results and quota read-back on Butcher.
- [x] Clear all three free Butcher rewards across testing, including two consecutive unattended clears after the staging fix.
- [x] Verify automatic exhausted-details recovery and Hunt Claim All receipt dismissal.
- [ ] Observe one uninterrupted three-clear route and final claims with the final signed candidate after the next weekly reset.
- [ ] Validate encounter-specific prompts, including Resonia where applicable. Unknown screens require takeover.
- [x] Install for explicitly authorized testing; first free Butcher clear verified.
- [x] Verify the zero-quota run skips deployment, claims Hunt rewards and completes both closing claim checks in the city.
- [x] Install the final signed candidate after the live route checks.
- [ ] Publish only after user confirmation.

## Local v2.7.1 Handbook And Coffee Recovery

- [x] Reproduce Tactics being recognized as city instead of Handbook.
- [x] Confirm fixed header captions on Primer, Tactics and Training; route to Errands by the shortest verified tab path.
- [x] Complete the coffee-skipped retry through Daily Draw, fresh Store opening, Temple and final rewards on Thor.
- [x] Add bounded controller confirmation and same-account recovery for an already-earned 80-Battery receipt, including a coffee-skipped retry.
- [x] Pass 519 native checks and 83 UI checks.
- [ ] Retest the actual fresh 80-Battery receipt after the next daily reset.
- [ ] Publish v2.7.1 after user confirmation.

## Local v2.7.2 Farming Repeat Recovery

- [x] Preserve the earned first clear after an unaccepted repeat input.
- [x] Add bounded repeat attempts, fresh completed-result/cost checks and transition verification.
- [x] Isolate result balance numerals from the Battery icon and verify the 199/60 reading.
- [x] Verify two automatic repeats, one exact 39-Backup refill, final funded clear and closing reward check on Thor.
- [x] Finish the requested five Disc clears across recovery: 300 Battery, 39 Backup, 2 newly regenerated Battery remaining.
- [ ] Publish v2.7.2 after user confirmation.

## Local v2.7.3 Battery And Combat Recovery

- [x] Review retained run state without controlling Thor; identify the latest Backup menu timeout.
- [x] Add independent fixed-caption menu proof, bounded city-only retries and confirmed receipt dismissal.
- [x] Verify coffee completion against its in-game errand after receipt dismissal.
- [x] Add a visual-progress watchdog independent of attack inputs, bounded controller recovery and pause on failure.
- [x] Add bounded allowlisted diagnostic history across retries.
- [x] Pass 670 native checks, 83 UI checks, source privacy audit and signed APK verification.
- [x] Install signed v2.7.3 and confirm code 27 on Thor without launching apps or running gameplay.
- [ ] Verify the fresh coffee receipt and Backup recovery after reset.
- [ ] Verify live wall/no-target recovery; archived captures and host tests do not establish live success.
- [ ] Publish after user confirmation.

## Local v2.7.4 Deliberate Controller Stop

- [x] Replace stop-on-any-input with a deliberate one-second L3 + R3 hold for every routine.
- [x] Preserve immediate on-screen Stop, foreground/session guards and held-input release.
- [x] Test sustained accidental triggers/sticks/buttons, short simultaneous clicks, genuine holds, injected inputs and disarming.
- [x] Pass 707 native checks and 83 UI checks.
- [x] Sign and install v2.7.4 on Thor without launching apps or running gameplay tests.
- [ ] Verify the controller gesture on Thor during the next authorized gameplay test.
- [ ] Publish after user confirmation.

## Local v2.7.5 Depleted Target Cue

- [x] Inspect the exact stopped screen and retained run diagnostics.
- [x] Confirm an active enemy has a faint gold rail with no recognizable green health fill.
- [x] Add thin stagger-rail fallback with contrast, size and screen-region checks; preserve squad, HUD and stop guards.
- [x] Add depleted-bar and no-target regressions; pass 752 native checks and 83 UI checks.
- [x] Resume the existing paused encounter with the revised production reader/rotation and verify S-rank 1/1 results.
- [x] Leave the earned result without starting a repeat or extracting Backup Charge.
- [x] Sign and install v2.7.5, then restart the companion on the lower screen.
- [ ] Verify the next complete daily/farming route across resets and other enemy-bar states.
- [ ] Publish after user confirmation.

## Local v2.7.6 Backup Menu Recognition

- [x] Confirm the three-clear run stopped before Backup extraction with 25 Battery; no Backup was used.
- [x] Reproduce the old Options crop reading Mail, plus short OCR fragments beside Storage and Agents.
- [x] Correct the footer crops and bounded caption matching; pass 761 native checks and 83 UI checks.
- [x] Verify six consecutive production-reader menu recognitions on Thor without conversion.
- [x] Sign and install v2.7.6 without running farming or converting reserves.
- [ ] Verify the full top-up and funded last battle with this candidate.
- [ ] Publish after user confirmation.

## Local v2.7.7 Remove Temple Automation

- [x] Delete Temple travel, management/claim actions and retry entry points from daily automation.
- [x] Remove the plan checkbox and prevent legacy saved plans from restoring it.
- [x] Remove Temple from completion requirements and dynamic ETA/progress counts.
- [x] Preserve coffee, draw, Video Store and reward checkpoints.
- [x] Replace the Bangboo homepage and combat mini card with the user-selected Expiring Events card.
- [x] Show nearest active event, deadline, supplied remaining Polychromes and explicit unknown/error states.
- [x] Keep Calendar navigation and both six-card arrangements compact.
- [x] Pass 763 native checks, 96 UI checks and 19 synthetic browser layout views.
- [x] Install signed v2.7.7 over Mac hotspot wireless ADB after user request.
- [ ] Publish after user confirmation.

- [x] v2.7.12: Recognize both Video Store confirmation layouts; saved-screen replay, 822 native and 96 UI checks passed; installed on Thor.
- [x] v2.7.12: Verify resumed Store completion, reward claims and handoff to Battery Farming (320 Battery read).
- [ ] v2.7.12: Observe battle and final city return; USB disconnected after farming handoff.

- [x] v2.7.13: Replace coffee errand travel with the Failume Heights coffee shortcut; prevent city re-entry loops and bound dialogue advances.
- [x] v2.7.13: Add Special-name, payment and dialogue regression checks.
- [ ] v2.7.13: Verify production route, coffee completion recovery and signed build on Thor; wireless ADB disconnected during testing.
- [ ] v2.7.13: Verify a fresh coffee purchase after the daily limit resets.

- [x] v2.7.14: Add a compact Second Screen switcher with YouTube, searchable installed apps and Leave Companion.
- [x] v2.7.14: Fix root Back/swipe-back to leave the companion while retaining its task.
- [x] v2.7.14: Pass 862 native and 105 UI checks and 538×468/468×468 layout checks.
- [x] v2.7.14: Installed via wireless ADB; verified YouTube and Settings handoff, app search/icons, explicit Leave, root swipe-back and companion resume with the same ZZZ task retained on the main display.
