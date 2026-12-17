param(
    [string]$FrontendPath = "..\cv-management-frontend"
)

$ErrorActionPreference = "Stop"
$backend = $PSScriptRoot
$frontend = Resolve-Path (Join-Path $backend $FrontendPath)
$static = Join-Path $backend "src\main\resources\static"

Write-Host "1/3 Build du frontend ($frontend)"
Push-Location $frontend
try {
    $env:VITE_API_BASE_URL = "/api"
    npm ci
    if ($LASTEXITCODE -ne 0) { throw "npm ci a echoue" }
    npm run build
    if ($LASTEXITCODE -ne 0) { throw "npm run build a echoue" }
}
finally {
    Remove-Item Env:VITE_API_BASE_URL -ErrorAction SilentlyContinue
    Pop-Location
}

Write-Host "2/3 Copie de dist/ vers src/main/resources/static"
if (Test-Path $static) { Remove-Item -Recurse -Force $static }
Copy-Item -Recurse (Join-Path $frontend "dist") $static

Write-Host "3/3 mvn clean package"
Push-Location $backend
try {
    .\mvnw.cmd clean package
    if ($LASTEXITCODE -ne 0) { throw "mvn package a echoue" }
}
finally {
    Pop-Location
}

Write-Host "OK : target\myapp.jar"
