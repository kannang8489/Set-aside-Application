@echo off
set ROOT_DIR=%~dp0..
set JAVA_HOME=C:\Progra~1\Java\jdk-21
set PATH=%JAVA_HOME%\bin;%PATH%
echo ========================================
echo ReactJS + Spring Boot Compilation
echo ========================================

REM Step 1: Setup environment variables
echo.
echo [1/5] Setting up environment variables...
powershell -ExecutionPolicy Bypass -File "%~dp0setup_env.ps1"
if %errorlevel% neq 0 (
    echo Failed to setup environment variables
    exit /b %errorlevel%
)

REM Step 2: Install client dependencies
echo.
echo [2/5] Installing client dependencies...
cd /d "%ROOT_DIR%\client"
call npm install
if %errorlevel% neq 0 (
    echo Failed to install client dependencies
    exit /b %errorlevel%
)

REM Step 3: Lint client code
echo.
echo [3/5] Linting client code...
call npm run lint
if %errorlevel% neq 0 (
    echo Client linting failed
    exit /b %errorlevel%
)

REM Step 4: Build client
echo.
echo [4/5] Building client...
call npm run build
if %errorlevel% neq 0 (
    echo Client build failed
    exit /b %errorlevel%
)

REM Step 5: Build Spring Boot application
echo.
echo [5/5] Building Spring Boot application...
cd /d "%ROOT_DIR%"
call mvnw clean package -DskipTests
if %errorlevel% neq 0 (
    echo Spring Boot build failed
    exit /b %errorlevel%
)

echo.
echo ========================================
echo Compilation completed successfully!
echo ========================================
