# Cloudinary Integration Guide

## Overview
This Tenant Management System now includes Cloudinary integration for storing and managing media files (images) for properties, tenants, and maintenance requests.

## Cloudinary Configuration

### 1. Dependencies Added
The following dependency has been added to `pom.xml`:
```xml
<dependency>
    <groupId>com.cloudinary</groupId>
    <artifactId>cloudinary-http44</artifactId>
    <version>1.38.0</version>
</dependency>
```

### 2. Configuration Properties
Added to `application.properties`:
```properties
# Cloudinary Configuration
cloudinary.cloud-name=dakugdr5x
cloudinary.api-key=179941234465194
cloudinary.api-secret=y4UNeXmEyNdeeXslWXPxDR5gWWU

# File Upload Configuration
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

### 3. Database Configuration
MySQL is configured with the following settings:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tms?serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=Prakash@1
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
```

## New Features

### 1. CloudinaryConfig.java
Configuration class that initializes Cloudinary bean with your credentials.

### 2. CloudinaryService.java
Service class providing the following methods:
- `uploadImage(MultipartFile file, String folder)` - Upload image to Cloudinary
- `deleteImage(String imageUrl)` - Delete image from Cloudinary
- `updateImage(String oldImageUrl, MultipartFile newFile, String folder)` - Replace existing image

### 3. FileUploadController.java
REST API endpoints for file uploads:
- `POST /api/upload/property` - Upload property images
- `POST /api/upload/tenant/profile` - Upload tenant profile images
- `POST /api/upload/tenant/idproof` - Upload tenant ID proof documents
- `POST /api/upload/maintenance` - Upload maintenance request images
- `DELETE /api/upload?imageUrl={url}` - Delete any image

## Entity Updates

### Property Entity
Added fields:
- `imageUrl` - URL of the property image stored in Cloudinary
- `imagePublicId` - Cloudinary public ID for the image

### Tenant Entity
Added fields:
- `profileImageUrl` - URL of the tenant's profile image
- `idProofImageUrl` - URL of the tenant's ID proof document

### MaintenanceRequest Entity
Added fields:
- `imageUrl` - URL of the issue/problem image
- `imagePublicId` - Cloudinary public ID for the image

## REST API Endpoints

### Property Image Upload
```
POST /api/properties/{id}/upload-image
Content-Type: multipart/form-data
Authorization: Bearer {token}

Request Parameter:
- image: MultipartFile

Response:
{
  "id": 1,
  "propertyName": "Downtown Apartment",
  "address": "123 Main St",
  ...
  "imageUrl": "https://res.cloudinary.com/dakugdr5x/image/upload/v123456/properties/uuid.jpg"
}
```

### Tenant Profile Image Upload
```
POST /api/tenants/{id}/upload-profile-image
Content-Type: multipart/form-data
Authorization: Bearer {token}

Request Parameter:
- image: MultipartFile

Response:
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  ...
  "profileImageUrl": "https://res.cloudinary.com/dakugdr5x/image/upload/v123456/tenants/profiles/uuid.jpg"
}
```

### Tenant ID Proof Upload
```
POST /api/tenants/{id}/upload-idproof
Content-Type: multipart/form-data
Authorization: Bearer {token}

Request Parameter:
- image: MultipartFile

Response:
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  ...
  "idProofImageUrl": "https://res.cloudinary.com/dakugdr5x/image/upload/v123456/tenants/idproofs/uuid.jpg"
}
```

### Maintenance Request Image Upload
```
POST /api/maintenance-requests/{id}/upload-image
Content-Type: multipart/form-data
Authorization: Bearer {token}

Request Parameter:
- image: MultipartFile

Response:
{
  "id": 1,
  "title": "Broken Faucet",
  "description": "...",
  ...
  "imageUrl": "https://res.cloudinary.com/dakugdr5x/image/upload/v123456/maintenance/uuid.jpg"
}
```

### Generic Upload Endpoints
```
POST /api/upload/property
POST /api/upload/tenant/profile
POST /api/upload/tenant/idproof
POST /api/upload/maintenance

All accept:
Content-Type: multipart/form-data
Parameter: file (MultipartFile)

Response:
{
  "imageUrl": "https://res.cloudinary.com/...",
  "message": "Image uploaded successfully"
}
```

### Delete Image
```
DELETE /api/upload?imageUrl={cloudinary_url}
Authorization: Bearer {token}

Response:
{
  "message": "Image deleted successfully"
}
```

## Folder Structure in Cloudinary

Images are organized in the following folders:
- `properties/` - Property images
- `tenants/profiles/` - Tenant profile pictures
- `tenants/idproofs/` - Tenant ID proof documents
- `maintenance/` - Maintenance request images

## Usage Examples

### Frontend JavaScript Example (Using Fetch API)

