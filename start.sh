#!/bin/bash

echo "🚀 Chat Application Startup Checklist"
echo "======================================"
echo ""

# Check 1: MySQL Running
echo "1️⃣  Checking MySQL..."
if pgrep -x "mysqld" > /dev/null; then
    echo "   ✅ MySQL is running"
else
    echo "   ❌ MySQL is NOT running"
    echo "   💡 Start with: brew services start mysql"
    echo ""
    read -p "   Do you want to start MySQL now? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        brew services start mysql
        sleep 3
        echo "   ✅ MySQL started"
    else
        echo "   ⚠️  Cannot start app without MySQL"
        exit 1
    fi
fi
echo ""

# Check 2: Database Exists
echo "2️⃣  Checking database..."
if mysql -u root -e "USE chat_db" 2>/dev/null; then
    echo "   ✅ Database 'chat_db' exists"
else
    echo "   ❌ Database 'chat_db' does NOT exist"
    echo "   💡 Creating database..."
    mysql -u root -e "CREATE DATABASE chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    if [ $? -eq 0 ]; then
        echo "   ✅ Database created successfully"
    else
        echo "   ❌ Failed to create database"
        echo "   Please create manually: CREATE DATABASE chat_db;"
        exit 1
    fi
fi
echo ""

# Check 3: Port Available
echo "3️⃣  Checking port 8080..."
if lsof -i :8080 > /dev/null 2>&1; then
    echo "   ❌ Port 8080 is already in use"
    echo ""
    ./check-port.sh
    exit 1
else
    echo "   ✅ Port 8080 is available"
fi
echo ""

# Check 4: Java Version
echo "4️⃣  Checking Java..."
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
echo "   Java version: $JAVA_VERSION"
if [ "$JAVA_VERSION" -ge "17" ]; then
    echo "   ✅ Java version is compatible"
else
    echo "   ❌ Java version should be 17 or higher"
    exit 1
fi
echo ""

# Check 5: Build Status
echo "5️⃣  Checking build..."
if [ -f "build/libs/chat-application-0.0.1-SNAPSHOT.jar" ]; then
    echo "   ✅ Application is built"
else
    echo "   ⚠️  Application not built yet"
    echo "   💡 Building now..."
    ./gradlew build -x test
    if [ $? -eq 0 ]; then
        echo "   ✅ Build successful"
    else
        echo "   ❌ Build failed"
        exit 1
    fi
fi
echo ""

# All checks passed
echo "======================================"
echo "✅ All checks passed!"
echo "======================================"
echo ""
echo "🚀 Starting application..."
echo "   Access at: http://localhost:8080"
echo "   Press Ctrl+C to stop"
echo ""

# Start the application
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
./gradlew bootRun
