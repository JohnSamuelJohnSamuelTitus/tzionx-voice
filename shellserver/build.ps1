param(
    [string]$AndroidPlatform = $(if ($env:ANDROID_PLATFORM) { $env:ANDROID_PLATFORM } else { "" }),
    [string]$BuildTools = $(if ($env:BUILD_TOOLS) { $env:BUILD_TOOLS } else { "36.0.0" })
)

$ErrorActionPreference = "Stop"

$Here = $PSScriptRoot
$Sdk = if ($env:ANDROID_HOME) {
    $env:ANDROID_HOME
} elseif ($env:ANDROID_SDK_ROOT) {
    $env:ANDROID_SDK_ROOT
} else {
    Join-Path $env:LOCALAPPDATA "Android\Sdk"
}

if (-not $AndroidPlatform) {
    if (Test-Path (Join-Path $Sdk "platforms\android-36\android.jar")) {
        $AndroidPlatform = "36"
    } elseif (Test-Path (Join-Path $Sdk "platforms\android-37\android.jar")) {
        $AndroidPlatform = "37"
    } else {
        throw "No supported android-36 or android-37 platform found in $Sdk\platforms"
    }
}

$AndroidJar = Join-Path $Sdk "platforms\android-$AndroidPlatform\android.jar"
$D8 = Join-Path $Sdk "build-tools\$BuildTools\d8.bat"
$Out = Join-Path $Here "build"
$Jar = Join-Path $Here "jemrec-capture.jar"

if (-not (Test-Path $AndroidJar)) { throw "missing $AndroidJar" }
if (-not (Test-Path $D8)) { throw "missing $D8" }

$Javac = $null
$Candidates = @()
if ($env:JEMREC_JAVA_HOME) { $Candidates += (Join-Path $env:JEMREC_JAVA_HOME "bin\javac.exe") }
if ($env:JAVA_HOME) { $Candidates += (Join-Path $env:JAVA_HOME "bin\javac.exe") }
$PathJavac = Get-Command javac -ErrorAction SilentlyContinue
if ($PathJavac) { $Candidates += $PathJavac.Source }
$Candidates += Get-ChildItem "C:\Program Files\Microsoft\jdk-*\bin\javac.exe" -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName }
$Candidates += Get-ChildItem "C:\Program Files\Eclipse Adoptium\jdk-*\bin\javac.exe" -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName }
$Candidates += Get-ChildItem "C:\Program Files\Java\jdk-*\bin\javac.exe" -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName }

foreach ($Candidate in ($Candidates | Where-Object { $_ -and (Test-Path $_) } | Select-Object -Unique)) {
    $VerOut = (& $Candidate -version 2>&1) -join " "
    if ($VerOut -match "javac (17|21)\.") {
        $Javac = $Candidate
        break
    }
}

if (-not $Javac) {
    throw "No javac 17 or 21 found. Install JDK 17/21 or set JAVA_HOME / JEMREC_JAVA_HOME."
}

if (Test-Path $Out) { Remove-Item -Recurse -Force $Out }
if (Test-Path $Jar) { Remove-Item -Force $Jar }

$ClassesDir = Join-Path $Out "classes"
$GenDir = Join-Path $Out "gen\com\genymobile\scrcpy"
New-Item -ItemType Directory -Force -Path $ClassesDir | Out-Null
New-Item -ItemType Directory -Force -Path $GenDir | Out-Null

$BuildConfigContent = @'
package com.genymobile.scrcpy;

public final class BuildConfig {
    public static final boolean DEBUG = false;

    private BuildConfig() {
        // not instantiable
    }
}
'@
[System.IO.File]::WriteAllText((Join-Path $GenDir "BuildConfig.java"), $BuildConfigContent, (New-Object System.Text.UTF8Encoding($false)))

Push-Location $Here
try {
    $Sources = @(
        Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object {
            $_.FullName.Substring($Here.Length + 1).Replace("\", "/")
        }
        Get-ChildItem -Path "build\gen" -Recurse -Filter "*.java" | ForEach-Object {
            $_.FullName.Substring($Here.Length + 1).Replace("\", "/")
        }
    )
    $SourcesFile = Join-Path $Out "sources.txt"
    [System.IO.File]::WriteAllLines($SourcesFile, $Sources, (New-Object System.Text.UTF8Encoding($false)))

    Write-Host "compiling $($Sources.Count) files against android-$AndroidPlatform"
    Write-Host "javac: $Javac"
    & $Javac --release 17 -nowarn -cp $AndroidJar -d "build/classes" "@build/sources.txt"
    if ($LASTEXITCODE -ne 0) {
        throw "javac failed with exit code $LASTEXITCODE"
    }

    $Classes = @(
        Get-ChildItem -Path "build\classes" -Recurse -Filter "*.class" | ForEach-Object {
            $_.FullName.Substring($Here.Length + 1).Replace("\", "/")
        }
    )
    $ClassesFile = Join-Path $Out "classes.txt"
    [System.IO.File]::WriteAllLines($ClassesFile, $Classes, (New-Object System.Text.UTF8Encoding($false)))

    Write-Host "dexing with build-tools $BuildTools"
    & $D8 --lib $AndroidJar --min-api 31 --output "jemrec-capture.jar" "@build/classes.txt"
    if ($LASTEXITCODE -ne 0) {
        throw "d8 failed with exit code $LASTEXITCODE"
    }

    $JarInfo = Get-Item $Jar
    $Hash = (Get-FileHash $Jar -Algorithm SHA256).Hash.Substring(0, 16).ToLowerInvariant()
    Write-Host "built $Jar ($($JarInfo.Length) bytes, sha256 $Hash...)"
} finally {
    Pop-Location
}
