# Quick Setup Guide - Email Integration Testing

## Prerequisites
1. MySQL running on localhost:3306
2. Database `tms` created
3. Maven installed
4. Java 21 installed

## Step 1: Build the Application
```bash
cd D:\TenantManagementSystem
mvn clean install -DskipTests
```

## Step 2: Start the Application
```bash
mvn spring-boot:run
```

Wait for the message: `Started TenantManagementSystemApplication`

## Step 3: Access the Application
Open browser and navigate to: **http://localhost:8080**

## Step 4: Login as Admin
- **URL**: http://localhost:8080/login
- **Username**: `admin`
- **Password**: `admin123`

## Step 5: Create a New Tenant

1. Click on **"Tenants"** in the navigation menu
2. Click **"Add New Tenant"** button
3. Fill in the form:
   - **First Name**: John
   - **Last Name**: Doe
   - **Email**: test@example.com (use a real email to test)
   - **Phone Number**: +1234567890
   - **Status**: Active
   - **Monthly Rent**: 1000
4. Click **"Create Tenant & Send Invitation"**

## Step 6: Verify Emails Sent

Check the email inbox for:
1. **Tenant Email** (test@example.com): Welcome email with login credentials
2. **Admin Email** (OmprakashreddySaggam@gmail.com): Tenant creation notification

## Step 7: Test Tenant Login

1. Logout from admin account
2. Login with tenant credentials from email:
   - Username: From welcome email
   - Password: From welcome email (temporary password)
3. Should successfully login and see dashboard

## Expected Email: Welcome Message

```
Subject: Welcome to Tenant Management System - Your Account Details

Dear John Doe,

Welcome to the Tenant Management System! Your account has been successfully created by the administrator. Below are your login credentials:

Username: john.doe
Temporary Password: Xyz123!@#Abc

⚠️ Important: For security reasons, please change your password immediately after your first login.

[Login to Your Account Button]
```

## Testing Email Notifications

### Test Maintenance Request Email:
1. Login as tenant
2. Go to Maintenance
3. Create a new maintenance request
4. Admin should receive email notification

### Test Payment Confirmation Email:
1. Login as admin
2. Go to Payments
3. Create a payment for tenant with status "PAID"
4. Tenant should receive payment confirmation email

### Test Maintenance Status Update Email:
1. Login as admin
2. Go to Maintenance
3. Update a request status (e.g., from OPEN to IN_PROGRESS)
4. Tenant should receive status update email

## Troubleshooting

### Database Connection Issues:
```bash
# Check MySQL is running
mysql -u root -p

# Create database if not exists
CREATE DATABASE IF NOT EXISTS tms;
```

### Email Not Sending:
- Check Gmail credentials in `src/main/resources/application.properties`
- Verify Gmail App Password is correct
- Check spam/junk folder
- Look at application logs for email errors

### Port Already in Use (8080):
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID)
taskkill /PID <PID> /F
```

### Build Errors:
```bash
# Clean and rebuild
mvn clean install -DskipTests

# If issues persist, delete target folder
rmdir /s /q target
mvn clean install -DskipTests
```

## Verifying Email Service

Check application logs for:
```
INFO  c.t.t.service.EmailService : Welcome email sent successfully to: test@example.com
INFO  c.t.t.service.TenantService : User account created for tenant: john.doe
INFO  c.t.t.service.TenantService : Tenant created successfully: 1
```

## Testing Different Scenarios

### Scenario 1: Create Tenant Without Property
- Leave "Assign Property" as "Select Property (Optional)"
- Should create tenant and send only welcome email

### Scenario 2: Create Tenant With Property
- Select a property from dropdown
- Should send welcome email + property assignment email (2 emails to tenant)

### Scenario 3: Duplicate Email
- Try creating tenant with same email
- Should show error: "Email already exists"

### Scenario 4: Update Tenant Property
1. Edit existing tenant
2. Change assigned property
3. Tenant should receive property assignment email

## Email Templates Preview

All emails include:
- ✅ Professional gradient headers
- ✅ Clear, readable content
- ✅ Call-to-action buttons
- ✅ Company branding
- ✅ Mobile responsive design
- ✅ Footer with copyright

## Security Notes

### For Production:
1. Use environment variables for email credentials
2. Enable HTTPS
3. Set secure cookie flags
4. Use real domain in email links
5. Implement rate limiting on emails
6. Add email verification

### Password Security:
- Random passwords are 12 characters
- Include uppercase, lowercase, numbers, special chars
- Stored encrypted with BCrypt
- Sent only once via email
- Should be changed on first login

## Next Steps After Testing

1. ✅ Verify all emails are received
2. ✅ Test tenant login with credentials
3. ✅ Create maintenance request (test notification)
4. ✅ Make payment (test confirmation)
5. ✅ Update maintenance status (test update email)
6. ✅ Assign property to tenant (test assignment email)

## Support

If you encounter any issues:
1. Check application logs in console
2. Review `EMAIL_INTEGRATION_SUMMARY.md` for detailed documentation
3. Verify all dependencies are installed
4. Check database connection
5. Verify email credentials

## Success Indicators

✅ Application starts without errors
✅ Can login as admin
✅ Can access tenant creation page
✅ Form submits successfully
✅ Welcome email received by tenant
✅ Admin notification email received
✅ Tenant can login with credentials
✅ All email templates display correctly

Happy Testing! 🚀

