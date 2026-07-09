# ArmorStatus

`ArmorStatus` is a Render category module that displays the local player's equipped armor as a vertical HUD list using the same rounded HUD panel style as `TargetHUD`.

Each row shows:

- The equipped armor item icon.
- The trimmed armor item name, when `show-name` is enabled.
- The remaining durability percentage and bottom durability bar, when `show-durability` is enabled.

Empty armor slots are skipped.

## Settings

- `color`: `DEFAULT` uses durability health colors, `HUD` uses the HUD color cycle.
- `position-x`: `LEFT`, `MIDDLE`, or `RIGHT`.
- `position-y`: `TOP`, `MIDDLE`, or `BOTTOM`.
- `offset-x`: horizontal offset from the selected anchor.
- `offset-y`: vertical offset from the selected anchor.
- `scale`: HUD scale.
- `background`: row background opacity.
- `outline`: draw a colored outline like TargetHUD.
- `shadow`: draw text shadow.
- `show-name`: show the armor item name.
- `show-durability`: show the durability percentage and bar.
