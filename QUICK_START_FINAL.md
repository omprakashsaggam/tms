# 🚀 QUICK START - Complete TMS Implementation

## ⚡ Start the Application

### Step 1: Build
```bash
cd D:\TenantManagementSystem
mvn clean install -DskipTests
```

### Step 2: Run
```bash
mvn spring-boot:run
```

### Step 3: Access
- **URL**: http://localhost:8080
- **Admin Login**: admin / admin123

---

## 👥 Test the Features

### 1. Admin Dashboard Test
1. Login as admin
2. You'll see the **Admin Dashboard** with:
   - Statistics cards (Properties, Tenants, Revenue, Requests)
   - Revenue chart
   - Occupancy chart
   - Recent tenants
   - Recent payments

### 2. Create a Tenant
1. Go to "Tenants" → "Add New Tenant"
2. Fill in details:
   - Email: your-email@gmail.com (use real email!)
   - Name, phone, etc.
   - Monthly Rent: 1000
3. Click "Create Tenant & Send Invitation"
4. Check email for welcome message with credentials

### 3. Test Tenant Dashboard
1. Logout from admin
2. Login with tenant credentials from email
3. You'll see the **Tenant Dashboard** with:
   - Welcome banner
   - Quick actions (Pay Rent, Request Maintenance, Payment History)
   - Property info card
   - Rent due card with amount
   - Maintenance requests list
   - Payment history

### 4. Test Online Payment
1. As tenant, click "Pay Rent" or "Pay Now"
2. You'll be redirected to Stripe payment page
3. Use test card: `4242 4242 4242 4242`
4. Enter any future expiry, CVC, ZIP
5. Click "Pay Securely"
6. Payment will be recorded and confirmation email sent

### 5. Test Maintenance Request
1. As tenant, click "Request Maintenance"
2. Fill in:
   - Title: "Leaking faucet"
   - Description: "Kitchen sink is leaking"
   - Priority: High
3. Submit
4. Admin receives email notification
5. Request appears in tenant's list

### 6. Test Payment Reminders
The system automatically sends reminders:
- 7 days before rent due
- 3 days before rent due
- On rent due date

**Manual Test**:
```java
// In PaymentReminderService (for testing)
paymentReminderService.sendManualReminder(tenantId);
```

---

## 📊 Features Overview

### Admin Can:
- ✅ View comprehensive dashboard
- ✅ Create/manage tenants
- ✅ View all properties
- ✅ Track all payments
- ✅ Monitor maintenance requests
- ✅ See real-time statistics
- ✅ View charts and analytics

### Tenant Can:
- ✅ View personal dashboard
- ✅ Pay rent online (Stripe)
- ✅ Submit maintenance requests
- ✅ View payment history
- ✅ See property information
- ✅ Track rent due dates
- ✅ Receive email reminders

---

## 📧 Email Notifications

### Tenants Receive:
1. **Welcome Email** - Login credentials on account creation
2. **Payment Reminder** - 7 days, 3 days, and on due date
3. **Payment Confirmation** - After successful payment
4. **Maintenance Status Update** - When request status changes
5. **Property Assignment** - When assigned to property

### Admins Receive:
1. **Tenant Created** - When new tenant added
2. **Maintenance Request** - When tenant submits request
3. **Payment Received** - When payment is made (optional)

---

## 🎨 Dashboard Features

### Admin Dashboard:
- **Statistics Cards**: Total properties, active tenants, total revenue, pending requests
- **Revenue Chart**: Line chart showing monthly revenue trends
- **Occupancy Chart**: Doughnut chart showing occupied vs vacant properties
- **Recent Tenants**: List of last 5 tenants with status badges
- **Recent Payments**: List of last 5 payments with amounts
- **Notification Bell**: Shows count of pending maintenance requests
- **Auto-refresh**: Statistics update every minute

### Tenant Dashboard:
- **Welcome Banner**: Personalized greeting
- **Quick Actions**: 3 interactive cards for common tasks
- **Property Card**: Shows assigned property details
- **Rent Due Card**: Displays next payment amount and date
- **Maintenance List**: Shows tenant's maintenance requests with status
- **Payment History**: Last 5 payments with status badges
- **Pay Rent Modal**: Inline payment option
- **Maintenance Modal**: Quick request submission

---

## 💳 Payment Flow

### Email Reminder:
```
1. Scheduled job runs daily at 9:00 AM
2. Calculates due date based on move-in date
3. Sends email with Stripe payment link
4. Tenant clicks "Pay Now with Stripe"
5. Redirected to secure payment page
6. Enters card details
7. Payment processed
8. Confirmation email sent
9. Payment recorded in database
```

### Manual Payment:
```
1. Tenant logs into dashboard
2. Clicks "Pay Rent" button
3. Redirected to Stripe payment page
4. Completes payment
5. Returns to dashboard with success message
```

---

## 🔧 Troubleshooting

