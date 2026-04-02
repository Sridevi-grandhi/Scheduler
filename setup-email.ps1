# Email Configuration Script for Windows
# Run this script to set up email environment variables

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Email Configuration Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Prompt for email configuration
$mailUsername = Read-Host "Enter your email address (e.g., your-email@gmail.com)"
$mailPassword = Read-Host "Enter your email app password (not your regular password!)" -AsSecureString
$mailFrom = Read-Host "Enter sender email (press Enter to use same as username)"

# Convert secure string to plain text
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($mailPassword)
$plainPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

# Set environment variables for current session
$env:MAIL_USERNAME = $mailUsername
if ([string]::IsNullOrEmpty($mailFrom)) {
    $env:MAIL_FROM = $mailUsername
} else {
    $env:MAIL_FROM = $mailFrom
}
$env:MAIL_PASSWORD = $plainPassword

Write-Host ""
Write-Host "✅ Environment variables set for current session!" -ForegroundColor Green
Write-Host ""
Write-Host "MAIL_USERNAME: $mailUsername" -ForegroundColor Yellow
Write-Host "MAIL_FROM: $env:MAIL_FROM" -ForegroundColor Yellow
Write-Host "MAIL_PASSWORD: [HIDDEN]" -ForegroundColor Yellow
Write-Host ""
Write-Host "⚠️  IMPORTANT: These variables are only set for this PowerShell session." -ForegroundColor Yellow
Write-Host "To make them persistent, set them as system environment variables or use:" -ForegroundColor Yellow
Write-Host "  [Environment]::SetEnvironmentVariable('MAIL_USERNAME', '$mailUsername', 'User')" -ForegroundColor Cyan
Write-Host "  [Environment]::SetEnvironmentVariable('MAIL_PASSWORD', '[password]', 'User')" -ForegroundColor Cyan
Write-Host ""
Write-Host "🔄 Please restart your backend server for the changes to take effect!" -ForegroundColor Magenta
Write-Host ""

