        # Admin Quick Reference - Tenant Management

## 🔐 Admin Login
**URL**: http://localhost:8080/login  
**Username**: `admin`  
**Password**: `admin123`

---

## 👥 Adding a New Tenant

### Step-by-Step:
1. **Login** as admin
2. Click **"Tenants"** in navigation
3. Click **"Add New Tenant"** button
4. Fill in the form:
   - ✅ **Required**: First Name, Last Name, Email, Phone, Status
   - ⚪ **Optional**: ID Proof, Property, Dates, Rent
5. Click **"Create Tenant & Send Invitation"**

### What Happens Automatically:
- ✉️ System generates random password (12 characters)
- 👤 User account created with username from email
- 📧 Welcome email sent to tenant with credentials
- 📬 Confirmation email sent to admin
- 🏠 Property assignment email sent (if property selected)

### Email Timing:
- Welcome email: **Immediate** (within seconds)
- Admin notification: **Immediate**
- Property assignment: **Immediate** (if applicable)

---

## 📧 Email Notifications Overview

### Tenant Receives:
| Action | Email Subject | When |
|--------|---------------|------|
| Account Created | Welcome to TMS - Account Details | On tenant creation |
| Property Assigned | Property Assignment Confirmation | When property assigned/changed |
| Maintenance Updated | Maintenance Request Status Updated | Status change |
| Payment Received | Payment Confirmation | Payment marked as PAID |
| Rent Due | Payment Reminder - Rent Due | Manual/Scheduled |
| Lease Expiring | Lease Expiry Notice | Manual/Scheduled |

### Admin Receives:
| Action | Email Subject | When |
|--------|---------------|------|
| Tenant Created | New Tenant Added | On tenant creation |
| Maintenance Request | New Maintenance Request | Tenant submits request |

---

## 🔑 Tenant Login Process

### First-Time Login:
1. Tenant receives welcome email
2. Email contains:
   - Username (usually: firstname.lastname or email prefix)
   - Temporary Password (12 random characters)
3. Tenant logs in at: http://localhost:8080/login
4. **Important**: Tenant should change password immediately

### If Tenant Loses Credentials:
**Option 1**: Resend welcome email (feature to be added)  
**Option 2**: Admin manually resets password  
**Option 3**: Check admin email for copy of notification

---

## 🛠️ Maintenance Requests

### When Tenant Submits Request:
1. Tenant creates maintenance request
2. Admin receives email notification with:
   - Tenant name
   - Description of issue
   - Priority level (color-coded)
   - Link to view details

### When Admin Updates Status:
1. Admin changes request status
2. Tenant receives email with:
   - Old status
   - New status
   - Link to view details

### Status Options:
- 🔵 **OPEN**: New request
- 🟡 **IN_PROGRESS**: Being worked on
- 🟢 **RESOLVED**: Fixed
- ⚫ **CLOSED**: Completed

---

## 💰 Payment Tracking

### When Recording Payment:
1. Admin creates payment record
2. Set status to **PAID**
3. Tenant automatically receives:
   - Payment confirmation email
   - Receipt with transaction details
   - Amount, method, date

### Payment Statuses:
- ⏳ **PENDING**: Not yet paid
- ✅ **PAID**: Payment received
- ❌ **OVERDUE**: Past due date
- ⏸️ **PARTIAL**: Partial payment made

---

## 📊 Dashboard Features

### Admin Can:
- ✅ View all tenants
- ✅ Create new tenant accounts
- ✅ Assign properties
- ✅ Update tenant information
- ✅ Track maintenance requests
- ✅ Record payments
- ✅ View payment history
- ✅ Manage properties

### Tenants Can:
- ✅ View their dashboard
- ✅ Submit maintenance requests
- ✅ View payment history
- ✅ View assigned property
- ✅ Update profile (coming soon)

---

## 🎨 Email Template Colors

| Email Type | Header Color | Icon |
|------------|--------------|------|
| Welcome | Purple 💜 | 🎉 |
| Payment Confirmation | Green 💚 | ✓ |
| Maintenance Request | Red ❤️ | 🔧 |
| Status Update | Cyan 💙 | ℹ️ |
| Payment Reminder | Orange 🧡 | ⏰ |
| Property Assignment | Purple 💜 | 🏠 |

