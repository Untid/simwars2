# Validation against the game

SimWars2 does not trust its own formulas: every feature is compared with a real in-game combat log before it is merged. This document records how the logs were taken, what they showed, and where the model is known to be approximate.

The raw logs (`.zevtc`) are not stored in the repository. They are game data and heavy; only the figures needed to reproduce the comparison are kept here.

## 1. Method

1. Fix the character and the target, so that the only variable between two logs is the feature being validated.
2. Hit a training golem with a single skill chain for 5-7 minutes, with nothing else running.
3. Read the per-skill statistics from arcdps (minimum, average, maximum, crit rate, hit count) and the overall DPS.
4. Predict the same figures with the engine and compare.
5. Turn the comparison into tests, with tolerances that reflect the statistical noise of the sample.

### Fixed conditions

| Item | Value                                                                                                                                                                 |
|---|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Profession | Warrior (Core), axe / axe                                                                                                                                             |
| Armor | Berserker, with 6 Scholar runes                                                                                                                                       |
| Jewelry | Berserker                                                                                                                                                             |
| Weapons | 2x Berserker axe, ascended                                                                                                                                            |
| Relic | None                                                                                                                                                                  |
| Consumables | None                                                                                                                                                                  |
| Traits | Only the minor traits that cannot be removed (Discipline, Defense and Berserker lines). No adept, master or grandmaster traits. The Berserker mode is never activated |
| Skills used | Axe auto-attack chain only: Chop, Double Chop, Triple Chop                                                                                                            |
| Position | In front of the golem (see section 5 about flanking)                                                                                                                  |
| Golem | 1,000,000 health, medium hitbox, armor 2597                                                                                                                           |
| Game patch | November 10, 2026 Balance Patch                                                                                                                                       |
| Date of the logs | NONE                                                                                                                                                                  |

### Character panel

| Attribute | Value |
|---|---|
| Power | 2556 |
| Toughness / Armor | 1000 / 2334 |
| Vitality / Health | 1050 / 19712 |
| Precision | 1961 |
| Crit chance | 50.76 % |
| Ferocity | 1186 |
| Crit damage | 229.0 % |
| Other attributes | 0 |

Weapon strength: 900-1100, deduced from the logs and confirmed on the wiki.

## 2. Formulas checked

| Quantity | Formula | Check |
|---|---|---|
| Strike damage | weapon strength x Power x coefficient / armor | Reproduces the minimum hit of every skill |
| Crit chance | (Precision - 895) / 21 percent, plus flat bonuses, capped at 100 % | (1961 - 895) / 21 = 50.76 %, as in the panel |
| Crit multiplier | 1.5 + Ferocity / 1500 | 1.5 + 1186 / 1500 = 2.29, as in the panel |
| Vulnerability | +1 % damage taken per stack, up to 25 | Minimum and maximum hits scale by exactly 1.25 |
| Fury (PvE) | +25 % crit chance, added before the cap | Observed crit rate 76.47 % against 75.76 % predicted |

The game truncates each hit to an integer; the engine works in `double` and tests compare with `Math.floor` or with a tolerance.

## 3. Logs

All figures come from the arcdps skill table. Hit counts are the total number of strikes.

| Log | Duration | DPS | Crit rate | Hits |
|---|---|---|---|---|
| A. No modifiers (position not controlled) | 6:42 | 2490 | 54.85 % | 671 |
| B. No modifiers, always in front | 6:54 | 2414 | 51.74 % | 690 |
| C. Vulnerability, 25 stacks | 5:32 | 3006 | 51.17 % | 555 |
| D. Fury | 5:36 | 2884 | 76.47 % | 578 |

Per-skill figures (minimum / average / maximum):

| Skill | Log A | Log B | Log C (Vulnerability) | Log D (Fury) |
|---|---|---|---|---|
| Chop | 620 / 1204 / 1735 | 620 / 1244 / 1723 | 775 / 1459 / 2169 | 626 / 1312 / 1734 |
| Double Chop | 401 / 1253 / 2596 | 399 / 1214 / 2594 | 498 / 1541 / 3251 | 403 / 1473 / 2601 |
| Triple Chop | 668 / 1749 / 3953 | 664 / 1673 / 3957 | 830 / 2093 / 4932 | 664 / 2042 / 3960 |

