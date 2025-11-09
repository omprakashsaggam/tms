# Email Templates Documentation

## Overview
This document describes all email templates used in the Tenant Management System.

## Common Design Elements

All email templates share these design features:
- **Responsive Layout**: Works on desktop and mobile
- **Gradient Headers**: Eye-catching colored gradients
- **Professional Typography**: Clean, readable fonts
- **Call-to-Action Buttons**: Prominent action buttons
- **Branded Footer**: Company information and copyright
- **Color-Coded Sections**: Visual hierarchy with colors

## Email Template List

### 1. Welcome Email (Tenant Account Creation)

**Triggered When**: Admin creates a new tenant account

**Recipients**: New tenant's email address

**Subject**: `Welcome to Tenant Management System - Your Account Details`

**Key Information**:
- Tenant's full name
- Username for login
- Temporary password (12 characters)
- Login link
- Security warning to change password

**Design**:
- Purple gradient header (#667eea to #764ba2)
- Credentials in highlighted gray box with border
- Yellow warning box for password change notice
- Purple "Login to Your Account" button

**Example Content**:
```
Dear John Doe,

Welcome to the Tenant Management System! Your account has been successfully 
created by the administrator. Below are your login credentials:

Username: john.doe
Temporary Password: Xyz123!@#Abc

⚠️ Important: For security reasons, please change your password immediately 
after your first login.

[Login to Your Account]
```

---

### 2. Tenant Created Notification (Admin)

**Triggered When**: Admin creates a new tenant account

**Recipients**: Admin email (OmprakashreddySaggam@gmail.com)

**Subject**: `New Tenant Added`

**Key Information**:
- Tenant's full name
- Tenant's email address
- Creation timestamp
- Confirmation that welcome email was sent

**Design**:
- Green gradient header (#28a745 to #20c997)
- Details in green-bordered box
- Confirmation message

**Example Content**:
```
Hello Admin,

A new tenant has been successfully added to the system.

Tenant Name: John Doe
Email: john.doe@example.com
Time: Jan 15, 2025 10:30 AM

A welcome email with login credentials has been sent to the tenant.
```

---

### 3. Maintenance Request Notification (Admin)

**Triggered When**: Tenant submits a new maintenance request

**Recipients**: Admin email

**Subject**: `New Maintenance Request`

**Key Information**:
- Tenant name who submitted request
- Description of the issue
- Priority level (HIGH/MEDIUM/LOW)
- Submission timestamp
- Link to view request

**Design**:
- Red gradient header (#dc3545 to #c82333)
- Priority badge with color coding:
  - HIGH: Red background
  - MEDIUM: Yellow background
  - LOW: Green background
- Red "View Request" button

**Example Content**:
```
Hello Admin,

A new maintenance request has been submitted and requires your attention.

Submitted by: John Doe
Description: Kitchen sink is leaking
Priority: HIGH
Time: Jan 15, 2025 02:15 PM

[View Request]
```

---

### 4. Maintenance Status Update (Tenant)

**Triggered When**: Admin/Manager updates maintenance request status

**Recipients**: Tenant who submitted the request

**Subject**: `Maintenance Request Status Updated`

**Key Information**:
- Tenant's name
- Request description
- Previous status
- New status
- Link to view details

**Design**:
- Cyan gradient header (#17a2b8 to #138496)
- Status badges with color coding
- Cyan "View Details" button

**Example Content**:
```
Dear John Doe,

Your maintenance request status has been updated.

Description: Kitchen sink is leaking
Previous Status: OPEN
New Status: IN_PROGRESS

[View Details]
```

---

### 5. Payment Confirmation (Tenant)

**Triggered When**: Payment is recorded as PAID

**Recipients**: Tenant who made the payment

**Subject**: `Payment Confirmation - Tenant Management System`

**Key Information**:
- Tenant's name
- Amount paid (large, bold)
- Payment method
- Transaction ID
- Payment date/time
- Link to payment history

**Design**:
- Green gradient header (#28a745 to #20c997)
- Green success box with payment details
- Large dollar amount display
- Green "View Payment History" button

**Example Content**:
```
Dear John Doe,

Thank you! Your payment has been successfully processed.

Amount Paid: $1,200.00
Payment Method: Credit Card
Transaction ID: TXN123456789
Date: Jan 15, 2025 03:45 PM

This is your official payment receipt. Please keep it for your records.

[View Payment History]
```

---

### 6. Payment Reminder (Tenant)

**Triggered When**: Manually sent by admin or scheduled reminder

**Recipients**: Tenant with upcoming payment

**Subject**: `Payment Reminder - Rent Due`

**Key Information**:
- Tenant's name
- Amount due (large, bold)
- Due date
- Link to make payment

**Design**:
- Orange gradient header (#ffc107 to #ff9800)
- Yellow warning box with amount
- Orange "Pay Now" button

**Example Content**:
```
Dear John Doe,

This is a friendly reminder that your rent payment is due soon.

Amount Due: $1,200.00
Due Date: January 31, 2025

Please ensure timely payment to avoid any late fees. You can make your 
payment through the tenant portal.

[Pay Now]
```

---

### 7. Lease Expiry Reminder (Tenant)

**Triggered When**: Manually sent by admin or scheduled reminder

**Recipients**: Tenant with expiring lease

**Subject**: `Lease Expiry Notice`

**Key Information**:
- Tenant's name
- Lease expiry date (large, bold)
- Next steps information

**Design**:
- Purple gradient header (#6f42c1 to #5a32a3)
- Purple-bordered box with expiry date
- Professional tone

**Example Content**:
```
Dear John Doe,

We would like to inform you that your lease agreement is approaching 
its expiry date.

Lease Expiry Date: March 31, 2025

Please contact the property management office to discuss lease renewal 
options or move-out procedures.
```

---

### 8. Property Assignment (Tenant)

**Triggered When**: Admin assigns/changes property for tenant

**Recipients**: Tenant

**Subject**: `Property Assignment Confirmation`

**Key Information**:
- Tenant's name
- Property name
- Property address
- Link to dashboard

**Design**:
- Purple gradient header (#667eea to #764ba2)
- Property details in bordered box
- Purple "View Dashboard" button

**Example Content**:
```
Dear John Doe,

Congratulations! A property has been assigned to you.

Property Name: Sunset Apartments Unit 5A
Address: 123 Main Street, City, State 12345

You can now access property details and manage your tenancy through 
the portal.

[View Dashboard]
```

---

## Email Structure

### HTML Structure
```html
<!DOCTYPE html>
<html lang='en'>
<head>
  <meta charset='UTF-8'>
  <meta name='viewport' content='width=device-width, initial-scale=1.0'>
  <title>Tenant Management System</title>
</head>
<body style='margin: 0; padding: 0; font-family: Arial, sans-serif;'>
  <!-- Email Content -->
  <div style='background-color: #f8f9fa; padding: 40px 20px;'>
    <div style='max-width: 600px; margin: 0 auto; background-color: white;'>
      <!-- Header -->
      <div style='background: gradient; padding: 40px; text-align: center;'>
        <h1 style='color: white;'>Title</h1>
      </div>
      <!-- Body -->
      <div style='padding: 40px;'>
        <!-- Content -->
      </div>
    </div>
  </div>
  <!-- Footer -->
  <div style='max-width: 600px; margin: 20px auto; text-align: center;'>
    <p style='color: #6c757d; font-size: 12px;'>
      This is an automated email from Tenant Management System
    </p>
    <p style='color: #6c757d; font-size: 12px;'>
      © 2025 Tenant Management System. All rights reserved.
    </p>
  </div>
</body>
</html>
```

## Color Scheme

### Primary Colors:
- **Purple**: #667eea to #764ba2 (Welcome, Property Assignment)
- **Green**: #28a745 to #20c997 (Success, Payments)
- **Red**: #dc3545 to #c82333 (Urgent, Maintenance)
- **Cyan**: #17a2b8 to #138496 (Updates, Information)
- **Orange**: #ffc107 to #ff9800 (Warnings, Reminders)

### Supporting Colors:
- **Gray Background**: #f8f9fa
- **Text Primary**: #333
- **Text Secondary**: #666
- **Text Muted**: #6c757d

## Button Styles

All buttons use:
```html
<a href='URL' style='
  display: inline-block;
  background: linear-gradient(135deg, COLOR1 0%, COLOR2 100%);
  color: white;
  padding: 15px 40px;
  text-decoration: none;
  border-radius: 5px;
  font-weight: bold;
  font-size: 16px;
'>Button Text</a>
```

## Best Practices

### DO:
✅ Use inline CSS (email clients don't support external CSS)
✅ Keep max-width at 600px for desktop readability
✅ Use table-based layouts for better compatibility
✅ Test in multiple email clients
✅ Include plain text alternative
✅ Use web-safe fonts (Arial, Helvetica)
✅ Keep important info above the fold

### DON'T:
❌ Use JavaScript
❌ Use external CSS files
❌ Rely on background images
❌ Use forms in emails
❌ Use video or audio elements
❌ Assume all CSS will work
❌ Make emails too long

## Testing Email Templates

### Tools:
1. **Litmus**: Email testing across clients
2. **Email on Acid**: Comprehensive testing
3. **Mailtrap**: Email testing environment
4. **Gmail**: Basic testing

### Test Checklist:
- [ ] Desktop Gmail
- [ ] Mobile Gmail
- [ ] Outlook Desktop
- [ ] Outlook Web
- [ ] Apple Mail
- [ ] Yahoo Mail
- [ ] Dark mode compatibility
- [ ] Images blocked scenario
- [ ] Plain text version

## Customization

To customize email templates, edit:
`src/main/java/com/tnt/tenantmanagementsystem/service/EmailService.java`

### Methods to modify:
- `buildWelcomeEmailTemplate()`
- `buildMaintenanceRequestTemplate()`
- `buildPaymentConfirmationTemplate()`
- etc.

### Variables you can change:
- Colors in gradient headers
- Button text and links
- Content wording
- Layout structure
- Font sizes and spacing

## Email Delivery

### SMTP Configuration:
- **Host**: smtp.gmail.com
- **Port**: 587
- **TLS**: Enabled
- **Authentication**: Required

### Rate Limits:
- Gmail: ~500 emails/day for standard accounts
- Consider using SendGrid, AWS SES, or Mailgun for production

### Tracking:
Currently not implemented. Consider adding:
- Open tracking (1x1 pixel)
- Click tracking (redirect links)
- Unsubscribe links (required for bulk emails)
- Bounce handling

## Accessibility

All emails include:
- Semantic HTML structure
- Sufficient color contrast
- Alt text for images (when added)
- Clear call-to-actions
- Readable font sizes (14px+)

## Localization

To add multi-language support:
1. Create template methods for each language
2. Detect user's preferred language from profile
3. Call appropriate template method
4. Store translations in properties files

## Compliance

### GDPR Considerations:
- Include unsubscribe option
- Explain why they're receiving email
- Provide privacy policy link
- Allow data export/deletion

### CAN-SPAM Act:
- Include physical address
- Clear identification as advertisement (if applicable)
- Unsubscribe mechanism
- Honor opt-out requests within 10 days

## Future Enhancements

1. **Template Editor**: Visual template editor for admins
2. **A/B Testing**: Test different email versions
3. **Analytics**: Track open rates, click rates
4. **Scheduling**: Schedule emails for later
5. **Attachments**: Add PDF receipts, documents
6. **Signatures**: Digital signatures for official documents
7. **Multi-language**: Support multiple languages
8. **Custom Branding**: Per-property branding options

---

**Last Updated**: January 2025
**Version**: 1.0
**Author**: Tenant Management System Team

