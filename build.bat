@echo off
setlocal enabledelayedexpansion
echo Building E-Inventory Java Application...
if exist build rmdir /s /q build
if not exist build\classes mkdir build\classes
if not exist dist mkdir dist

dir /s /b src\*.java > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)

set "JAR_CMD=jar"
where jar >nul 2>&1
if errorlevel 1 (
    if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jar.exe" set "JAR_CMD=%JAVA_HOME%\bin\jar.exe"
)
if "!JAR_CMD!"=="jar" (
    where jar >nul 2>&1
    if errorlevel 1 (
        for /d %%D in ("C:\Program Files\Java\jdk*") do (
            if exist "%%D\bin\jar.exe" set "JAR_CMD=%%D\bin\jar.exe"
        )
    )
)

"!JAR_CMD!" cfe dist\EInventorySystem.jar com.einventory.Main -C build\classes .
if errorlevel 1 (
    echo Packaging JAR failed!
    exit /b 1
)

echo.
echo Build succeeded! Executable package created at: dist\EInventorySystem.jar
echo Run with: java -jar dist\EInventorySystem.jar
endlocal
