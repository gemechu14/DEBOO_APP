# Troubleshooting Service Failure

## Step 1: Check the Detailed Logs

Run this command to see the actual error:

```bash
sudo journalctl -u deboo.service -n 100 --no-pager
```

Or check the last 50 lines:
```bash
sudo journalctl -u deboo.service -n 50
```

## Step 2: Common Issues and Fixes

### Issue 1: Upload Directory Doesn't Exist

The application expects `/var/deboo-app/upload` but your JAR is in `/data/`.

**Fix:**
```bash
# Create the upload directory
sudo mkdir -p /var/deboo-app/upload
sudo chown -R root:root /var/deboo-app
sudo chmod 755 /var/deboo-app/upload
```

**OR** update the service file to use `/data/upload` instead.

### Issue 2: Java Version Mismatch

Check Java version:
```bash
java -version
/usr/bin/java -version
```

Should be Java 17 or higher. If not installed:
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

### Issue 3: Database Connection

Test database connectivity:
```bash
# Test PostgreSQL connection
psql -h 10.1.152.57 -U postgres -d deboo_app
```

If connection fails, check:
- Database server is running
- Network connectivity
- Firewall rules
- Database credentials

### Issue 4: File Permissions

Check JAR file permissions:
```bash
ls -la /data/Deboo-Backend.jar
```

Should be readable:
```bash
sudo chmod 644 /data/Deboo-Backend.jar
```

### Issue 5: Missing Configuration

The service might need the upload directory path updated. Check your service file:
```bash
sudo cat /etc/systemd/system/deboo.service
```

## Step 3: Update Service File

If your JAR is in `/data/`, update the service to match:

```bash
sudo nano /etc/systemd/system/deboo.service
```

Update to:
```ini
[Unit]
Description=Deboo Prod App
After=network.target postgresql.service

[Service]
Type=simple
User=root
WorkingDirectory=/data
ExecStart=/usr/bin/java -Dspring.profiles.active=prod -Dfile.upload.directory=/data/upload -jar /data/Deboo-Backend.jar
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

Then:
```bash
# Create upload directory in /data
sudo mkdir -p /data/upload
sudo chmod 755 /data/upload

# Reload and restart
sudo systemctl daemon-reload
sudo systemctl restart deboo.service
sudo systemctl status deboo.service
```

## Step 4: Test Manually

Try running the JAR manually to see the error:

```bash
cd /data
java -Dspring.profiles.active=prod -Dfile.upload.directory=/data/upload -jar Deboo-Backend.jar
```

This will show you the exact error message.

## Step 5: Check Application Logs

If the app starts but then fails, check:
```bash
# If using journalctl
sudo journalctl -u deboo.service -f

# Or check if there's a log file
ls -la /data/*.log
```

