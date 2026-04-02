# Email Configuration Guide

This application automatically sends email confirmations when users apply for jobs. Follow these steps to configure the email service.

## ⚠️ IMPORTANT: Email Configuration Required

**You MUST configure email credentials before starting the backend server!**

### ✅ EASIEST METHOD: Use .env File (Recommended)

The easiest way is to add email configuration to your `.env` file in the project root:

```bash
# Email Configuration (Required for Job Application email notifications)
# For Gmail: Enable 2FA and generate an App Password at https://myaccount.google.com/apppasswords
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password-here
MAIL_FROM=your-email@gmail.com
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
```

**If using Docker Compose:** The `.env` file is automatically loaded. Just restart the backend service:
```bash
docker compose restart backend
```

**If running backend manually:** Use the startup scripts that automatically load `.env`:
- **Windows:** `.\start-backend.ps1`
- **Linux/Mac:** `./start-backend.sh`

### Alternative: Environment Variables (Manual Setup)

Set these environment variables **before starting the backend**:

## Quick Setup

### Option 1: Gmail SMTP (Easiest for Testing)

1. **Enable 2-Factor Authentication** on your Gmail account
2. **Generate an App Password**:
   - Go to Google Account settings
   - Security → 2-Step Verification → App passwords
   - Generate a password for "Mail"
3. **Set Environment Variables**:
   ```bash
   export MAIL_USERNAME=your-email@gmail.com
   export MAIL_PASSWORD=your-app-password
   export MAIL_FROM=your-email@gmail.com
   ```

### Option 2: AWS SES

1. **Set up AWS SES** and verify your email/domain
2. **Create SMTP credentials** in AWS SES console
3. **Set Environment Variables**:
   ```bash
   export MAIL_USERNAME=your-aws-smtp-username
   export MAIL_PASSWORD=your-aws-smtp-password
   export AWS_SES_HOST=email-smtp.us-east-1.amazonaws.com
   export MAIL_FROM=noreply@yourdomain.com
   ```
4. **Update `application.properties`** to use AWS SES settings (see comments in file)

### Option 3: SendGrid

1. **Create a SendGrid account** and get an API key
2. **Set Environment Variables**:
   ```bash
   export SENDGRID_API_KEY=your-sendgrid-api-key
   export MAIL_FROM=noreply@yourdomain.com
   ```
3. **Update `application.properties`** to use SendGrid settings (see comments in file)

## Configuration in application.properties

The email configuration is already set up in `backend-java/src/main/resources/application.properties`. Uncomment and modify the relevant section based on your email provider.

## Testing

Without email configuration, the application will log email content to the console. This is useful for development/testing. Configure email credentials to enable actual email sending.

## Email Content

The confirmation email includes:
- ✅ Job title
- ✅ Location
- ✅ Application date
- ✅ Thank-you message


