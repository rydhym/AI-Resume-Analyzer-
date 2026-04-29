# Run script for Resume AI Backend (PowerShell)
# Downloads Maven automatically if not installed

$ErrorActionPreference = "Stop"
$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$mavenDir = Join-Path $projectDir ".maven"
$mavenBin = Join-Path $mavenDir "apache-maven-3.9.6\bin\mvn.cmd"
$mavenZip = Join-Path $projectDir ".maven-download.zip"
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"

Write-Host ""
Write-Host "  ==============================" -ForegroundColor Cyan
Write-Host "   Resume AI - Starting Backend" -ForegroundColor Cyan
Write-Host "  ==============================" -ForegroundColor Cyan
Write-Host ""

# Find Java
$javaCmd = "java"
if ($env:JAVA_HOME) {
    $javaCmd = Join-Path $env:JAVA_HOME "bin\java.exe"
}
$javaCheck = Get-Command $javaCmd -ErrorAction SilentlyContinue
if (-not $javaCheck) {
    $javaCheck = Get-Command "java" -ErrorAction SilentlyContinue
    if ($javaCheck) { $javaCmd = "java" }
}
if (-not $javaCheck) {
    Write-Host "  [ERROR] Java not found! Install Java 17+" -ForegroundColor Red
    exit 1
}
Write-Host "  Java found: $javaCmd" -ForegroundColor Green

# Check if Maven is already in PATH
$mvnInPath = Get-Command "mvn" -ErrorAction SilentlyContinue

if ($mvnInPath) {
    Write-Host "  Maven found in PATH" -ForegroundColor Green
    $mvnCmd = "mvn"
} elseif (Test-Path $mavenBin) {
    Write-Host "  Using local Maven" -ForegroundColor Green
    $mvnCmd = $mavenBin
} else {
    Write-Host "  Maven not found. Downloading Apache Maven 3.9.6..." -ForegroundColor Yellow
    Write-Host "  (This is a one-time download ~10MB)" -ForegroundColor Yellow
    
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $mavenUrl -OutFile $mavenZip
    
    Write-Host "  Extracting..." -ForegroundColor Yellow
    if (-not (Test-Path $mavenDir)) {
        New-Item -ItemType Directory -Path $mavenDir -Force | Out-Null
    }
    Expand-Archive -Path $mavenZip -DestinationPath $mavenDir -Force
    Remove-Item $mavenZip -Force
    
    if (Test-Path $mavenBin) {
        Write-Host "  Maven installed locally." -ForegroundColor Green
        $mvnCmd = $mavenBin
    } else {
        Write-Host "  [ERROR] Maven extraction failed." -ForegroundColor Red
        exit 1
    }
}

# Set JAVA_HOME if not set
if (-not $env:JAVA_HOME) {
    $env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $javaCmd)
    Write-Host "  Set JAVA_HOME: $env:JAVA_HOME" -ForegroundColor Green
}

Write-Host ""
Write-Host "  Starting Spring Boot..." -ForegroundColor Yellow
Write-Host "  (First run downloads dependencies ~3-5 min)" -ForegroundColor Yellow
Write-Host ""

Set-Location $projectDir
& $mvnCmd spring-boot:run
