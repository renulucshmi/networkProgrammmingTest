@echo off
REM Quick compilation script for all advanced features

echo ╔════════════════════════════════════════════════════════════╗
echo ║   Compiling Remote Classroom Polling System              ║
echo ║   With Advanced Network Programming Features             ║
echo ╚════════════════════════════════════════════════════════════╝
echo.

REM Clean output directory
echo [1/3] Cleaning output directory...
if exist out rmdir /s /q out
mkdir out

REM Compile all Java files
echo [2/3] Compiling Java source files...
javac -d out -sourcepath src src\server\*.java src\server\rmi\*.java src\client\*.java src\client\rmi\*.java

if %ERRORLEVEL% EQU 0 (
    echo [3/3] ✓ Compilation successful!
    echo.
    echo ╔════════════════════════════════════════════════════════════╗
    echo ║   Compilation Complete - Ready to Run                    ║
    echo ╚════════════════════════════════════════════════════════════╝
    echo.
    echo Available commands:
    echo   - run-server.bat         : Start main server
    echo   - run-client.bat         : Start student client
    echo   - run-admin-client.bat   : Start RMI admin client
    echo.
) else (
    echo [ERROR] Compilation failed! Check errors above.
    pause
    exit /b 1
)

pause