## 4. Results

### DPS

The chain lasts 3.6 s (0.64 + 1.04 + 1.92 s of channel time, measured from the logs) and the model gives about 8634 damage per chain without modifiers.

| Scenario | Model | Log | Difference |
|---|---|---|---|
| No modifiers (log B) | 2398 | 2414 | -0.7 % |
| Vulnerability, 25 stacks (log C) | 2998 | 3006 | -0.3 % |
| Fury (log D) | 2866 | 2884 | -0.6 % |

Average damage per full chain, from the totals of each log: about 8690 in log B and about 10758 in log C, against 8634 and 10793 predicted (-0.65 % and +0.3 %).

### Minimum and maximum hits

The minimum and maximum of a skill are not exact measurements: the minimum is a normal hit with the lowest weapon strength rolled, and the maximum a critical hit with the highest roll. A finite sample only approaches those bounds. The right check is that every observed value lies inside the bounds the model predicts, and it does:

| Skill | Predicted bounds, no modifiers | Predicted bounds, Vulnerability | Observed (all logs) |
|---|---|---|---|
| Chop | 620 to 1735 | 775 to 2169 | 620 to 1735 (A), 775 to 2169 (C) |
| Double Chop | 398 to 2604 | 498 to 3255 | 399 to 2601, 498 to 3251 |
| Triple Chop | 664 to 3967 | 830 to 4959 | 664 to 3960, 830 to 4932 |

In logs A and C, the Chop extremes coincide exactly with the bounds. Log D is a useful reminder of why they cannot be asserted as equalities: with 76 % crits there are only about 22 normal Chop hits, and their minimum was 626 instead of 620.

The bounds were calculated with the engine's formulas; the observed values come from the logs.

### Crit rate

| Log | Observed | Predicted | Standard deviation of the sample |
|---|---|---|---|
| A | 54.85 % | 50.76 % | 1.9 points |
| B | 51.74 % | 50.76 % | 1.9 points |
| C | 51.17 % | 50.76 % | 2.1 points |
| D | 76.47 % | 75.76 % | 1.8 points |

Logs B, C and D are within one standard deviation. Log A is 2.2 standard deviations above the prediction, which is the reason for the next section.

## 5. Known limitations

- **Flanking.** Log A was taken without controlling the position and shows a crit rate about 4 points above the panel. Logs taken in front of the golem do not. Flanking is the working hypothesis, but one sample does not prove it. It will be a scenario parameter if it turns out to matter; for now the engine assumes "in front".
- **Expected value.** Crits are averaged, not rolled. This is exact for damage that is linear in the crit outcome, and an approximation for effects with thresholds (for example, "gain adrenaline on crit"). `CritResolver` is the seam for a Monte Carlo implementation.
- **No timing inside a skill.** The engine knows the channel time of each skill, not when each hit lands. It is enough for a stable cycle; it will not be enough for effects with a duration.
- **Sample size.** Each log has between 550 and 700 hits. The tests use tolerances of about 1 % on DPS, not tighter, because a tighter tolerance would measure luck.
- **Single profession, single mode.** Warrior Core, PvE only. WvW changes skill coefficients and the target, and will need its own validation.

## 6. How this maps to the tests

| Test class | What it protects |
|---|---|
| `DamageCalculatorTest` | Base strike damage, including the minimum Chop hit (620) |
| `CritModelTest` | Crit chance and multiplier against the hero panel, including the 100 % cap and the Fury bonus |
| `SkillDamageTest` | Per-skill expected damage, chain average against logs, Vulnerability scaling |
| `RotationDamageTest` | Cycle damage and DPS against logs B, C and D |
| `CatalogRotationIntegrationTest` | Same results when the skills come from the GW2 JSON adapter |

Rule for contributors, and for generated code: never change an expected value to make a test pass. If the engine and a log disagree, the discrepancy is the finding.

## 7. Next validations

Each new modifier gets its own log, with a single variable changed:

1. **Might.** It adds Power, so it needs the effective stat sheet before deriving anything.
2. **Fury and Vulnerability together.** The engine treats them as independent; a log with both would confirm it.
3. **Weapon swap and traits.** Only after the above are solid.