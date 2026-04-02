#!/bin/bash
# Email Configuration Script for Linux/Mac
# Run this script to set up email environment variables

echo "========================================"
echo "Email Configuration Setup"
echo "========================================"
echo ""

# Prompt for email configuration
read -p "Enter your email address (e.g., your-email@gmail.com): " MAIL_USERNAME
read -sp "Enter your email app password (not your regular password!): " MAIL_PASSWORD
echo ""
read -p "Enter sender email (press Enter to use same as username): " MAIL_FROM

# Set default if empty
if [ -z "$MAIL_FROM" ]; then
    MAIL_FROM=$MAIL_USERNAME
fi

# Export environment variables
export MAIL_USERNAME
export MAIL_PASSWORD
export MAIL_FROM

echo ""
echo "✅ Environment variables set for current session!"
echo ""
echo "MAIL_USERNAME: $MAIL_USERNAME"
echo "MAIL_FROM: $MAIL_FROM"
echo "MAIL_PASSWORD: [HIDDEN]"
echo ""
echo "⚠️  IMPORTANT: These variables are only set for this shell session."
echo "To make them persistent, add to ~/.bashrc or ~/.zshrc:"
echo "  export MAIL_USERNAME=\"$MAIL_USERNAME\""
echo "  export MAIL_PASSWORD=\"[password]\""
echo "  export MAIL_FROM=\"$MAIL_FROM\""
echo ""
echo "🔄 Please restart your backend server for the changes to take effect!"
echo ""

