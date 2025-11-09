# 🎯 JPA/Hibernate Auto-Schema Configuration

## ✅ All Changes Applied Using JPA Annotations

Your Tenant Management System uses **JPA/Hibernate** for automatic database schema management. No manual SQL scripts are needed!

## 📋 Entity Classes Configuration

### 1. Property Entity ✓
**File:** `src/main/java/com/tnt/tenantmanagementsystem/entity/Property.java`

```java
@Entity
@Table(name = "properties")
public class Property {
    // ...existing fields...
    
    @Column(columnDefinition = "TEXT")
    private String imageUrl;
    
    @Column(columnDefinition = "TEXT")
    private String imagePublicId;
    
    // ...rest of the code...
}
```

**Database columns that will be created:**
- `image_url` (TEXT) - Stores Cloudinary image URL
- `image_public_id` (TEXT) - Stores Cloudinary public ID

---

### 2. Tenant Entity ✓
**File:** `src/main/java/com/tnt/tenantmanagementsystem/entity/Tenant.java`

```java
@Entity
@Table(name = "tenants")
public class Tenant {
    // ...existing fields...
    
    @Column(columnDefinition = "TEXT")
    private String profileImageUrl;
    
    @Column(columnDefinition = "TEXT")
    private String idProofImageUrl;
    
    // ...rest of the code...
}
```

**Database columns that will be created:**
- `profile_image_url` (TEXT) - Stores tenant profile image URL
- `id_proof_image_url` (TEXT) - Stores tenant ID proof document URL

---

### 3. MaintenanceRequest Entity ✓
**File:** `src/main/java/com/tnt/tenantmanagementsystem/entity/MaintenanceRequest.java`

```java
@Entity
@Table(name = "maintenance_requests")
public class MaintenanceRequest {
    // ...existing fields...
    
    @Column(columnDefinition = "TEXT")
    private String imageUrl;
    
    @Column(columnDefinition = "TEXT")
    private String imagePublicId;
    
    // ...rest of the code...
}
```

**Database columns that will be created:**
- `image_url` (TEXT) - Stores maintenance issue image URL
- `image_public_id` (TEXT) - Stores Cloudinary public ID

---

## 📦 DTO Classes Configuration

### 1. PropertyDto ✓
**File:** `src/main/java/com/tnt/tenantmanagementsystem/dto/PropertyDto.java`

```java
@Data
public class PropertyDto {
    // ...existing fields...
    
    private String imageUrl;
    private String imagePublicId;
}
```

---

### 2. TenantDto ✓
**File:** `src/main/java/com/tnt/tenantmanagementsystem/dto/TenantDto.java`

```java
@Data
public class TenantDto {
    // ...existing fields...
    
    private String profileImageUrl;
    private String idProofImageUrl;
}
```

---

### 3. MaintenanceRequestDto ✓
**File:** `src/main/java/com/tnt/tenantmanagementsystem/dto/MaintenanceRequestDto.java`

```java
@Data
public class MaintenanceRequestDto {
    // ...existing fields...
    
    private String imageUrl;
    private String imagePublicId;
}
```

---

## 🔄 Service Layer Mapping

### PropertyService ✓
**Mappers updated to include image fields:**
- `mapDtoToEntity()` - Maps imageUrl and imagePublicId from DTO to Entity
- `mapEntityToDto()` - Maps imageUrl and imagePublicId from Entity to DTO

### TenantService ✓
**Mappers updated to include image fields:**
- `mapDtoToEntity()` - Maps profileImageUrl and idProofImageUrl
- `mapEntityToDto()` - Maps profileImageUrl and idProofImageUrl

### MaintenanceRequestService ✓
**Methods updated to include image fields:**
- `createMaintenanceRequest()` - Sets imageUrl and imagePublicId
- `updateMaintenanceRequest()` - Updates imageUrl and imagePublicId
- `mapEntityToDto()` - Maps image fields

---

## ⚙️ Hibernate Configuration

**File:** `src/main/resources/application.properties`

```properties
# JPA/Hibernate Configuration
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### What `ddl-auto=update` does:
✅ Creates tables if they don't exist
✅ Adds new columns to existing tables
✅ Preserves all existing data
✅ Never drops columns or tables
✅ Updates schema on every application start

---

## 🚀 How It Works

1. **Application Startup:**
   - Spring Boot reads your entity classes
   - Hibernate analyzes the `@Entity` annotations
   - Compares with existing database schema
   - Generates and executes ALTER TABLE statements automatically

2. **New Columns:**
   When you add new fields like `imageUrl` to an entity:
   - Hibernate detects the new field
   - Generates: `ALTER TABLE properties ADD COLUMN image_url TEXT;`
   - Executes the statement automatically
   - Your existing data remains intact

3. **No Manual SQL Needed:**
   - ❌ No SQL scripts to write
   - ❌ No manual ALTER TABLE commands
   - ❌ No schema migration tools needed
   - ✅ Just update your entity classes!

---

## 📊 Database Schema Overview

### Tables Created/Updated by Hibernate:

**properties**
- All existing columns
- ➕ `image_url` (TEXT)
- ➕ `image_public_id` (TEXT)

**tenants**
- All existing columns
- ➕ `profile_image_url` (TEXT)
- ➕ `id_proof_image_url` (TEXT)

**maintenance_requests**
- All existing columns
- ➕ `image_url` (TEXT)
- ➕ `image_public_id` (TEXT)

---

## ✅ Verification Steps

### 1. Check Application Logs
When you start the application, you'll see SQL statements in the logs:

```sql
Hibernate: alter table properties add column image_url text
Hibernate: alter table properties add column image_public_id text
Hibernate: alter table tenants add column profile_image_url text
Hibernate: alter table tenants add column id_proof_image_url text
Hibernate: alter table maintenance_requests add column image_url text
Hibernate: alter table maintenance_requests add column image_public_id text
```

### 2. Verify in MySQL
After starting the application:

```sql
USE tms;

-- Check properties table
DESCRIBE properties;

-- Check tenants table
DESCRIBE tenants;

-- Check maintenance_requests table
DESCRIBE maintenance_requests;
```

You should see the new image columns in each table!

---

## 🎯 Benefits of JPA/Hibernate Approach

✅ **No SQL Scripts** - Entity classes are the single source of truth
✅ **Automatic Updates** - Schema changes happen automatically
✅ **Type Safety** - Java types map to database types
✅ **Cross-Database** - Works with MySQL, PostgreSQL, etc.
✅ **Version Control** - Track schema changes via entity class changes
✅ **No Data Loss** - Existing data is always preserved
✅ **Developer Friendly** - Just work with Java objects

---

## 🔍 What to Check

Before starting the application, verify:
- ✓ All entity classes have `@Entity` annotation
- ✓ All new fields have appropriate `@Column` annotations
- ✓ `spring.jpa.hibernate.ddl-auto=update` is set in application.properties
- ✓ MySQL database `tms` exists
- ✓ Database credentials are correct

---

## 🎉 Summary

All changes have been made using **JPA/Hibernate annotations**:

1. ✅ Entity classes updated with new image fields
2. ✅ DTOs updated to include image fields
3. ✅ Service mappers updated to handle image fields
4. ✅ Hibernate configured to auto-update schema
5. ✅ No manual SQL scripts required

**When you start your application:**
- Hibernate will detect the new fields
- Automatically add columns to the database
- Your application will be ready to store images!

---

**That's the power of JPA/Hibernate! 🚀**

