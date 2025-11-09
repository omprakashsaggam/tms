# 🚀 JASPERREPORTS QUICK START GUIDE

## Step 1: Restart Your Application

```bash
cd D:\TenantManagementSystem
mvn spring-boot:run
```

Wait for: `Started TenantManagementSystemApplication`

---

## Step 2: Login as Admin

1. Open browser: `http://localhost:8080/login`
2. Login with admin credentials
3. You should see the dashboard

---

## Step 3: Generate Your First Report

### Option A: From Reports Page

1. Click **"Reports & Invoices"** in sidebar
2. You'll see 4 report cards
3. Click **"Download Properties Report"**
4. Wait for loading indicator
5. PDF downloads automatically!

### Option B: Generate Invoice from Payment

1. Click **"Payments"** in sidebar
2. Find any payment row
3. Click the **purple PDF icon** (📄)
4. Invoice PDF downloads!

---

## Step 4: Test All Reports

### 1. Properties Report
- **Button:** Download Properties Report (Blue card)
- **File:** `properties_report_2025-11-09.pdf`
- **Contains:** All properties with availability status

### 2. Tenants Report
- **Button:** Download Tenants Report (Green card)
- **File:** `tenants_report_2025-11-09.pdf`
- **Contains:** All tenants with contact information

### 3. Payments Report
- **Button:** Download Payments Report (Purple card)
- **Optional:** Enter start/end dates for filtering
- **File:** `payments_report_2025-11-09.pdf`
- **Contains:** Payment history and financial summary

### 4. Rent Invoice
- **Location:** Payments page, Actions column
- **Button:** Purple PDF icon in each payment row
- **File:** `invoice_[ID]_2025-11-09.pdf`
- **Contains:** Professional rent invoice

---

## Troubleshooting

### If reports don't generate:

**1. Check Maven Dependencies**
```bash
mvn dependency:resolve
```

**2. Check Console for Errors**
Look for JasperReports-related errors in terminal

**3. Verify JRXML Files Exist**
```
src/main/resources/reports/
├── rent_invoice.jrxml
├── properties_report.jrxml
├── tenants_report.jrxml
└── payments_report.jrxml
```

**4. Check Browser Console**
- Press F12
- Look for JavaScript errors
- Check Network tab for failed API calls

**5. Verify Admin Access**
- Reports require ADMIN or MANAGER role
- Regular tenants can't access /reports

---

## API Endpoints (For Testing)

```bash
# Properties Report
curl -o properties.pdf http://localhost:8080/api/reports/properties \
  -H "Cookie: JWT-TOKEN=your-token"

# Tenants Report
curl -o tenants.pdf http://localhost:8080/api/reports/tenants \
  -H "Cookie: JWT-TOKEN=your-token"

# Payments Report (All)
curl -o payments.pdf http://localhost:8080/api/reports/payments \
  -H "Cookie: JWT-TOKEN=your-token"

# Payments Report (Filtered)
curl -o payments.pdf \
  "http://localhost:8080/api/reports/payments?startDate=2025-01-01&endDate=2025-11-09" \
  -H "Cookie: JWT-TOKEN=your-token"

# Invoice for Payment ID 1
curl -o invoice.pdf http://localhost:8080/api/reports/invoice/1 \
  -H "Cookie: JWT-TOKEN=your-token"
```

---

## Expected Results

### Successful Download:
- ✅ Loading indicator appears
- ✅ PDF downloads automatically
- ✅ Success message displays
- ✅ File opens in PDF viewer

### What's in the Reports:

**Properties Report:**
- Header with TMS branding
- Summary statistics (total, available, rent value)
- Table with all properties
- Color-coded availability status
- Total rent calculation

**Tenants Report:**
- Header with TMS branding
- Summary statistics (total, active tenants)
- Table with all tenants
- Contact information
- Active/Inactive status

**Payments Report:**
- Header with TMS branding  
- Summary statistics (total, paid, pending)
- Table with all payments
- Payment method badges
- Status indicators
- Total amount calculation

**Rent Invoice:**
- Professional invoice header
- Invoice number and dates
- Bill To section (tenant)
- Property information
- Itemized charges
- Total amount
- Payment status and method
- Company contact info

---

## Customizing Reports (Advanced)

### Edit JRXML Files:

1. **Install Jaspersoft Studio**
   - Download from: https://community.jaspersoft.com/
   - Open JRXML file in designer
   - Make visual changes
   - Save and test

2. **Common Customizations:**
   - Change colors/fonts
   - Add company logo
   - Modify layout
   - Add/remove fields
   - Change page size

3. **After Editing:**
   - Save JRXML file
   - Restart Spring Boot app
   - Test report generation

---

## ✅ Checklist

- [ ] Application running on port 8080
- [ ] Logged in as admin
- [ ] Can access /reports page
- [ ] Properties report downloads successfully
- [ ] Tenants report downloads successfully
- [ ] Payments report downloads successfully
- [ ] Invoice generates from payments page
- [ ] PDFs open and display correctly
- [ ] Data is accurate in reports
- [ ] TMS branding appears correctly

---

## 🎉 You're Done!

Your JasperReports implementation is complete and ready to use!

**Next Steps:**
- Generate reports for your stakeholders
- Email invoices to tenants
- Keep monthly financial records
- Share property portfolios
- Maintain tenant rosters

**Enjoy your professional PDF reporting system! 📊✨**

