@echo off
REM Script to generate a self-signed SSL certificate for Deboo Crowdfunding App (Windows)

echo Generating self-signed SSL certificate...

REM Create certificate directory if it doesn't exist
if not exist "src\main\resources\certificate" mkdir "src\main\resources\certificate"

REM Generate PKCS12 keystore with self-signed certificate
keytool -genkeypair ^
  -alias deboo-app ^
  -keyalg RSA ^
  -keysize 2048 ^
  -storetype PKCS12 ^
  -keystore src\main\resources\certificate\deboo-keystore.p12 ^
  -validity 3650 ^
  -storepass DebooApp@2026 ^
  -dname "CN=deboo.coopbankoromiasc.com, OU=IT, O=CoopBank, L=Addis Ababa, ST=Addis Ababa, C=ET"

echo.
echo SSL Certificate generated successfully!
echo Location: src\main\resources\certificate\deboo-keystore.p12
echo Password: DebooApp@2026
echo Alias: deboo-app
echo.
echo NOTE: This is a self-signed certificate suitable for testing.
echo For production, use a certificate from a trusted CA (like Let's Encrypt).
pause


