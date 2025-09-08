# COMENZI SIMPLE DEBUGGING APLICAȚIA CAMIN

Write-Host "🔧 DEBUGGING COMENZI SIMPLE" -ForegroundColor Green

Write-Host ""
Write-Host "STEP 1: TEST BACKEND" -ForegroundColor Yellow
Write-Host "Invoke-WebRequest -Uri http://localhost:8080/ -Method GET"

Write-Host ""
Write-Host "STEP 2: BUILD & INSTALL APP" -ForegroundColor Yellow
Write-Host ".\gradlew.bat assembleDebug"
Write-Host "adb install -r frontend-android-app\build\outputs\apk\debug\frontend-android-app-dev-debug.apk"
Write-Host "adb shell pm clear com.proiect.camin"

Write-Host ""
Write-Host "STEP 3: MONITOR NETWORK" -ForegroundColor Cyan
Write-Host "adb logcat -c"
Write-Host "adb logcat | Select-String 'okhttp|StudentApi|TokenStore|Authorization'"

Write-Host ""
Write-Host "STEP 4: MONITOR ERRORS" -ForegroundColor Red
Write-Host "adb logcat -c"  
Write-Host "adb logcat '*:E' | Select-String 'com.proiect.camin'"

Write-Host ""
Write-Host "STEP 5: MONITOR UI" -ForegroundColor Magenta
Write-Host "adb logcat -c"
Write-Host "adb logcat | Select-String 'DashboardActivity|MyRoomViewModel|ContractsViewModel'"

Write-Host ""
Write-Host "🎯 START DEBUGGING: Copy-paste aceste comenzi una câte una!" -ForegroundColor Green
