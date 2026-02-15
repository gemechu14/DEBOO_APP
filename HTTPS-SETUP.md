# HTTPS Configuration Guide for Deboo Crowdfunding Backend

This guide explains how to enable HTTPS for the Deboo application.

## Option 1: Self-Signed Certificate (Development/Testing)

### Generate Self-Signed Certificate

#### On Windows:
```bash
generate-ssl-cert.bat
```

#### On Linux/Mac:
```bash
chmod +x generate-ssl-cert.sh
./generate-ssl-cert.sh
```

#### Manual Generation:
```bash
keytool -genkeypair \
  -alias deboo-app \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore src/main/resources/certificate/deboo-keystore.p12 \
  -validity 3650 \
  -storepass DebooApp@2026 \
  -dname "CN=deboo.coopbankoromiasc.com, OU=IT, O=CoopBank, L=Addis Ababa, ST=Addis Ababa, C=ET"
```

### Enable HTTPS in Application

The `application-prod.yml` is already configured for HTTPS. The application will:
- Listen on port **8443** for HTTPS
- Use the certificate from `src/main/resources/certificate/deboo-keystore.p12`

## Option 2: Production Certificate (Recommended)

### A. Using Let's Encrypt (Free)

1. **Install Certbot on server:**
   ```bash
   sudo apt update
   sudo apt install certbot
   ```

2. **Generate certificate:**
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
     -passout pass:YourSecurePassword
   ```

4. **Update application-prod.yml:**
   ```yaml
   server:
     port: 8443
     ssl:
       enabled: true
       key-store: file:/var/deboo-app/certificate/deboo-keystore.p12
       key-store-password: YourSecurePassword
       key-alias: deboo-app
   ```

5. **Set up auto-renewal:**
   ```bash
   sudo crontab -e
   # Add this line to renew certificate monthly and restart app
   0 0 1 * * certbot renew --quiet && systemctl restart deboo-app
   ```

### B. Using Existing Certificate

If you already have a certificate (`.crt` and `.key` files):

1. **Convert to PKCS12:**
   ```bash
   openssl pkcs12 -export \
     -in certificate.crt \
     -inkey private.key \
     -out deboo-keystore.p12 \
     -name deboo-app \
     -passout pass:YourPassword
   ```

2. **Copy to resources:**
   ```bash
   # For building JAR
   cp deboo-keystore.p12 src/main/resources/certificate/
   
   # For server deployment
   cp deboo-keystore.p12 /var/deboo-app/certificate/
   ```

3. **Update configuration with the password**

## Build JAR with HTTPS Enabled

### 1. Generate/Copy Certificate
First, ensure certificate is in place:
```bash
# Using self-signed
./generate-ssl-cert.sh  # or .bat on Windows

# Or copy existing certificate
cp your-certificate.p12 src/main/resources/certificate/deboo-keystore.p12
```

### 2. Build the JAR
```bash
mvn clean package -DskipTests
```

The JAR will be at: `target/Deboo-Backend.jar`

### 3. Deploy to Server
```bash
# Transfer JAR
scp target/Deboo-Backend.jar user@server:/var/deboo-app/

# If using external certificate file, also transfer it
scp src/main/resources/certificate/deboo-keystore.p12 user@server:/var/deboo-app/certificate/
```

### 4. Run with HTTPS
```bash
java -jar -Dspring.profiles.active=prod Deboo-Backend.jar
```

The application will be available at: **https://your-server:8443**

## Testing HTTPS

### Test locally:
```bash
# Using curl (ignore self-signed certificate warning)
curl -k https://localhost:8443/api/campaigns

# Using browser
https://localhost:8443/swagger-ui.html
```

### Test on server:
```bash
curl -k https://your-server:8443/api/campaigns
```

## HTTP to HTTPS Redirect (Optional)

To automatically redirect HTTP to HTTPS, add this configuration class:

Create: `src/main/java/com/dxvalley/crowdfunding/configuration/HttpsRedirectConfig.java`

```java
package com.dxvalley.crowdfunding.configuration;

import org.apache.catalina.connector.Connector;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
public class HttpsRedirectConfig {
    
    @Bean
    public ServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
        tomcat.addAdditionalTomcatConnectors(createHttpConnector());
        return tomcat;
    }
    
    private Connector createHttpConnector() {
        Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
        connector.setScheme("http");
        connector.setPort(8181);
        connector.setSecure(false);
        connector.setRedirectPort(8443);
        return connector;
    }
}
```

## Nginx Reverse Proxy (Alternative Approach)

Instead of handling SSL in Spring Boot, you can use Nginx:

### Nginx Configuration:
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
    
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    location / {
        proxy_pass http://localhost:8181;  # Spring Boot on HTTP
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /uploads/ {
        alias /var/deboo-app/upload/;
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

With this approach:
- Spring Boot runs on HTTP (port 8181)
- Nginx handles SSL termination
- No need to configure SSL in Spring Boot

## Troubleshooting

### Certificate errors:
```bash
# Verify keystore
keytool -list -v -keystore src/main/resources/certificate/deboo-keystore.p12 \
  -storepass DebooApp@2026 -storetype PKCS12

# Test SSL connection
openssl s_client -connect localhost:8443
```

### Port already in use:
```bash
# Check what's using port 8443
sudo netstat -tulpn | grep 8443

# Kill process if needed
sudo kill -9 <PID>
```

### Browser certificate warnings:
- Self-signed certificates will show security warnings
- Click "Advanced" → "Proceed to site" (not recommended for production)
- For production, use a proper CA-signed certificate

## Security Recommendations

1. **Use strong passwords** for keystores (not the default one)
2. **Enable only TLS 1.2 and 1.3** (disable older protocols)
3. **Use production certificates** from trusted CAs (Let's Encrypt, DigiCert, etc.)
4. **Keep certificates up to date** - set up auto-renewal
5. **Restrict cipher suites** to strong encryption only
6. **Use HSTS headers** to enforce HTTPS

## Quick Commands Summary

```bash
# Generate self-signed certificate
./generate-ssl-cert.sh

# Build JAR with HTTPS
mvn clean package -DskipTests

# Run with HTTPS
java -jar -Dspring.profiles.active=prod target/Deboo-Backend.jar

# Access application
https://localhost:8443
```


