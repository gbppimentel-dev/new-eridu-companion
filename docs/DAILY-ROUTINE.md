# Daily Routine — Local Development

Local v2.7.11 checks the UI layout before the routine's existing start gate. A verified Controller city needs no input. Touch mode uses five fixed, caption-verified setup targets to open the menu, Options, Input, UI Layout and Controller; verified controller Back then returns to the city. This runs only after a user routine request and linked-account verification. Opening the companion alone changes no setting. A live isolated test completed Touch → Controller → city in about 44 seconds, without errands or resource spending. Unknown screens, account changes and Stop remain guarded.

Local v2.7.10 applies the controller-HUD fast path and verified-squad combat dispatch to farming, matching the behavior already used for weekly bosses. The alternate arena repeatedly classified as Unknown despite a confirmed squad and visible controller HUD, so menu OCR delayed portrait observations and the rotation stopped at its swap-confirmation deadline. Combat no longer depends on background similarity while those HUD checks pass. All portrait age, repeated-confirmation, swap, target and progress safeguards remain active. Private bounded diagnostics now record public active-agent IDs and frame age, without raw OCR or account identifiers.

Local v2.7.9 verifies Koleda → Rina → Claret before every farming deployment, including newly selected Drive Disc stages. A different stage had restored Ellen/Lycaon/Soukaku; the combat reader correctly identified them, but the old farming path did not check that squad until combat. Farming now uses the same existing-preset selection and exact deployment-label checks as weekly bosses, then rechecks the Battery cost. It never runs the Claret rotation with another squad. Daily preset preferences remain in daily history; weekly history is separate. The already-started encounter remains paused for manual handling; the new predeployment path requires a subsequent live run.

Local v2.7.8 fixes the final reserve top-up gate after a six-run disc-farming session. Logs confirmed 360 Battery spent and a remaining 41, followed by `Game Menu Was Not Confirmed` with no reserve extraction. The actual footer crops read clipped fragments instead of complete Options, Storage and Agents labels. All three regions now isolate complete captions; live read-only checks reproduce the old failure and verify the corrected reads. The one-time filler, exact amount checks and forbidden-currency guards remain unchanged. At 42 Battery, a 60-Battery stage needs 18 Backup Charge; natural regeneration during menu travel or combat may still leave a small remainder. This is distinct from leaving an unfinished 42-Battery balance. The next complete extraction/final-battle run remains a live-test item.

As of local v2.7.7, Suibian Temple is retired from automation at the user’s request. The runner no longer travels there, manages the store, claims its revenue or resumes Temple receipts. Old plan switches and Temple completion records are ignored. The current errands are Coffee, Daily Draw and Video Store, with daily reward checks retained before and after farming. Temple-specific sections below describe historical validation, not the current route. Passive account details remain available. The homepage and combat mini card now show Expiring Events in place of Bangboo, using the existing event snapshot; tapping it opens Calendar. Unknown dates or reward totals are never treated as zero rewards.

Local v2.7.6 corrects the Backup menu’s controller footer crops. On the December 1 failure the old Options crop read Mail, and neighboring labels/icons polluted Storage and Agents. The revised reader still requires all three exact caption words, allowing only a bounded one- or two-character OCR fragment beside each. This addresses recognition before conversion; it does not relax Backup quantities or authorize extra top-ups.

Local v2.7.5 recognizes a thin, contrast-bounded gold stagger rail when an enemy’s remaining health fill is no longer visibly green. The December 1 paused encounter reproduced that case. With the revised production reader/rotation, the existing battle resumed and reached verified S-rank 1/1 results; no repeat or Backup extraction was started. The independent progress watchdog and deliberate Stop gesture remain active. This targeted recovery does not verify every enemy-bar appearance or the next full daily route.

Local v2.7.3 adds bounded Battery receipt/menu recovery and a visual combat-progress watchdog. Camera searches and short reposition pulses use controller axes only with a fresh combat HUD and the expected squad. Attack inputs never reset target-progress time. If four recovery actions cannot restore progress, the runner requests a combat pause and reports Attention. Health-bar cues are heuristic: they do not provide exact target telemetry or enemy counts.

