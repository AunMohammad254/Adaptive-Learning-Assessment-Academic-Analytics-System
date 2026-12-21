<#
.SYNOPSIS
  Builds a native Windows AdaptiveLearn.exe portable bundle (with bundled JRE 21)
  using JDK 21's built-in jpackage tool — no Java installation required for end users.
#>
$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
Set-Location $repoRoot

$version = "1.0.0"
$appName = "AdaptiveLearn"
$stagingDir = Join-Path $repoRoot "target\jpackage-input"
$distDir = Join-Path $repoRoot "target\dist"
$zipPath = Join-Path $repoRoot "target\AdaptiveLearn-v$version-win-portable.zip"
$icoPath = Join-Path $repoRoot "src\main\resources\images\adaptivelearn.ico"

Write-Host "1/4 Building shaded runnable JAR..." -ForegroundColor Cyan
mvn -q package -DskipTests
if ($LASTEXITCODE -ne 0) { throw "Maven package failed." }

Write-Host "2/4 Preparing jpackage input directory..." -ForegroundColor Cyan
Remove-Item -Path $stagingDir, $distDir, $zipPath -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path $stagingDir, $distDir | Out-Null
Copy-Item -Path (Join-Path $repoRoot "target\adaptivelearn-runnable.jar") -Destination $stagingDir

Write-Host "3/4 Running jpackage (native Windows .exe + bundled JRE 21)..." -ForegroundColor Cyan
jpackage `
  --type app-image `
  --name $appName `
  --app-version $version `
  --vendor "AdaptiveLearn" `
  --description "Adaptive Learning, Assessment & Academic Analytics System" `
  --icon $icoPath `
  --input $stagingDir `
  --main-jar adaptivelearn-runnable.jar `
  --main-class com.adaptivelearning.Launcher `
  --dest $distDir

if ($LASTEXITCODE -ne 0) { throw "jpackage failed." }

Write-Host "4/4 Creating portable ZIP archive..." -ForegroundColor Cyan
Compress-Archive -Path (Join-Path $distDir $appName) -DestinationPath $zipPath -Force

$exe = Get-Item (Join-Path $distDir "$appName\$appName.exe")
$zip = Get-Item $zipPath
Write-Host ""
Write-Host "SUCCESS!" -ForegroundColor Green
Write-Host "  Native EXE : $($exe.FullName) ($([math]::Round($exe.Length/1KB, 1)) KB)"
Write-Host "  Portable ZIP: $($zip.FullName) ($([math]::Round($zip.Length/1MB, 1)) MB)"
