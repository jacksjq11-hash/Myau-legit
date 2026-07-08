# ArmorStatus

`ArmorStatus` is a Render category module that displays the local player's equipped armor as a vertical HUD list using the same compact rectangular style as `TargetHUD`.

Each row shows:

- The equipped armor item icon.
- The remaining durability percentage.
- A bottom durability bar that shrinks as the armor loses durability.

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
