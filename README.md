# SimWars2

Combat benchmark simulator for Guild Wars 2, inspired by SimulationCraft.
Given a character's stats, a set of skills and a rotation, it computes the expected damage per cycle and the DPS against a target. Every modifier is validated against real in-game combat logs before it is added.

> **Status:** early development (`v0.x`). The damage core and its first three modifiers are working and validated; the web UI, the Spring Boot middleware and the Blish HUD client are not built yet.

## Why this project

The goal is to estimate how much DPS a build can do, and to compare builds (different gear, traits or boons) by running the same engine twice with different inputs. The first milestone is a pure PvE benchmark with static rotations and no human latency.

## Current scope (MVP)

- Profession: Warrior (Core), axe/axe auto-attack chain as the first validated rotation.
- Game mode: PvE only (WvW is planned after PvE is solid).
- Critical hits modeled as an expected value (deterministic, no RNG).
- Stats are provided directly (no gear or trait pipeline yet).
- Modifiers implemented and validated: **Vulnerability** (target, up to 25 stacks), **Fury** (attacker, flat crit chance) and **Might** (attacker, Power per stack).

## Architecture

Maven multi-module project, Java 21. The domain has no framework dependencies, and the compiler enforces it: `simwars2-domain` does not declare Spring or Jackson.

```
simwars2/
├── simwars2-domain/          Pure Java: damage model, skills, rotations, ports
└── simwars2-infrastructure/  Adapters (Jackson): GW2 API JSON -> domain objects
```

Domain packages and their dependencies (arrows point to what is used):

```
rotation    ──► damage, player, environment, skill
damage      ──► player, environment, condition, skill, stats
player      ──► stats
environment ──► condition
skill, stats, condition   (no dependencies)
```

| Package | Contents |
|---|---|
| `stats` | `StatSheet`, `CritModel` (crit chance and multiplier from Precision, Ferocity and a flat bonus) |
| `skill` | `Hit`, `Skill`, `SkillCatalogPort` (port implemented by the infrastructure module) |
| `condition` | `Vulnerability` |
| `environment` | `Target`, `Scenario` (everything that surrounds the target) |
| `player` | `Player`, `Boons` (everything the attacker carries: base stats plus Fury and Might) |
| `damage` | `DamageCalculator`, `SkillDamage`, `CritResolver` and `ExpectedValueCritResolver` |
| `rotation` | `Rotation`, `RotationDamage` (cycle damage and DPS) |

Design choices:

- **Immutable value objects.** Records with validation in the compact constructor.
- **Pure functions** for the damage maths, so they are trivially testable.
- **Target and attacker are separate.** Modifiers live where they belong in the game: Vulnerability on the target, Fury and Might on the attacker. Adding one does not change any method signature.
- **Base stats and effective stats.** A `Player` holds the hero panel without boons; `effectiveStats()` applies the boons (Might adds Power) before any damage is computed. `stats` never depends on `player`.
- **Hexagonal ports.** The domain defines `SkillCatalogPort`; `Gw2JsonSkillCatalog` adapts the GW2 API format to it, expanding `hit_count` into individual hits.
- **`CritResolver` as a strategy,** so switching from expected value to Monte Carlo means adding an implementation, not changing the engine.

## Validation against the game

Each feature was checked against arcdps logs taken on a 1M-health golem (armor 2597) with a fixed character: Power 2556, Precision 1961, Ferocity 1186, weapon strength 900-1100. Only one variable changes between logs. Full methodology and raw figures are in [docs/VALIDATION.md](docs/VALIDATION.md).

| Scenario | Model DPS | Log DPS | Difference |
|---|---|---|---|
| Axe chain, no modifiers | 2398 | 2414 | -0.7 % |
| + Vulnerability (25 stacks) | 2998 | 3006 | -0.3 % |
| + Fury | 2866 | 2884 | -0.6 % |
| + Might (25 stacks) | 3102 | 3063 | +1.3 % (+0.4 % using the observed crit rate) |

Each log has 550-700 hits, so the observed crit rate carries about 2 percentage points of sampling noise, which is about 1.7 % of DPS. DPS comparisons therefore use a 2 % tolerance; a stricter 1 % check uses the crit rate observed in the log, which isolates the modifier being validated. Crit chance (50.76 %) and crit damage (229.0 %) match the in-game hero panel exactly, the Might panel confirms +750 Power for 25 stacks, and the minimum and maximum hit of every skill stay inside the bounds the model predicts.

## Getting started

Requirements: JDK 21 and Maven (the bundled Maven of IntelliJ works).

```
mvn clean test
```

Run it from the repository root so the reactor builds `domain` before `infrastructure`. The CI workflow runs the same command on every push and pull request to `main` and `develop`.

## Roadmap

- [x] Base damage and crit model validated against logs
- [x] Skills with per-hit coefficients, rotations and DPS
- [x] Skill catalog port and GW2 JSON adapter
- [x] Vulnerability (target modifier)
- [x] Fury (attacker boon, flat crit chance)
- [x] Might (attacker boon, Power) and the effective stat sheet
- [ ] Fury, Might and Vulnerability together, validated in a single log
- [ ] Time modifiers (Quickness, then Alacrity once skills with cooldowns are added)
- [ ] Trait and relic modifiers, validated one at a time
- [ ] Stat pipeline (gear, runes, sigils to `StatSheet`)
- [ ] Spring Boot middleware with SQLite and Flyway
- [ ] Web UI (Thymeleaf + HTMX)
- [ ] Blish HUD client (C#)
- [ ] WvW mode

## Development notes

`main` holds tagged milestones, `develop` is the integration branch, and work happens in `feature/*`, `refactor/*`, `chore/*` and `docs/*` branches merged through pull requests with CI.

GitHub Copilot is used for boilerplate. Damage formulas and expected values are never taken from generated code: they come from the game logs (see `.github/copilot-instructions.md`).

## Disclaimer

SimWars2 is an unofficial, non-commercial fan project. It is not affiliated with, endorsed or sponsored by ArenaNet or NCSOFT. It does not automate or modify the game client.

© ArenaNet LLC. All rights reserved. NCSOFT, ArenaNet, Guild Wars, Guild Wars 2, GW2, Heart of Thorns, Path of Fire, End of Dragons, Secrets of the Obscure, Janthir Wilds, Visions of Eternity, and all associated logos, designs, and composite marks are trademarks or registered trademarks of NCSOFT Corporation. All other trademarks are the property of their respective owners.