### Issue: Dashboards not showing correctly
**Solution**: 
- Ensure Tailwind CSS CDN is loading
- Check browser console for errors
- Clear browser cache

### Issue: Payment reminder not sending
**Solution**:
- Check if @EnableScheduling is enabled
- Verify tenant has moveInDate set
- Check email configuration in application.properties
- Look at logs for errors

### Issue: Stripe payment failing
**Solution**:
- Verify Stripe API keys are correct
- Use test card: 4242 4242 4242 4242
- Check Stripe dashboard for errors
- Verify HTTPS in production

### Issue: Can't access tenant data
**Solution**:
- Ensure tenant has linked user account
- Check if user_id is set in tenants table
- Verify authentication is working

---

## 📝 Important Notes

### For Development:
- ✅ Use test Stripe keys (already configured)
- ✅ Check spam folder for emails
- ✅ MongoDB not required - using MySQL
- ✅ H2 console not available - using MySQL Workbench
- ✅ JPA auto-creates/updates tables

### For Production:
- ⚠️ Change Stripe to live keys
- ⚠️ Enable HTTPS
- ⚠️ Set secure cookie flags
- ⚠️ Use environment variables for secrets
- ⚠️ Set ddl-auto to validate (not update)
- ⚠️ Configure production email SMTP
- ⚠️ Set up database backups

---

## 🎯 Success Checklist

After starting the application, verify:

- [ ] Application starts without errors
- [ ] Can access http://localhost:8080
- [ ] Admin login works (admin/admin123)
- [ ] Admin dashboard shows statistics
- [ ] Can create new tenant
- [ ] Welcome email received by tenant
- [ ] Tenant can login with credentials
- [ ] Tenant dashboard loads correctly
- [ ] Can submit maintenance request
- [ ] Admin receives maintenance email
- [ ] Can initiate rent payment
- [ ] Stripe payment page loads
- [ ] Payment can be completed
- [ ] Payment confirmation email received
- [ ] Payment appears in history
- [ ] Charts display correctly
- [ ] All navigation works
- [ ] Logout works for both roles

---

## 🚦 Quick Commands

### Start Application:
```bash
mvn spring-boot:run
```

### Stop Application:
```
Ctrl + C
```

### Clean Build:
```bash
mvn clean install
```

### Check Database:
```bash
mysql -u root -pPrakash@1
USE tms;
SHOW TABLES;
SELECT * FROM tenants;
```

### View Logs:
Check console where mvn spring-boot:run is running

---

## 📱 Responsive Design

All dashboards are fully responsive:
- ✅ Desktop (1920px+)
- ✅ Laptop (1024px - 1919px)
- ✅ Tablet (768px - 1023px)
- ✅ Mobile (320px - 767px)

Test by resizing browser window!

---

## 🎨 Color Guide

### Admin Dashboard:
- Blue (#667eea) - Primary elements
- Green (#22c55e) - Success/Active states
- Orange (#f59e0b) - Warnings/Pending
- Purple (#8b5cf6) - Revenue/Financial

### Tenant Dashboard:
- Blue-Indigo gradient - Header/Primary
- Green gradient - Rent payment
- Orange - Maintenance
- Blue - Information

---

## 📊 Default Test Data

After first run, you'll have:
- **Admin User**: admin / admin123 (ROLE_ADMIN)
- **Sample Properties**: If DataInitializer is enabled
- **Sample Tenants**: Create via admin panel

---

## 🔐 Security

### Implemented:
- ✅ JWT authentication
- ✅ HTTP-only cookies
- ✅ Role-based access control
- ✅ Password encryption (BCrypt)
- ✅ Secure payment processing (Stripe)
- ✅ Email validation
- ✅ CSRF protection

### User Isolation:
- ✅ Tenants can only see their own data
- ✅ Admins can see all data
- ✅ API endpoints properly secured
- ✅ Dashboard routes protected

---

## 💡 Tips for Best Experience

1. **Use Real Email** - To receive actual notifications
2. **Test Stripe** - Use test card numbers
3. **Check Console** - For any errors or logs
4. **Monitor Database** - Use MySQL Workbench
5. **Review Emails** - Check spam folder if not received
6. **Try Mobile** - Test responsive design
7. **Clear Cache** - If changes don't appear
8. **Use Incognito** - To test fresh sessions

---

## 🎊 You're All Set!

The application is **fully functional** with:
- ✅ Separate Admin/Tenant dashboards
- ✅ Professional Tailwind CSS design
- ✅ Online payments via Stripe
- ✅ Automated email reminders
- ✅ Complete feature set
- ✅ Production-ready code

**Enjoy your advanced Tenant Management System!** 🚀

---

**Need Help?**
- Check `COMPLETE_IMPLEMENTATION_SUMMARY.md` for detailed docs
- Review application logs in console
- Refer to `TESTING_GUIDE.md` for step-by-step testing

