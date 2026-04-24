@echo off
setlocal enabledelayedexpansion

:: =========================================================================
:: DEPLOYMENT SCRIPT FOR TOMCAT (WAR)
:: =========================================================================

:: --- CONFIGURATION ---
set "TOMCAT_HOME=C:\Users\devuser\apache-tomcat-9.0.87"
set "WEBAPPS_DIR=%TOMCAT_HOME%\webapps"
set "BIN_DIR=%TOMCAT_HOME%\bin"
set "PROJECT_ROOT=%~dp0"
set "WAR_SOURCE=%PROJECT_ROOT%web\target\web-0.0.1-SNAPSHOT.war"
set "TARGET_WAR_NAME=set-aside-app.war"

echo [1/5] Cleaning and building project with Maven...
:: Check if mvnw exists, otherwise use mvn
if exist "%PROJECT_ROOT%mvnw.cmd" (
    call "%PROJECT_ROOT%mvnw.cmd" clean package -DskipTests
) else (
    call mvn clean package -DskipTests
)

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven build failed.
    exit /b %ERRORLEVEL%
)

echo [2/5] Stopping Tomcat if running...
:: Attempt to call shutdown script
if exist "%BIN_DIR%\shutdown.bat" (
    call "%BIN_DIR%\shutdown.bat"
    :: Give it a few seconds to release file locks
    timeout /t 5 /nobreak > nul
)

echo [3/5] Removing existing WAR and exploded folder...
if exist "%WEBAPPS_DIR%\%TARGET_WAR_NAME%" (
    del /f /q "%WEBAPPS_DIR%\%TARGET_WAR_NAME%"
    echo Removed old WAR.
)
set "FOLDER_NAME=%TARGET_WAR_NAME:.war=%"
if exist "%WEBAPPS_DIR%\%FOLDER_NAME%" (
    rd /s /q "%WEBAPPS_DIR%\%FOLDER_NAME%"
    echo Removed old exploded folder.
)

echo [4/5] Deploying new WAR to Tomcat...
if not exist "%WAR_SOURCE%" (
    echo [ERROR] WAR file not found at %WAR_SOURCE%
    exit /b 1
)
copy /y "%WAR_SOURCE%" "%WEBAPPS_DIR%\%TARGET_WAR_NAME%"

echo [5/5] Starting Tomcat...
if exist "%BIN_DIR%\startup.bat" (
    start "Tomcat Server" "%BIN_DIR%\startup.bat"
) else (
    echo [ERROR] Startup script not found in %BIN_DIR%
    exit /b 1
)

echo =========================================================================
echo DEPLOYMENT SUCCESSFUL
echo Application will be available at: http://localhost:8080/%FOLDER_NAME%
echo =========================================================================
pause
