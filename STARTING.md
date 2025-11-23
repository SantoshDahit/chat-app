# 🚀 Starting the Chat Application

## Quick Start

### Option 1: Automated Startup (Recommended)
```bash
./start.sh
```

This script will:
- ✅ Check if MySQL is running
- ✅ Verify database exists
- ✅ Check port 8080 is available
- ✅ Verify Java version
- ✅ Build if needed
- ✅ Start the application

### Option 2: Manual Steps

#### Step 1: Start MySQL
```bash
# Check if MySQL is running
pgrep -x mysqld

# If not running, start it
brew services start mysql
# Or
mysql.server start
```

#### Step 2: Create Database (First time only)
```bash
mysql -u root -p
```
```sql
CREATE DATABASE chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;
```

#### Step 3: Check Port
```bash
./check-port.sh
```

#### Step 4: Start Application
```bash
./gradlew bootRun
```

## Access the Application

Once started, open your browser:
```
http://localhost:8080
```

**You should see the login page.**

## First Time Setup

### 1. Register a User
- Go to: http://localhost:8080/register
- Fill in:
  - Username: `john`
  - Email: `john@example.com`
  - Display Name: `John Doe`
  - Password: `password123`
- Click "Register"

### 2. Login
- Go to: http://localhost:8080/login
- Enter credentials:
  - Username: `john`
  - Password: `password123`
- Click "Login"

### 3. Create Test Users (Optional)
Register more users to test chat:
```
User 2:
- Username: jane
- Email: jane@example.com
- Display Name: Jane Smith
- Password: password123

User 3:
- Username: bob
- Email: bob@example.com
- Display Name: Bob Wilson
- Password: password123
```

## Troubleshooting Startup

### MySQL Not Running
```bash
# Check status
brew services list | grep mysql

# Start MySQL
brew services start mysql

# Or manually
mysql.server start

# Test connection
mysql -u root -p -e "SELECT 1"
```

### Database Doesn't Exist
```bash
mysql -u root -p -e "CREATE DATABASE chat_db;"
```

### Port 8080 Already in Use
```bash
# Check and kill
./check-port.sh

# Or manually
lsof -ti :8080 | xargs kill -9
```

### Application Won't Start

**Check logs for errors:**
```bash
# When running with ./gradlew bootRun
# Logs appear in terminal
```

**Common issues:**

1. **"Communications link failure"**
   - MySQL not running
   - Wrong password in application.yml

2. **"Port 8080 already in use"**
   - Another instance running
   - Run: `./check-port.sh`

3. **"Table doesn't exist"**
   - Database created but tables not created
   - Let Hibernate create them (happens on first start)

## Stopping the Application

### If running in terminal:
```bash
Ctrl + C
```

### If running in background:
```bash
# Find the process
jps -l | grep ChatApplication

# Kill it
kill -9 <PID>

# Or use port-based kill
./check-port.sh
```

### Stop all Gradle daemons:
```bash
./gradlew --stop
```

## Development Mode

### Hot Reload (DevTools)
The application uses Spring Boot DevTools for hot reload:
- Change Java files → Auto-restart
- Change templates/static files → Auto-refresh

### View Logs
```bash
# Application runs in terminal
# All logs visible in real-time
```

### Debug Mode
```bash
# Run with debug
./gradlew bootRun --debug-jvm
```

Then attach debugger on port 5005

## Production Checklist

Before deploying:

- [ ] Change default passwords in application.yml
- [ ] Update security settings
- [ ] Configure proper MySQL user (not root)
- [ ] Set up SSL/HTTPS
- [ ] Configure session timeout
- [ ] Enable production logging
- [ ] Set up monitoring

## Quick Commands Reference

```bash
# Start with checks
./start.sh

# Start manually
./gradlew bootRun

# Build only
./gradlew build

# Clean build
./gradlew clean build

# Stop Gradle daemons
./gradlew --stop

# Check MySQL
pgrep -x mysqld

# Check port
./check-port.sh

# View all Gradle tasks
./gradlew tasks
```

## Expected Startup Output

```
> Task :bootRun

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

... [logs] ...

2025-11-24 ... Started ChatApplication in X.XXX seconds
```

## Verification Steps

### 1. Check Application Started
Look for: `Started ChatApplication in X.XXX seconds`

### 2. Test Login Page
```bash
curl http://localhost:8080/login
# Should return HTML
```

### 3. Check Database Tables
```bash
mysql -u root -p chat_db -e "SHOW TABLES;"
```

Should show:
```
+-------------------------+
| Tables_in_chat_db       |
+-------------------------+
| conversation_participants|
| conversations           |
| message_attachments     |
| message_reactions       |
| message_status          |
| messages                |
| users                   |
+-------------------------+
```

### 4. Test Registration
- Go to /register
- Create account
- Should redirect to /login

### 5. Test Login
- Go to /login
- Enter credentials
- Should redirect to /chat

## Common Startup Issues

| Issue | Solution |
|-------|----------|
| MySQL not found | Install: `brew install mysql` |
| Port in use | Run: `./check-port.sh` |
| Database error | Create: `CREATE DATABASE chat_db` |
| Build failed | Run: `./gradlew clean build` |
| Permission denied | Run: `chmod +x *.sh` |

## Need Help?

See full documentation:
- `TROUBLESHOOTING.md` - Common issues
- `README.md` - Complete guide
- `QUICKSTART.md` - Quick reference

---

**TL;DR - Just run:**
```bash
./start.sh
```

Then open: http://localhost:8080 🚀
