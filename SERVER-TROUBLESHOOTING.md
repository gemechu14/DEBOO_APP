# Server Troubleshooting Guide

## 🔍 Issue: Connection Refused on Port 8181

### Problem
You're getting: `Error: connect ECONNREFUSED 10.1.151.56:8181`

### Solutions

---

## ✅ Solution 1: Use HTTPS Port (8443) or Update Config

**Your production config uses port 8443, but you're accessing 8181.**

### Option A: Access HTTPS Port 8443
```bash
# Use HTTPS on port 8443
https://10.1.151.56:8443/api/campaigns
```

### Option B: Update Production to Use Port 8181 (Already Done)
The config has been updated to use port 8181. Rebuild and redeploy:

```bash
# On your local machine
mvn clean package -DskipTests

# Copy to server
scp target/Deboo-Backend.jar user@10.1.151.56:/data/

# On server - restart
sudo systemctl restart deboo.service
```

---

## ✅ Solution 2: Check if Application is Listening

**On the server, run these commands:**

```bash
# Check if port 8181 is listening
sudo netstat -tulpn | grep 8181

# Or using ss
sudo ss -tulpn | grep 8181

# Check if Java process is running
ps aux | grep java
```

**Expected output:**
```
tcp6  0  0 :::8181  :::*  LISTEN  1830091/java
```

If you see `127.0.0.1:8181` instead of `:::8181`, the app is only listening on localhost.

---

## ✅ Solution 3: Check Firewall

**On the server:**

```bash
# Check firewall status
sudo ufw status
# or
sudo firewall-cmd --list-all

# Allow port 8181
sudo ufw allow 8181/tcp
# or
sudo firewall-cmd --permanent --add-port=8181/tcp
sudo firewall-cmd --reload
```

---

## ✅ Solution 4: Check Application Logs

**On the server:**

```bash
# View recent logs
sudo journalctl -u deboo.service -n 100 --no-pager

# Follow logs in real-time
sudo journalctl -u deboo.service -f

# Check for errors
sudo journalctl -u deboo.service | grep -i error
```

**Look for:**
- "Started CrowdFundingBackendApplication" - App started successfully
- "Tomcat started on port(s): 8181" - Port is bound
- Any SSL/certificate errors
- Database connection errors

---

## ✅ Solution 5: Verify Service Configuration

**Check your systemd service:**

```bash
# View service file
sudo cat /etc/systemd/system/deboo.service

# Check service status
sudo systemctl status deboo.service

# Check if service is enabled
sudo systemctl is-enabled deboo.service
```

**Your service should look like:**
```ini
[Unit]
Description=Deboo Prod App
After=network.target

[Service]
User=root
WorkingDirectory=/data
ExecStart=/usr/bin/java -Dspring.profiles.active=prod -jar /data/Deboo-Backend.jar
SuccessExitStatus=143
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

---

## ✅ Solution 6: Test Locally on Server

**SSH into the server and test:**

```bash
# Test from server itself
curl -k https://localhost:8181/api/campaigns

# Test from server using server IP
curl -k https://10.1.151.56:8181/api/campaigns

# Check if port is open
telnet localhost 8181
```

---

## ✅ Solution 7: Address Binding Issue (Fixed in Config)

**The config now includes `address: 0.0.0.0` to listen on all interfaces.**

If you still have issues, verify the JAR was rebuilt with the new config:

```bash
# On server - check when JAR was last modified
ls -lh /data/Deboo-Backend.jar

# If old, redeploy the new JAR
```

---

## 🔧 Quick Diagnostic Commands

**Run these on the server to diagnose:**

```bash
# 1. Check if service is running
sudo systemctl status deboo.service

# 2. Check if port is listening
sudo netstat -tulpn | grep 8181

# 3. Check firewall
sudo ufw status

# 4. Check application logs
sudo journalctl -u deboo.service -n 50

# 5. Test from server itself
curl -k https://localhost:8181/actuator/health

# 6. Check Java process
ps aux | grep java | grep Deboo
```

---

## 🎯 Most Likely Issues

1. **Wrong Port** - Using HTTP (8181) but app is on HTTPS (8443) ✅ **FIXED**
2. **Firewall Blocking** - Port not open in firewall
3. **Binding to localhost** - App only listening on 127.0.0.1 ✅ **FIXED**
4. **App Not Started** - Check logs for startup errors
5. **Database Errors** - App might be crashing due to DB issues

---

## 📋 Step-by-Step Fix

1. **Rebuild with new config:**
   ```bash
   mvn clean package -DskipTests
   ```

2. **Copy to server:**
   ```bash
   scp target/Deboo-Backend.jar user@10.1.151.56:/data/
   ```

3. **On server - restart:**
   ```bash
   sudo systemctl restart deboo.service
   ```

4. **Check status:**
   ```bash
   sudo systemctl status deboo.service
   sudo journalctl -u deboo.service -n 50
   ```

5. **Test from server:**
   ```bash
   curl -k https://localhost:8181/actuator/health
   ```

6. **Open firewall (if needed):**
   ```bash
   sudo ufw allow 8181/tcp
   ```

7. **Test from your machine:**
   ```bash
   curl -k https://10.1.151.56:8181/api/campaigns
   ```

---

## ✅ After Fixing

**Access your application:**
- **HTTPS:** https://10.1.151.56:8181/api/campaigns
- **Swagger:** https://10.1.151.56:8181/swagger-ui.html

**Note:** Use `-k` flag with curl to ignore self-signed certificate warnings.


