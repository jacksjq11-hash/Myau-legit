# BuffEffects

`BuffEffects` is a Render category module that displays the local player's active potion effects as a vertical HUD list using the same compact rectangular style as `TargetHUD`.

Each row shows:

- The potion icon on the left.
- The localized potion name and amplifier level.
- The remaining duration.
- A bottom duration bar using either the potion color or the HUD color; the bar shrinks as the effect's remaining time gets shorter.

## Settings

- `color`: `DEFAULT` uses the potion color, `HUD` uses the HUD color cycle.
- `position-x`: `LEFT`, `MIDDLE`, or `RIGHT`.
- `position-y`: `TOP`, `MIDDLE`, or `BOTTOM`.
- `offset-x`: horizontal offset from the selected anchor.
- `offset-y`: vertical offset from the selected anchor.
- `scale`: HUD scale.
- `background`: row background opacity.
- `outline`: draw a colored outline like TargetHUD.
- `shadow`: draw text shadow.
