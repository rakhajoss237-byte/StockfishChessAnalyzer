$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$GradleVersion = '8.9'
$GradleZipUrl = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
$ExpectedSha256 = 'd725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab'
$CacheRoot = Join-Path $env:LOCALAPPDATA 'StockfishChessAnalyzer\gradle'
$GradleHome = Join-Path $CacheRoot "gradle-$GradleVersion"
$GradleExe = Join-Path $GradleHome 'bin\gradle.bat'

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw 'Java tidak ditemukan. Install JDK 17 dan pastikan java ada di PATH.'
}
if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) {
    Write-Warning 'ANDROID_HOME/ANDROID_SDK_ROOT belum diatur. Pastikan Android SDK Platform 35 terpasang di Android Studio.'
}

if (-not (Test-Path $GradleExe)) {
    New-Item -ItemType Directory -Force -Path $CacheRoot | Out-Null
    $ZipPath = Join-Path $CacheRoot "gradle-$GradleVersion-bin.zip"
    Write-Host "Mengunduh Gradle $GradleVersion dari server resmi..."
    Invoke-WebRequest -Uri $GradleZipUrl -OutFile $ZipPath
    $ActualSha256 = (Get-FileHash -Algorithm SHA256 $ZipPath).Hash.ToLowerInvariant()
    if ($ActualSha256 -ne $ExpectedSha256) {
        Remove-Item $ZipPath -Force
        throw "Checksum Gradle tidak cocok. Expected $ExpectedSha256, actual $ActualSha256"
    }
    Expand-Archive -Path $ZipPath -DestinationPath $CacheRoot -Force
    Remove-Item $ZipPath -Force
}

Push-Location $ProjectRoot
try {
    & $GradleExe --no-daemon testDebugUnitTest assembleDebug
    if ($LASTEXITCODE -ne 0) { throw "Gradle build gagal dengan exit code $LASTEXITCODE" }
    Write-Host "APK: $ProjectRoot\app\build\outputs\apk\debug\app-debug.apk" -ForegroundColor Green
} finally {
    Pop-Location
}
