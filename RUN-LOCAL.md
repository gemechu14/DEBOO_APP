# How to Run Locally

## ✅ Build Complete!

Your JAR file is ready: `target/Deboo-Backend.jar`

---

## 🚀 Run Locally (HTTPS)

### Step 1: Run the Application

```bash
java -jar target/Deboo-Backend.jar
```

### Step 2: Access the Application

**HTTPS URLs:**
- **API Base:** https://localhost:8181/api/campaigns
- **Swagger UI:** https://localhost:8181/swagger-ui.html
- **Health Check:** https://localhost:8181/actuator/health

**Note:** Your browser will show a security warning because it's a self-signed certificate. Click:
- **Chrome/Edge:** "Advanced" → "Proceed to localhost (unsafe)"
- **Firefox:** "Advanced" → "Accept the Risk and Continue"

---

## 🔧 Alternative: Run with Maven (Development)

If you want to run directly without building JAR first:

```bash
mvn spring-boot:run
```

This will:
- Compile the code
- Start the application
- Auto-reload on code changes (if devtools is enabled)

---

## 📋 Quick Commands

### Build Only:
```bash
mvn clean package -DskipTests
```

### Build and Run:
```bash
mvn clean package -DskipTests
java -jar target/Deboo-Backend.jar
```

### Run with Maven:
```bash
mvn spring-boot:run
```

### Run in Background (Windows PowerShell):
```bash
Start-Process java -ArgumentList "-jar","target/Deboo-Backend.jar" -NoNewWindow
```

### Stop the Application:
Press `Ctrl + C` in the terminal where it's running

---

## 🧪 Test the API

### Using curl (ignore certificate warning):
```bash
curl -k https://localhost:8181/api/campaigns
```

### Using PowerShell:
```powershell
Invoke-WebRequest -Uri https://localhost:8181/api/campaigns -SkipCertificateCheck
```

### Using Browser:
Just open: https://localhost:8181/swagger-ui.html

---

## ⚙️ Configuration

**Current Settings:**
- **Port:** 8181 (HTTPS)
- **SSL:** Enabled
- **Certificate:** Self-signed (for local development)
- **Database:** Configured in `application.yml`

**To change port or settings:**
Edit `src/main/resources/application.yml` and rebuild.

---

## 🐛 Troubleshooting

### Port Already in Use:
```bash
# Find what's using port 8181
netstat -ano | findstr :8181

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

### Certificate Issues:
If you get SSL errors, regenerate the certificate:
```bash
# Remove old certificate
Remove-Item src/main/resources/certificate/Coop_Server_Side_SSL_Cert.p12

# Generate new one
keytool -genkeypair -alias diaspora_banking -keyalg RSA -keysize 2048 -storetype PKCS12 -keystore src/main/resources/certificate/Coop_Server_Side_SSL_Cert.p12 -validity 3650 -storepass C3rT_P@ss! -dname "CN=localhost, OU=IT, O=CoopBank, L=Addis Ababa, ST=Addis Ababa, C=ET"

# Rebuild
mvn clean package -DskipTests
```

### Database Connection Issues:
- Check database is running
- Verify credentials in `application.yml`
- Check network connectivity to database server

---

## 📦 For Production Deployment

After testing locally:

1. **Copy JAR to server:**
   ```bash
   scp target/Deboo-Backend.jar user@server:/data/
   ```

2. **Restart service:**
   ```bash
   ssh user@server "sudo systemctl restart deboo.service"
   ```

That's it! The service will use the production profile automatically.

---

## 🎉 You're Ready!

Just run:
```bash
java -jar target/Deboo-Backend.jar
```

Then open: **https://localhost:8181/swagger-ui.html**


