# TiT Forge 1.20.1 continuation — 2026-12-13

## Decisions carried into this branch

- Tetra is pinned to `1.20.1-6.17.0` in Gradle and the runtime dependency metadata.
- Do not add a cap on the combined projectile count `shots_per_trigger × pellets_per_round`. The actual product is used.
- The existing upper bound on independent shots per trigger remains untouched by this decision.
- Continue from the preserved `codex/workspace-recovery-20261119` recovery state; this branch does not rewrite or replace that remote branch.

## Code change in this continuation

`ShotCountCalculator` no longer truncates the combined projectile count to 64. Its integer result uses exact conversion, so impossible-to-represent overflow is explicit instead of silently reducing the configured combination. Existing source assertions were updated to expect 20 independent shots × 20 pellets to produce 400 projectiles.

## Known unresolved acceptance issue

The 2026-10-28 offhand rendering checkpoint reports first-person offhand render injection did not run in four trials. The current mixin is attached to `AnimateGeoItemRenderer`; prior evidence did not identify why the renderer path was skipped. Do not claim visual acceptance until this is investigated and tested in a running client.
