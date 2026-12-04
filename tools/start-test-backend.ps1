param([string]$Php = 'C:/xampp/php/php.exe')
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$backend = Join-Path (Split-Path $project -Parent) 'sistemafacturacion/api'
$database = (Join-Path $project '.tools/mobile-test.sqlite').Replace('\','/')
New-Item -ItemType Directory -Force (Join-Path $project '.tools') | Out-Null
if (-not (Test-Path $database)) { New-Item -ItemType File $database | Out-Null }
$env:DB_CONNECTION='sqlite'
$env:DB_DATABASE=$database
$env:APP_ENV='testing'
$env:APP_DEBUG='false'
$env:APP_CONFIG_CACHE=(Join-Path $project '.tools/laravel-test-config.php')
$env:CACHE_STORE='array'
$env:SESSION_DRIVER='array'
$env:LOG_CHANNEL='stderr'
$env:TURNSTILE_SECRET_KEY='1x0000000000000000000000000000000AA'
& $Php (Join-Path $PSScriptRoot 'prepare-backend.php')
if ($LASTEXITCODE -ne 0) { throw 'No se pudo preparar la base aislada.' }
Push-Location (Join-Path $backend 'public')
try {
    Write-Host 'API de pruebas: http://127.0.0.1:8765/api/v1/ (Ctrl+C para detener)'
    & $Php -S 127.0.0.1:8765 -t . (Join-Path $backend 'vendor/laravel/framework/src/Illuminate/Foundation/resources/server.php')
} finally { Pop-Location }
