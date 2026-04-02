# How to Set Up .env File

## Step 1: Create or Edit .env File

The `.env` file should be in the **project root** (same directory as `docker-compose.yml`).

## Step 2: Add Required Variables

Your `.env` file should contain:

```bash
# Weather API (Required for Event Management)
VITE_WEATHER_API_KEY=your_weatherapi_key_here

# Google Maps API (Required for Job Application geocoding)
VITE_GOOGLE_MAPS_API_KEY=your_google_maps_key_here

# Email Configuration (Required for Job Application email notifications)
# For Gmail: Enable 2FA and generate an App Password at https://myaccount.google.com/apppasswords
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password-here
MAIL_FROM=your-email@gmail.com
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
```

## Step 3: Get Your Email App Password

### For Gmail:

1. **Enable 2-Factor Authentication** on your Gmail account
   - Go to: https://myaccount.google.com/security
   - Enable 2-Step Verification if not already enabled

2. **Generate App Password**
   - Go to: https://myaccount.google.com/apppasswords
   - Select "Mail" as the app
   - Select your device
   - Click "Generate"
   - Copy the 16-character password (it may have spaces, that's okay)

3. **Use the App Password** in your `.env` file:
   ```
   MAIL_PASSWORD=abcd efgh ijkl mnop
   ```
   (You can include or remove spaces - both work)

## Step 4: Important Notes

### ✅ DO:
- Place `.env` in project root (same folder as `docker-compose.yml`)
- Use `=` with no spaces: `MAIL_USERNAME=email@gmail.com`
- Use actual values (not placeholders)
- Use Gmail App Password (not your regular password)

### ❌ DON'T:
- Don't use quotes: `MAIL_USERNAME="email@gmail.com"` ❌
- Don't add spaces around `=`: `MAIL_USERNAME = email@gmail.com` ❌
- Don't use your regular Gmail password ❌
- Don't commit `.env` to git (it's already in `.gitignore`)

## Step 5: Verify Setup

After creating/updating `.env`:

1. **Restart backend:**
   ```bash
   docker compose restart backend
   ```

2. **Check logs:**

   **Windows PowerShell:**
   ```powershell
   docker compose logs backend | Select-String -Pattern "email" -CaseSensitive:$false
   ```

   **Linux/Mac:**
   ```bash
   docker compose logs backend | grep -i email
   ```

3. **Look for:**
   ```
   ✅ Email service configured successfully
   ```

## Example .env File

Here's a complete example:

```bash
# Weather API
VITE_WEATHER_API_KEY=abc123def456ghi789

# Google Maps API
VITE_GOOGLE_MAPS_API_KEY=AIzaSyABC123XYZ789

# Email Configuration (Gmail)
MAIL_USERNAME=myemail@gmail.com
MAIL_PASSWORD=abcd efgh ijkl mnop
MAIL_FROM=myemail@gmail.com
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
```

## Troubleshooting

**Variables not being picked up?**
- Make sure `.env` is in project root
- No typos in variable names
- Restart backend after changes

**Authentication errors?**
- Make sure 2FA is enabled
- Use App Password (not regular password)
- App Password is 16 characters

**Email not sending?**
- Check backend logs: `docker compose logs backend`
- Look for error messages
- Verify App Password is correct

