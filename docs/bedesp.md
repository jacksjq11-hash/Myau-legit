# BedESP

`BedESP` is listed under the Render category in the click GUI.

## Surroundings

The `surroundings` switch shows bed defense block icons above the bed.

When enabled, BedESP checks the top face of each defense layer above the two bed blocks. Layer 1 reads the blocks at bed Y + 1 over the bed footprint, layer 2 reads bed Y + 2 over that footprint expanded by one block, and each later layer expands one more block.

Each displayed icon row is one defense layer, ordered from the bed upward. For example, if the first layer is obsidian and the second layer is wool, the label area shows an obsidian icon and then a wool icon above it. Blocks below the bed are never scanned or displayed.
