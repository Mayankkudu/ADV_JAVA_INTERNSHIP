<#
.SYNOPSIS
    Stages, commits, and pushes daily internship assignments or projects to GitHub.
.EXAMPLE
    .\scripts\upload.ps1 -Message "Day 03: JDBC CRUD assignment"
#>
param(
    [string]$Message = "Update internship work ($(Get-Date -Format 'yyyy-MM-dd'))"
)

$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
try {
    git status --short
    $changes = git status --porcelain
    if (-not $changes) {
        Write-Host "No changes to commit." -ForegroundColor Yellow
        exit 0
    }

    git add -A
    git commit -m $Message

    $branch = git rev-parse --abbrev-ref HEAD
    $upstream = git rev-parse --abbrev-ref "@{u}" 2>$null
    if ($LASTEXITCODE -eq 0 -and $upstream) {
        git push
    } else {
        git push -u origin $branch
    }
}
finally {
    Pop-Location
}
