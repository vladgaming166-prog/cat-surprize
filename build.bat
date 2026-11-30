@echo off
setlocal EnableExtensions

rem Use this project's Java 21 JDK for the build only.
rem This does not change global Windows environment variables.
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"

cd /d "%~dp0"

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: Java 21 JDK was not found at:
    echo   %JAVA_HOME%
    echo.
    echo Install Eclipse Temurin / Adoptium JDK 21 at that exact path,
    echo then run build.bat again. Global PATH and JAVA_HOME are left unchanged.
    exit /b 1
)

echo Using Java from:
echo   %JAVA_HOME%
"%JAVA_HOME%\bin\java.exe" -version
echo.

echo Building ExtraAbilitiesV4...
call "%~dp0gradlew.bat" --no-daemon -Dorg.gradle.java.home="%JAVA_HOME%" build
set "BUILD_EXIT=%ERRORLEVEL%"

if not "%BUILD_EXIT%"=="0" (
    echo.
    echo Build failed with exit code %BUILD_EXIT%.
    exit /b %BUILD_EXIT%
)

echo.
echo BUILD SUCCESSFUL
echo The mod JAR is in:
echo   %cd%\build\libs\
dir /b "build\libs\*.jar"
exit /b 0
