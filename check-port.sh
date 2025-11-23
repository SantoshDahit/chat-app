#!/bin/bash

# Check and Kill Process on Port 8080

echo "🔍 Checking what's running on port 8080..."
echo ""

# Check if anything is running on port 8080
PORT_INFO=$(lsof -i :8080)

if [ -z "$PORT_INFO" ]; then
    echo "✅ Port 8080 is FREE - nothing running"
    echo ""
    echo "You can start the application with:"
    echo "  ./gradlew bootRun"
    exit 0
fi

# Show what's running
echo "📌 Process found on port 8080:"
echo "$PORT_INFO"
echo ""

# Get the PID
PID=$(lsof -ti :8080)

# Ask user if they want to kill it
echo "⚠️  Do you want to kill this process? (y/n)"
read -r RESPONSE

if [ "$RESPONSE" = "y" ] || [ "$RESPONSE" = "Y" ]; then
    echo ""
    echo "🔪 Killing process $PID..."
    kill -9 $PID
    
    # Verify it's killed
    sleep 1
    if lsof -i :8080 > /dev/null 2>&1; then
        echo "❌ Failed to kill process"
        exit 1
    else
        echo "✅ Process killed successfully!"
        echo ""
        echo "Port 8080 is now free. You can start the application."
    fi
else
    echo ""
    echo "ℹ️  Process not killed. Port 8080 is still in use."
    exit 0
fi
