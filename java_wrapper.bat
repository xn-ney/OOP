@echo off
setlocal enabledelayedexpansion
echo === JAVAW WRAPPER === > "%~dp0java_wrapper.log"
echo %DATE% %TIME% >> "%~dp0java_wrapper.log"
echo CMDLINE: %* >> "%~dp0java_wrapper.log"

rem Log each argument
set idx=0
for %%a in (%*) do (
    echo ARG[!idx!]: %%a >> "%~dp0java_wrapper.log"
    set /a idx+=1
)

rem Pass through to real java
"C:\Users\lopez\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_21.0.10.v20260205-0638\jre\bin\java.exe" %*
set EXITCODE=%ERRORLEVEL%
echo EXIT CODE: %EXITCODE% >> "%~dp0java_wrapper.log"
exit /b %EXITCODE%
