# 🚀 Quick Start Guide - Cloudinary Integration

## Step 1: Reload Maven Dependencies ⚡

**In IntelliJ IDEA:**
1. Right-click on `pom.xml`
2. Select **Maven** → **Reload Project**

**OR via Command Line:**
```bash
cd D:\TenantManagementSystem
mvn clean install -DskipTests
```

This will download the Cloudinary library.

## Step 2: Verify MySQL Database 🗄️

Make sure MySQL is running and the database exists:

```sql
-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS tms;
```

**That's it!** JPA/Hibernate will automatically create and update all tables when you start the application.

The configuration `spring.jpa.hibernate.ddl-auto=update` in `application.properties` ensures that:
- New columns (imageUrl, imagePublicId, etc.) are automatically added
- Existing data is preserved
- No manual SQL scripts needed

## Step 3: Start the Application 🏃

```bash
mvn spring-boot:run
```

Or run from your IDE:
- Run `TenantManagementSystemApplication.java`

**The application will start on:** http://localhost:8080

## Step 4: Test the Integration ✅

### Option A: Using the Test Interface (Recommended)

1. Open browser: **http://localhost:8080/image-upload-test.html**
2. First, login to get your JWT token:
   - POST http://localhost:8080/api/auth/login
   - Body: `{"email": "your@email.com", "password": "yourpassword"}`
3. Copy the JWT token from the response
4. Paste it in the "JWT Token" field on the test page
5. Try uploading images!

### Option B: Using Postman/cURL

**1. Login to get JWT token:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@example.com\",\"password\":\"password\"}"
```

**2. Upload a property image:**
```bash
curl -X POST http://localhost:8080/api/properties/1/upload-image \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "image=@/path/to/your/image.jpg"
```

## Step 5: Verify in Cloudinary ☁️

1. Login to Cloudinary: https://cloudinary.com/console
2. Navigate to **Media Library**
3. You should see your uploaded images organized in folders:
   - `properties/`
   - `tenants/profiles/`
   - `tenants/idproofs/`
   - `maintenance/`

## Common Issues & Solutions 🔧

### Issue 1: "Cannot resolve symbol 'cloudinary'"
**Solution:** Reload Maven dependencies (see Step 1)

### Issue 2: Database connection error
**Solution:** 
- Check MySQL is running: `mysql -u root -p`
- Verify credentials in `application.properties`
- Create database: `CREATE DATABASE tms;`

### Issue 3: JWT token invalid
**Solution:**
- Login again to get a fresh token
- Check token expiration (24 hours by default)
- Make sure token is copied correctly (no extra spaces)

### Issue 4: File upload fails
**Solution:**
- Check file size (max 10MB)
- Verify Cloudinary credentials in `application.properties`
- Check internet connection (required for Cloudinary)

### Issue 5: 403 Forbidden error
**Solution:**
- Make sure you have the right role (ADMIN/MANAGER)
- Check JWT token is valid
- Verify Spring Security configuration

## API Endpoints Reference 📚

### Upload Endpoints
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/properties/{id}/upload-image` | POST | Upload property image |
| `/api/tenants/{id}/upload-profile-image` | POST | Upload tenant profile |
| `/api/tenants/{id}/upload-idproof` | POST | Upload tenant ID proof |
| `/api/maintenance-requests/{id}/upload-image` | POST | Upload maintenance image |

### Generic Upload Endpoints
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/upload/property` | POST | Generic property upload |
| `/api/upload/tenant/profile` | POST | Generic tenant profile upload |
| `/api/upload/tenant/idproof` | POST | Generic ID proof upload |
| `/api/upload/maintenance` | POST | Generic maintenance upload |
| `/api/upload?imageUrl={url}` | DELETE | Delete any image |

## Configuration Files 📝

### application.properties
```properties
# MySQL Database
spring.datasource.url=jdbc:mysql://localhost:3306/tms?serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=Prakash@1

# Cloudinary
cloudinary.cloud-name=dakugdr5x
cloudinary.api-key=179941234465194
cloudinary.api-secret=y4UNeXmEyNdeeXslWXPxDR5gWWU

# File Upload (Max 10MB)
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

## Example Usage (JavaScript) 💻

```javascript
// Upload property image
async function uploadPropertyImage(propertyId, imageFile) {
    const formData = new FormData();
    formData.append('image', imageFile);
    
    const response = await fetch(`http://localhost:8080/api/properties/${propertyId}/upload-image`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${yourJwtToken}`
        },
        body: formData
    });
    
    const data = await response.json();
    console.log('Image URL:', data.imageUrl);
    return data;
}

// Use it
const fileInput = document.querySelector('input[type="file"]');
const file = fileInput.files[0];
uploadPropertyImage(1, file);
```

## Test Data 🧪

Create some test data first:

```sql
-- Insert a test property
INSERT INTO properties (property_name, address, city, state, status) 
VALUES ('Test Property', '123 Main St', 'New York', 'NY', 'AVAILABLE');

-- Insert a test tenant
INSERT INTO tenants (first_name, last_name, email, phone_number, status) 
VALUES ('John', 'Doe', 'john@example.com', '1234567890', 'ACTIVE');

-- Insert a test maintenance request
INSERT INTO maintenance_requests (tenant_id, property_id, title, description, priority, status, created_at, updated_at) 
VALUES (1, 1, 'Test Issue', 'Test Description', 'HIGH', 'OPEN', NOW(), NOW());
```

## Success Checklist ✓

- [ ] Maven dependencies loaded successfully
- [ ] MySQL database 'tms' exists and is running
- [ ] Application starts without errors
- [ ] Can login and get JWT token
- [ ] Test upload page loads (http://localhost:8080/image-upload-test.html)
- [ ] Successfully upload an image
- [ ] Image appears in Cloudinary Media Library
- [ ] Image URL is saved in database

## Next Steps 🎯

1. ✅ Integrate image upload in your frontend forms
2. ✅ Display images in property/tenant listings
3. ✅ Add image galleries for properties
4. ✅ Implement image thumbnails
5. ✅ Add image cropping/editing features

## Documentation 📖

For detailed information, see:
- **CLOUDINARY_INTEGRATION.md** - Complete integration guide
- **CLOUDINARY_CHANGES_SUMMARY.md** - Summary of all changes

## Database Schema 🗄️

**Automatic Schema Management:**
Your entity classes use JPA annotations, and Hibernate will automatically:
- Create tables on first run
- Add new columns (imageUrl, profileImageUrl, etc.) when you start the app
- Preserve existing data

No manual SQL scripts needed! Just make sure MySQL is running with the `tms` database created.

## Need Help? 💡

Check these resources:
- Cloudinary Docs: https://cloudinary.com/documentation
- Spring Boot Upload: https://spring.io/guides/gs/uploading-files/
- Application logs: Check console for error messages

---

**You're all set! Happy coding! 🎉**

