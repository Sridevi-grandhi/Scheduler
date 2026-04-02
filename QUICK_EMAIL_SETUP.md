# Quick Email Setup Guide

## ✅ EASIEST METHOD: Use .env File

### Step 1: Add Email Configuration to `.env`

Open or create `.env` file in your project root and add:

```bash
# Email Configuration
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password-here
MAIL_FROM=your-email@gmail.com
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
```

### Step 2: Get Gmail App Password

1. Enable 2-Factor Authentication on your Gmail account
2. Go to https://myaccount.google.com/apppasswords
3. Generate a password for "Mail"
4. Copy the 16-character password and use it as `MAIL_PASSWORD`

### Step 3: Restart Backend

**If using Docker Compose:**
```bash
docker compose restart backend
```

**If running backend manually:**

**Windows (PowerShell):**
```powershell
.\start-backend.ps1
```

**Linux/Mac:**
```bash
chmod +x start-backend.sh
./start-backend.sh
```

**Or manually:**
```bash
cd backend-java
./gradlew bootRun
```

### Step 4: Verify

1. Check backend logs for:
   ```
   Email service configured successfully. From address: your-email@gmail.com
   ```

2. Submit a test job application

3. Check logs for:
   ```
   === EMAIL SENT SUCCESSFULLY ===
   ```

## ❌ Common Mistakes

1. **Not restarting the backend** after adding credentials
2. **Using regular Gmail password** instead of App Password
3. **Forgetting 2FA** - App Passwords only work with 2FA enabled
4. **Wrong format in .env** - Make sure there are no quotes around values
5. **Typos in variable names** - Must be exactly `MAIL_USERNAME`, `MAIL_PASSWORD`, etc.

## 🔍 Troubleshooting

**Check if variables are loaded:**
```bash
# In backend logs, look for:
Email service is NOT CONFIGURED  # ❌ Variables not loaded
Email service configured successfully  # ✅ Variables loaded
```

**If using Docker:**

**Windows PowerShell:**
```powershell
# Verify .env file is being read
docker compose config | Select-String MAIL
```

**Linux/Mac:**
```bash
# Verify .env file is being read
docker compose config | grep MAIL
```

**Manual verification (Windows PowerShell):**
```powershell
# Check if variables are set
$env:MAIL_USERNAME
$env:MAIL_PASSWORD
```

**Manual verification (Linux/Mac):**
```bash
echo $MAIL_USERNAME
echo $MAIL_PASSWORD
```

## 📝 Example .env File

```bash
# Weather API
VITE_WEATHER_API_KEY=abc123...

# Google Maps API
VITE_GOOGLE_MAPS_API_KEY=xyz789...

# Email Configuration
MAIL_USERNAME=myemail@gmail.com
MAIL_PASSWORD=abcd efgh ijkl mnop
MAIL_FROM=myemail@gmail.com
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
```

**Important:** The `.env` file is in `.gitignore`, so your credentials won't be committed to git!

