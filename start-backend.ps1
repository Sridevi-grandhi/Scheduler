# Backend Startup Script with Email Configuration
# This script sets email environment variables and starts the backend server

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Backend Server" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if email credentials are already set
$mailUsername = $env:MAIL_USERNAME
$mailPassword = $env:MAIL_PASSWORD

if ([string]::IsNullOrEmpty($mailUsername) -or [string]::IsNullOrEmpty($mailPassword)) {
    Write-Host "⚠️  Email credentials not found in environment!" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Would you like to configure email now? (y/n): " -NoNewline -ForegroundColor Yellow
    $configureEmail = Read-Host
    
    if ($configureEmail -eq 'y' -or $configureEmail -eq 'Y') {
        $mailUsername = Read-Host "Enter your email address (e.g., your-email@gmail.com)"
        $mailPasswordSecure = Read-Host "Enter your email app password" -AsSecureString
        $mailFrom = Read-Host "Enter sender email (press Enter to use same as username)"
        
        # Convert secure string to plain text
        $BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($mailPasswordSecure)
        $mailPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)
        
        # Set environment variables for current session
        $env:MAIL_USERNAME = $mailUsername
        if ([string]::IsNullOrEmpty($mailFrom)) {
            $env:MAIL_FROM = $mailUsername
        } else {
            $env:MAIL_FROM = $mailFrom
        }
        $env:MAIL_PASSWORD = $mailPassword
        
        Write-Host ""
        Write-Host "✅ Email credentials configured for this session!" -ForegroundColor Green
    } else {
        Write-Host ""
        Write-Host "ℹ️  Starting server without email configuration." -ForegroundColor Cyan
        Write-Host "   Email notifications will be logged to console." -ForegroundColor Cyan
    }
} else {
    Write-Host "✅ Email credentials found in environment!" -ForegroundColor Green
    Write-Host "   MAIL_USERNAME: $mailUsername" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Starting backend server..." -ForegroundColor Cyan
Write-Host ""

# Navigate to backend directory
Set-Location backend-java

# Start the server
Write-Host "Running: ./gradlew bootRun" -ForegroundColor Gray
Write-Host ""

./gradlew bootRun

