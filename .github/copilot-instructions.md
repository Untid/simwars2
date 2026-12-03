# Project instructions

SimWars2: Guild Wars 2 combat benchmark simulator. Java 21, Maven multi-module.

## Architecture
- `simwars2-domain`: pure Java. Never import Spring, Jackson or any external library.
- `simwars2-infrastructure`: adapters (Jackson). Depends on domain, never the reverse.
- Package dependencies go one way: stats, skill and condition depend on nothing;
  environment depends on condition; player on stats; damage on all of them;
  rotation on damage. `stats` must never import from `player`.

## Style
- Immutable records with validation in the compact constructor. No Lombok, no setters.
- Damage formulas are pure static functions. Do not modify validated formulas.
- Explicit imports, no wildcards.
- Game rules (boon values, modifiers) live in constants with a name; no magic numbers.

## Tests
- JUnit 5 + AssertJ. Test package mirrors the production package.
- Expected values come from real game logs. Never change an expected value
  to make a test pass; report the discrepancy instead.