The runner keeps two bounded app-private diagnostic files (128 KiB each), recording task transitions, receipt/menu flags, target cues and recovery actions. Raw OCR, images and credentials are excluded. These records survive a retry so the previous failure can be reviewed. Fresh coffee/Backup recovery and live combat recovery require tomorrow’s user test; installation alone does not validate those paths.

Local v2.7.2 verifies the completed result, current batch cost and local Battery budget before repeating. An unaccepted repeat receives at most three controller attempts, five seconds apart, while the same verified result remains visible. The next rotation starts only after loading or combat. The user-requested Swiftspine and Splitclaw run earned five clears across recovery, spending 300 Battery with one exact 39-Backup fill, followed by the final reward check. Two Battery regenerated during the run. See [local validation](validation-v2.7.2-local.json).

Local v2.7.1 fixes a reproduced Handbook failure: Tactics was misclassified as city after the left-only search wrapped from Primer. Fixed header captions now confirm the Handbook, and the runner takes the shortest verified route to Errands. A coffee-skipped retry completed Daily Draw, fresh Store opening, Temple and final rewards in 5m54s without Battery or reserve use. Coffee receipt recovery now uses bounded controller Confirm inputs for a verified 80-Battery reward, even when coffee is skipped; that fresh receipt still needs the next reset for live revalidation. See [local validation](validation-v2.7.1-local.json).

This is a development preview. The complete unattended route is not yet validated.

Local v2.6.6 fixes service handoffs, split Cloud Crest receipts and the combat inactivity timer. Loading is excluded from HUD-confirmation time. Targeted live testing completed Temple claim/restart and a three-battle disc-farming run through the final reward check; the fresh-day Store opening remains unverified. See [v2.6.6 validation](validation-v2.6.6-local.json).

v2.7.0 includes the [Koleda / Rina / Claret combat rotation](COMBAT-ROTATION.md) introduced in v2.6.5. Targeted v2.6.6 testing cleared three consecutive Disc battles, and weekly testing cleared the three free Butcher rewards across runs. Every farming target and chain overlay remain unverified.

The plan selects errands, farming target and whether to use Backup Battery Charge once to complete the final batch. Daily errands use the Asia reset at 04:00 UTC+08; failed or stopped runs remain retryable. Available daily engagement rewards are banked before errands, again before farming, and after farming. Farm Only checks rewards before and after combat too. Errand-cycle completion is saved as soon as all four errands and the reward checkpoint are verified, so a later farming interruption cannot undo it. Task checkpoints are saved immediately from in-game progress or a verified service result. Max Engagement alone never marks a task complete. Old day-complete records without task evidence cannot lock out unfinished errands.

Farming is available independently of that reset and reads the current game balance, including overflow above 240. Starting at 03:00 and again at 05:00 does not assume the Battery has refilled.

HoYoLAB notes never gate the routine. Starting Battery is read in game, confirmed battle costs are subtracted locally for repeats, and the game balance is re-read after exiting results. Menu inputs settle for one second and transitions must match twice. Returns wait through unrecognized fade frames without sending speculative inputs, and handbook closing verifies its sidebar level. The observed server-timeout dialog is handled only after its Reconnect and Log In Again button labels are verified; recovery is bounded to three Reconnect attempts.

The app shows the current task, verified task/battle progress, elapsed time, an estimated remaining duration, last trigger and daily availability. ETA is an estimate; loading and reconnecting can extend it. The detailed run deck reserves space above Today; the cards compress to remain visible. Errands and Farming use non-scrolling steps. Targets and stages use five-row paged lists. Disc rows show the paired set artwork and names. There is no fullscreen automation popup. No complete-route duration has been measured yet. The former 10–20 minute estimate was provisional; actual run ETA remains visible in the main panel. Verified material battles have taken about 70–102 seconds including loading and result verification; route length and final charge adjustments add time.

Inputs use the actual discovered Thor controller node and focus the existing ZZZ task on display 0. Touch is used only for the verified UI-layout setup when Controller is disabled; errands and combat remain controller-only. Stop is available in the companion; holding physical L3 + R3 together for one second also stops the run. Ordinary button presses, trigger bumps and stick movement no longer cancel it. Physical events still reach the game; the runner continues to verify screens before acting. All held routine buttons are released on exit. No routine starts automatically on boot.

