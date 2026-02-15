# Deployment Guide - Deboo Crowdfunding Backend

This guide explains how to build the JAR file and deploy it to a production server.

## Prerequisites

- Java 17 or higher installed on both local machine and server
- Maven installed on local machine
- Access to the production server (SSH)
- PostgreSQL database running on the server

## Step 1: Build the JAR File

### On your local machine:

1. **Clean and build the project:**
   ```bash
   mvn clean package
   ```

2. **Skip tests (optional, for faster build):**
   ```bash
   mvn clean package -DskipTests
   ```

3. **The JAR file will be created at:**
   ```
   target/Deboo-Backend.jar
   ```

## Step 2: Prepare Server Directory Structure

### On the production server (via SSH):

1. **Create application directory:**
   ```bash
   sudo mkdir -p /var/deboo-app
   sudo mkdir -p /var/deboo-app/upload
   sudo chown -R $USER:$USER /var/deboo-app
   ```

2. **Set proper permissions for upload directory:**
   ```bash
   chmod 755 /var/deboo-app
   chmod 755 /var/deboo-app/upload
   ```

## Step 3: Transfer JAR to Server

### Option A: Using SCP (Secure Copy)

```bash
scp target/Deboo-Backend.jar user@your-server-ip:/var/deboo-app/
```

Replace:
- `user` with your server username
- `your-server-ip` with your server IP address or hostname

### Option B: Using SFTP

```bash
sftp user@your-server-ip
put target/Deboo-Backend.jar /var/deboo-app/
exit
```

### Option C: Using rsync

```bash
rsync -avz target/Deboo-Backend.jar user@your-server-ip:/var/deboo-app/
```

## Step 4: Create Application Properties (Optional)

If you need to override any configuration, create `application-prod.yml` on the server:

```bash
nano /var/deboo-app/application-prod.yml
```

Or transfer your existing production config:
```bash
scp src/main/resources/application-prod.yml user@your-server-ip:/var/deboo-app/
```

## Step 5: Run the Application on Server

### Option A: Run directly with Java

```bash
cd /var/deboo-app
java -jar -Dspring.profiles.active=prod Deboo-Backend.jar
```

### Option B: Run in background (nohup)

```bash
cd /var/deboo-app
nohup java -jar -Dspring.profiles.active=prod Deboo-Backend.jar > app.log 2>&1 &
```

### Option C: Create a Systemd Service (Recommended for Production)

1. **Create service file:**
   ```bash
   sudo nano /etc/systemd/system/deboo-app.service
   ```

2. **Add the following content:**
   ```ini
   [Unit]
   Description=Deboo Crowdfunding Backend Application
   After=network.target postgresql.service

   [Service]
   Type=simple
   User=your-username
   WorkingDirectory=/var/deboo-app
   ExecStart=/usr/bin/java -jar -Dspring.profiles.active=prod /var/deboo-app/Deboo-Backend.jar
   Restart=always
   RestartSec=10
   StandardOutput=journal
   StandardError=journal

   [Install]
   WantedBy=multi-user.target
   ```

3. **Replace `your-username` with your actual username**

4. **Enable and start the service:**
   ```bash
   sudo systemctl daemon-reload
   sudo systemctl enable deboo-app
   sudo systemctl start deboo-app
   ```

5. **Check status:**
   ```bash
   sudo systemctl status deboo-app
   ```

6. **View logs:**
   ```bash
   sudo journalctl -u deboo-app -f
   ```

## Step 6: Verify Deployment

1. **Check if application is running:**
   ```bash
   curl http://localhost:8181/api/campaigns
   ```

2. **Check logs for any errors:**
   ```bash
   # If using systemd
   sudo journalctl -u deboo-app -n 50
   
   # If using nohup
   tail -f /var/deboo-app/app.log
   ```

## Step 7: Update Nginx/Apache (if using reverse proxy)

If you're using a reverse proxy, update your configuration:

### Nginx Example:
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://localhost:8181;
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

## Updating the Application

When you need to update the application:

1. **Stop the service:**
   ```bash
   sudo systemctl stop deboo-app
   ```

2. **Backup current JAR (optional):**
   ```bash
   cp /var/deboo-app/Deboo-Backend.jar /var/deboo-app/Deboo-Backend.jar.backup
   ```

3. **Transfer new JAR:**
   ```bash
   scp target/Deboo-Backend.jar user@your-server-ip:/var/deboo-app/
   ```

4. **Start the service:**
   ```bash
   sudo systemctl start deboo-app
   ```

## Troubleshooting

### Application won't start:
- Check Java version: `java -version` (should be 17+)
- Check logs: `sudo journalctl -u deboo-app -n 100`
- Verify database connection
- Check port 8181 is not in use: `sudo netstat -tulpn | grep 8181`

### Files not uploading:
- Check upload directory permissions: `ls -la /var/deboo-app/upload`
- Verify directory exists: `ls -la /var/deboo-app/`
- Check application logs for errors

### Database connection issues:
- Verify PostgreSQL is running: `sudo systemctl status postgresql`
- Check database credentials in `application-prod.yml`
- Verify network connectivity to database server

## Environment Variables (Alternative)

Instead of using `application-prod.yml`, you can use environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://10.1.152.57:5432/deboo_app
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD='@deboo@app#'
export FILE_UPLOAD_DIRECTORY=/var/deboo-app/upload
java -jar Deboo-Backend.jar
```

## Quick Deployment Script

Create a deployment script `deploy.sh`:

```bash
#!/bin/bash
SERVER_USER="your-username"
SERVER_IP="your-server-ip"
APP_DIR="/var/deboo-app"

echo "Building JAR..."
mvn clean package -DskipTests

echo "Stopping service on server..."
ssh $SERVER_USER@$SERVER_IP "sudo systemctl stop deboo-app"

echo "Transferring JAR..."
scp target/Deboo-Backend.jar $SERVER_USER@$SERVER_IP:$APP_DIR/

echo "Starting service on server..."
ssh $SERVER_USER@$SERVER_IP "sudo systemctl start deboo-app"

echo "Deployment complete!"
```

Make it executable:
```bash
chmod +x deploy.sh
```

Run it:
```bash
./deploy.sh
```



