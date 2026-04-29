@echo off
title Resume AI Analyzer
echo.
echo  ================================================
echo   Resume AI Analyzer - Capstone Project
echo  ================================================
echo.

REM Check if Java is available
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo  [ERROR] Java not found! Install Java 17+ first.
    echo  Download: https://adoptium.net/
    pause
    exit /b 1
)

echo  [1/3] Starting Spring Boot backend...
echo        (First run downloads dependencies - may take a few minutes)
echo.

REM Start backend in a new window
start "Resume AI - Backend" cmd /c "cd /d "%~dp0backend" && mvnw.cmd spring-boot:run"

echo  [2/3] Waiting for backend to start (30 seconds)...
timeout /t 30 /nobreak >nul

echo  [3/3] Starting React frontend...
echo.
start "Resume AI - Frontend" cmd /c "cd /d "%~dp0frontend" && npm start"

echo.
echo  ================================================
echo   Both servers starting!
echo   Backend:  http://localhost:8080
echo   Frontend: http://localhost:3000
echo  ================================================
echo.
echo  Press any key to exit this launcher...
pause >nul
