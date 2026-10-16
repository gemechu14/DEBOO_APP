#!/usr/bin/env bash
# Build Deboo-Backend and deploy it to the production server.
# Usage (PowerShell): & "C:\Program Files\Git\bin\bash.exe" backendProductionDeploy.sh
set -e

SERVER="gemechub@10.1.151.56"
JAR_NAME="Deboo-Backend.jar"
REMOTE_DIR="/data"
PROFILE="prod"
PORT=8181
SERVICE="deboo.service"
STARTED_MARKER="Started CrowdFundingBackendApplication"
UPLOAD_DIR="/var/deboo-app/upload"

cd "$(dirname "$0")"

echo "Switching to branch main"
git checkout main

echo "Building app..."
./mvnw clean package -DskipTests

JAR_PATH="target/$JAR_NAME"
if [ ! -f "$JAR_PATH" ]; then
    echo "Build failed: $JAR_PATH not found"
    exit 1
fi

# Restart steps run on the server. They are shipped as a file (not passed via "bash -c")
# so the jar name is not in the shell's command line and pkill only matches the java process.
RESTART_SCRIPT="target/restart-backend.sh"
cat > "$RESTART_SCRIPT" <<EOF
#!/usr/bin/env bash
set -e
cd $REMOTE_DIR
mkdir -p $UPLOAD_DIR

# Stop the service first: replacing the jar under a running JVM causes NoClassDefFoundError.
# Also stop any copy started outside systemd (it would hold port $PORT)
echo "Stopping $SERVICE..."
systemctl stop $SERVICE || true
if pgrep -f "java.*$JAR_NAME" > /dev/null; then
    echo "Stopping stray $JAR_NAME process..."
    pkill -f "java.*$JAR_NAME" || true
    sleep 5
    pkill -9 -f "java.*$JAR_NAME" || true
fi

# Keep the previous jar as a backup
if [ -f $JAR_NAME ]; then
    mv $JAR_NAME $JAR_NAME.bak
fi
mv /home/gemechub/$JAR_NAME $REMOTE_DIR/$JAR_NAME

# Make sure the service starts the app with the $PROFILE profile (otherwise it uses local settings)
UNIT_FILE=/etc/systemd/system/$SERVICE
if ! grep -q -- "--spring.profiles.active=$PROFILE" \$UNIT_FILE; then
    echo "Adding --spring.profiles.active=$PROFILE to \$UNIT_FILE (backup: \$UNIT_FILE.bak)"
    cp \$UNIT_FILE \$UNIT_FILE.bak
    sed -i "s#^ExecStart=.*#ExecStart=/usr/bin/java -jar $REMOTE_DIR/$JAR_NAME --spring.profiles.active=$PROFILE#" \$UNIT_FILE
fi
grep ExecStart \$UNIT_FILE
systemctl daemon-reload
systemctl enable $SERVICE

START_TIME="\$(date '+%Y-%m-%d %H:%M:%S')"
echo "Restarting $SERVICE..."
systemctl restart $SERVICE

# Wait (up to 2 minutes) until the app reports it started, or the service fails
for i in \$(seq 1 60); do
    if journalctl -u $SERVICE --since "\$START_TIME" --no-pager | grep -q "$STARTED_MARKER"; then
        journalctl -u $SERVICE --since "\$START_TIME" --no-pager | grep "$STARTED_MARKER"
        echo "Deployed successfully."
        exit 0
    fi
    # The app may log only to a file, so a listening port also counts as started
    if ss -ltn | grep -q ":$PORT "; then
        echo "$SERVICE is listening on port $PORT. Deployed successfully."
        exit 0
    fi
    if systemctl is-failed --quiet $SERVICE; then
        break
    fi
    sleep 2
done

systemctl status $SERVICE --no-pager | head -n 10
echo "Failed to start. Root causes from journalctl -u $SERVICE:"
journalctl -u $SERVICE --since "\$START_TIME" --no-pager | grep -E "Caused by|ERROR" | sort -u | head -n 20
exit 1
EOF

echo "Copying $JAR_NAME to server..."
scp "$JAR_PATH" "$RESTART_SCRIPT" "$SERVER:~/"

echo "Installing and restarting on server (sudo password may be asked)..."
ssh -t "$SERVER" "sudo bash ~/restart-backend.sh"

echo "Done! Backend API: https://10.1.151.56:$PORT"
