# ===== DEBUGGING COMMANDS PENTRU APLICAȚIA CAMIN =====

Write-Host "🔧 DEBUGGING SETUP - APLICAȚIA CAMIN" -ForegroundColor Green

# 1. Testează backend
function Test-Backend {
    Write-Host "📡 Testing backend..." -ForegroundColor Yellow
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/" -Method GET -TimeoutSec 5
        Write-Host "✅ Backend WORKS: $($response.StatusCode)" -ForegroundColor Green
    } catch {
        Write-Host "❌ Backend FAILED: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# 2. Logcat pentru DOAR aplicația ta
function Start-AppLogcat {
    Write-Host "📱 Starting filtered logcat for com.proiect.camin..." -ForegroundColor Yellow
    adb logcat -c
    adb logcat | Select-String "com.proiect.camin"
}

# 3. Logcat pentru ERRORI DOAR
function Start-ErrorLogcat {
    Write-Host "🚨 Starting ERROR-only logcat..." -ForegroundColor Red
    adb logcat -c
    adb logcat "*:E" | Select-String "com.proiect.camin"
}

# 4. Logcat pentru NETWORKING (API calls)
function Start-NetworkLogcat {
    Write-Host "🌐 Starting NETWORK logcat..." -ForegroundColor Cyan
    adb logcat -c
    adb logcat | Select-String "okhttp|Retrofit|StudentApi|AuthInterceptor|TokenStore"
}

# 5. Logcat pentru UI Components
function Start-UILogcat {
    Write-Host "🎨 Starting UI logcat..." -ForegroundColor Magenta
    adb logcat -c
    adb logcat | Select-String "DashboardActivity|MyRoomViewModel|ContractsViewModel|PaymentsViewModel"
}

# 6. Instalează app + clear data
function Install-FreshApp {
    Write-Host "📦 Installing fresh app..." -ForegroundColor Blue
    adb install -r frontend-android-app/build/outputs/apk/debug/frontend-android-app-dev-debug.apk
    adb shell pm clear com.proiect.camin
    Write-Host "✅ App installed and data cleared" -ForegroundColor Green
}

# 7. Test specific API endpoint
function Test-APIEndpoint {
    param([string]$endpoint)
    Write-Host "🔍 Testing endpoint: $endpoint" -ForegroundColor Yellow
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080$endpoint" -Method GET -TimeoutSec 10
        Write-Host "✅ API SUCCESS: $($response.StatusCode)" -ForegroundColor Green
        Write-Host "📋 Response: $($response.Content)" -ForegroundColor Gray
    } catch {
        Write-Host "❌ API FAILED: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# 8. Complete debugging session
function Start-FullDebugSession {
    Write-Host "🚀 STARTING FULL DEBUG SESSION" -ForegroundColor Green
    Write-Host "==============================================="
    
    # Test backend first
    Test-Backend
    
    # Install fresh app
    Install-FreshApp
    
    # Wait for user
    Write-Host "📱 Now open the app and login, then press Enter to continue..." -ForegroundColor Yellow
    Read-Host
    
    # Start network monitoring
    Write-Host "🌐 Starting network monitoring..." -ForegroundColor Cyan
    Start-NetworkLogcat
}

# Usage Instructions
Write-Host ""
Write-Host "📖 USAGE INSTRUCTIONS:" -ForegroundColor White
Write-Host "• Test-Backend                    # Test if Spring Boot is running"
Write-Host "• Start-AppLogcat                 # Show only your app logs"
Write-Host "• Start-ErrorLogcat               # Show only errors"
Write-Host "• Start-NetworkLogcat             # Show API calls"
Write-Host "• Start-UILogcat                  # Show UI component logs"
Write-Host "• Install-FreshApp                # Install and clear data"
Write-Host "• Test-APIEndpoint '/api/v1/...'  # Test specific API"
Write-Host "• Start-FullDebugSession          # Complete debugging setup"
Write-Host ""
Write-Host "🎯 RECOMMENDED: Run 'Start-FullDebugSession' first!" -ForegroundColor Green