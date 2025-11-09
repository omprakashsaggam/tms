# Troubleshooting 302 Redirect Issue - Step by Step Guide

## Quick Diagnosis Steps

### Step 1: Check if Login is Successful
1. Open browser DevTools (F12)
2. Go to Network tab
3. Navigate to `http://localhost:8080/login`
4. Enter credentials and click Login
5. Check the `/api/auth/login` request:
   - **Status should be 200 OK**
   - If 400/401: Wrong credentials or server error
   - If 500: Check server logs for exceptions

### Step 2: Verify Cookie is Set
1. In DevTools, go to Application tab (Chrome) or Storage tab (Firefox)
2. Navigate to Cookies → `http://localhost:8080`
3. Look for `JWT-TOKEN` cookie:
   - **Should be present** after successful login
   - Check properties:
     - HttpOnly: ✓ (should be checked)
     - Secure: ✗ (unchecked for localhost HTTP)
     - Path: `/`
     - Expires: ~24 hours from now

### Step 3: Check Console Logs
Open browser Console tab and look for:
```
Attempting login...
Login response status: 200
Login successful, response data: {token: "...", username: "...", roles: [...]}
All cookies: [may be empty due to HttpOnly]
Redirecting to dashboard...
```

### Step 4: Monitor Dashboard Request
1. After redirect, check Network tab for `/dashboard` request
2. Look at Request Headers:
   - Should include `Cookie: JWT-TOKEN=...`
   - If cookie is missing, authentication will fail

### Step 5: Check Server Logs
Look for these log messages:
```
Processing request: /dashboard
Checking cookies for JWT-TOKEN...
Found cookie: JWT-TOKEN = [PRESENT]
JWT-TOKEN cookie found!
Extracted username from JWT: admin
Authentication successful for user: admin
```

## Common Issues and Solutions

### Issue 1: Cookie Not Being Set

**Symptoms:**
- No `JWT-TOKEN` cookie in browser DevTools
- Login appears successful but dashboard redirects to login

**Solutions:**
1. Check AuthController is returning HTTP 200
2. Verify cookie is being added in AuthController:
   ```java
   Cookie jwtCookie = new Cookie("JWT-TOKEN", jwtResponse.getToken());
   jwtCookie.setHttpOnly(true);
   jwtCookie.setSecure(false);
   jwtCookie.setPath("/");
   jwtCookie.setMaxAge(24 * 60 * 60);
   response.addCookie(jwtCookie);
   ```
3. Clear all browser cookies and try again
4. Try in incognito/private browsing mode

### Issue 2: Cookie Set But Not Sent with Dashboard Request

**Symptoms:**
- Cookie visible in DevTools
- Dashboard request doesn't include cookie in headers
- 302 redirect to /login

**Solutions:**
1. Ensure `credentials: 'include'` is in all fetch calls:
   ```javascript
   fetch('/dashboard', {
       credentials: 'include'
   })
   ```
2. Check cookie domain matches current domain
3. Verify cookie path is `/` (not a specific path)
4. Check cookie hasn't expired

### Issue 3: Cookie Sent But Authentication Fails

**Symptoms:**
- Cookie present in request headers
- Still getting 302 redirect
- Server logs show JWT validation failure

**Solutions:**
1. Check server logs for JWT validation errors
2. Verify JWT secret key is consistent
3. Check JWT hasn't expired
4. Ensure UserDetailsService can load the user
5. Verify JwtUtil.validateToken() logic

### Issue 4: CORS Issues

**Symptoms:**
- Login works in Postman but not in browser
- CORS errors in console

**Solutions:**
1. Add CORS configuration:
   ```java
   @Bean
   public CorsFilter corsFilter() {
       CorsConfiguration config = new CorsConfiguration();
       config.setAllowCredentials(true);
       config.addAllowedOrigin("http://localhost:8080");
       config.addAllowedHeader("*");
       config.addAllowedMethod("*");
       
       UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
       source.registerCorsConfiguration("/**", config);
       return new CorsFilter(source);
   }
   ```

### Issue 5: Session/State Management Conflict

**Symptoms:**
- Intermittent authentication failures
- Works sometimes, fails other times

**Solutions:**
1. Verify SessionCreationPolicy is STATELESS:
   ```java
   .sessionManagement(session -> session
       .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
   )
   ```
2. Clear browser cache and cookies completely
3. Restart the application
4. Check for multiple authentication filters

## Manual Testing Checklist

- [ ] Application starts without errors
- [ ] Can access `/login` page
- [ ] Login with valid credentials returns 200
- [ ] `JWT-TOKEN` cookie is set in browser
- [ ] Console shows "Login successful" message
- [ ] Redirect to `/dashboard` occurs
- [ ] Dashboard request includes JWT-TOKEN cookie
- [ ] Dashboard page loads (no 302)
- [ ] Statistics load on dashboard
- [ ] Can navigate to /properties page
- [ ] Can navigate to /tenants page
- [ ] Can navigate to /maintenance page
- [ ] Can navigate to /payments page
- [ ] Logout clears cookie
- [ ] After logout, /dashboard redirects to /login

## Advanced Debugging

### Enable Detailed Spring Security Logs
Add to `application.properties`:
```properties
logging.level.org.springframework.security=TRACE
logging.level.org.springframework.security.web.FilterChainProxy=DEBUG
```

### Test with cURL
```bash
# Login and save cookies
curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  -c cookies.txt

# Access dashboard with cookies
curl -v http://localhost:8080/dashboard \
  -b cookies.txt
```

### Check Database
```sql
-- Verify user exists
SELECT * FROM users WHERE username = 'admin';

-- Check user roles
SELECT u.username, r.name 
FROM users u 
JOIN user_roles ur ON u.id = ur.user_id 
JOIN roles r ON ur.role_id = r.id
WHERE u.username = 'admin';
```

## Still Not Working?

If none of the above helps:

1. **Clean rebuild:**
   ```bash
   mvnw clean install
   ```

2. **Delete target directory:**
   ```bash
   rmdir /s /q target
   mvnw clean compile
   ```

3. **Clear browser completely:**
   - Close all browser windows
   - Clear all browsing data
   - Restart browser

4. **Check for port conflicts:**
   ```bash
   netstat -ano | findstr :8080
   ```

5. **Try different browser:**
   - Test in Chrome, Firefox, and Edge
   - Use incognito/private mode

6. **Verify MySQL is running:**
   ```bash
   mysql -u root -p
   ```

7. **Check application logs carefully:**
   - Look for any Exception stack traces
   - Check for JWT parsing errors
   - Verify database connection

## Need More Help?

Contact the development team with:
1. Full browser console logs
2. Server application logs
3. Network tab screenshot showing the request/response
4. Cookie details from DevTools
5. Steps to reproduce the issue

