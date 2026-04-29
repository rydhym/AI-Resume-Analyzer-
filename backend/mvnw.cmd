@REM Maven Wrapper for Windows - handles paths with special characters
@echo off

set "WDIR=%~dp0.mvn\wrapper"
set "WJAR=%WDIR%\maven-wrapper.jar"
set "WURL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"

if not exist "%WDIR%" mkdir "%WDIR%"

if exist "%WJAR%" goto RUN_MAVEN

echo Downloading Maven Wrapper...
powershell -Command "Invoke-WebRequest -Uri '%WURL%' -OutFile '%WJAR%'"
if exist "%WJAR%" goto RUN_MAVEN

echo [ERROR] Download failed. Download manually from:
echo   %WURL%
exit /b 1

:RUN_MAVEN
set "JAVACMD=java"
if defined JAVA_HOME set "JAVACMD=%JAVA_HOME%\bin\java"

echo Using: %JAVACMD%
"%JAVACMD%" -jar "%WJAR%" %*
exit /b %errorlevel%
