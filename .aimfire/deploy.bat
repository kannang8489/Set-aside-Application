@echo off
echo ========================================
echo Starting ReactJS + Spring Boot Development Servers
echo ========================================

REM Load environment variables from .env file
cd ..
if exist .env (
    for /f "usebackq tokens=1,* delims==" %%a in (".env") do (
        set "%%a=%%b"
    )
)

REM Start both servers (blocking - runs sequentially)
echo.
echo Starting Spring Boot server on port %SERVER_PORT%...
start "Spring Boot Server" cmd /k "mvnw spring-boot:run"

timeout /t 5 /nobreak >nul

echo Starting React client on port 5173...
cd client
start "React Client" cmd /k "npm run dev"

cd ..\.aimfire
echo.
echo ========================================
echo Both servers started!
echo React Client: http://localhost:5173
echo Spring Boot API: http://localhost:%SERVER_PORT%
echo ========================================
