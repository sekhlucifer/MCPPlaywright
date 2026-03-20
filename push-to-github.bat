@echo off
REM Push the current project to the remote GitHub repository.
REM Usage: double-click or run in cmd from the project root.

SETLOCAL ENABLEDELAYEDEXPANSION
SET REPO_URL=https://github.com/sekhlucifer/EclipseCode.git

echo This script will initialize a git repo (if none), add all files, and push to %REPO_URL%
echo Ensure you have git installed and configured with credentials or SSH keys.
echo.
pause

REM Check git availability
git --version >nul 2>&1
IF ERRORLEVEL 1 (
  echo Git is not installed or not on PATH. Please install Git and try again.
  pause
  exit /b 1
)

REM Move to script directory (project root)
cd /d "%~dp0"
echo Working directory: %CD%

REM Initialize repo if needed
if not exist .git (
  echo Initializing new git repository...
  git init
) else (
  echo Existing git repository detected.
)

REM Add remote if not present or different
for /f "tokens=*" %%R in ('git remote get-url origin 2^>nul') do set ORIGIN=%%R
if "%ORIGIN%"=="%REPO_URL%" (
  echo Remote origin already set to %REPO_URL%
) else (
  if defined ORIGIN (
    echo A different origin URL is already set: %ORIGIN%
    echo To replace it, run: git remote set-url origin %REPO_URL%
  ) else (
    echo Adding remote origin %REPO_URL%
    git remote add origin %REPO_URL%
  )
)

REM Add all files and commit
git add -A
set COM_MSG=Update from local workspace
git commit -m "%COM_MSG%" 2>nul || echo No changes to commit.

REM Push to remote (will prompt for username/password if using HTTPS)
echo Pushing to origin main (may prompt for credentials)...
git branch --show-current >nul 2>&1
if ERRORLEVEL 1 (
  echo Could not determine current branch; creating main branch and pushing.
  git branch -M main
)
git push -u origin main

echo Done. Verify the remote repository to confirm files were uploaded.
pause
ENDLOCAL