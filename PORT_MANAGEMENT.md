# 🔌 Port Management Guide

## Quick Commands

### Check What's Running on Port 8080
```bash
lsof -i :8080
```

### Kill Process on Port 8080 (Quick)
```bash
lsof -ti :8080 | xargs kill -9
```

### Use Helper Script (Recommended)
```bash
./check-port.sh
```

## Detailed Methods

### Method 1: Using lsof (Best for Mac)

**1. Find the process:**
```bash
lsof -i :8080
```

**Output will show:**
```
COMMAND   PID   USER   FD   TYPE             DEVICE SIZE/OFF NODE NAME
java    12345  dalluoo  123u  IPv6 0x1234567890abcdef      0t0  TCP *:http-alt (LISTEN)
```

**2. Kill by PID:**
```bash
kill -9 12345
```

**3. Or kill directly:**
```bash
# Kill all processes on port 8080
lsof -ti :8080 | xargs kill -9
```

### Method 2: Find Java Processes

**List all Java processes:**
```bash
jps -l
```

**Output:**
```
12345 com.kayple.chat.ChatApplication
12346 org.gradle.launcher.daemon.bootstrap.GradleDaemon
```

**Kill specific process:**
```bash
kill -9 12345
```

**Kill all Java processes (CAREFUL!):**
```bash
pkill -9 java
```

### Method 3: Using ps and grep

**Find Java processes:**
```bash
ps aux | grep java
```

**Kill by PID:**
```bash
kill -9 <PID>
```

### Method 4: Check Multiple Ports

**Check several ports at once:**
```bash
lsof -i :8080 -i :3306 -i :5432
```

## Common Scenarios

### Scenario 1: Port Already in Use
```bash
# Check what's using it
lsof -i :8080

# Kill it
lsof -ti :8080 | xargs kill -9

# Verify it's free
lsof -i :8080
# (should show nothing)
```

### Scenario 2: Gradle Daemon Running
```bash
# List Gradle daemons
./gradlew --status

# Stop all Gradle daemons
./gradlew --stop
```

### Scenario 3: Application Won't Stop
```bash
# Try graceful shutdown first
kill <PID>

# Wait 5 seconds, then force kill
kill -9 <PID>
```

### Scenario 4: Find All Listening Ports
```bash
# Show all listening ports
lsof -iTCP -sTCP:LISTEN -n -P
```

## Understanding Kill Signals

```bash
kill <PID>       # SIGTERM (graceful, allows cleanup)
kill -9 <PID>    # SIGKILL (force kill, immediate)
kill -15 <PID>   # SIGTERM (same as kill)
```

**Best practice:** Try `kill` first, use `kill -9` if it doesn't stop.

## Helper Scripts

### check-port.sh (Interactive)
```bash
./check-port.sh
```
- Shows what's running
- Asks if you want to kill it
- Verifies it's killed

### Quick kill script
Create `kill-port.sh`:
```bash
#!/bin/bash
PORT=${1:-8080}
echo "Killing process on port $PORT..."
lsof -ti :$PORT | xargs kill -9
echo "Done!"
```

Usage:
```bash
./kill-port.sh 8080
```

## Troubleshooting

### "lsof: command not found"
Install via Homebrew:
```bash
brew install lsof
```

### Port Still Shows as Used
```bash
# Wait a few seconds and check again
sleep 3
lsof -i :8080
```

### Multiple Processes on Same Port
```bash
# Kill all at once
lsof -ti :8080 | xargs kill -9
```

### Permission Denied
```bash
# Use sudo (be careful!)
sudo lsof -ti :8080 | xargs sudo kill -9
```

## Prevention

### Always stop application cleanly
```bash
# Stop Gradle application
Ctrl+C in terminal

# Or if running in background
./gradlew --stop
```

### Check before starting
```bash
# Add this to your run script
if lsof -i :8080 > /dev/null 2>&1; then
    echo "Port 8080 is in use. Kill it first."
    exit 1
fi
./gradlew bootRun
```

## Common Port Numbers

```
8080 - Spring Boot default
3306 - MySQL
5432 - PostgreSQL
6379 - Redis
27017 - MongoDB
9090 - Prometheus
```

## Quick Reference

| Command | Description |
|---------|-------------|
| `lsof -i :8080` | Show what's on port 8080 |
| `lsof -ti :8080` | Get PID only |
| `lsof -ti :8080 \| xargs kill -9` | Kill process on port |
| `jps -l` | List Java processes |
| `./gradlew --status` | Check Gradle daemons |
| `./gradlew --stop` | Stop Gradle daemons |
| `pkill -9 java` | Kill ALL Java (dangerous!) |

## Pro Tips

1. **Always check first:**
   ```bash
   lsof -i :8080
   ```

2. **Use the helper script:**
   ```bash
   ./check-port.sh
   ```

3. **Stop gracefully when possible:**
   ```bash
   Ctrl+C  # Better than kill -9
   ```

4. **Clean up Gradle daemons:**
   ```bash
   ./gradlew --stop
   ```

---

**Most Used Command:**
```bash
./check-port.sh  # Interactive and safe!
```

Or:
```bash
lsof -ti :8080 | xargs kill -9  # Quick kill
```
