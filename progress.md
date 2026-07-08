## 2026-07-07 - Task: Build and start OpenMyau-Fix
### What was done
- Cloned `https://github.com/Mornly/OpenMyau-Fix` into `E:\VibeCoding\myau-legit`.
- Adjusted the Gradle runtime compatibility so the Forge 1.8.9 development client can start locally.
- Added a short build and run note for future use.

### Testing
- `.\gradlew.bat build` completed successfully.
- `.\gradlew.bat runClient --stacktrace` started the Minecraft 1.8.9 client with Temurin Java 8.
- Verified the running Java process and startup log; the log reached Forge load completion and local world startup.

### Notes
- `build.gradle.kts`: downgraded Shadow to the Gradle 7 compatible line and bound `JavaExec` tasks to Java 8.
- `gradle/wrapper/gradle-wrapper.properties`: pinned the wrapper to Gradle 7.6.4 so Loom 0.10.x `runClient` can execute.
- `docs/build-and-run.md`: documented the build and run commands plus the version pinning reason.
- `progress.md`: recorded this task and verification evidence.
- Rollback: run `git restore build.gradle.kts gradle/wrapper/gradle-wrapper.properties docs/build-and-run.md progress.md` from `E:\VibeCoding\myau-legit`.

## 2026-07-07 - Task: Rename build output and add BedESP surroundings display
### What was done
- Renamed the build output to `MyauLegit` and changed the project version to `0.1`.
- Added a `surroundings` switch to BedESP for showing defense block layers above beds.
- The BedESP surroundings scan starts at the bed Y level and excludes any blocks below the bed.

### Testing
- `.\gradlew.bat clean build` completed successfully.
- Verified `build/libs/MyauLegit-0.1.jar` was generated.
- Verified generated `version.json` and `mcmod.info` inside the jar both contain version `0.1`.
- Verified the old build output name no longer appears outside `.git`.

### Notes
- `gradle.properties`: changed `version` to `0.1` and `jarName` to `MyauLegit`.
- `docs/build-and-run.md`: updated the documented jar name.
- `docs/bedesp.md`: documented the new BedESP `surroundings` switch.
- `src/main/java/myau/module/modules/BedESP.java`: added the `surroundings` property, layered defense scanning, and above-bed text rendering.
- `progress.md`: recorded this task and verification evidence.
- Rollback: run `git restore gradle.properties docs/build-and-run.md src/main/java/myau/module/modules/BedESP.java progress.md` and delete `docs/bedesp.md` from `E:\VibeCoding\myau-legit`.

## 2026-07-07 - Task: Fix BedESP surroundings display
### What was done
- Replaced the broad surroundings shell scan with a narrow continuous layer check directly above the two bed blocks.
- Changed the surroundings display from block-name text to item icons.
- Prevented normal terrain, leaves, and other nearby world blocks from being treated as bed defense layers.

### Testing
- `.\gradlew.bat build` completed successfully.

### Notes
- `src/main/java/myau/module/modules/BedESP.java`: now derives displayed layers from the blocks directly above the bed and renders those layers as item icons.
- `docs/bedesp.md`: updated the surroundings behavior documentation from text labels to icon rows.
- `progress.md`: recorded this fix and verification evidence.
- Rollback: run `git restore src/main/java/myau/module/modules/BedESP.java docs/bedesp.md progress.md` from `E:\VibeCoding\myau-legit`.

## 2026-07-08 - Task: Fix BedESP surroundings only showing first layer
### What was done
- Changed BedESP surroundings detection from sampling only the two blocks directly above the bed to sampling each expanded layer top face.
- Layer 1 now reads the bed footprint at bed Y + 1; layer 2 reads the expanded footprint at bed Y + 2; later layers keep expanding outward.

### Testing
- `.\gradlew.bat build` completed successfully.

### Notes
- `src/main/java/myau/module/modules/BedESP.java`: changed layer detection so second and later outer defense layers can be displayed as icon rows.
- `docs/bedesp.md`: updated the documented layer detection rule.
- `progress.md`: recorded this task and verification evidence.
- Rollback: run `git restore src/main/java/myau/module/modules/BedESP.java docs/bedesp.md progress.md` from `E:\VibeCoding\myau-legit`.

## 2026-07-08 - Task: Add Render BuffEffects HUD
### What was done
- Added a `BuffEffects` Render module that displays the local player's active potion effects in a vertical list.
- Each row renders a potion icon, localized effect name, amplifier level, and remaining duration.
- Added configurable position, offsets, scale, and background opacity.

### Testing
- `.\gradlew.bat build` was attempted but did not complete because the current worktree contains an unrelated untracked Fabric entry file at `src/main/java/myau/fabric/FabricClientInit.java` that imports missing `net.fabricmc.api.ClientModInitializer`.
- Static checks confirmed `BuffEffects` is registered in `Myau` and added to the ClickGUI Render module list.

### Notes
- `src/main/java/myau/module/modules/BuffEffects.java`: added the new vertical local-player buff HUD module.
- `src/main/java/myau/Myau.java`: registered `BuffEffects` with the module manager.
- `src/main/java/myau/ui/ClickGui.java`: added `BuffEffects` to the Render category.
- `docs/buff-effects.md`: documented the new module and settings.
- `progress.md`: recorded this task and the build blocker.
- Rollback: delete `src/main/java/myau/module/modules/BuffEffects.java`, run `git restore src/main/java/myau/Myau.java src/main/java/myau/ui/ClickGui.java progress.md`, and delete `docs/buff-effects.md` from `E:\VibeCoding\myau-legit`.

## 2026-07-08 - Task: Restore Forge build and run client
### What was done
- Updated the Forge build path to ignore the Fabric entry files that are not available in this Forge 1.8.9 project.
- Rebuilt the project and started the development Minecraft client.

