# 🔧 Troubleshooting Guide

## Fixed Issues

### ✅ Logout Not Working (404 Error)

**Problem:** Clicking logout shows "No static resource logout" error

**Root Cause:** 
- Logout button was using JavaScript `window.location.href = '/logout'` (GET request)
- Spring Security requires POST request for logout for CSRF protection

**Solution Applied:**
1. Changed logout button to use HTML form with POST method
2. Updated `SecurityConfig.java` to explicitly configure logout URL
3. Removed JavaScript logout function

**Before:**
```html
<button class="btn-logout" onclick="logout()">Logout</button>
```

**After:**
```html
<form th:action="@{/logout}" method="post">
    <button type="submit" class="btn-logout">Logout</button>
</form>
```

**SecurityConfig.java:**
```java
.logout(logout -> logout
    .logoutUrl("/logout")
    .logoutSuccessUrl("/login?logout")
    .invalidateHttpSession(true)
    .deleteCookies("JSESSIONID")
    .permitAll()
)
```

---

## Common Issues & Solutions

### 1. 404 - Page Not Found

**Symptoms:**
- "Whitelabel Error Page"
- "No static resource [resource-name]"

**Causes & Solutions:**

#### a) Missing Controller Mapping
**Solution:** Check if controller exists for the URL
```java
@GetMapping("/your-path")
public String yourMethod() {
    return "template-name";
}
```

#### b) Template Not Found
**Solution:** Verify template exists in `src/main/resources/templates/`
```
templates/
├── login.html
├── register.html
└── chat.html
```

#### c) Static Resources Not Found
**Solution:** Check files are in `src/main/resources/static/`
```
static/
├── css/
│   └── chat.css
└── js/
    └── chat.js
```

### 2. WebSocket Connection Closed

**Symptoms:**
```
java.lang.IllegalStateException: Message will not be sent because 
the WebSocket session has been closed
```

**Causes:**
- User navigated away or closed browser
- Network interruption
- Session timeout

**Solution:**
This is normal behavior - WebSocket tries to send to disconnected client.

**Prevention:**
```java
// In WebSocketEventListener
@EventListener
public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
    // Clean up user session
    log.info("WebSocket disconnected");
}
```

### 3. Port Already in Use

**Symptoms:**
```
Web server failed to start. Port 8080 was already in use.
```

**Solution:**
```bash
# Check what's using port 8080
./check-port.sh

# Or manually
lsof -i :8080
lsof -ti :8080 | xargs kill -9
```

### 4. Database Connection Failed

**Symptoms:**
```
com.mysql.cj.jdbc.exceptions.CommunicationsException: 
Communications link failure
```

**Solutions:**

#### a) MySQL Not Running
```bash
# Start MySQL
brew services start mysql

# Or
mysql.server start
```

#### b) Wrong Credentials
Check `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/chat_db
    username: root
    password: yourpassword
```

#### c) Database Doesn't Exist
```bash
mysql -u root -p
CREATE DATABASE chat_db;
```

### 5. CSRF Token Error

**Symptoms:**
- Form submission fails
- "Invalid CSRF token" error

**Solution:**
Make sure forms include CSRF token (Thymeleaf does this automatically):
```html
<form th:action="@{/your-endpoint}" method="post">
    <!-- Thymeleaf adds CSRF token automatically -->
    <button type="submit">Submit</button>
</form>
```

For AJAX requests, include CSRF token:
```javascript
const csrfToken = document.getElementById('csrfToken').value;
const csrfHeader = document.getElementById('csrfHeader').value;

fetch('/api/endpoint', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        [csrfHeader]: csrfToken
    },
    body: JSON.stringify(data)
});
```

### 6. Gradle Build Failed

**Symptoms:**
- Compilation errors
- Dependency resolution failed

**Solutions:**

#### a) Clean and Rebuild
```bash
./gradlew clean build
```

