# Fix: "Directory '/' does not contain a Gradle build"

## Problem
IntelliJ IDEA is trying to run Gradle from root directory `/` instead of the project directory.

## Quick Fix (Try These In Order)

### Solution 1: Invalidate Caches and Restart
1. In IntelliJ: `File → Invalidate Caches...`
2. Check **"Invalidate and Restart"**
3. Click **OK**
4. Wait for IntelliJ to restart and re-index

### Solution 2: Re-import Gradle Project
1. Close IntelliJ IDEA completely
2. Delete these folders in the project:
   ```bash
   cd /Users/dalluoo/Documents/chat-application
   rm -rf .gradle build
   ```
3. Reopen IntelliJ IDEA
4. When prompted, click **"Import Gradle Project"**
5. Or: Right-click `build.gradle` → **"Import Gradle Project"**

### Solution 3: Manual Gradle Settings
1. Open Settings: `⌘,` (Mac)
2. Go to: `Build, Execution, Deployment → Build Tools → Gradle`
3. For "Build and run using": Select **"Gradle"**
4. For "Run tests using": Select **"Gradle"**
5. **Gradle JVM**: Select **"21"** or **"temurin-21"**
6. **Gradle user home**: Should be empty or `~/.gradle`
7. Click **Apply** → **OK**

### Solution 4: Check Project Structure
1. Go to: `File → Project Structure` (`⌘;`)
2. Under **Project**:
   - **SDK**: Select **21** (temurin-21 or ms-21)
   - **Language level**: **21**
3. Under **Modules**:
   - Select `chat-application`
   - **Module SDK**: **Project SDK**
4. Click **Apply** → **OK**

### Solution 5: Reimport from Scratch
1. Close IntelliJ IDEA
2. Delete `.idea` folder:
   ```bash
   cd /Users/dalluoo/Documents/chat-application
   rm -rf .idea
   ```
3. Open IntelliJ IDEA
4. Click **"Open"**
5. Select the `chat-application` folder
6. Select **"Open as Project"**
7. When prompted, choose **"Gradle"**

## Verify It Works

### Test 1: Command Line (should work)
```bash
cd /Users/dalluoo/Documents/chat-application
./gradlew clean build
```
✅ If this works, Gradle is fine - it's just IntelliJ configuration

### Test 2: IntelliJ Terminal
Open IntelliJ Terminal and run:
```bash
pwd
```
Should show: `/Users/dalluoo/Documents/chat-application`

If it shows `/`, IntelliJ is using wrong working directory.

### Test 3: Run Configuration
1. Click Run dropdown (top right)
2. Select **"Edit Configurations..."**
3. Check **"bootRun [chat-application]"**
4. Verify **"Working directory"** is: `$PROJECT_DIR$`

## Root Cause

IntelliJ is trying to execute Gradle from `/` (root) instead of `/Users/dalluoo/Documents/chat-application`.

This happens when:
- Project was opened incorrectly
- Gradle settings point to wrong directory
- IntelliJ cache is corrupted

## Files We Created To Help

✅ `.idea/gradle.xml` - Correct Gradle project path
✅ `.idea/runConfigurations/` - Proper run configurations
✅ `gradle.properties` - Forces Java 21

## Alternative: Use Terminal in IntelliJ

If IntelliJ Gradle continues to fail, you can always use the built-in terminal:

1. Open Terminal in IntelliJ (bottom panel)
2. Run:
   ```bash
   ./gradlew bootRun
   ```
3. Application will start successfully

## Still Not Working?

### Nuclear Option: Fresh Start
```bash
# 1. Close IntelliJ
# 2. Clean everything
cd /Users/dalluoo/Documents/chat-application
rm -rf .idea .gradle build target

# 3. Reopen IntelliJ
# 4. File → Open → Select chat-application folder
# 5. Choose "Open as Gradle Project"
```

## Success Check

When fixed, you should see in IntelliJ:
- ✅ Gradle elephant icon appears in right sidebar
- ✅ "Tasks" folder shows under Gradle
- ✅ No red errors in build.gradle
- ✅ Project compiles successfully

---

**Most Common Fix:** Solution 1 (Invalidate Caches) or Solution 2 (Re-import) usually works! 🎯
