# Building the JAR File - Step by Step

## Prerequisites
- Java 17 or higher installed
- Maven installed
- Internet connection (for downloading dependencies)

## Step 1: Clean Previous Builds

```bash
mvn clean
```

This removes the `target` directory and any old build artifacts.

## Step 2: Build the JAR (Skip Tests)

```bash
mvn clean package -DskipTests
```

Or if you want to run tests:
```bash
mvn clean package
```

## Step 3: Verify the JAR File

After building, check that the JAR exists and has a reasonable size:

```bash
ls -lh target/Deboo-Backend.jar
```

The file should be at least 50-100 MB (depending on dependencies).

## Step 4: Test the JAR Locally (Optional)

Before transferring to server, test it locally:

```bash
java -jar target/Deboo-Backend.jar
```

Or with production profile:
```bash
java -Dspring.profiles.active=prod -jar target/Deboo-Backend.jar
```

## Step 5: Transfer to Server

### Using SCP:
```bash
scp target/Deboo-Backend.jar user@your-server-ip:/data/
```

### Using SFTP:
```bash
sftp user@your-server-ip
put target/Deboo-Backend.jar /data/
exit
```

### Verify on Server:
```bash
# On the server
ls -lh /data/Deboo-Backend.jar
file /data/Deboo-Backend.jar
```

The `file` command should show: `Java archive data (JAR)`

## Troubleshooting Build Issues

### Issue: "Maven not found"
```bash
# Install Maven (Ubuntu/Debian)
sudo apt update
sudo apt install maven

# Or download from: https://maven.apache.org/download.cgi
```

### Issue: "Java version mismatch"
```bash
# Check Java version
java -version
# Should be 17 or higher

# If not, install Java 17
sudo apt install openjdk-17-jdk
```

### Issue: "Dependencies download failed"
```bash
# Clean Maven cache and retry
rm -rf ~/.m2/repository
mvn clean package -DskipTests
```

### Issue: "JAR file is 0 bytes or very small"
- The build failed - check the error messages
- Make sure you're in the project root directory
- Run `mvn clean` first, then rebuild

## Complete Build Script

Create a file `build.sh`:

```bash
#!/bin/bash
echo "Cleaning previous builds..."
mvn clean

echo "Building JAR file..."
mvn package -DskipTests

if [ -f "target/Deboo-Backend.jar" ]; then
    echo "✓ Build successful!"
    echo "JAR file location: target/Deboo-Backend.jar"
    ls -lh target/Deboo-Backend.jar
else
    echo "✗ Build failed!"
    exit 1
fi
```

Make it executable:
```bash
chmod +x build.sh
```

Run it:
```bash
./build.sh
```

