param([string[]]$Tasks = @('assembleDebug','testDebugUnitTest','lintDebug'), [string]$ApiBaseUrl = '')
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $jdk = Get-ChildItem "$PSScriptRoot/.tools" -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
    if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME/bin/javac.exe")) { throw 'Configura JAVA_HOME con un JDK 21.' }
    $gradleArgs = @('--console=plain') + $Tasks
    if ($ApiBaseUrl) { $gradleArgs += "-PapiBaseUrl=$ApiBaseUrl" }
    & ./gradlew.bat @gradleArgs
    if ($LASTEXITCODE -ne 0) { throw "Gradle terminó con código $LASTEXITCODE" }
} finally { Pop-Location }