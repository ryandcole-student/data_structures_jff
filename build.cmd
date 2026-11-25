@echo off
setlocal enabledelayedexpansion

:: Config
set SRC_DIR=.
set BUILD_DIR=build

:: Clean build directory
if exist %BUILD_DIR% rmdir /s /q %BUILD_DIR%
mkdir %BUILD_DIR%

:: Find main class file
echo Searching for main class...
set MAIN_CLASS=
set MAIN_PACKAGE=
set MAIN_FILE=

for /r %SRC_DIR% %%f in (*.java) do (
    findstr /c:"public static void main" "%%f" >nul
    if !errorlevel! == 0 (
        set MAIN_FILE=%%f
        set MAIN_CLASS=%%~nf
        goto :foundMain
    )
)

:foundMain
if "%MAIN_CLASS%"=="" (
    echo ERROR: No main method found.
    exit /b 1
)

echo Found main file: %MAIN_FILE%

:: Extract package name (if exists)
for /f "tokens=2 delims= " %%p in ('findstr /r "^package " "%MAIN_FILE%"') do (
    set MAIN_PACKAGE=%%p
)

:: Remove semicolon from package
if defined MAIN_PACKAGE (
    set MAIN_PACKAGE=%MAIN_PACKAGE:;=%
    set FULL_MAIN_CLASS=%MAIN_PACKAGE%.%MAIN_CLASS%
) else (
    set FULL_MAIN_CLASS=%MAIN_CLASS%
)

echo Main class: %FULL_MAIN_CLASS%

:: Collect all source files
set FILES=
for /r %SRC_DIR% %%f in (*.java) do (
    set FILES=!FILES! "%%f"
)

:: Compile
echo Compiling...
javac -d %BUILD_DIR% !FILES!
if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

:: Create manifest
(
echo Main-Class: %FULL_MAIN_CLASS%
) > manifest.txt

:: Create JAR
echo Creating JAR...
jar cfm run.jar manifest.txt -C %BUILD_DIR% .
if errorlevel 1 (
    echo JAR creation failed.
    exit /b 1
)

copy data build

:: Cleanup
del manifest.txt

echo Done! Output: run.jar
endlocal
