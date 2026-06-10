@echo off
setlocal enabledelayedexpansion

set JAVA=C:\Users\lopez\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_21.0.10.v20260205-0638\jre\bin\java.exe
set LIB=C:\Users\lopez\eclipse-workspace\OOP\lib
set BIN=C:\Users\lopez\eclipse-workspace\OOP\bin

set CP=%BIN%
for %%j in ("%LIB%\*.jar") do set CP=!CP!;%%j

echo Starting Inventory Management System...
"%JAVA%" --module-path "%LIB%" --add-modules javafx.controls,javafx.fxml -cp "%CP%" inventory.App

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application exited with code %ERRORLEVEL%
    echo If you see a graphics error, make sure you have a display connected.
    echo Try running without --module-path if using classpath-only approach.
)

endlocal
