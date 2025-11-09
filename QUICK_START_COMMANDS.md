# Quick Start Commands

## 🚀 Start the Application

### Step 1: Navigate to Project
```bash
cd D:\TenantManagementSystem
```

### Step 2: Build (First Time or After Changes)
```bash
mvn clean install -DskipTests
```

### Step 3: Run the Application
```bash
mvn spring-boot:run
```

### Step 4: Access the Application
Open browser: **http://localhost:8080**

---

## 🔑 Default Login Credentials

**Admin Account:**
- Username: `admin`
- Password: `admin123`

---

## 📋 Quick Test Scenario

### Test 1: Create New Tenant
```
1. Login as admin
2. Click "Tenants" → "Add New Tenant"
3. Fill form:
   - First Name: John
   - Last Name: Doe
   - Email: your-test-email@gmail.com
   - Phone: +1234567890
   - Status: Active
   - Monthly Rent: 1000
4. Click "Create Tenant & Send Invitation"
5. Check email for welcome message
```

### Test 2: Verify Tenant Login
```
1. Logout from admin
2. Check tenant's email for credentials
3. Login with tenant credentials
4. Should see dashboard
```

### Test 3: Maintenance Request
```
1. Login as tenant
2. Go to "Maintenance"
3. Create new request
4. Check admin email for notification
```

### Test 4: Update Maintenance Status
```
1. Login as admin
2. Go to "Maintenance"
3. Update status of tenant's request
4. Check tenant email for update notification
```

### Test 5: Record Payment
```
1. Login as admin
2. Go to "Payments"
3. Create payment for tenant (status: PAID)
4. Check tenant email for confirmation
```

---

## 🛑 Stop the Application

Press: `Ctrl + C` in the terminal where application is running

---

## 🔧 Troubleshooting Commands

### Check if MySQL is Running
```bash
mysql -u root -p
```

### Check Port 8080
```bash
netstat -ano | findstr :8080
```

### Kill Process on Port 8080
```bash
taskkill /PID <PID> /F
```

### Clean Build (if errors)
```bash
mvn clean
mvn install -DskipTests
```

### View Application Logs
Check the console where `mvn spring-boot:run` is running

---

## 📊 Database Commands

### Access MySQL
```bash
mysql -u root -pPrakash@1
```

### Select Database
```sql
USE tms;
```

### View Tables
```sql
SHOW TABLES;
```

### View Tenants
```sql
SELECT * FROM tenants;
```

### View Users
```sql
SELECT * FROM users;
```

### View Tenant-User Link
```sql
SELECT t.id, t.first_name, t.last_name, t.email, u.username, u.enabled
FROM tenants t
LEFT JOIN users u ON t.user_id = u.id;
```

---

## 📧 Test Email Delivery

### Using Real Gmail
1. Use your own Gmail address as tenant email
2. Check inbox and spam folder
3. Emails should arrive within seconds

### Email Logs
Check console output for:
```
INFO  c.t.t.service.EmailService : Welcome email sent successfully to: email@example.com
INFO  c.t.t.service.TenantService : User account created for tenant: username
```

---

## 🎯 Success Indicators

✅ Application starts without errors  
✅ Can access http://localhost:8080  
✅ Can login as admin  
✅ Can access tenant creation page  
✅ Form submits successfully  
✅ Welcome email received  
✅ Admin notification received  
✅ Tenant can login  

---

## 📁 Key Files Location

### Configuration
- `src/main/resources/application.properties`

### Services
- `src/main/java/com/tnt/tenantmanagementsystem/service/EmailService.java`
- `src/main/java/com/tnt/tenantmanagementsystem/service/TenantService.java`

### Controllers
- `src/main/java/com/tnt/tenantmanagementsystem/controller/AuthController.java`
- `src/main/java/com/tnt/tenantmanagementsystem/controller/TenantController.java`

### UI
- `src/main/resources/templates/tenants/create.html`
- `src/main/resources/templates/login.html`

### Documentation
- `EMAIL_INTEGRATION_SUMMARY.md`
- `EMAIL_TEMPLATES_DOCUMENTATION.md`
- `TESTING_GUIDE.md`
- `ADMIN_QUICK_REFERENCE.md`

---

## ⚡ Pro Tips

1. **First Run**: Use `mvn clean install` to download dependencies
2. **Subsequent Runs**: Use `mvn spring-boot:run` directly
3. **After Code Changes**: Run `mvn clean install` again
4. **Check Logs**: Always monitor console for errors
5. **Test Emails**: Use your own email first to verify
6. **Database**: Ensure MySQL is running before starting app
7. **Port Conflict**: Make sure port 8080 is free

---

## 🆘 Common Issues

### Issue: "Cannot connect to database"
```bash
# Check MySQL is running
mysql -u root -p

# Create database if needed
CREATE DATABASE IF NOT EXISTS tms;
```

### Issue: "Port 8080 already in use"
```bash
# Find and kill process
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Issue: "Email not sending"
- Check Gmail credentials in application.properties
- Verify internet connection
- Check spam folder
- Review console logs

### Issue: "Build failed"
```bash
# Clean and rebuild
rmdir /s /q target
mvn clean install -DskipTests
```

---

## 🎓 Learning Resources

- Spring Boot Mail: https://spring.io/guides/gs/sending-email/
- Thymeleaf: https://www.thymeleaf.org/
- Spring Security: https://spring.io/projects/spring-security
- JPA/Hibernate: https://spring.io/projects/spring-data-jpa

---

**Last Updated**: January 2025  
**Status**: Ready to Run ✅

