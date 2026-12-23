# Farming And Weekly Combat Rotation

## Live Combat Portraits

Sunbringer uses one squad slot. Her base combat card reads **Eldreda**. When the HUD identifies **Eldreda**, **Lindverne** or **Dracaene** for three consecutive frames, the card changes its name and portrait. Switching forms keeps the encounter clock running. Tapping the card still opens Sunbringer if she is in your roster.

Combat Support on Today works during manual play, including solo story stages and trial teams. It checks the large active portrait and two smaller reserve portraits against local references for 65 agents. A guest can appear even when you have never owned that agent. The companion can also add portraits from the linked roster. You do not need to scan Drive Discs, select a preset or enable automation to use the display.

Three matching frames confirm each portrait independently. The confirmed active agent moves to the center and gets **On Field**. A brief interruption clears the tag while keeping the squad visible for up to 4.5 seconds. A newly confirmed guest can replace a previous match. A missing, obscured or unfamiliar portrait can leave a slot at **Identifying Agent**. Story NPCs without a known portrait and special transformations may stay unidentified.

The [source manifest](../tests/fixtures/public-hud.json) lists the public artwork. Offline checks used [OneDragon HUD samples](https://github.com/OneDragon-Anything/ZenlessZoneZero-OneDragon/tree/b6e6a4c547bc163b0ba927e946aefc4b6549a324/assets/template/battle) for geometry calibration and replay. No replay screenshots ship in the APK. Farming and weekly automation have separate squad checks before they send combat inputs.

## Hollow Zero Rest Area

When Eous occupies the large HUD portrait and the three agents move to smaller panels, **Today** switches to **Hollow Zero**. The rest clock starts when the companion recognizes that layout. Confirmed portraits follow the HUD from left to right. None of those agents gets the **On Field** tag. If the portraits are unreadable, the Eous panel remains available.

**Bounty Commissions** uses the latest synced HoYoLAB record when available. It can trail progress in the game. The next confirmed battle starts a new encounter timer. This display works during manual play and sends no controller inputs.

## Angels Of Delusion Farming

For **Farm Only** and the Battery step of **Full Routine**, use your saved **Angels** preset with Sunna, Aria and Nangong Yu. The companion keeps the existing order when the correct trio is ready. If a switch is needed, it looks for the exact **Angels** label in both columns. It verifies each move against the outline and scrollbar, then presses A only after two matching readings of the focused, full preset. If a move skips a row, the companion can see Angels above the highlight and move back. An unreadable or incomplete preset stops the search. The companion reads the deployment labels twice, uses the actual order to choose the swap direction and checks Battery cost before deploying.

| Agent | Controller behavior |
| --- | --- |
| [Sunna](https://www.prydwen.gg/zenless/characters/sunna) | Hold Y when EX is ready to follow Bubblegum Barrage with Special Photography Technique. Return to Aria. Revisit Sunna between combos to refresh the buff. |
| [Aria](https://www.prydwen.gg/zenless/characters/aria) | Hold X for Perfect Pitch after an assist or EX. Attempt two charged attacks after a chain and three after an Ultimate. Between opportunities use four basic taps, Special and a charged basic. |
| [Nangong Yu](https://www.prydwen.gg/zenless/characters/nangong-yu) | Use a ready EX and follow with held X inputs for charged Daze attacks. Try the charged follow-ups after a chain or Ultimate as well. Return to Aria for the damage window. |

The companion checks for a ready Ultimate on each active agent. It prefers Aria on either side of a recognized Chain Attack prompt, then Nangong Yu. Ordinary swaps use the verified order. The game can direct a Quick Assist to another agent, so the runner reads the new active portrait and corrects the route if needed. A swallowed swap retries the same bumper at most twice. The progress strip displays the last action and whether the input was a tap or a hold.

Every battle starts with a fresh squad check, including **Do It Again**. The companion needs two matching readings of all three portraits. A generic combat phase cannot authorize a repeat. An unconfirmed team, missing agent or repeated swap failure stops the rotation. To interrupt a routine, tap **Stop** or hold **L3 + R3** together for one second.

The companion reads visible portraits, button icons, chain prompts, target cues and approximate health. It cannot count Fandom Power, Downbeats or Dance Prowess, or confirm a precise charge release or successful assist. The input timings are estimates. The Angels rotation has been tested offline with simulated frames. The older device results below cover the previous team.

## Weekly Bosses And Earlier Farming Versions

v2.7.0 replaces the former modulo-based farming button loop. During the original v2.6.5 inspection, the requested squad was inspected through Preset Config on Thor after the existing routine completed: **Koleda → Rina → Claret Flint**. No preset was changed. The game was returned to the city. No combat tests were performed, no test battle was deployed, and no Battery was restored or spent during this inspection.

| Agent | Controller behavior |
| --- | --- |
| Koleda | Use a visibly ready Ultimate or EX Special, then R1 to Rina. Avoid a basic-attack phase. |
| Rina | Use a ready Ultimate; hold a ready EX Special, then prioritize R1 to Claret. If EX is unavailable, swap onward. |
| Claret | Use a ready Ultimate. Use Sharpness-ready enhancement inputs, alternating a tap with a held EX/follow-up. Use two basic taps and a held third input with a recovery dodge. React to visible health loss with a defensive dodge, then resume. Revisit supports after roughly 16 seconds on field, at a combo boundary. |

Claret’s in-game descriptions were read during the inspection. Her EX uses Sharpness and enters Crimson Inscription. Continuing to hold Special chains into follow-ups. Her enhanced basic string has three attacks, and holding its third attack extends it. The implementation uses conservative initial timings; it does not claim to recognize the exact current combo frame, Gash/Maim state or Crimson Inscription duration.

Each battle must observe all three expected portraits together twice. The active portrait then needs repeated fresh agreement before the routine chooses an agent-specific action. Readiness comes from the controller icon interiors: purple for the supports’ EX, red for Claret’s Sharpness-ready EX, and gold for Ultimate. These are visual hints, not exact resource telemetry. Icon hints also need repeated observations; an unchanged ready Ultimate cannot cause repeated casts until its unavailable state has been observed.

A persistently missing squad portrait while normal combat controls remain visible causes the routine to pause the battle. This is a missing-agent guard, not exact death telemetry. A health-bar colour heuristic queues defensive dodges; it is not an exact HP reading.

R1 swaps are acknowledged by a newly observed active portrait. If an input is swallowed by an EX/impact animation, the routine retries at most twice, spaced apart and only while fresh portraits repeatedly confirm the same original agent. A bounded failure pauses the battle instead of advancing an assumed order. Chain choices require the chain prompt plus a recognized agent name and its corresponding LB/RB legend. Claret is preferred on either side. A recognized support is accepted when Claret is not offered; unrecognized choices receive no input and may expire in game.

Holds are bounded to two seconds. The routine checks Stop, the deliberate one-second L3 + R3 hold, game visibility, observer heartbeat and linked-session freshness throughout the hold, and attempts release even if a press, wait or guard fails. Menu navigation and resource rules remain the existing controller-only routine. A different/unrecognized squad does not receive the former generic attack loop.

## Validation scope

Host checks cover the rotation state transitions, missing readiness, fresh/unknown portraits, swap acknowledgment, chain preference/debounce, icon signal classification, and interruption/release behavior. A previously captured combat image confirms the existing controller-label crop, purple EX crop and unavailable Ultimate crop. This does **not** validate Claret’s live red readiness icon, every chain overlay or the new rotation’s effectiveness.

Live testing was deferred for v2.6.5 and subsequently authorised for v2.6.6. That test reproduced the loading-watchdog regression: the no-input timer expired while loading before the first two HUD observations could agree. v2.6.6 starts this timer on arrival in combat and resets it during loading. See the v2.6.6 validation record for measured device coverage; the timings remain an initial rotation rather than exact animation-state telemetry.


## v2.6.6 targeted device result

The final candidate cleared three consecutive 60-Battery Swiftspine and Splitclaw disc battles, exited farming, re-read the remaining balance and completed the final daily reward check. The run took 7m37s including navigation/loading and spent 180 current Battery, with no Backup or consumables. It left 5 newly remaining/regenerated Battery because reserve filling was disabled for this test. An earlier successful guarded test used a further 60 current Battery. The final signed APK was installed on Thor.

This validates the tested squad and stage. It does not establish optimal rotation timing, universal enemy coverage or every chain overlay. The Store confirmation detector passed the captured blocked popup; a fresh-day Store opening still needs a future end-to-end check.

## v2.7.0 Weekly Result

The same rotation earned all three free level-65 Newborn Dead End Butcher rewards across testing with Koleda / Rina / Claret. Two clears ran consecutively without manual combat or staging input after the marker fix. The first and last observed results were S rank in 2m 29s and 2m 17s. No Battery or Polychromes were spent during weekly testing. Result/zero-quota return and final reward handling are covered in the [weekly validation](WEEKLY-ROUTINE.md). Other bosses and exact animation-state optimization remain unverified.
