# Deployment Guide - JasperReports Font Library Fix

## Problem
JasperReports requires native font libraries (libfreetype, libfontconfig) which aren't available by default in minimal container environments.

## Solutions

### Option 1: Using Dockerfile (Recommended for most platforms)

If your platform supports Docker deployments:

1. The `Dockerfile` in the root directory is configured with all required font libraries
2. Deploy using this Dockerfile instead of nixpacks
3. The Dockerfile uses `eclipse-temurin:21-jre` base image with proper font library installation

**Deployment command:**
```bash
docker build -t tenant-management-system .
docker run -p 8080:8080 tenant-management-system
```

### Option 2: Using nixpacks.toml (For Railway, Render, etc.)

The `nixpacks.toml` and `start.sh` are configured to:
1. Install all required nixpkgs (freetype, fontconfig, fonts, etc.)
2. Dynamically find library paths at startup
3. Set LD_LIBRARY_PATH before starting the Java application

**Files involved:**
- `nixpacks.toml` - Package and build configuration
- `start.sh` - Startup script that sets library paths

### Option 3: Manual Configuration

If deploying to a custom environment, ensure these packages are installed:

**Required packages:**
- freetype (provides libfreetype.so.6)
- fontconfig (provides libfontconfig.so.1)
- dejavu-fonts or liberation-fonts
- glib, harfbuzz, cairo (supporting libraries)

**Environment variables:**
```bash
export LD_LIBRARY_PATH=/path/to/freetype/lib:/path/to/fontconfig/lib:$LD_LIBRARY_PATH
```

**Java options:**
```bash
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -jar app.jar
```

## Verification

After deployment, check the logs for:
1. "Setting up library paths..." message
2. Paths to found libraries
3. No "libfreetype.so.6: cannot open shared object file" errors

## Testing Reports

Test the JasperReports functionality:
1. Login as admin
2. Navigate to Reports section
3. Generate any report (Properties, Tenants, Payments)
4. If successful, the font libraries are correctly configured

## Troubleshooting

### Error: "libfreetype.so.6: cannot open shared object file"
- Library not found in LD_LIBRARY_PATH
- Check deployment logs for library paths
- Verify nixpkgs are installed correctly

### Solution:
1. Check `start.sh` output in deployment logs
2. Ensure nixpacks installed all packages
3. Try the Dockerfile approach instead

### Error: Font rendering issues in PDF
- Fonts not installed
- Add font packages to nixpacks or Dockerfile

## Platform-Specific Notes

### Railway
- Uses nixpacks by default
- The nixpacks.toml should work automatically
- Check build logs for library installation

### Render
- Supports both Docker and nixpacks
- Recommend using Dockerfile for consistency

### Heroku
- Use buildpacks or Docker
- Add required system libraries via buildpack

### AWS/Azure/GCP
- Use the Dockerfile
- Ensure container has enough memory (512MB+)

## Current Configuration Status

✅ Dockerfile created with proper font library setup
✅ nixpacks.toml configured with all required packages
✅ start.sh script for dynamic library path resolution
✅ .dockerignore for optimized builds

## Next Steps

1. Commit all changes:
   ```bash
   git add Dockerfile .dockerignore nixpacks.toml start.sh
   git commit -m "Fix JasperReports font library dependencies"
   git push
   ```

2. Deploy and monitor logs for library path messages

3. Test report generation functionality

