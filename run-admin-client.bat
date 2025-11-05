@echo off
REM Start RMI Admin Client

echo ╔════════════════════════════════════════════════════════════╗
echo ║   Remote Administration Client (Java RMI)                ║
echo ╚════════════════════════════════════════════════════════════╝
echo.
echo Connecting to RMI service...
echo Server: localhost:1099
echo.

java -cp out client.rmi.AdminClient localhost 1099

pause