Resources: current Battery, the 80-Battery coffee and an optional final top-off from Backup Battery Charge. No Polychrome refresh, Ether Battery conversion or Auto Combat ticket action is allowed. A zero balance never starts a full reserve-funded extra batch. Expert targets request 40 Battery; if the saved Burnout setting doubles it to 80, the runner verifies the exit-Burnout confirmation and re-checks 40 before deployment.

## Evidence

- Linked-account checks, controller routing, handbook entry, coffee warp and 80 Battery reward verified on Thor.
- Manual controller override verified to stop an active run.
- Thor-sized browser checks cover the non-scrolling plan, target lists, 31-stage pagination, unclipped combat names, run deck and all six visible Today cards. Physical-device verification of 2.6 is recorded separately.
- Current errands are read by focused card: Coffee 1/1 and Draw 0/1 are distinct from the 400 engagement cap. Completed steps persist across retries.
- Fresh-reset coffee (+80 Battery), Mr. Roar surprise-box draw and Ninne Video Store opening completed automatically. The store selects a Happy promoter, Recommended Tapes and the Open shortcut, then acknowledges the final confirmation.
- Automated Dennies route verified the 125000 reward and 100 Battery cost, deployed, completed a battle through real controller input and counted the cost locally. The first measured completed battle took about 102 seconds; complete-route duration still needs measurement.
- Coffee, Daily Draw, Video Store and Temple checkpoints all survived retries and were skipped without a HoYoLAB refresh. Temple travel handles remembered map positions and reads the active tile border separately from artwork.
- Daily reset boundaries, 03:00/05:00 eligibility, reserve arithmetic, account isolation and UI progress regressions checked locally.
- Exact Backup Charge extraction verified on Thor using two quantity-reading modes and repeated agreement before confirmation. The in-game balance is re-read after conversion; natural regeneration during slow steps is allowed within its elapsed-time bound.
- Two consecutive Dennies battles completed through native X repeat without waiting for a HoYoLAB or results-screen Battery refresh.
- A 60-Battery Drive Disc battle completed and was counted correctly. Its distinct post-battle setup return is now recognized separately from Combat Simulation. Static Buffed Attributes, Reward Details and View Rewards labels identify that return even when low Battery disables Next; this check does not wait for Battery regeneration.
- A 40-Battery Expert run completed end to end, including native Burnout-off verification, battle completion, cost accounting and the category-to-city exit. It took 6m13s with the tested saved squad and target.
- The selected-row stage scan completed with 15 Drive Disc and 16 Expert entries, without duplicated artwork suffixes. Names are recognized from game text and can retain OCR spelling errors.
- A 100-Battery Agent XP run completed end to end, including recovery from the observed server-timeout dialog, selected-preset popup, Investigator Log reward verification, battle accounting and city return. It took 3m02s with the tested saved squad.
- The 2.6 Disc repeat completed end to end in 5m23s: exact 57 Backup Charge filler from 3 to 60, one 60-Battery battle, low-Battery results exit and final daily reward check. One naturally regenerated Battery remained. This is a measured Farm Only run, not a complete errand-route estimate.
- Full daily route, alternative draw variants and every farming target remain under live validation. Unrecognized screens stop the routine rather than guessing.

The v2.6.4 source and development-preview artifacts are published with user authorization. Targeted test results do not certify the remaining full-route and compatibility tasks.

## Video Store Confirmation — Local 2.6.3

The opening-congratulations popup requires its complete message, final line and Confirm button label to agree. The runner confirms through A, returns to the city and reads the focused Store errand card. It records completion only for 1/1, including when an already-open service message was observed. Requesting Open or reaching the city alone does not complete the checkpoint.

A retry can settle this specific popup when Store is selected, Farm Only is off, the daily cycle is incomplete and the exact linked account is verified. Other unknown menus remain blocked.

## Temple Navigation — Local 2.6.4

Business Log contains a Total Obtained statistic; that text is never treated as a reward receipt. Both tab labels and the selected orange tab are verified before navigation. Business Log uses RB to select Auto-Manage; the runner waits for the selected tab before reading its Start/Stop controls. Start uses X. Completion requires a stable Stop Auto-Manage state, and therefore does not skip Auto-Sell when the Omnicoin period cap is full. The active job is never stopped by this route.

