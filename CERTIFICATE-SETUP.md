# Certificate Setup Instructions

## ⚠️ IMPORTANT: Add Your Certificate File

Before building, you need to add your SSL certificate file:

### Step 1: Copy Certificate File

Copy your certificate file `Coop_Server_Side_SSL_Cert.p12` to:

```
src/main/resources/certificate/Coop_Server_Side_SSL_Cert.p12
```

### Step 2: Verify Certificate Details

Your certificate should have:
- **Type:** PKCS12 (.p12)
- **Password:** `C3rT_P@ss!`
- **Alias:** `diaspora_banking`

### Step 3: Verify Certificate (Optional)

To verify your certificate details:

```bash
keytool -list -v -keystore src/main/resources/certificate/Coop_Server_Side_SSL_Cert.p12 \
  -storepass C3rT_P@ss! -storetype PKCS12
```

This will show you:
- Certificate alias (should be `diaspora_banking`)
- Validity dates
- Certificate details

### Step 4: Build After Adding Certificate

Once the certificate file is in place:

```bash
mvn clean package -DskipTests
```

---

## ✅ Configuration Summary

**Local (application.yml):**
- Port: **8443** (HTTPS)
- Certificate: `classpath:certificate/Coop_Server_Side_SSL_Cert.p12`
- Password: `C3rT_P@ss!`
- Alias: `diaspora_banking`

**Production (application-prod.yml):**
- Port: **8443** (HTTPS)
- Same certificate configuration
- Uses production database settings

---

## 🚀 After Building

**Local:**
```bash
java -jar target/Deboo-Backend.jar
# Access: https://localhost:8443
```

**Production:**
```bash
# Copy JAR to server
scp target/Deboo-Backend.jar user@server:/data/

# Restart service (that's it!)
sudo systemctl restart deboo.service
# Access: https://your-server:8443
```

---

## ❓ If Certificate File is Missing

If you don't have the certificate file, you can:

1. **Use the existing certificate** from your server
2. **Generate a new one** using:
   ```bash
   generate-ssl-cert.bat  # Windows
   # Then update application.yml to use deboo-keystore.p12
   ```


