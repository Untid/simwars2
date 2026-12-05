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

| Item | Value |
|---|---|
| Profession | Warrior (Core), axe / axe |
| Armor | Berserker, with 6 Scholar runes |
| Jewelry | Berserker |
| Weapons | 2x Berserker axe, ascended |
| Relic | None |
| Consumables | None |
| Traits | Only the minor traits that cannot be removed (Discipline, Defense and Berserker lines). No adept, master or grandmaster traits. The Berserker mode is never activated |
| Skills used | Axe auto-attack chain only: Chop, Double Chop, Triple Chop |
| Position | In front of the golem (see section 5 about flanking) |
| Golem | 1,000,000 health, medium hitbox, armor 2597 |
| Game patch | November 10, 2026 Balance Patch |
| Date of the logs | Unknown (taken over several days; the figures are consistent with a single patch) |

### Character panel

This is the base panel, without boons. Might adds Power on top of it (see log E).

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
| Might | +30 Power per stack at level 80 (0.3125 x 80 + 5), up to 25 stacks | Panel Power goes from 2556 to 3306, which is +750 |

The game truncates each hit to an integer; the engine works in `double` and tests compare with `Math.floor` or with a tolerance.

## 3. Logs

All figures come from the arcdps skill table. Hit counts are the total number of strikes.

| Log | Variable | Duration | DPS | Crit rate | Hits |
|---|---|---|---|---|---|
| A | None (position not controlled) | 6:42 | 2490 | 54.85 % | 671 |
| B | None, always in front | 6:54 | 2414 | 51.74 % | 690 |
| C | Vulnerability, 25 stacks | 5:32 | 3006 | 51.17 % | 555 |
| D | Fury | 5:36 | 2884 | 76.47 % | 578 |
| E | Might, 25 stacks (Power 3306 in the panel) | 5:26 | 3063 | 49.63 % | 544 |

Per-skill figures (minimum / average / maximum):

| Skill | Log A | Log B | Log C (Vulnerability) | Log D (Fury) | Log E (Might) |
|---|---|---|---|---|---|
| Chop | 620 / 1204 / 1735 | 620 / 1244 / 1723 | 775 / 1459 / 2169 | 626 / 1312 / 1734 | 811 / 1460 / 2233 |
| Double Chop | 401 / 1253 / 2596 | 399 / 1214 / 2594 | 498 / 1541 / 3251 | 403 / 1473 / 2601 | 515 / 1603 / 3349 |
| Triple Chop | 668 / 1749 / 3953 | 664 / 1673 / 3957 | 830 / 2093 / 4932 | 664 / 2042 / 3960 | 861 / 2118 / 5085 |

## 4. Results

### DPS

The chain lasts 3.6 s (0.64 + 1.04 + 1.92 s of channel time, measured from the logs) and the model gives about 8634 damage per chain without modifiers.

| Scenario | Model | Log | Difference |
|---|---|---|---|
| No modifiers (log B) | 2398 | 2414 | -0.7 % |
| Vulnerability, 25 stacks (log C) | 2998 | 3006 | -0.3 % |
| Fury (log D) | 2866 | 2884 | -0.6 % |
| Might, 25 stacks (log E) | 3102 | 3063 | +1.3 % |
| Might, using the crit rate observed in log E (49.63 %) | 3075 | 3063 | +0.4 % |

Average damage per full chain, from the totals of each log: about 8690 in log B and about 10758 in log C, against 8634 and 10793 predicted (-0.65 % and +0.3 %).

**Log E and the tolerance.** With 544 hits, the standard deviation of the observed crit rate is about 2.1 points, and log E came out 1.1 points below the panel value. That alone moves the expected DPS by about 0.9 %. Replacing the panel crit chance with the observed one brings the difference from +1.3 % to +0.4 %, so the gap is crit-rate noise and not a Might error. For reference, ignoring Might altogether would put the model about 22 % below the log.

For this reason DPS tests against logs use two checks:

1. **Model as it is**, with a tolerance of 2 %, which reflects the real noise of a 550-700 hit sample (about 1.7 % of DPS, estimated from the crit rate variance alone).
2. **Model with the crit rate observed in the log**, with a tolerance of 1 %. It removes the crit noise and isolates the effect being validated, through a `CritResolver` that uses the observed rate.