---

## ⚠️ Common Issues & Solutions

### Issue: Email Not Received
**Check**:
- ✅ Spam/Junk folder
- ✅ Email address spelling
- ✅ Application logs for errors
- ✅ Gmail credentials in config

**Solution**:
- Verify email in tenant profile
- Check application.properties settings
- Review console logs

### Issue: Tenant Can't Login
**Check**:
- ✅ Username from email (case-sensitive)
- ✅ Password from email (exact match)
- ✅ Browser cache cleared
- ✅ Caps Lock off

**Solution**:
- Copy-paste credentials from email
- Try different browser
- Check user account exists in database

### Issue: 302 Redirect Loop
**Check**:
- ✅ JWT cookie being set
- ✅ Browser allows cookies
- ✅ Incognito/private mode

**Solution**:
- Clear cookies and cache
- Enable cookies in browser
- Check browser console for errors

---

## 📝 Best Practices

### When Creating Tenants:
1. ✅ Use tenant's real email address
2. ✅ Double-check email spelling
3. ✅ Add phone number for backup contact
4. ✅ Assign property if known
5. ✅ Set correct status (usually ACTIVE or PENDING)
6. ✅ Enter move-in date for tracking
7. ✅ Record deposit and monthly rent

### Email Communication:
1. ✅ Inform tenants they'll receive welcome email
2. ✅ Tell them to check spam folder
3. ✅ Remind them to change password
4. ✅ Keep admin email accessible
5. ✅ Save tenant creation confirmations

### Security:
1. ✅ Never share admin credentials
2. ✅ Don't reuse passwords
3. ✅ Log out when done
4. ✅ Don't email passwords separately
5. ✅ Encourage tenants to change passwords

---

## 📞 Support Information

### Application Logs:
Located in console where `mvn spring-boot:run` is running

### Database:
- **Host**: localhost:3306
- **Database**: tms
- **Username**: root
- **Password**: Prakash@1

### Email:
- **Admin Email**: OmprakashreddySaggam@gmail.com
- **SMTP**: smtp.gmail.com:587

### Documentation:
- `EMAIL_INTEGRATION_SUMMARY.md` - Complete overview
- `EMAIL_TEMPLATES_DOCUMENTATION.md` - Email templates
- `TESTING_GUIDE.md` - Testing procedures

---

## 🚀 Quick Actions

### Create Tenant:
```
Tenants → Add New Tenant → Fill Form → Create
```

### View Maintenance:
```
Maintenance → View All → Filter by Status
```

### Record Payment:
```
Payments → Add Payment → Select Tenant → Save
```

### Assign Property:
```
Tenants → Edit Tenant → Select Property → Save
```

---

## 📋 Checklist for New Tenant

- [ ] Tenant details entered correctly
- [ ] Email address verified
- [ ] Welcome email sent successfully
- [ ] Admin confirmation received
- [ ] Tenant informed about email
- [ ] Property assigned (if applicable)
- [ ] Deposit recorded
- [ ] Monthly rent set
- [ ] Move-in date recorded
- [ ] Tenant can login successfully

---

## 🎯 Tips for Success

1. **Always verify email addresses** before creating accounts
2. **Test with your own email first** to see how it works
3. **Keep admin email accessible** for notifications
4. **Remind tenants to check spam** for first email
5. **Document custom passwords** if you bypass auto-generation
6. **Regular backups** of tenant information
7. **Update statuses** to keep system current
8. **Respond to maintenance requests** promptly

---

## 📅 Regular Tasks

### Daily:
- Check new maintenance requests
- Review payment notifications
- Respond to tenant emails

### Weekly:
- Review pending tenants
- Update maintenance statuses
- Record payments

### Monthly:
- Send payment reminders
- Review lease expiries
- Generate reports

---

**Need Help?** Check the documentation files or review application logs.

**Last Updated**: January 2025  
**Version**: 1.0

