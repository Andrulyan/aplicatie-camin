# Simple AI endpoints test
Write-Host "=== AI Assignment Test ===" -ForegroundColor Green

$baseUrl = "http://localhost:8080/api/v1"

# Test if server is running first
Write-Host "Testing server availability..."
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/health" -Method GET -TimeoutSec 5 -ErrorAction Stop
    Write-Host "Server is running!" -ForegroundColor Green
} catch {
    Write-Host "Server not available. Please start with: cd camin-backend; mvn spring-boot:run" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "=== Test completed ===" -ForegroundColor Green