### Testing
- `.\gradlew.bat build` completed successfully.
- `.\gradlew.bat runClient --stacktrace` was started and remained running.
- Verified the Java 8 Minecraft client process is running from the project launch.

### Notes
- `build.gradle.kts`: excluded `myau/fabric/**` from Java compilation and `fabric.mod.json` from Forge resources.
- `docs/build-and-run.md`: documented the Forge build exclusions.
- `progress.md`: recorded this task and verification evidence.
- Rollback: run `git restore build.gradle.kts docs/build-and-run.md progress.md` from `E:\VibeCoding\myau-legit`.

## 2026-07-08 - Task: Match BuffEffects to TargetHUD style
### What was done
- Changed `BuffEffects` from a rounded circular-card style to the same compact rectangular HUD style used by `TargetHUD`.
- Added `TargetHUD`-style anchors, color mode, outline, shadow, background, and bottom accent bar behavior.

### Testing
- `.\gradlew.bat build` completed successfully.

### Notes
- `src/main/java/myau/module/modules/BuffEffects.java`: restyled each buff row to match TargetHUD's 27px rectangular layout with left icon, two text rows, and bottom accent bar.
- `docs/buff-effects.md`: updated the settings and style description.
- `progress.md`: recorded this task and verification evidence.
- Rollback: run `git restore src/main/java/myau/module/modules/BuffEffects.java docs/buff-effects.md progress.md` from `E:\VibeCoding\myau-legit`.

## 2026-07-08 - Task: Fix BuffEffects row shadow stacking
### What was done
- Fixed `BuffEffects` row rendering so each effect draws its background, outline, icon, text, and text shadow inside its own translated row space.
- Avoided changing the shared `RenderUtil.drawOutlineRect` helper because the issue only affected the new multi-row BuffEffects usage.

### Testing
- `.\gradlew.bat build` completed successfully.
- `git diff --check` completed without whitespace errors; it only reported existing CRLF/LF conversion warnings for already modified files.

### Notes
- `src/main/java/myau/module/modules/BuffEffects.java`: translated each row before drawing and switched row internals to local coordinates so background/shadow layers no longer stack on the first effect.
- `progress.md`: recorded this fix and verification evidence.
- Rollback: delete `src/main/java/myau/module/modules/BuffEffects.java` if reverting the whole BuffEffects feature, or restore it from the previous saved version before this entry; restore `progress.md` from your preferred checkpoint if needed.

## 2026-07-08 - Task: Restart client after BuffEffects row shadow fix
### What was done
- Restarted the Forge 1.8.9 development client from `E:\VibeCoding\myau-legit` so the BuffEffects rendering fix is loaded by the running game.

### Testing
- `.\gradlew.bat runClient --stacktrace` started successfully.
- `run/logs/latest.log` shows Forge loaded successfully and the local player joined an integrated world.

### Notes
- `progress.md`: recorded the client restart verification.
- Rollback: no source rollback is required for this runtime action; close the launched development client process if you want to stop it.

## 2026-07-08 - Task: Make BuffEffects duration bar dynamic
### What was done
- Changed the BuffEffects bottom bar from a fixed full-width accent bar to a live remaining-duration bar.
- The bar now shrinks as each active potion effect's remaining time gets shorter and resets when that effect is refreshed or reapplied.
- Restarted the Forge 1.8.9 development client so the running game loads the updated BuffEffects code.

### Testing
- `.\gradlew.bat build` completed successfully.
- `git diff --check` completed without whitespace errors; it only reported existing CRLF/LF conversion warnings for already modified files.
- `.\gradlew.bat runClient --stacktrace` started successfully, and `run/logs/latest.log` shows Forge loaded successfully and the local player joined an integrated world.

### Notes
- `src/main/java/myau/module/modules/BuffEffects.java`: tracks the observed maximum duration per potion effect and renders the colored bottom bar proportionally to remaining duration.
- `docs/buff-effects.md`: documented that the bottom bar now shrinks with remaining effect time.
- `progress.md`: recorded this behavior change and verification evidence.
- Rollback: restore `src/main/java/myau/module/modules/BuffEffects.java`, `docs/buff-effects.md`, and `progress.md` from the previous checkpoint if this behavior should be reverted.

## 2026-07-08 - Task: Add TargetHUD-style ArmorStatus
### What was done
- Added an `ArmorStatus` Render module for the local player's equipped armor.
- Each equipped armor piece is displayed as a TargetHUD-style row with the item icon, durability percentage, and a durability bar.
- Empty armor slots are skipped, and the durability bar updates from the item's current damage value.
- Registered the module in the module manager and ClickGUI Render category, then restarted the Forge 1.8.9 development client.

### Testing
- `.\gradlew.bat build` completed successfully.
- `git diff --check` completed without whitespace errors; it only reported existing CRLF/LF conversion warnings for already modified files.
- `.\gradlew.bat runClient --stacktrace` started successfully, and `run/logs/latest.log` shows Forge loaded successfully and the local player joined an integrated world.

### Notes
- `src/main/java/myau/module/modules/ArmorStatus.java`: added the new armor durability HUD renderer.
- `src/main/java/myau/Myau.java`: registered `ArmorStatus` with the module manager.
- `src/main/java/myau/ui/ClickGui.java`: added `ArmorStatus` to the Render category.
- `docs/armor-status.md`: documented the new module and settings.
- `progress.md`: recorded this feature and verification evidence.
- Rollback: delete `src/main/java/myau/module/modules/ArmorStatus.java` and `docs/armor-status.md`, then restore `src/main/java/myau/Myau.java`, `src/main/java/myau/ui/ClickGui.java`, and `progress.md` from the previous checkpoint.
