<#
.SYNOPSIS
    Build the Locomotion mod jar and copy it to the dist folder.
.EXAMPLE
    ./r.ps1            # build and copy to ./dist
    ./r.ps1 -Clean     # clean build first
    ./r.ps1 -Out D:\mods
#>
param(
    [switch]$Clean,
    [string]$Out = (Join-Path $PSScriptRoot 'dist')
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$tasks = @()
if ($Clean) { $tasks += 'clean' }
$tasks += 'assemble'

Write-Host "> gradlew $($tasks -join ' ')" -ForegroundColor Cyan
& .\gradlew.bat @tasks --console=plain
if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed (exit $LASTEXITCODE)" -ForegroundColor Red
    exit $LASTEXITCODE
}

$jar = Get-ChildItem (Join-Path $PSScriptRoot 'build\libs') -Filter 'locomotion-fabric-*.jar' |
    Where-Object { $_.Name -notmatch '-(sources|dev|javadoc)\.jar$' } |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1

if (-not $jar) {
    Write-Host "No jar found in build\libs" -ForegroundColor Red
    exit 1
}

New-Item -ItemType Directory -Force -Path $Out | Out-Null
Copy-Item $jar.FullName -Destination $Out -Force

$dest = Join-Path $Out $jar.Name
Write-Host ("Done: {0} ({1:N0} KB)" -f $dest, ($jar.Length / 1KB)) -ForegroundColor Green
