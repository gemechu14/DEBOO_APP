# Quick Start Guide - HTTPS Deployment

## ✅ JAR File Built Successfully!

**Location:** `target/deboo-crowdfunding-1.0.0.jar`

## 🔒 HTTPS is Configured

The application is now configured to run on **HTTPS (port 8443)** when using the production profile.

---

## 🚀 Option 1: Quick Start with Self-Signed Certificate (Testing)

### Step 1: Generate SSL Certificate

**On Windows:**
```bash
generate-ssl-cert.bat
```

**On Linux:**
```bash
chmod +x generate-ssl-cert.sh
./generate-ssl-cert.sh
```

### Step 2: Rebuild JAR (to include certificate)
```bash
mvn clean package -DskipTests
```

### Step 3: Run Locally
```bash
java -jar -Dspring.profiles.active=prod target/deboo-crowdfunding-1.0.0.jar
```

### Step 4: Test
- **HTTPS:** https://localhost:8443/api/campaigns
- **Swagger:** https://localhost:8443/swagger-ui.html

**Note:** Browser will show security warning for self-signed certificate - click "Advanced" → "Proceed"

---

## 🏢 Option 2: Production Deployment (Recommended)

### Method A: Using Let's Encrypt (Free SSL)

1. **On Server - Install Certbot:**
   ```bash
   sudo apt update
   sudo apt install certbot
   ```

2. **Generate Certificate:**
   ```bash
   sudo certbot certonly --standalone -d deboo.coopbankoromiasc.com
   ```

3. **Convert to PKCS12:**
   ```bash
   sudo openssl pkcs12 -export \
     -in /etc/letsencrypt/live/deboo.coopbankoromiasc.com/fullchain.pem \
     -inkey /etc/letsencrypt/live/deboo.coopbankoromiasc.com/privkey.pem \
     -out /var/deboo-app/certificate/deboo-keystore.p12 \
     -name deboo-app \
     -passout pass:ChangeThisPassword
   ```

4. **Update application-prod.yml on server:**
   ```yaml
   server:
     ssl:
       key-store: file:/var/deboo-app/certificate/deboo-keystore.p12
       key-store-password: ChangeThisPassword
   ```

5. **Deploy JAR:**
   ```bash
   # Transfer JAR
   scp target/deboo-crowdfunding-1.0.0.jar user@server:/var/deboo-app/
   
   # Run on server
   java -jar -Dspring.profiles.active=prod /var/deboo-app/deboo-crowdfunding-1.0.0.jar
   ```

6. **Access:**
   - https://deboo.coopbankoromiasc.com:8443

### Method B: Using Nginx Reverse Proxy (Easier)

**Recommended for production** - Let Nginx handle SSL, Spring Boot runs on HTTP.

1. **Deploy JAR normally (HTTP mode):**
   ```bash
   scp target/deboo-crowdfunding-1.0.0.jar user@server:/var/deboo-app/
   ```

2. **Run without SSL config (uses default HTTP port 8181):**
   ```bash
   java -jar /var/deboo-app/deboo-crowdfunding-1.0.0.jar
   ```

3. **Configure Nginx:**
   ```nginx
   server {
       listen 80;
       server_name deboo.coopbankoromiasc.com;
       return 301 https://$server_name$request_uri;
   }

   server {
       listen 443 ssl;
       server_name deboo.coopbankoromiasc.com;

       ssl_certificate /etc/letsencrypt/live/deboo.coopbankoromiasc.com/fullchain.pem;
       ssl_certificate_key /etc/letsencrypt/live/deboo.coopbankoromiasc.com/privkey.pem;

       location / {
           proxy_pass http://localhost:8181;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
           proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
           proxy_set_header X-Forwarded-Proto $scheme;
       }

       location /uploads/ {
           alias /var/deboo-app/upload/;
       }
   }
   ```

4. **Get Let's Encrypt certificate for Nginx:**
   ```bash
   sudo certbot --nginx -d deboo.coopbankoromiasc.com
   ```

5. **Access:**
   - https://deboo.coopbankoromiasc.com (standard HTTPS port 443)

---

## 📦 What's Included

✅ JAR file built with all features  
✅ HTTPS configuration ready  
✅ Local file storage (upload folder)  
✅ Physical file deletion on media delete  
✅ Production database configuration  
✅ SSL certificate generation scripts  

---

## 🔑 Default SSL Configuration (Production)

- **Port:** 8443 (HTTPS)
- **Protocol:** TLS 1.2, TLS 1.3
- **Keystore Type:** PKCS12
- **Certificate Location:** `src/main/resources/certificate/deboo-keystore.p12`
- **Default Password:** `DebooApp@2026` (⚠️ **Change in production!**)

---

## 📋 Files Created

1. **`generate-ssl-cert.sh`** - Linux/Mac certificate generator
2. **`generate-ssl-cert.bat`** - Windows certificate generator  
3. **`HTTPS-SETUP.md`** - Detailed HTTPS configuration guide
4. **`DEPLOYMENT.md`** - Full deployment documentation
5. **`target/deboo-crowdfunding-1.0.0.jar`** - Built application JAR

---

## 🎯 Recommended Production Setup

**Best Practice:**  
Use **Nginx as reverse proxy** + **Let's Encrypt** for SSL

**Why?**
- Free SSL certificates (auto-renewal)
- Standard HTTPS port (443)
- Better performance
- Easier certificate management
- Can serve static files directly

---

## 🔧 Systemd Service (Auto-start on boot)

Create `/etc/systemd/system/deboo-app.service`:

```ini
[Unit]
Description=Deboo Crowdfunding Backend
After=network.target

[Service]
Type=simple
User=youruser
WorkingDirectory=/var/deboo-app
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=prod /var/deboo-app/deboo-crowdfunding-1.0.0.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

Enable and start:
```bash
sudo systemctl daemon-reload
sudo systemctl enable deboo-app
sudo systemctl start deboo-app
sudo systemctl status deboo-app
```

---

## ❓ Need Help?

- **HTTPS Details:** See `HTTPS-SETUP.md`
- **Deployment:** See `DEPLOYMENT.md`
- **Generate Certificate:** Run `generate-ssl-cert.bat` or `.sh`

---

## 🎉 You're Ready to Deploy!

Choose your deployment method above and follow the steps. For production, **Nginx + Let's Encrypt** is recommended for best security and ease of use.


