# Build and Run

This project is a Minecraft Forge 1.8.9 mod built with Architectury Loom.

## Commands

Build the mod jar:

```powershell
.\gradlew.bat build
```

Start the development Minecraft client:

```powershell
.\gradlew.bat runClient
```

## Runtime Notes

- The Gradle wrapper is pinned to Gradle 7.6.4 because `runClient` from the Loom 0.10.x task set fails Gradle 8 task validation.
- Shadow is pinned to 7.1.2 because Shadow 8 requires Gradle 8.
- Minecraft 1.8.9 LaunchWrapper must run on Java 8. The Gradle script binds `JavaExec` tasks to the Java 8 toolchain, so the Gradle daemon can still run on the locally installed JDK 17 while the game client runs on Java 8.
- The Forge build excludes `myau/fabric/**` and `fabric.mod.json`; those files are not part of the Forge 1.8.9 build path.
- The build output jar is written to `build/libs/MyauLegit-0.1.jar`.
