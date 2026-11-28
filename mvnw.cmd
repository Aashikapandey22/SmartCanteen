@REM ----------------------------------------------------------------------------
@REM Maven Wrapper script for Windows
@REM ----------------------------------------------------------------------------
@echo off
setlocal
set "DIR=%~dp0"
if exist "%DIR%\.mvn\wrapper\maven-wrapper.properties" (
    powershell -Command "mvn %*"
)
