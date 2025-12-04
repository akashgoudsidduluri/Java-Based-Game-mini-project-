@echo off
setlocal
set SRC_DIR=src
set OUT_DIR=out

if exist "%OUT_DIR%" rd /s /q "%OUT_DIR%"
mkdir "%OUT_DIR%"

del sources.txt 2>nul
for /R "%SRC_DIR%" %%f in (*.java) do @echo %%f>>sources.txt

echo Compiling...
javac -d "%OUT_DIR%" @sources.txt
if errorlevel 1 (
  echo Compilation failed.
  del sources.txt
  exit /b 1
)

echo Running...
java -cp "%OUT_DIR%" Main

del sources.txt
endlocal