# Quick test for payment and export endpoints
Write-Host "Testing backend endpoints..." -ForegroundColor Green

# Test basic connectivity
Write-Host "`n1. Testing basic connectivity..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health" -Method GET -ErrorAction Stop
    Write-Host "✅ Backend is running" -ForegroundColor Green
} catch {
    Write-Host "❌ Backend not accessible: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test authentication first - get a token
Write-Host "`n2. Getting authentication token..." -ForegroundColor Yellow
$loginData = @{
    email = "alexandru.balan@stud.acs.upb.ro"
    password = "parola123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/login" -Method POST -ContentType "application/json" -Body $loginData -ErrorAction Stop
    $token = $loginResponse.accessToken
    Write-Host "✅ Authentication successful" -ForegroundColor Green
    $headers = @{ "Authorization" = "Bearer $token" }
} catch {
    Write-Host "❌ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test export CSV (should work)
Write-Host "`n3. Testing CSV export for payments..." -ForegroundColor Yellow
try {
    $exportResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/students/11/payments/export?format=csv" -Method GET -Headers $headers -ErrorAction Stop
    Write-Host "✅ CSV Export successful - Status: $($exportResponse.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "❌ CSV Export failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
}

# Test export PDF (might have issues)
Write-Host "`n4. Testing PDF export for payments..." -ForegroundColor Yellow
try {
    $exportResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/students/11/payments/export?format=pdf" -Method GET -Headers $headers -ErrorAction Stop
    Write-Host "✅ PDF Export successful - Status: $($exportResponse.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "❌ PDF Export failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
}

# Test get payments list first
Write-Host "`n5. Getting payments list..." -ForegroundColor Yellow
try {
    $paymentsResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/students/11/payments" -Method GET -Headers $headers -ErrorAction Stop
    $pendingPayments = $paymentsResponse | Where-Object { $_.status -eq "PENDING" }
    
    if ($pendingPayments.Count -gt 0) {
        $paymentId = $pendingPayments[0].id
        Write-Host "✅ Found pending payment ID: $paymentId" -ForegroundColor Green
        
        # Test payment processing
        Write-Host "`n6. Testing payment processing..." -ForegroundColor Yellow
        $paymentData = @{
            method = "Test Payment"
        } | ConvertTo-Json

        try {
            $payResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/students/11/payments/$paymentId/pay" -Method POST -ContentType "application/json" -Body $paymentData -Headers $headers -ErrorAction Stop
            Write-Host "✅ Payment processing successful" -ForegroundColor Green
        } catch {
            Write-Host "❌ Payment processing failed: $($_.Exception.Message)" -ForegroundColor Red
            Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        }
    } else {
        Write-Host "⚠️  No pending payments found for testing" -ForegroundColor Yellow
    }
} catch {
    Write-Host "❌ Failed to get payments: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n✅ Test completed" -ForegroundColor Green
