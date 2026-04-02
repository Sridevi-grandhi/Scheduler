# Email Recipient Configuration

## Overview

Email notifications for job applications and status updates are **automatically sent to the logged-in user's account email address**, not any email from the `.env` file or form submissions.

## How It Works

### 1. **Email Source: Authentication Context**

The system extracts the email address from the **JWT token/authentication context**:

```java
Authentication authentication  // From Spring Security
String email = authentication.getName();  // Returns logged-in user's email
```

### 2. **Application Confirmation Emails**

When a user submits a job application:

- ✅ **Recipient**: Logged-in user's account email (from authentication)
- ❌ **NOT**: Email from application form
- ❌ **NOT**: Email from `.env` file

**Code Location**: `JobApplicationController.submitApplication()`
```java
// Get authenticated user's email from JWT token
String authenticatedUserEmail = getAuthenticatedUserEmail(authentication);

// Send email to logged-in user's account
emailService.sendApplicationConfirmation(
    authenticatedUser.getFullName(),
    authenticatedUserEmail,  // ← User's account email
    jobTitle,
    location
);
```

### 3. **Status Update Emails**

When an application status changes:

- ✅ **Recipient**: Application owner's account email (from database)
- ✅ **Source**: User account record (not form data)
- ❌ **NOT**: Any hardcoded email

**Code Location**: `JobApplicationController.updateStatus()`
```java
// Get application owner from database
User applicationOwner = userRepository.findById(application.getUserId());

// Send email to owner's account email
emailService.sendStatusUpdate(
    applicationOwner.getFullName(),
    applicationOwner.getEmail(),  // ← Account email from database
    jobTitle,
    status
);
```

## What `.env` File Is Used For

The `.env` file email configuration is **ONLY** for SMTP credentials (sender configuration):

```bash
MAIL_USERNAME=sender@gmail.com      # SMTP username (sender)
MAIL_PASSWORD=app-password          # SMTP password (sender)
MAIL_FROM=sender@gmail.com          # "From" address (sender)
MAIL_HOST=smtp.gmail.com            # SMTP server
MAIL_PORT=587                       # SMTP port
```

**These are NOT used for recipients!** They're only for:
- Authenticating with the email server
- Setting the "From" address
- Configuring SMTP connection

## Email Flow

```
User Submits Application
    ↓
Backend extracts email from JWT token
    ↓
Fetches user record from database
    ↓
Sends email to: user.email (from database)
    ↓
Uses .env credentials for SMTP (sender only)
```

## Verification

To verify emails are going to the correct address:

1. **Check Backend Logs**:

   **Windows PowerShell:**
   ```powershell
   docker compose logs backend | Select-String "Sending.*email to"
   ```

   **Linux/Mac:**
   ```bash
   docker compose logs backend | grep "Sending.*email to"
   ```

2. **Look for log messages**:
   ```
   Sending application confirmation email to authenticated user: user@example.com
   Sending status update email to application owner (from account): user@example.com
   ```

3. **The recipient email in logs should match**:
   - The email you used to log in
   - The email in your user account
   - **NOT** the email from `.env` file

## Important Notes

✅ **Emails are sent to logged-in user's account email**  
✅ **Uses JWT token to identify user**  
✅ **Fetches email from database (user table)**  
✅ **No hardcoded recipient emails**  
❌ **`.env` email is only for SMTP sender credentials**  
❌ **Form email is only stored in database, not used for notifications**

## Troubleshooting

**If emails aren't being sent to the correct address:**

1. Check authentication:
   ```bash
   # Verify user is logged in
   # Check JWT token is valid
   ```

2. Check logs for recipient email:

   **Windows PowerShell:**
   ```powershell
   docker compose logs backend | Select-String "authenticated user"
   ```

   **Linux/Mac:**
   ```bash
   docker compose logs backend | grep "authenticated user"
   ```

3. Verify user email in database:
   ```sql
   SELECT email, full_name FROM users WHERE id = <userId>;
   ```

4. Ensure email is being extracted correctly:
   - Check `getAuthenticatedUserEmail()` method
   - Verify `Authentication.getName()` returns email
   - Check JWT token contains email

