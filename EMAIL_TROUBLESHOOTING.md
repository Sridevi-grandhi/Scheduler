# Email Troubleshooting Guide

If users are not receiving email confirmations, follow these steps to diagnose and fix the issue.

## Quick Diagnostic Steps

### 1. Check if Email Service is Configured

Look for these log messages when the application starts:

**✅ Email Service Configured:**
```
Email service configured successfully. From address: your-email@gmail.com
SMTP Host: smtp.gmail.com, Port: 587
```

**❌ Email Service NOT Configured:**
```
Email service is not configured. Set MAIL_USERNAME and MAIL_PASSWORD environment variables...
```

### 2. Check Application Logs When User Applies

When a user submits a job application, check the backend logs for:

**✅ Email Sent Successfully:**
```
=== EMAIL SENT SUCCESSFULLY ===
To: user@example.com
Subject: Application Received - Job Title
```

**❌ Email Send Failed:**
```
=== EMAIL SEND FAILED ===
Error: [error message]
```

**❌ Email Service Not Configured:**
```
=== EMAIL SERVICE NOT CONFIGURED ===
JavaMailSender bean is null. Email credentials may not be set.
```

## Common Issues and Solutions

### Issue 1: Email Credentials Not Set

**Symptoms:**
- Log shows "Email service is not configured"
- JavaMailSender bean is null

**Solution:**

#### Option A: Use .env File (Easiest)

1. Create or edit `.env` file in project root:
```bash
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password-here
MAIL_FROM=your-email@gmail.com
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
```

2. **If using Docker Compose:**
```bash
docker compose restart backend
```

3. **If running manually:** Use startup scripts:
```bash
# Windows
.\start-backend.ps1

# Linux/Mac
./start-backend.sh
```

#### Option B: Set Environment Variables Manually

Set the required environment variables before starting the application:

```bash
# Windows PowerShell
$env:MAIL_USERNAME="your-email@gmail.com"
$env:MAIL_PASSWORD="your-app-password"
$env:MAIL_FROM="your-email@gmail.com"

# Windows CMD
set MAIL_USERNAME=your-email@gmail.com
set MAIL_PASSWORD=your-app-password
set MAIL_FROM=your-email@gmail.com

# Linux/Mac
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password
export MAIL_FROM=your-email@gmail.com
```

**Important:** Restart the backend server after setting environment variables!

### Issue 2: Gmail Authentication Failed

**Symptoms:**
- Email send fails with authentication error
- "535-5.7.8 Username and Password not accepted"

**Solution:**
1. Enable 2-Factor Authentication on your Gmail account
2. Generate an App Password (not your regular password):
   - Go to https://myaccount.google.com/apppasswords
   - Select "Mail" and your device
   - Use the generated 16-character password as `MAIL_PASSWORD`

### Issue 3: Email Sending Times Out

**Symptoms:**
- Email send fails with timeout error
- Connection timeout or read timeout

**Solution:**
1. Check your internet connection
2. Verify firewall is not blocking port 587
3. Try a different email provider (SendGrid, AWS SES)

### Issue 4: Wrong SMTP Configuration

**Symptoms:**
- Email send fails with "Could not connect to SMTP host"

**Solution:**
Update `application.properties` or set environment variables:
- For Gmail: `MAIL_HOST=smtp.gmail.com`, `MAIL_PORT=587`
- For AWS SES: `MAIL_HOST=email-smtp.us-east-1.amazonaws.com`, `MAIL_PORT=587`
- For SendGrid: `MAIL_HOST=smtp.sendgrid.net`, `MAIL_PORT=587`

## Testing Email Configuration

### Option 1: Check Logs

1. Submit a test job application
2. Check backend console/logs for email-related messages
3. Look for "EMAIL SENT SUCCESSFULLY" or error messages

### Option 2: Test Environment Variables

Before starting the server, verify variables are set:

```bash
# Windows PowerShell
echo $env:MAIL_USERNAME
echo $env:MAIL_PASSWORD

# Linux/Mac
echo $MAIL_USERNAME
echo $MAIL_PASSWORD
```

### Option 3: Verify Email in Backend Logs

Even if email sending fails, the email content will be logged. Check logs for:
```
=== EMAIL NOTIFICATION (LOGGED - Email not configured) ===
To: user@example.com
Subject: Application Received - ...
```

## Configuration Checklist

- [ ] `MAIL_USERNAME` environment variable is set
- [ ] `MAIL_PASSWORD` environment variable is set  
- [ ] `MAIL_FROM` environment variable is set (optional, defaults to noreply@tardusinc.com)
- [ ] Backend server restarted after setting environment variables
- [ ] Spring Boot Mail dependency is in `build.gradle` (✅ already added)
- [ ] Email configuration in `application.properties` (✅ already configured)

## Alternative: Use a Test Email Service

For development/testing, you can use:
- **Mailtrap** (https://mailtrap.io) - Catches emails without sending them
- **Ethereal Email** (https://ethereal.email) - Generates test credentials

Update `application.properties` with Mailtrap credentials:
```
spring.mail.host=smtp.mailtrap.io
spring.mail.port=2525
spring.mail.username=your-mailtrap-username
spring.mail.password=your-mailtrap-password
```

