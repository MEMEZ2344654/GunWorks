# Gunworks (Forge 1.21.1)

A small gun mod: shooting, reloading, aiming down sights, ammo, and a 3D attachment screen.
Ships with three guns: the **MAC-10** (SMG, 9mm), the **AR-15** (carbine, 5.56mm) and the **M16** (A2-style rifle with carry handle, 5.56mm).

## Getting the jar
Push this folder to GitHub (main branch). The **Actions** tab builds it; download **mac10-mod-jar** from the finished run
(it contains `gunworks-1.0.0.jar`) and drop it in a Forge 1.21.1 `mods` folder (Java 21).
Local build: `./gradlew build` (jar ends up in `build/libs`).

## Playing
The **Gunworks** creative tab has both guns (with a full mag), every attachment, and the ammo.

| Action | How |
|---|---|
| Shoot | **Left click** (hold for full-auto, click for semi, one click = one burst) |
| Change fire mode | **V** (guns with more than one mode) |
| Aim down sights | Hold **right click** |
| Reload | **R** (uses ammo from your inventory; creative = free) |
| Attachments screen | **Z** (rebind in Controls -> Gunworks) |

| Gun | Ammo | Fire modes (first = default) | Damage | Mags (std / ext / drum) |
|---|---|---|---|---|
| MAC-10 | 9mm Rounds | AUTO | 2.5 | 30 / 50 / 90 |
| AR-15 | 5.56mm Rounds | AUTO, SEMI | 4.0 | 30 / 40 / 60 |
| M16 | 5.56mm Rounds | AUTO, BURST (3), SEMI | 4.5 | 30 / 40 / 60 |

The current fire mode shows on the ammo HUD and in the tooltip. SEMI and BURST read every click (even very fast ones),
so quick clicking never drops shots. Drum magazines are modelled with the drum lying flat under the gun.

An empty gun + left click starts a reload by itself. Switching away mid-reload cancels it.

### Aiming
- Hold right click to raise the gun to your eye. The sights line up with the centre of the screen, the view zooms
  slightly (MAC-10 x1.15, AR-15 x1.30), the crosshair hides, and recoil is calmer.
- While aiming you move at 60% speed and bullets spread less (MAC-10 x0.5, AR-15 x0.3). The server applies the spread
  reduction, so it counts in multiplayer too.
- Aiming drops when you open a screen, start reloading, or put the gun away.
- Right click is fully taken over while a gun is in your main hand, so it will not place blocks or use doors/items.

### Attachments screen
Drag the gun preview to rotate, scroll to zoom, right-click the preview to reset.
Drag a suppressor into the left slot and an extended/drum mag into the right slot; drag them back out
(or shift-click) to remove.

## Tuning how it looks in your hands (live, no rebuild)
    /gunhand show
    /gunhand set gunscale 1.3        bigger / smaller gun
    /gunhand set gunx 0.05           gunx guny gunz = move the gun, gunyaw gunpitch = rotate it
    /gunhand set rx 0.1              rx ry rz = move your RIGHT hand
    /gunhand set lx 0.9              lx ly lz = move your LEFT hand ("left 0" hides it)
    /gunhand set aimy -0.01          aimx aimy aimz = nudge the aimed position (added on top of the gun's own aim values)
    /gunhand reset
The AR-15 is much longer than the MAC-10, so its left hand usually needs `lz` adjusted.
When it looks right, run `/gunhand show` and bake the numbers into the defaults.

## Adding another gun
1. In `Guns.java` add a `GunDef` (damage, fire rate, mag sizes, ammo...) and add it to `ALL`. Chain `.modes(FireMode.AUTO, FireMode.SEMI, ...)` for a fire-mode selector (the first mode is the default).
   Its items register automatically: `<id>`, `<id>_suppressor`, `<id>_extended_mag`, `<id>_drum_mag`.
2. Chain `.aim(x, y, z, yaw, dist, zoom, spreadMul)` onto the `GunDef` to set up aiming:
   - `x y z`: how far (in blocks) the whole weapon slides so the sight sits in front of your eye
   - `yaw`: extra turn while aiming; -10 cancels the model's default 10 degree hip yaw
   - `dist`: how far in front of the camera the sight ends up (smaller = closer, bigger view of the gun)
   - `zoom`: field-of-view zoom (1.0 = none)
   - `spreadMul`: multiplier on bullet spread while aiming
   To get `x y z` for a new model: take the sight point in model pixels `p` (rear sight, or front blade for guns without one),
   then `S0 = (0.56, -0.52, -0.72) + t/16 + Ry(rot) * scale * (p/16 - 0.5)` using the model's `firstperson_righthand`
   `translation t`, `rotation` and `scale`, and use `(0, 0, -dist) - S0`. Then fine-tune with `/gunhand set aimx|aimy|aimz`.
3. Add models in `assets/gunworks/models/item/`: `<id>.json` (with the 5 `overrides`, like `mac10.json`), the 5 variants
   (`<id>_ext`, `_drum`, `_supp`, `_supp_ext`, `_supp_drum`) and the 3 attachment icons
   (`<id>_suppressor`, `<id>_extended_mag`, `<id>_drum_mag`). Make sure the model has a sight line to aim along.
4. Add names to `lang/en_us.json`.

## Project layout
    src/main/java/com/example/gunworks
        Gunworks, ModItems, ModTabs, ModMenus   registration
        Guns, GunDef, FireMode                  gun definitions (stats, aim setup, fire modes)
        GunItem, GunData, GunAttachments        the item, per-gun state, attachment state
        GunLogic, GunActionPacket, Network      server-side shooting/reloading/aim state, client -> server actions
        AttachmentMenu                          attachment slots (server side)
        client/ClientEvents                     input, recoil, aim state, FOV, ammo HUD
        client/FirstPersonRenderer              gun + arms in first person, aim pose
        client/HandTuning                       /gunhand live tuning
        client/ClientSetup                      keybinds, HUD layer, crosshair hiding
        client/AttachmentScreen                 3D attachment screen
    src/main/resources/assets/gunworks          models, textures, lang
    tools/gen_guns.py                           regenerates the AR-15 and M16 models and the shared texture (needs Python, Pillow, numpy)

## Notes
- Sounds are vanilla placeholders. Shooting is instant-hit (no bullet drop).
- The aim state is trusted from the client (it only affects spread), like crouching would be.
- Mod id is `gunworks` (Gunworks.java, mods.toml, settings.gradle, build.gradle, assets/gunworks).
- The AR-15 and M16 models share a 256x256 palette texture (`ar15.png`); run `python tools/gen_guns.py` from the repo root to regenerate them.
- The MAC-10 models were drawn by hand in Blockbench, so edit them there, not with the script.
