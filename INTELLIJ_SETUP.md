# IntelliJ IDEA Setup Guide for Chat Application

## Problem: Java 24 Incompatibility

IntelliJ is trying to use Java 24 with Gradle 8.11.1, but Gradle requires Java 21 or lower.

## Solutions Applied

### 1. ✅ Created `gradle.properties`
```properties
org.gradle.java.home=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
```

### 2. ✅ Updated `.idea/gradle.xml`
Set `gradleJvm` to `temurin-21`

### 3. ✅ Updated `.idea/misc.xml`
Set project SDK to Java 21

## Steps to Fix in IntelliJ IDEA

### Step 1: Reload Gradle Project
1. Close IntelliJ IDEA completely
2. Reopen the project
3. IntelliJ should now detect the Gradle configuration with Java 21

### Step 2: Manual Configuration (if needed)
If the error persists:

1. **Open Gradle Settings:**
   - Mac: `IntelliJ IDEA → Settings` (`⌘,`)
   - Navigate to: `Build, Execution, Deployment → Build Tools → Gradle`

2. **Change Gradle JVM:**
   - Find "Gradle JVM" dropdown
   - Select: **"temurin-21"** or **"21 (OpenJDK 21.0.5)"**
   - Click **Apply** and **OK**

3. **Reload Gradle:**
   - Right-click on `build.gradle`
   - Select `Reload Gradle Project`

### Step 3: Set Project SDK
1. Go to `File → Project Structure` (`⌘;`)
2. Under **Project**, set:
   - SDK: **temurin-21** or **21**
   - Language level: **21**
3. Click **Apply** and **OK**

### Step 4: Verify Java Version
Open Terminal in IntelliJ and run:
```bash
./gradlew --version
```

You should see:
```
JVM:          21.0.5 (Eclipse Adoptium 21.0.5+11)
```

## Alternative: Use Different Java for Gradle Only

If you want to keep Java 24 for other projects:

1. In Gradle settings, choose Java 21 **only** for this project
2. Other projects can still use Java 24

## Troubleshooting

### Error: "Gradle JVM not found"
**Solution:** Install Java 21 if not present
```bash
brew install --cask temurin@21
```

### Error: "Cannot find Java home"
**Solution:** Verify Java 21 path
```bash
/usr/libexec/java_home -V
```

Then update `gradle.properties` with the correct path.

### Error: Still showing Java 24
**Solution:** 
1. Delete `.gradle` folder in project root
2. Delete `.idea` folder
3. Reimport project as Gradle project

## Build Successfully!

Once configured, you should be able to:
```bash
./gradlew clean build    # ✅ Build successfully
./gradlew bootRun        # ✅ Run application
```

## Quick Test

Run this to verify everything works:
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
./gradlew --version
```

Expected output:
```
Gradle 8.11.1
JVM: 21.0.5
```

---

**Note:** After making these changes, restart IntelliJ IDEA for best results!