### Minimum and maximum hits

The minimum and maximum of a skill are not exact measurements: the minimum is a normal hit with the lowest weapon strength rolled, and the maximum a critical hit with the highest roll. A finite sample only approaches those bounds. The right check is that every observed value lies inside the bounds the model predicts, and it does:

| Skill | No modifiers | Vulnerability | Might | Observed |
|---|---|---|---|---|
| Chop | 620 to 1735 | 775 to 2169 | 801 to 2245 | 620 to 1735 (A), 775 to 2169 (C), 811 to 2233 (E) |
| Double Chop | 398 to 2604 | 498 to 3255 | 515 to 3368 | 399 to 2601, 498 to 3251, 515 to 3349 |
| Triple Chop | 664 to 3967 | 830 to 4959 | 859 to 5132 | 664 to 3960, 830 to 4932, 861 to 5085 |

In logs A and C, the Chop extremes coincide exactly with the bounds. Log D is a useful reminder of why they cannot be asserted as equalities: with 76 % crits there are only about 22 normal Chop hits, and their minimum was 626 instead of 620.

The bounds were calculated with the engine's formulas; the observed values come from the logs.

### Crit rate

| Log | Observed | Predicted | Standard deviation of the sample |
|---|---|---|---|
| A | 54.85 % | 50.76 % | 1.9 points |
| B | 51.74 % | 50.76 % | 1.9 points |
| C | 51.17 % | 50.76 % | 2.1 points |
| D | 76.47 % | 75.76 % | 1.8 points |
| E | 49.63 % | 50.76 % | 2.1 points |

Logs B, C, D and E are within one standard deviation. Log A is 2.2 standard deviations above the prediction, which is the reason for the next section.

## 5. Known limitations

- **Flanking.** Log A was taken without controlling the position and shows a crit rate about 4 points above the panel. Logs taken in front of the golem do not. Flanking is the working hypothesis, but one sample does not prove it. It will be a scenario parameter if it turns out to matter; for now the engine assumes "in front".
- **Expected value.** Crits are averaged, not rolled. This is exact for damage that is linear in the crit outcome, and an approximation for effects with thresholds (for example, "gain adrenaline on crit"). `CritResolver` is the seam for a Monte Carlo implementation.
- **No timing inside a skill.** The engine knows the channel time of each skill, not when each hit lands. It is enough for a stable cycle; it will not be enough for effects with a duration.
- **Sample size.** Each log has between 550 and 700 hits, which gives about 1.7 % of noise on DPS. A tolerance tighter than 2 % on the unmodified model would measure luck, not correctness. Longer logs (about 10 minutes) reduce the noise for the combined-effects validation.
- **Single profession, single mode.** Warrior Core, PvE only. WvW changes skill coefficients and the target, and will need its own validation.
- **Single patch assumed.** The logs were taken over several days. Their minimum and maximum hits are mutually consistent, which suggests the same coefficients throughout, but the exact dates were not recorded.

## 6. How this maps to the tests

| Test class | What it protects |
|---|---|
| `DamageCalculatorTest` | Base strike damage, including the minimum Chop hit (620) |
| `CritModelTest` | Crit chance and multiplier against the hero panel, including the 100 % cap and the Fury bonus |
| `StatSheetTest` | Validation of stats and the Power bonus applied by Might |
| `BoonsTest`, `PlayerTest` | Fury bonus, Might Power per stack, limits of 0 to 25 stacks, effective stats |
| `SkillDamageTest` | Per-skill expected damage, chain average against logs, Vulnerability scaling |
| `RotationDamageTest` | Cycle damage and DPS against logs B, C, D and E, and independence of the modifiers |
| `CatalogRotationIntegrationTest` | Same results when the skills come from the GW2 JSON adapter |

Rule for contributors, and for generated code: never change an expected value to make a test pass. If the engine and a log disagree, the discrepancy is the finding.

## 7. Next validations

Each new modifier gets its own log, with a single variable changed:

1. **Might, Fury and Vulnerability together** (about 10 minutes, to reduce the noise). The engine treats them as independent; a log with all three would confirm it.
2. **Quickness.** It shortens activation time, so it is validated through the channel time of each skill in the log rather than through damage.
3. **Weapon swap and traits.** Only after the above are solid.