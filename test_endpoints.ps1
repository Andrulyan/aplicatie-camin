# Test AI endpoints
Write-Host "=== Testing AI Endpoints ===" -ForegroundColor Green

$baseUrl = "http://localhost:8080/api/v1"

# Test basic connectivity
Write-Host "1. Testing server connectivity..."
try {
    # Try swagger endpoint first
    $response = Invoke-WebRequest -Uri "http://localhost:8080/swagger-ui/index.html" -Method GET -TimeoutSec 5 -UseBasicParsing
    Write-Host "✓ Server is running (Swagger UI accessible)" -ForegroundColor Green
} catch {
    Write-Host "✗ Server not available: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test login with your credentials
Write-Host "2. Testing login..."
$loginBody = @{
    email = "iulian.din@stud.acs.upb.ro"
    password = "Admin1234!"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.accessToken
    Write-Host "✓ Login successful, token obtained" -ForegroundColor Green
} catch {
    Write-Host "✗ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Response: $($_.Exception.Response)" -ForegroundColor Yellow
    exit 1
}

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# Test AI batch creation
Write-Host "3. Testing AI batch creation..."
$batchBody = @{
    dormId = 1
    gender = "M"
    algorithm = "BASELINE"
} | ConvertTo-Json

try {
    $batchResponse = Invoke-RestMethod -Uri "$baseUrl/ai/batches" -Method POST -Body $batchBody -Headers $headers
    Write-Host "✓ AI batch created successfully!" -ForegroundColor Green
    Write-Host "  Batch ID: $($batchResponse.id)" -ForegroundColor Cyan
    Write-Host "  Status: $($batchResponse.status)" -ForegroundColor Cyan
    Write-Host "  Total Requests: $($batchResponse.totalRequests)" -ForegroundColor Cyan
    Write-Host "  Total Proposals: $($batchResponse.totalProposals)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ AI batch creation failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response: $responseBody" -ForegroundColor Yellow
    }
}

Write-Host "=== Test completed ===" -ForegroundColor Green
