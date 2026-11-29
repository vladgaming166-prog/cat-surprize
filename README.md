# Cat Surprise

A Fabric mod for Minecraft **1.21.11** that opens a desktop window with a cute cat whenever the game launches.

Window title: **YOU HAVE BEEN CAT-IFIED!**

The cat PNG is packed inside the mod JAR. Nothing extra has to be installed besides Fabric Loader and this mod.

## Requirements

- Windows 10 or Windows 11
- Minecraft 1.21.11
- [Fabric Loader](https://fabricmc.net/use/) for 1.21.11
- Java 21 JDK at:

  `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`

Java 8 is not supported. `build.bat` points Gradle at that JDK for the build only. It does not change global Windows environment variables.

## Build

1. Install the JDK at the path above.
2. Double-click `build.bat`, or run it from Command Prompt in this folder.
3. Wait until the script prints `BUILD SUCCESSFUL`.
4. Copy the remapped mod JAR from `build/libs/`. Use `cat-surprise-1.0.0.jar` (not `-sources` or `-dev`).

`build.bat` runs `gradlew.bat build` and leaves the finished JAR in `build/libs/`.

On Linux or macOS you can build with the same Gradle wrapper:

```bash
./gradlew build
```

## Download

Ready-to-install mod JAR (Minecraft 1.21.11, Fabric):

https://github.com/vladgaming166-prog/cat-surprize/raw/cursor/cat-surprise-mod-a1f4/dist/cat-surprise-1.0.0.jar

Copy that file into `%appdata%\.minecraft\mods`. Fabric API is not required.

## Install in Minecraft

1. Install Minecraft 1.21.11.
2. Install Fabric Loader for 1.21.11 (Fabric API is not required).
3. Copy `build/libs/cat-surprise-1.0.0.jar` into your `mods` folder:

   `%appdata%\.minecraft\mods`

4. Launch Minecraft with the Fabric 1.21.11 profile.

When the client starts, Fabric initializes the mod, the embedded cat PNG is loaded from the JAR, and a separate Swing window appears asynchronously so Minecraft startup is not frozen. If a desktop is unavailable (headless server, missing display, and similar), the mod logs a warning and the game continues.

## Project layout

| Path | Purpose |
| --- | --- |
| `src/main/java/com/catsurprise/CatSurpriseClient.java` | Client entrypoint that opens the Swing window |
| `src/main/resources/fabric.mod.json` | Fabric mod metadata |
| `src/main/resources/assets/cat-surprise/cat.png` | Embedded cat image shown in the window |
| `src/main/resources/assets/cat-surprise/icon.png` | Mod menu / JAR icon |
| `build.bat` | Windows build using the specified Java 21 JDK |
| `gradlew` / `gradlew.bat` | Gradle wrapper |

## License

MIT
