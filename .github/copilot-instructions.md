# Project instructions

SimWars2: Guild Wars 2 combat benchmark simulator. Java 21, Maven multi-module.

## Architecture
- `simwars2-domain`: pure Java. Never import Spring, Jackson or any external library.
- `simwars2-infrastructure`: adapters (Jackson). Depends on domain, never the reverse.
- Package dependencies go one way: stats, skill and condition depend on nothing;
  environment depends on condition; player on stats; damage on all of those;
  rotation on damage, player, environment and skill. `stats` must never import
  from `player`.

## Style
- Immutable records with validation in the compact constructor. No Lombok, no setters.
- Damage formulas are pure static functions. Do not modify validated formulas.
- Explicit imports, no wildcards.
- Game rules (boon values, modifiers) live in constants with a name; no magic numbers.
- `Player.stats()` is the hero panel without boons. Boons are applied in
  `Player.effectiveStats()`; never pass a panel that already includes Might.

## Tests
- JUnit 5 + AssertJ. Test package mirrors the production package.
- Expected values come from real game logs. Never change an expected value
  to make a test pass; report the discrepancy instead.
- Against game logs, assert DPS, averages and crit rate with a tolerance (2 % for
  DPS with the model as it is; 1 % when the crit rate observed in the log is used).
  Minimum and maximum hits are bounds, not equalities: an observed value must lie
  inside the predicted range.

## References
- Validation data and methodology: `docs/VALIDATION.md`.
- Never commit game logs (`.zevtc`), API keys or files from `.env`.