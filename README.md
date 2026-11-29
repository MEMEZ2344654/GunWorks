# Gunworks (Forge 1.21.1)

Guns with attachments, ammo, reloading and a 3D attachment screen. Starts with the MAC-10.

## Getting the jar
Push this folder to GitHub (main branch). The **Actions** tab builds it; download **mac10-mod-jar** from the finished run
(it contains `gunworks-1.0.0.jar`) and drop it in a Forge 1.21.1 `mods` folder (Java 21).

## Playing
Creative tab **Gunworks** has the gun (with a full mag), each attachment, and 9mm rounds.

| Action | How |
|---|---|
| Shoot | Hold **left click** |
| Reload | **R** (uses 9mm Rounds from your inventory; creative = free) |
| Attachments screen | **Z** (rebind in Controls -> Gunworks) |

In the attachments screen: drag the gun preview to rotate, scroll to zoom, right-click the preview to reset.
Drag a suppressor into the left slot and an extended/drum mag into the right slot; drag them back out (or shift-click) to remove.
Mag sizes: standard 30, extended 50, drum 90. Empty gun + left click starts a reload by itself.

## Tuning how it looks in your hands (live, no rebuild)
    /gunhand show
    /gunhand set gunscale 1.3        (bigger / smaller gun)
    /gunhand set gunx 0.05           (gunx guny gunz = move the gun, gunyaw gunpitch = rotate it)
    /gunhand set rx 0.1              (rx ry rz = move your RIGHT hand)
    /gunhand set lx 0.9              (lx ly lz = move your LEFT hand, "left 0" hides it)
    /gunhand reset
When it looks right, run `/gunhand show` and send the numbers to make them the permanent defaults.

## Adding another gun
1. In `Guns.java` add a `GunDef` (damage, fire rate, mag sizes, ammo...). Its items get registered automatically:
   `<id>`, `<id>_suppressor`, `<id>_extended_mag`, `<id>_drum_mag`.
2. Add models in `assets/gunworks/models/item/`: `<id>.json` (with the 5 `overrides`, like mac10.json), the 5 variants
   (`<id>_ext`, `_drum`, `_supp`, `_supp_ext`, `_supp_drum`) and the 3 attachment icons.
3. Add names to `lang/en_us.json`.

## Notes
- Sounds are vanilla placeholders. Shooting is instant-hit (no bullet drop).
- Mod id is `gunworks` (Gunworks.java, mods.toml, settings.gradle, build.gradle, assets/gunworks).
