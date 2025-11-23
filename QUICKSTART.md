# ⚡ Quick Start Guide

## 🚀 Run the Application (3 Ways)

### 1️⃣ IntelliJ Terminal (Recommended)
```bash
./gradlew bootRun
```

### 2️⃣ Quick Run Script
```bash
./run.sh
```

### 3️⃣ Build and Run JAR
```bash
./gradlew build
java -jar build/libs/chat-application-0.0.1-SNAPSHOT.jar
```

## 🔌 Port Management

**Check if port 8080 is in use:**
```bash
./check-port.sh
```

**Or manually:**
```bash
lsof -i :8080              # Check what's running
lsof -ti :8080 | xargs kill -9  # Kill it
```

## 🌐 Access Application
```
http://localhost:8080
```

## 🔧 Fix IntelliJ Gradle Error

**Error:** "Directory '/' does not contain a Gradle build"

**Quick Fix:**
```
File → Invalidate Caches... → Invalidate and Restart
```

## 📖 Documentation

- `SETUP_SUMMARY.md` - Complete overview
- `GRADLE_FIX.md` - Fix directory error
- `INTELLIJ_SETUP.md` - IntelliJ configuration
- `README.md` - Full project documentation

## ✅ Verify Setup

```bash
./gradlew --version    # Check Gradle
./gradlew clean build  # Test build
./gradlew tasks        # See all tasks
```

## 🎯 Common Commands

```bash
./gradlew clean        # Clean build
./gradlew build        # Build project
./gradlew bootRun      # Run application
./gradlew test         # Run tests
./gradlew tasks        # List all tasks
```

---

**Status:** ✅ Project is fully functional!
**Issue:** IntelliJ configuration only
**Solution:** Use Terminal or fix IntelliJ (see docs)
