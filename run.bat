@echo off
setlocal
if not exist dist\EInventorySystem.jar (
    call build.bat
    if errorlevel 1 exit /b 1
)
echo Launching E-Inventory System...
java -jar dist\EInventorySystem.jar
endlocal