#### b) Refresh Dependencies
```bash
./gradlew clean build --refresh-dependencies
```

#### c) Clear Gradle Cache
```bash
rm -rf ~/.gradle/caches
./gradlew clean build
```

### 7. IntelliJ Can't Find Classes

**Symptoms:**
- Red underlines on valid code
- "Cannot resolve symbol"

**Solutions:**

#### a) Invalidate Caches
```
File → Invalidate Caches → Invalidate and Restart
```

#### b) Reimport Gradle Project
```
Right-click build.gradle → Reload Gradle Project
```

#### c) Rebuild Project
```
Build → Rebuild Project
```

### 8. Thymeleaf Template Error

**Symptoms:**
```
org.thymeleaf.exceptions.TemplateInputException
```

**Common Causes:**

#### a) Missing Namespace
```html
<!-- Add these to <html> tag -->
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
```

#### b) Null Object Reference
```html
<!-- Use safe navigation -->
<span th:text="${user?.displayName}">Default</span>

<!-- Or check for null -->
<div th:if="${user != null}">
    <span th:text="${user.displayName}">Name</span>
</div>
```

### 9. WebSocket Not Connecting

**Symptoms:**
- Messages not showing in real-time
- Console error: "WebSocket connection failed"

**Solutions:**

#### a) Check WebSocket URL
```javascript
const socket = new SockJS('http://localhost:8080/ws');
// Make sure URL matches your server
```

#### b) Check Security Config
```java
.csrf(csrf -> csrf
    .ignoringRequestMatchers("/ws/**"))
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/ws/**").permitAll()
)
```

#### c) Check Browser Console
Look for errors like:
- CORS issues
- Connection refused
- 403 Forbidden

### 10. Session Expired

**Symptoms:**
- Logged out unexpectedly
- "Session expired" message

**Solutions:**

#### a) Increase Session Timeout
```yaml
server:
  servlet:
    session:
      timeout: 30m  # 30 minutes
```

#### b) Implement Remember Me
```java
.rememberMe(remember -> remember
    .key("uniqueAndSecret")
    .tokenValiditySeconds(86400) // 1 day
)
```

---

## Debugging Tips

### 1. Enable Debug Logging
```yaml
logging:
  level:
    com.kayple.chat: DEBUG
    org.springframework.security: DEBUG
    org.springframework.web: DEBUG
```

### 2. Check Application Logs
```bash
# When running with gradlew bootRun
# Logs appear in terminal

# Or check build/logs/ if configured
```

### 3. Use Browser DevTools
- **Console:** JavaScript errors
- **Network:** API calls, WebSocket connections
- **Application:** Cookies, Local Storage

### 4. Test Endpoints
```bash
# Test if endpoint exists
curl -X GET http://localhost:8080/login

# Test POST with CSRF
curl -X POST http://localhost:8080/logout \
  -H "Cookie: JSESSIONID=your-session-id" \
  -H "X-CSRF-TOKEN: your-csrf-token"
```

---

## Quick Fixes Checklist

When something goes wrong:

- [ ] Restart the application
- [ ] Clear browser cache
- [ ] Check port is not in use
- [ ] Verify MySQL is running
- [ ] Check application.yml settings
- [ ] Look at console/logs for errors
- [ ] Try in incognito/private window
- [ ] Rebuild: `./gradlew clean build`
- [ ] Check this troubleshooting guide

---

## Getting Help

If issues persist:

1. Check the error message carefully
2. Search the error in logs
3. Review the specific section in this guide
4. Check Spring Boot documentation
5. Review security configuration

---

## Recent Fixes Applied

✅ **Logout 404 Error** - Fixed by using POST form instead of GET
✅ **WebSocket Session Closed** - Normal behavior, added better error handling
✅ **Port Management** - Added `check-port.sh` script
✅ **Gradle Setup** - Complete migration from Maven

---

**Most Common Issue:** Port 8080 in use
**Quick Fix:** `./check-port.sh`
