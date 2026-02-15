# Fix for 403 Error on Image Access

## Problem
Getting `HTTP ERROR 403` when accessing images on server: `https://10.1.151.56:8181/uploads/1770896032701_3.webp`

## Solutions Applied

### 1. Added FileController (Fallback)
Created a REST controller to serve files if static resource handler fails.

### 2. Updated Upload Directory Path
Changed production upload directory to match service working directory:
- **Old:** `/var/deboo-app/upload`
- **New:** `/data/upload` (matches service WorkingDirectory)

### 3. Enhanced Static Resource Handler
Added logging and cache configuration.

---

## Server Setup Required

### Step 1: Create Upload Directory on Server

**SSH into your server and run:**

```bash
# Create upload directory
sudo mkdir -p /data/upload

# Set proper permissions (since service runs as root)
sudo chown root:root /data/upload
sudo chmod 755 /data/upload

# Verify
ls -la /data/
```

### Step 2: Check Existing Files

**If files are already uploaded, check where they are:**

```bash
# Check if files exist in /data/upload
ls -la /data/upload/

# Or check if they're in /var/deboo-app/upload
ls -la /var/deboo-app/upload/

# If files are in /var/deboo-app/upload, either:
# Option A: Move them to /data/upload
sudo mv /var/deboo-app/upload/* /data/upload/

# Option B: Update application-prod.yml to use /var/deboo-app/upload
# and create the directory:
sudo mkdir -p /var/deboo-app/upload
sudo chown root:root /var/deboo-app/upload
sudo chmod 755 /var/deboo-app/upload
```

### Step 3: Rebuild and Deploy

**On your local machine:**

```bash
# Rebuild JAR
mvn clean package -DskipTests

# Copy to server
scp target/Deboo-Backend.jar user@10.1.151.56:/data/
```

**On server:**

```bash
# Restart service
sudo systemctl restart deboo.service

# Check logs
sudo journalctl -u deboo.service -n 50
```

### Step 4: Test

**On server, test the endpoint:**

```bash
# Test from server itself
curl -k https://localhost:8181/uploads/1770896032701_3.webp -I

# Should return HTTP 200 with image headers
```

---

## Alternative: Use Different Directory

If you prefer `/var/deboo-app/upload`:

1. **Update `application-prod.yml`:**
   ```yaml
   file:
     upload:
       directory: /var/deboo-app/upload
   ```

2. **Create directory on server:**
   ```bash
   sudo mkdir -p /var/deboo-app/upload
   sudo chown root:root /var/deboo-app/upload
   sudo chmod 755 /var/deboo-app/upload
   ```

3. **Rebuild and deploy**

---

## Verify Configuration

**Check application logs on server:**

```bash
sudo journalctl -u deboo.service -n 100 | grep -i upload
```

Look for:
- "Configuring static resource handler for uploads at: ..."
- "File uploaded successfully: ..."
- Any errors about directory creation

---

## Troubleshooting

### Still Getting 403?

1. **Check SecurityConfig:**
   - Verify `/uploads/**` is in `permitAll()` list ✅ (Already done)

2. **Check File Permissions:**
   ```bash
   # On server
   ls -la /data/upload/
   # Files should be readable (644 or 755)
   ```

3. **Check Directory Exists:**
   ```bash
   # On server
   test -d /data/upload && echo "Directory exists" || echo "Directory missing"
   ```

4. **Test FileController:**
   ```bash
   # Should work even if static handler fails
   curl -k https://10.1.151.56:8181/uploads/1770896032701_3.webp -v
   ```

5. **Check Application Logs:**
   ```bash
   sudo journalctl -u deboo.service -f
   # Then try accessing the image URL
   ```

---

## Expected Behavior

After fix:
- ✅ Images accessible at: `https://10.1.151.56:8181/uploads/filename.webp`
- ✅ No 403 errors
- ✅ Proper content-type headers
- ✅ Works from browser and API calls

---

## Quick Fix Summary

1. **Create directory:** `sudo mkdir -p /data/upload && sudo chmod 755 /data/upload`
2. **Rebuild JAR:** `mvn clean package -DskipTests`
3. **Deploy:** `scp target/Deboo-Backend.jar user@server:/data/`
4. **Restart:** `sudo systemctl restart deboo.service`
5. **Test:** `curl -k https://10.1.151.56:8181/uploads/1770896032701_3.webp`


