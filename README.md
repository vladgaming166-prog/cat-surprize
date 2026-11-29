# Cat Surprise

A Fabric mod for Minecraft **1.21.11**.

On launch it opens a desktop window with the cat image and the message **rawrrrr**, then crashes Minecraft before the game opens with:

**Ohhhh ce..faci😈**

Closing the cat window (X / Alt+F4) brings it back. End the `javaw` process in Task Manager to actually close it.

## Requirements

- Windows 10 or Windows 11
- Minecraft 1.21.11
- [Fabric Loader](https://fabricmc.net/use/) for 1.21.11
- Java 21 JDK at:

  `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`

Java 8 is not supported. `build.bat` points Gradle at that JDK for the build only. It does not change global Windows environment variables.

## Download

https://github.com/vladgaming166-prog/cat-surprize/raw/cursor/cat-surprise-mod-a1f4/dist/cat-surprise-1.0.2.jar

Copy that file into `%appdata%\.minecraft\mods` and delete older `cat-surprise-*.jar` files. Fabric API is not required.

## Build

1. Install the JDK at the path above.
2. Double-click `build.bat`, or run it from Command Prompt in this folder.
3. Wait until the script prints `BUILD SUCCESSFUL`.
4. Copy `cat-surprise-1.0.2.jar` from `build/libs/` (not `-sources` or `-dev`).

```bash
./gradlew build
```

## Install in Minecraft

1. Install Minecraft 1.21.11 and Fabric Loader for 1.21.11.
2. Put `cat-surprise-1.0.2.jar` in `%appdata%\.minecraft\mods`.
3. Remove older Cat Surprise jars.
4. Launch the Fabric 1.21.11 profile.

## License

MIT
