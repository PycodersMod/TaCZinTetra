# TiT weapon model and texture render audit — 2026-12-14

## Scope and source versions

- TiT Forge 1.20.1 pins TaCZ `1.20.1-1.1.8-hotfix` in `build.gradle.kts`.
- This review compared the bundled gun-pack JSON with the TaCZ source at commit `b43eb84c38e9768d8e73c8b14f0b845669704b38`.
- Tetra is pinned to `1.20.1-6.17.0`.

## Asset route

`TaCZGunpackExporter` exports the gun ID, index, display JSON, pack metadata, and translations to `<game>/tacz/taczintetra`. TiT intentionally does not duplicate TaCZ's large geometry and texture files. Each display JSON points to the corresponding asset already shipped in TaCZ's default gun pack.

| Tetra body | Display ID | Geometry model | UV texture | LOD / slot texture |
| --- | --- | --- | --- | --- |
| Pistol | `tacz:modular_gun_display` | `tacz:gun/m1911_geo` | `tacz:gun/uv/m1911` | `tacz:gun/lod/m1911` / `tacz:gun/slot/m1911` |
| Rifle | `tacz:modular_gun_rifle_display` | `tacz:gun/m4a1_geo` | `tacz:gun/uv/m4a1` | `tacz:gun/lod/m4a1` / `tacz:gun/slot/m4a1` |
| Machine gun | `tacz:modular_gun_machine_gun_display` | `tacz:gun/m249_geo` | `tacz:gun/uv/m249` | `tacz:gun/lod/m249` / `tacz:gun/slot/m249` |
| Shotgun | `tacz:modular_gun_shotgun_display` | `tacz:gun/m870_geo` | `tacz:gun/uv/m870` | `tacz:gun/lod/m870` / `tacz:gun/slot/m870` |
| Sniper | `tacz:modular_gun_sniper_display` | `tacz:gun/ai_awp_geo` | `tacz:gun/uv/ai_awp` | `tacz:gun/lod/ai_awp` / `tacz:gun/slot/ai_awp` |

The five geometry JSONs and the five matching UV, LOD, and slot texture files exist in the pinned TaCZ source pack. The runtime renderer resolves the display selected from the Tetra body variant, then obtains the model and texture from `TimelessAPI.getGunDisplay(stack)`.

## TaCZ texture resource path normalization

TaCZ's pinned source parses display JSON into `GunDisplay`, then `DisplayManager.apply()` calls `IDisplay.init()`. `GunDisplay.init()` maps the texture identifier through `FileToIdConverter("textures", ".png"). As a result, `TimelessAPI.getGunDisplay(stack).getModelTexture()` already returns the resource-manager file ID (for example, `tacz:textures/gun/uv/m1911.png`). The probe should pass that value directly to `ResourceManager.getResource()`; adding the `textures/` prefix or `.png` suffix again would produce a false negative.

## Rendering paths to keep distinct

- First person calls TaCZ `renderFirstPerson()` through SBM's `RenderHandEvent` handler. The recently added TiT gates address SBM's default main-hand-only and main-hand-occupies-view checks. The body visual probe records the selected gun/display IDs, model and texture resolution, and completed screenshot path; dual-hand, heat HUD, and refit-screen probes also log screenshot paths from their save callbacks.
- Inventory `GUI` context renders TaCZ's slot texture. It is not the full 3D weapon model.
- TiT's refit-screen preview explicitly calls the item renderer with `FIXED` context, which takes the full geometry-model path. The optional `taczintetra.refit_screen_screenshot_probe` logs the display/model route, texture ID, whether the active resource manager resolves that texture, and the saved screenshot path.
- Ground and third-person contexts use TaCZ's regular geometry path; third-person offhand has a separate TiT compatibility render hook. When `taczintetra.dev_automation` is enabled, that hook logs the item, texture ID, whether the active resource manager resolves the texture, and whether the model render call completed.

## Status and remaining acceptance

Static source inspection confirms that the configured identifiers match assets shipped by the pinned TaCZ source. It does not confirm that the running modpack's merged resource pack exposes those assets or that every view renders correctly. Do not mark weapon rendering accepted until a client run checks each body family in first person, third person, offhand, inventory, and the refit-screen preview, with screenshots and the probe log retained.

Known pack-level risk: a higher-priority resource pack or a TaCZ version change may replace or remove a referenced model/texture even though the TiT JSON remains valid. If the runtime probe reports a resolved display/model and `textureResourceResolved=true` but the screenshot is missing or purple, investigate renderer behavior and resource-pack precedence; if it reports `false`, inspect the installed TaCZ JAR and merged resource packs before changing identifiers.
