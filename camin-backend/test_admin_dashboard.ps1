# Admin Dashboard Smoke Tests
# These tests validate the /api/v1/admin/dashboard endpoint

$BASE_URL = "http://localhost:8080/api/v1"

Write-Host "Testing Admin Dashboard Endpoint..." -ForegroundColor Green

# Test 1: Login as admin and get token
Write-Host "`n1. Login as admin..." -ForegroundColor Yellow
$loginResponse = Invoke-RestMethod -Uri "$BASE_URL/auth/login" -Method POST -ContentType "application/json" -Body '{"email":"admin@camin.ro","password":"Admin123!"}'

if ($loginResponse.accessToken) {
    Write-Host "✓ Admin login successful" -ForegroundColor Green
    $token = $loginResponse.accessToken
} else {
    Write-Host "✗ Admin login failed" -ForegroundColor Red
    exit 1
}

# Test 2: Access dashboard with admin token
Write-Host "`n2. Access dashboard with admin token..." -ForegroundColor Yellow
try {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    $dashboard = Invoke-RestMethod -Uri "$BASE_URL/admin/dashboard" -Method GET -Headers $headers
    
    Write-Host "✓ Dashboard accessible with admin token" -ForegroundColor Green
    Write-Host "  Students Total: $($dashboard.students.total)" -ForegroundColor Cyan
    Write-Host "  Rooms Total: $($dashboard.rooms.total)" -ForegroundColor Cyan
    Write-Host "  Occupancy: $($dashboard.rooms.occupancyPct)%" -ForegroundColor Cyan
    Write-Host "  Submitted Requests: $($dashboard.requests.submitted)" -ForegroundColor Cyan
    Write-Host "  Open Tickets: $($dashboard.tickets.open)" -ForegroundColor Cyan
    Write-Host "  Overdue Payments: $($dashboard.payments.overdueCount)" -ForegroundColor Cyan
    Write-Host "  Upcoming Events (7d): $($dashboard.events.upcoming7d)" -ForegroundColor Cyan
    Write-Host "  Pending AI Batches: $($dashboard.ai.pendingBatches)" -ForegroundColor Cyan
    
} catch {
    Write-Host "✗ Dashboard access failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 3: Try to access dashboard without token (should fail)
Write-Host "`n3. Try to access dashboard without token (should fail)..." -ForegroundColor Yellow
try {
    $unauthorized = Invoke-RestMethod -Uri "$BASE_URL/admin/dashboard" -Method GET -ErrorAction Stop
    Write-Host "✗ Dashboard should not be accessible without token" -ForegroundColor Red
    exit 1
} catch {
    if ($_.Exception.Response.StatusCode -eq "Unauthorized") {
        Write-Host "✓ Dashboard properly protected - returns 401 Unauthorized" -ForegroundColor Green
    } else {
        Write-Host "✗ Unexpected error: $($_.Exception.Message)" -ForegroundColor Red
        exit 1
    }
}

# Test 4: Login as student and try to access dashboard (should fail)
Write-Host "`n4. Login as student and try to access dashboard (should fail)..." -ForegroundColor Yellow
try {
    $studentLogin = Invoke-RestMethod -Uri "$BASE_URL/auth/login" -Method POST -ContentType "application/json" -Body '{"email":"student@test.com","password":"Student123!"}'
    
    if ($studentLogin.accessToken) {
        $studentHeaders = @{
            "Authorization" = "Bearer $($studentLogin.accessToken)"
            "Content-Type" = "application/json"
        }
        
        try {
            $forbidden = Invoke-RestMethod -Uri "$BASE_URL/admin/dashboard" -Method GET -Headers $studentHeaders -ErrorAction Stop
            Write-Host "✗ Dashboard should not be accessible to students" -ForegroundColor Red
            exit 1
        } catch {
            if ($_.Exception.Response.StatusCode -eq "Forbidden") {
                Write-Host "✓ Dashboard properly protected - returns 403 Forbidden for student" -ForegroundColor Green
            } else {
                Write-Host "✗ Unexpected error: $($_.Exception.Message)" -ForegroundColor Red
                exit 1
            }
        }
    } else {
        Write-Host "⚠ Student account not found, skipping student access test" -ForegroundColor Yellow
    }
} catch {
    Write-Host "⚠ Student login failed, skipping student access test" -ForegroundColor Yellow
}

# Test 5: Test caching (make two requests and check response time)
Write-Host "`n5. Test caching (make two requests)..." -ForegroundColor Yellow
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# First request
$start1 = Get-Date
$dashboard1 = Invoke-RestMethod -Uri "$BASE_URL/admin/dashboard" -Method GET -Headers $headers
$time1 = (Get-Date) - $start1

# Second request (should be cached)
$start2 = Get-Date
$dashboard2 = Invoke-RestMethod -Uri "$BASE_URL/admin/dashboard" -Method GET -Headers $headers
$time2 = (Get-Date) - $start2

Write-Host "✓ First request: $($time1.TotalMilliseconds)ms" -ForegroundColor Green
Write-Host "✓ Second request: $($time2.TotalMilliseconds)ms" -ForegroundColor Green

if ($time2.TotalMilliseconds -lt $time1.TotalMilliseconds) {
    Write-Host "✓ Caching appears to be working (second request faster)" -ForegroundColor Green
} else {
    Write-Host "⚠ Caching may not be working optimally" -ForegroundColor Yellow
}

Write-Host "`n🎉 All dashboard tests passed!" -ForegroundColor Green
Write-Host "Admin Dashboard endpoint is working correctly." -ForegroundColor Green
