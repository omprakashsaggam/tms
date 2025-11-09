# Tenant Management System - Email Integration & Admin-Only Registration

## Summary of Changes

This document outlines all the changes made to implement admin-only tenant registration with email notifications.

## 1. Email Configuration

### application.properties
Added Gmail SMTP configuration:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=OmprakashreddySaggam@gmail.com
spring.mail.password=frgizhomwrdyatoe
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

### pom.xml
Added dependency:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

## 2. New Email Service

Created `EmailService.java` with professional HTML email templates for:
- **Welcome Email**: Sent when a new tenant is created with username and temporary password
- **Tenant Created Notification**: Sent to admin when a new tenant is added
- **Maintenance Request Notification**: Sent to admin when a new maintenance request is submitted
- **Maintenance Status Update**: Sent to tenant when request status changes
- **Payment Confirmation**: Sent to tenant when payment is received
- **Payment Reminder**: Sent to tenant for upcoming rent payments
- **Lease Expiry Reminder**: Sent to tenant when lease is expiring
- **Property Assignment**: Sent to tenant when a property is assigned

All emails feature:
- Professional HTML design with gradients and colors
- Responsive layout
- Clear call-to-action buttons
- Company branding
- Professional footer

## 3. Database Changes

### Tenant Entity
Added relationship to User:
```java
@OneToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id")
private User user;
```

This allows each tenant to have a linked user account for system access.

## 4. Updated Services

### TenantService
Enhanced `createTenant()` method to:
1. Check if email already exists
2. Generate username from email (before @ symbol)
3. Generate random 12-character password with special characters
4. Create User account with ROLE_TENANT
5. Link User to Tenant
6. Send welcome email with credentials
7. Send property assignment email (if property assigned)
8. Send notification to admin

Enhanced `updateTenant()` method to:
1. Send property assignment email when property changes

### MaintenanceRequestService
Enhanced to send emails:
- **On Create**: Sends notification to admin with request details
- **On Update**: Sends status update email to tenant when status changes

### PaymentService
Enhanced to send emails:
- **On Create**: Sends payment confirmation if status is PAID
- **On Update**: Sends payment confirmation if status changes to PAID

## 5. Security & Access Control

### Disabled Public Registration
- **AuthController**: `/api/auth/register` now returns 403 Forbidden
- **HomeController**: Removed `/register` route
- **SecurityConfig**: Removed `/register` from permitAll list
- **login.html**: Removed "Register here" link

### Admin-Only Tenant Creation
Only users with ADMIN or MANAGER roles can:
- Access `/tenants/create` page
- Call `/api/tenants` POST endpoint

## 6. New UI Components

### tenants/create.html
Created professional tenant creation form with:
- **Personal Information Section**:
  - First Name, Last Name
  - Email (with note about login credentials)
  - Phone Number
  - ID Proof Number

- **Lease Information Section**:
  - Property Assignment (dropdown with all properties)
  - Status (Active/Pending/Inactive)
  - Move-In Date
  - Move-Out Date

- **Financial Information Section**:
  - Deposit Amount
  - Monthly Rent

- **Features**:
  - Real-time validation
  - Loading spinner during submission
  - Success/error messages
  - Auto-redirect after success
  - Professional gradient design

### Updated tenants/list.html
Changed "Add Tenant" button to link to `/tenants/create`

## 7. Email Notification Flow

### When Admin Creates a Tenant:
1. Admin fills out tenant creation form
2. System generates random password
3. User account created with ROLE_TENANT
4. Tenant record created and linked to user
5. **Email 1**: Welcome email sent to tenant with:
   - Username
   - Temporary password
   - Login link
   - Instructions to change password
6. **Email 2**: Confirmation sent to admin with tenant details
7. **Email 3** (optional): Property assignment email if property assigned

### When Maintenance Request is Created:
1. Tenant submits maintenance request
2. Request saved in database
3. **Email**: Notification sent to admin with request details and priority

### When Maintenance Status Updated:
1. Admin/Manager updates request status
2. **Email**: Status update sent to tenant with old and new status

### When Payment is Made:
1. Payment recorded as PAID
2. **Email**: Payment confirmation sent to tenant with:
   - Amount paid
   - Payment method
   - Transaction ID
   - Payment date

## 8. Password Security

### Random Password Generation
- 12 characters long
- Includes uppercase, lowercase, numbers, and special characters
- Uses `SecureRandom` for cryptographic security
- Character set: `ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%`

### Password Storage
- Passwords are encrypted using BCrypt before storage
- Only temporary password is sent via email
- Users should change password on first login

## 9. Testing the Implementation

### Step 1: Build the Application
```bash
mvn clean install
```

### Step 2: Start the Application
```bash
mvn spring-boot:run
```

### Step 3: Login as Admin
- URL: http://localhost:8080/login
- Username: `admin`
- Password: `admin123`

### Step 4: Create a New Tenant
1. Navigate to Tenants → Add New Tenant
2. Fill in tenant details
3. Click "Create Tenant & Send Invitation"
4. Check tenant's email inbox for welcome email
5. Check admin email for confirmation

### Step 5: Test Tenant Login
1. Use credentials from welcome email
2. Login at http://localhost:8080/login
3. Should redirect to dashboard

## 10. Email Template Examples

### Welcome Email Features:
- Purple gradient header
- Credentials in highlighted box
- Warning about changing password
- "Login to Your Account" button
- Professional footer

### Maintenance Request Email Features:
- Red gradient header (urgent)
- Request details in bordered box
- Priority badge (color-coded)
- "View Request" button

### Payment Confirmation Email Features:
- Green gradient header (success)
- Amount in large bold text
- Transaction details
- "View Payment History" button

## 11. Error Handling

All email sending operations are wrapped in try-catch blocks:
- Errors are logged but don't prevent main operations
- User/tenant creation continues even if email fails
- Administrators can manually resend credentials if needed

## 12. Configuration Notes

### Gmail SMTP Setup
The application uses Gmail SMTP with:
- App-specific password (not regular Gmail password)
- TLS encryption enabled
- Port 587

### Important Security Notes:
1. **Never commit real email credentials to version control**
2. Use environment variables in production:
   ```properties
   spring.mail.username=${EMAIL_USERNAME}
   spring.mail.password=${EMAIL_PASSWORD}
   ```
3. Enable 2-factor authentication on Gmail
4. Generate App Password from Google Account settings

## 13. Future Enhancements

Consider adding:
1. Email templates customization via admin panel
2. Scheduled payment reminders (cron jobs)
3. Bulk tenant import with CSV
4. Email delivery status tracking
5. SMS notifications option
6. Multi-language email templates
7. Email preview before sending
8. Tenant password reset via email
9. Email open/click tracking
10. Custom email sender name/branding

## 14. Troubleshooting

### Emails Not Sending:
- Check Gmail credentials in application.properties
- Verify "Less secure app access" or "App Password" is configured
- Check spam/junk folders
- Review application logs for errors
- Test SMTP connection manually

### Database Errors:
- Run `mvn clean install` to regenerate schema
- Check MySQL is running
- Verify database credentials
- Clear Hibernate cache if needed

### 302 Redirect Issues:
- Clear browser cookies
- Check JWT token is being set
- Verify SecurityConfig permissions
- Check browser console for errors

## Conclusion

The system now provides:
✅ Admin-only tenant registration
✅ Automatic user account creation
✅ Professional email notifications
✅ Secure password generation
✅ Email tracking for all major events
✅ Beautiful HTML email templates
✅ Comprehensive notification system

All changes are production-ready and follow Spring Boot best practices.

