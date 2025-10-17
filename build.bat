@echo off
echo Building Hostel Management System...

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

REM Compile all Java files
echo Compiling Java files...
javac -cp "lib/*" -d bin src/main/java/com/hostel/model/*.java src/main/java/com/hostel/dao/*.java src/main/java/com/hostel/service/*.java src/main/java/com/hostel/ui/*.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo.
    echo To run the application, use:
    echo java -cp "bin;lib/*" com.hostel.ui.HostelManagementGUI
    echo.
    pause
) else (
    echo Compilation failed!
    pause
)