# Myau-legit

Personal hobby fork of the Myau/OpenMyau client codebase. This repository is kept for private tinkering, UI experiments, and local client-side feature changes.

## Base

- Base client: [OpenMyau-Fix](https://github.com/Mornly/OpenMyau-Fix)
- OpenMyau-Fix developer: [Mornly](https://github.com/Mornly)
- Original upstream: [OpenMyau](https://github.com/60124808866/OpenMyau)
- Based on: OpenMyau-20250910

Additional code references kept from the base project:

- [Leader Client](https://github.com/Mornly/LeaderClient)
- [OpenMyau-Plus](https://github.com/IamNespola/OpenMyau-Plus)
- [MyauReborn](https://github.com/Infinity114514/MyauReborn)

## Changes In This Fork

- Renamed the local build output to `MyauLegit`.
- Restyled `TargetHUD`, `ArmorStatus`, and `BuffEffects` with cleaner rounded panels.
- Added a ClickGUI paintbrush entry for an in-game HUD position editor.
- Made draggable HUD sections for `TargetHUD`, `ArmorStatus`, and `BuffEffects`.
- Added `ArmorStatus` options to hide armor names and durability text, with compact layout handling.
- Added a `KillAura` held-item orbit visual that renders the local player's held item model around the target.
- Smoothed `KillAura` rotations when the target changes or the module is disabled, reducing sudden snap-back.
- Changed `KillAura` AutoBlock `Legit` mode to a manual-use style that only respects the player's real right-click blocking input.

## Notes

This is not an official OpenMyau/OpenMyau-Fix release. It is a personal modified build for experimenting and playing around with the client code.

Build and run notes are in [`docs/build-and-run.md`](docs/build-and-run.md).
