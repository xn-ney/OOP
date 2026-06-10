@echo off
setlocal enabledelayedexpansion

set "FX_LIB=C:\Users\lopez\eclipse-workspace\OOP\lib"

REM Find real java.exe (same dir as this script, or PATH)
set "WRAPPER_DIR=%~dp0"
set "REAL_JAVA="

REM Look for java.exe starting from wrapper's directory, going up
set "CANDIDATE=%~dp0"
:loop
if exist "!CANDIDATE!bin\java.exe" (
    set "REAL_JAVA=!CANDIDATE!bin\java.exe"
    goto :found
)
if exist "!CANDIDATE!..\bin\java.exe" (
    set "REAL_JAVA=!CANDIDATE!..\bin\java.exe"
    goto :found
)
set "CANDIDATE=!CANDIDATE!..\"
if "!CANDIDATE!"=="!CANDIDATE:~0,3!" goto :notfound
goto :loop

:notfound
where java.exe >nul 2>&1
if %errorlevel% equ 0 (
    set "REAL_JAVA=java.exe"
    goto :found
)
echo ERROR: Cannot find java.exe
exit /b 1

:found
REM Build command: insert FX_LIB into module path before any -p argument
set "ARGS="
set "FOUND_P=0"
set "FOUND_MP=0"
:parse
if "%~1"=="" goto :done
set "arg=%~1"
if /i "!arg!"=="-p" (
    set "FOUND_P=1"
    set "ARGS=!ARGS! -p "!FX_LIB!;%~2""
    shift
    shift
    goto :parse
)
if /i "!arg!"=="--module-path" (
    set "FOUND_MP=1"
    set "ARGS=!ARGS! --module-path "!FX_LIB!;%~2""
    shift
    shift
    goto :parse
)
set "ARGS=!ARGS! "!arg!""
shift
goto :parse

:done
REM If -p wasn't found, prepend our own module-path
if "!FOUND_P!"=="0" if "!FOUND_MP!"=="0" set "ARGS=--module-path "!FX_LIB!" --add-modules javafx.controls,javafx.fxml !ARGS!"

"!REAL_JAVA!" !ARGS!
exit /b %errorlevel%
