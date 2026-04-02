# Real-Time Email Notifications Implementation

## Overview

The career page now sends **real-time email notifications** to logged-in users whenever they:
1. Apply for a job
2. Their application status changes (any status transition)

## How It Works

### 1. Application Submission Emails

When a user submits a job application:

- ✅ Email is sent **immediately** to the logged-in user's account email
- ✅ Uses email from **authentication context** (JWT token), not form data
- ✅ Email includes: Job title, Location, Application date, Thank-you message

**Trigger**: User clicks "Submit Application" button

### 2. Status Change Emails

When an application status changes, an email is sent **automatically**:

- ✅ **ALL status changes** trigger an email notification
- ✅ Status transitions covered:
  - SUBMITTED → UNDER_REVIEW
  - UNDER_REVIEW → SHORTLISTED
  - SHORTLISTED → INTERVIEW_SCHEDULED
  - INTERVIEW_SCHEDULED → INTERVIEWED
  - INTERVIEWED → ACCEPTED
  - Any status → REJECTED
  - Any status → WITHDRAWN

**Trigger**: Backend detects status field change in database

### 3. Email Recipient

- ✅ Always uses **logged-in user's account email** (from database)
- ✅ Extracted from JWT token/authentication context
- ❌ NOT from application form
- ❌ NOT from `.env` file (`.env` is only for SMTP sender credentials)

### 4. Email Types

Based on status and available information:

1. **Interview Scheduled** (with date & meeting link):
   - Special email with interview details
   - Includes meeting link and date/time

2. **Status Update with Details** (has interview date or meeting link):
   - Includes additional details in email

3. **Standard Status Update** (all other changes):
   - Covers: SUBMITTED, UNDER_REVIEW, SHORTLISTED, ACCEPTED, REJECTED, WITHDRAWN, INTERVIEWED

## Implementation Details

### Backend (Spring Boot)

**File**: `JobApplicationController.java`

1. **Application Submission**:
   ```java
   // Gets authenticated user's email from JWT
   String authenticatedUserEmail = getAuthenticatedUserEmail(authentication);
   
   // Sends email to logged-in user
   emailService.sendApplicationConfirmation(
       authenticatedUser.getFullName(),
       authenticatedUserEmail, // ← Account email
       jobTitle,
       location
   );
   ```

2. **Status Updates**:
   ```java
   // Detects status change
   ApplicationStatus oldStatus = application.getStatus();
   application.setStatus(status);
   
   // Always sends email for ANY status change
   emailService.sendStatusUpdate(
       recipientName,
       recipientEmail, // ← Account email from database
       jobTitle,
       status.toString()
   );
   ```

**File**: `EmailService.java`

- All email methods now actually send emails (not just log)
- Uses Spring Mail (JavaMailSender) to send emails
- Falls back to logging if email service not configured
- No success confirmations shown to user (emails sent silently)

### Frontend (React)

- ✅ No email confirmation messages shown
- ✅ Only shows "Application Submitted!" success message
- ✅ No mention of email in UI
- ✅ Real-time updates via SSE (Server-Sent Events)

## Email Flow

```
User Action
    ↓
Backend detects change
    ↓
Extracts email from JWT token
    ↓
Fetches user from database
    ↓
Sends email to user.email (account email)
    ↓
Email sent via SMTP (using .env credentials for sender only)
    ↓
User receives email in their inbox
```

## Status Change Detection

The backend automatically detects status changes when:

1. **Direct API call**: `PUT /api/applications/{id}/status?status=UNDER_REVIEW`
2. **Status field update**: Any change to `application.status` field
3. **Database save**: When `applicationRepository.save()` is called

## Testing

### Test Application Submission Email:

1. Log in to the application
2. Submit a job application
3. Check your email inbox (the email you used to log in)
4. You should receive a confirmation email

### Test Status Update Email:

1. Have an application submitted
2. Change the status (via admin panel or API)
3. Check your email inbox
4. You should receive a status update email

### Verify Email Address:

Check backend logs:

**Windows PowerShell:**
```powershell
docker compose logs backend | Select-String "Sending.*email to"
```

**Linux/Mac:**
```bash
docker compose logs backend | grep "Sending.*email to"
```

Should show:
```
Sending application confirmation email to authenticated user: your-email@example.com
Status changed from SUBMITTED to UNDER_REVIEW. Sending email to application owner: your-email@example.com
```

## Important Notes

✅ **Emails sent automatically** - No manual trigger needed  
✅ **Uses logged-in user's email** - From account, not form  
✅ **All status changes trigger emails** - Not just specific ones  
✅ **Real-time delivery** - Emails sent immediately  
✅ **No UI confirmations** - Emails sent silently  
❌ **`.env` email is for sender only** - Not used for recipients  
❌ **No success messages** - Email sending is transparent to user

## Troubleshooting

**Emails not being sent?**
- Check SMTP configuration in `.env` file
- Verify email credentials are correct
- Check backend logs for email errors
- Ensure user is logged in (JWT token valid)

**Wrong email address?**
- Verify logged-in user's email in database
- Check JWT token contains correct email
- Review backend logs for recipient email

**Status change not triggering email?**
- Check if status actually changed (compare oldStatus vs newStatus)
- Verify status update endpoint is being called
- Check backend logs for email sending attempts

