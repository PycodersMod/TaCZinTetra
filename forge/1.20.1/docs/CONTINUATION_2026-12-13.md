# TiT Forge 1.20.1 continuation — 2026-12-13

## Decisions carried into this branch

- Tetra is pinned to `1.20.1-6.17.0` in Gradle and the runtime dependency metadata.
- Do not add a cap on the combined projectile count `shots_per_trigger × pellets_per_round`. The actual product is used.
- The existing upper bound on independent shots per trigger remains untouched by this decision.
- Continue from the preserved `codex/workspace-recovery-20261119` recovery state; this branch does not rewrite or replace that remote branch.

## Code change in this continuation

`ShotCountCalculator` no longer truncates the combined projectile count to 64. Its integer result uses exact conversion, so impossible-to-represent overflow is explicit instead of silently reducing the configured combination. Existing source assertions were updated to expect 20 independent shots × 20 pellets to produce 400 projectiles.

## Known unresolved acceptance issue

The 2026-10-28 checkpoint's four failed runs predate the 2026-12-13 source correction. The current code changes two actual SBM gates: it allows `canRenderInHand(..., OFF_HAND)` for a paired one-handed modular-gun loadout and intercepts `FirstPersonRenderHandler.mainHandBlocksOffhand` for that same loadout. Development-only gate logs are recorded once per distinct hand/item state. Third-person offhand render diagnostics are recorded once per distinct item/display-texture route, including a missing display or texture route, so checking all five body families will not be hidden by a first-use-only log. These diagnostics distinguish an unhit Mixin, a rejected condition, and a missing model route, but do not prove visible pixels were drawn. Client verification and screenshots remain pending.

Other reported issues are tracked as follows:

- **Last loaded round:** current GameTest source covers a shot starting at one round and asserts that ammo reaches zero. This is source-level coverage, not confirmation that the user's first-person client path is fixed.
- **Reload input:** separate main-hand Shift+R and offhand Ctrl+R routing mixins exist. Their behavior still needs a client run with the intended key bindings and paired-gun states.
- **Weapon appearance:** five body families have a static asset-route audit in `recovery/WEAPON_TEXTURE_RENDER_AUDIT_2026-12-14.md`; each render context still needs screenshot acceptance.
- The refit-screen screenshot probe now records and captures once per distinct `gunId + displayId`, including missing renderer/display/model cases. It no longer treats the first preview as representative of all body families.
- **Aim, recoil, offsets, and arm animation:** remain runtime-observation items; no source-only conclusion is recorded here.
