@echo off
cd /d "%~dp0"
if exist "C:\Program Files\Java\jdk-21\bin\javaw.exe" (
    start "" "C:\Program Files\Java\jdk-21\bin\javaw.exe" -jar "%~dp0FamilyGrid.jar"
) else (
    start "" javaw -jar "%~dp0FamilyGrid.jar"
)
