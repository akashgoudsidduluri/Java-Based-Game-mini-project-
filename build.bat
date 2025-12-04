@echo off
setlocal
call run.bat
if errorlevel 1 (
  echo Build failed.
  exit /b 1
)

set OUT_DIR=out
set JAR=SpaceShooterPackE.jar

if exist "%JAR%" del "%JAR%"
cd "%OUT_DIR%"
jar cfe ..\%JAR% Main *
cd ..
echo Created %JAR%
endlocal