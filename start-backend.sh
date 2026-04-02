#!/bin/bash
# Backend Startup Script with Email Configuration
# This script sets email environment variables and starts the backend server

echo "========================================"
echo "Starting Backend Server"
echo "========================================"
echo ""

# Check if email credentials are already set
if [ -z "$MAIL_USERNAME" ] || [ -z "$MAIL_PASSWORD" ]; then
    echo "⚠️  Email credentials not found in environment!"
    echo ""
    read -p "Would you like to configure email now? (y/n): " configure_email
    
    if [ "$configure_email" = "y" ] || [ "$configure_email" = "Y" ]; then
        read -p "Enter your email address (e.g., your-email@gmail.com): " MAIL_USERNAME
        read -sp "Enter your email app password: " MAIL_PASSWORD
        echo ""
        read -p "Enter sender email (press Enter to use same as username): " MAIL_FROM
        
        if [ -z "$MAIL_FROM" ]; then
            MAIL_FROM=$MAIL_USERNAME
        fi
        
        export MAIL_USERNAME
        export MAIL_PASSWORD
        export MAIL_FROM
        
        echo ""
        echo "✅ Email credentials configured for this session!"
    else
        echo ""
        echo "ℹ️  Starting server without email configuration."
        echo "   Email notifications will be logged to console."
    fi
else
    echo "✅ Email credentials found in environment!"
    echo "   MAIL_USERNAME: $MAIL_USERNAME"
fi

echo ""
echo "Starting backend server..."
echo ""

# Navigate to backend directory
cd backend-java || exit

# Start the server
echo "Running: ./gradlew bootRun"
echo ""

./gradlew bootRun

