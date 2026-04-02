# PowerShell Commands Reference

## Common Commands for Windows Users

Since you're using Windows PowerShell, here are the correct commands to use instead of Unix/Linux commands:

### Viewing Logs

**Instead of `grep`:**
```powershell
# PowerShell (correct)
docker compose logs backend | Select-String "Sending.*email to"

# Unix/Linux (won't work in PowerShell)
docker compose logs backend | grep "Sending.*email to"  # ❌ Won't work
```

**Check for email-related logs:**
```powershell
docker compose logs backend | Select-String -Pattern "email|Email|EMAIL" -CaseSensitive:$false
```

**Check for specific email addresses:**
```powershell
docker compose logs backend | Select-String "your-email@example.com"
```

### Checking Environment Variables

**Check Docker Compose config:**
```powershell
docker compose config | Select-String MAIL
```

**Check .env file:**
```powershell
Get-Content .env | Select-String "MAIL"
```

### Viewing All Backend Logs

```powershell
# Last 50 lines
docker compose logs backend --tail=50

# Follow logs in real-time
docker compose logs -f backend

# Filter for specific patterns
docker compose logs backend | Select-String "email|Email|ERROR|SUCCESS"
```

### Common Email-Related Commands

```powershell
# Check if email service is configured
docker compose logs backend | Select-String "Email service configured"

# Check if emails were sent
docker compose logs backend | Select-String "EMAIL SENT SUCCESSFULLY"

# Check for email errors
docker compose logs backend | Select-String "EMAIL.*FAILED|ERROR.*email"

# Check which email addresses are being used
docker compose logs backend | Select-String "Sending.*email to|To:"
```

### Alternative: Using findstr (Windows CMD)

If you prefer using CMD instead of PowerShell:
```cmd
docker compose logs backend | findstr "Sending.*email to"
docker compose logs backend | findstr /i "email"
```