#### Upload Property Image
```javascript
async function uploadPropertyImage(propertyId, imageFile) {
    const formData = new FormData();
    formData.append('image', imageFile);
    
    const response = await fetch(`/api/properties/${propertyId}/upload-image`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${authToken}`
        },
        body: formData
    });
    
    return await response.json();
}
```

#### Upload Tenant Profile Image
```javascript
async function uploadTenantProfile(tenantId, imageFile) {
    const formData = new FormData();
    formData.append('image', imageFile);
    
    const response = await fetch(`/api/tenants/${tenantId}/upload-profile-image`, {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${authToken}`
        },
        body: formData
    });
    
    return await response.json();
}
```

#### HTML Form Example
```html
<!-- Property Image Upload -->
<form id="propertyImageForm">
    <input type="file" name="image" accept="image/*" required>
    <button type="submit">Upload Property Image</button>
</form>

<script>
document.getElementById('propertyImageForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const formData = new FormData(e.target);
    const propertyId = 1; // Replace with actual property ID
    
    try {
        const response = await fetch(`/api/properties/${propertyId}/upload-image`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: formData
        });
        
        const data = await response.json();
        console.log('Uploaded:', data.imageUrl);
        // Display the image
        document.getElementById('propertyImage').src = data.imageUrl;
    } catch (error) {
        console.error('Upload failed:', error);
    }
});
</script>
```

## Security Features

1. **Role-Based Access Control**: 
   - Property images: ADMIN, MANAGER
   - Tenant images: ADMIN, MANAGER
   - Maintenance images: ADMIN, MANAGER, TENANT

2. **File Size Limits**: Maximum 10MB per file

3. **Automatic Old Image Deletion**: When uploading a new image, the old one is automatically deleted from Cloudinary

## Image Optimization

Cloudinary automatically provides:
- Image format optimization (WebP, AVIF)
- Quality optimization
- Responsive image delivery
- CDN caching

You can access optimized versions by modifying the URL:
```
Original: https://res.cloudinary.com/dakugdr5x/image/upload/v123/properties/abc.jpg
Optimized: https://res.cloudinary.com/dakugdr5x/image/upload/w_500,q_auto,f_auto/v123/properties/abc.jpg
```

## Database Schema Updates

The following columns are defined in the entity classes and will be **automatically created** by JPA/Hibernate when you start the application:

### Property Entity (properties table)
```java
@Column(columnDefinition = "TEXT")
private String imageUrl;

@Column(columnDefinition = "TEXT")
private String imagePublicId;
```

### Tenant Entity (tenants table)
```java
@Column(columnDefinition = "TEXT")
private String profileImageUrl;

@Column(columnDefinition = "TEXT")
private String idProofImageUrl;
```

### MaintenanceRequest Entity (maintenance_requests table)
```java
@Column(columnDefinition = "TEXT")
private String imageUrl;

@Column(columnDefinition = "TEXT")
private String imagePublicId;
```

**Note:** With `spring.jpa.hibernate.ddl-auto=update` in `application.properties`, these columns will be created automatically when you start the application. No manual SQL scripts needed!

## Setup Instructions

1. **Maven Dependencies**: Run Maven reload/update to download Cloudinary dependencies
   ```bash
   mvn clean install
   ```

2. **Database**: Ensure MySQL is running with the database `tms` created
   ```sql
   CREATE DATABASE IF NOT EXISTS tms;
   ```
   
   **Note:** All tables and columns will be automatically created by JPA/Hibernate on application startup.

3. **Application Start**: Start the Spring Boot application
   ```bash
   mvn spring-boot:run
   ```

4. **Test Upload**: Use Postman or curl to test image upload
   ```bash
   curl -X POST http://localhost:8080/api/upload/property \
     -H "Authorization: Bearer YOUR_JWT_TOKEN" \
     -F "file=@/path/to/image.jpg"
   ```

## Troubleshooting

### Issue: "Cannot resolve symbol 'cloudinary'"
**Solution**: Reload Maven dependencies in your IDE (IntelliJ IDEA: Right-click pom.xml → Maven → Reload Project)

### Issue: Image upload fails
**Solution**: Check Cloudinary credentials in application.properties and verify file size is under 10MB

### Issue: Database errors
**Solution**: Ensure MySQL is running and the connection settings are correct in application.properties

## Future Enhancements

Consider implementing:
1. Multiple image uploads for properties
2. Image gallery for each property
3. Image thumbnails for list views
4. Image transformation on-the-fly (resize, crop, filters)
5. Video upload support for property tours
6. Image metadata storage (upload date, uploader, description)

## Support

For issues or questions regarding Cloudinary integration, refer to:
- [Cloudinary Documentation](https://cloudinary.com/documentation)
- [Spring Boot File Upload Guide](https://spring.io/guides/gs/uploading-files/)

