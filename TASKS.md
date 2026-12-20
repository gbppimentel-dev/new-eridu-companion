# tasks & validation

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