The verified reward popup accepts Temple currency labels (Omnicoin or Cloud Crest), plus its Obtain Rewards title and Confirm button. Unknown screens remain bounded waits and do not receive speculative A presses.

## Temple Claim Recovery — Local 2.6.2

The Temple route reads the fixed completed-management and Claim Revenue labels before sending its X shortcut. The custom Obtain Rewards receipt requires its title, Confirm button and Temple currency label to agree. Pending revenue and receipts are handled before verified running-state completion. The period cap alone is not completion evidence.

A retry can resume a positively identified Temple claim/receipt on the exact linked account when Temple is enabled, Farm Only is off and the daily cycle remains incomplete. It settles that service first, returns to the city and performs the normal reward checkpoints. Unknown menus and other accounts are never treated as resumable Temple screens. Identity interruptions pause inputs for bounded re-verification; Stop and manual override remain active.

## Stage List And Labels

Update Stage List opens the Handbook through controller input and reads Area Patrol and Expert Challenge names. It does not deploy or spend Battery. Use it if a game update adds a stage; the explanation page appears before starting. Unknown stage rewards retain a generic disc icon rather than an invented pair.

Completion reads **Done**. Video Store uses **Running**, **Collect**, **Closed** and **Unknown**. Temple uses **Done**, **Managing**, **Collect**, **Attention**, **Idle** and **Unknown**. Unknown means no verified state; Closed and Idle mean the service needs starting.

Disc pair names follow the existing local equipment catalog. Stage associations were cross-checked against the game’s Swiftspine reward screen and the [Area Patrol stage list](https://gamemarket.gg/news/zenless-zone-zero/which-zzz-area-patrol-stage-should-you-farm-for-double-rewards), with the newest pair confirmed in [HoYoverse’s Steam announcements](https://store.steampowered.com/news/posts/?enddate=1785245407&feed=steam_community_announcements). Artwork uses the already bundled game assets.

Further Thor testing was stopped at the user’s request before the final v2.6.4 Handbook chord change was device-verified. The signed preview is saved for user testing; see [release validation](validation-v2.6.4.json).


## Weekly Route

v2.7.0 adds [Do Weeklies](WEEKLY-ROUTINE.md), with independent account history. It does not change daily eligibility or Battery farming settings. Three free Butcher rewards were earned across testing, including two consecutive unattended clears; zero-quota recovery, Hunt reward receipts and both final claim checks passed. Other bosses and one uninterrupted three-clear run with the final candidate remain unverified.

### Video Store Confirmation Recovery (2.7.12)

The opening popup may show either “Wishing you a prosperous store opening. May the Dennies flow!” or “When the Dennies pour in, prosperity will follow!” The reader checks both message layouts and their Confirm caption. Confirm by itself is not sufficient evidence. Completion still requires the focused Store errand to read 1/1 in the in-game handbook. An interrupted run can resume at either recognized popup without repeating completed errands.

Controller discovery requires BTN_SOUTH, BTN_EAST and both stick axes, rather than accepting a matching Odin name alone. This excludes the Odin Station Virtual Mouse from both automated inputs and passive controller feedback.

At controller-run initialization, the helper brings the already-visible main-display ZZZ activity into input focus once. This addresses a case where task focus alone left gamepad delivery on the companion display. It does not swap tasks or launch the game from the background. No touch fallback was added for Store confirmations.

### Failume Heights Coffee (2.7.13)

Coffee checks its handbook errand first. A completed card is recorded without travelling or ordering again. An incomplete card routes through Quick Nav → Failume Heights → Tin Master's Coffee, avoiding the changing Boastrum/Tin Master conversation route. Wrapped area names are read within the corresponding Quick Nav tile.

Conversation advances require the visible Tin Master speaker caption and are bounded by repeated text and a total input limit. Returning to the city triggers handbook verification instead of another interaction press. An observed 80-Battery receipt is still confirmed and verified; when only the completed errand is observed, history records that the reward amount was not observed. The routine never infers coffee completion just from a HoYoLAB Battery update.

Local tests cover already-served dialogue, unchanged conversations, city input rejection, Special name variants, supported Denny/free prices and unsafe prices/resource prompts. Fresh-order and full route validation for this candidate remain pending until Thor reconnects.
