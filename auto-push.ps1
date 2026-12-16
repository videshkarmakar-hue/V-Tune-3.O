# ==============================================
# V-TUNE 3.O - AUTOMATIC GITHUB SOURCE CODE PUSH
# Developer: Videsh Karmakar
# ==============================================

$ErrorActionPreference = "Continue"

$RepoURL = "https://github.com/videshkarmakar-hue/V-Tune-3.O.git"
$Interval = 15

Set-Location $PSScriptRoot

Write-Host "======================================" -ForegroundColor Cyan
Write-Host " V-TUNE 3.O - GITHUB AUTO PUSH SYSTEM" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan

# Verify Git installation
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    Write-Host "ERROR: Git is not installed!" -ForegroundColor Red
    exit 1
}

# Verify Git repository
git rev-parse --is-inside-work-tree *> $null

if ($LASTEXITCODE -ne 0) {
    git init
}

# Configure GitHub remote
$Remote = git remote get-url origin 2>$null

if ($LASTEXITCODE -ne 0) {
    git remote add origin $RepoURL
}
elseif ($Remote -ne $RepoURL) {
    git remote set-url origin $RepoURL
}

# Detect current branch
$Branch = git branch --show-current

if ([string]::IsNullOrWhiteSpace($Branch)) {
    $Branch = "main"
    git checkout -b $Branch
}

Write-Host "Repository: $RepoURL" -ForegroundColor Green
Write-Host "Branch: $Branch" -ForegroundColor Green
Write-Host "Monitoring every $Interval seconds..." -ForegroundColor Yellow

# Continuous monitoring
while ($true) {

    try {

        # Detect all source-code changes
        git add -A

        if ($LASTEXITCODE -ne 0) {
            throw "Git staging failed"
        }

        # Check staged changes
        git diff --cached --quiet

        if ($LASTEXITCODE -eq 1) {

            $Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

            Write-Host ""
            Write-Host "Changes detected! Preparing push..." -ForegroundColor Yellow

            # Automatically commit changes
            git commit -m "Auto Update: $Timestamp"

            if ($LASTEXITCODE -ne 0) {
                throw "Git commit failed"
            }

            # Push updates to GitHub
            git push -u origin $Branch

            if ($LASTEXITCODE -eq 0) {
                Write-Host "SUCCESS: Updates pushed to GitHub!" -ForegroundColor Green
            }
            else {
                Write-Host "PUSH FAILED: Will retry next cycle." -ForegroundColor Red
            }

        }
        elseif ($LASTEXITCODE -eq 0) {

            Write-Host "[$(Get-Date -Format 'HH:mm:ss')] No changes detected." -ForegroundColor Gray

        }
        else {
            throw "Unable to check staged changes"
        }

    }
    catch {
        Write-Host "ERROR: $_" -ForegroundColor Red
    }

    Start-Sleep -Seconds $Interval
}