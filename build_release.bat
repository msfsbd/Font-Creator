@echo off
title Font Creator - One Click Release Build
echo ========================================================
echo               Building Release APK...
echo ========================================================
echo.

call gradlew.bat assembleRelease

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================================
    echo   [SUCCESS] Release APK built successfully!
    echo   Location: app\build\outputs\apk\release\app-release.apk
    echo ========================================================
) else (
    echo.
    echo ========================================================
    echo   [ERROR] Release build failed. Please check log above.
    echo ========================================================
)

echo.
pause
