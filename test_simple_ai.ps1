# Simple test for AI endpoints

$baseUrl = "http://localhost:8080/api/v1"
Write-Host "Testing AI endpoints..." -ForegroundColor Green

# Test login first
$loginResponse = curl -s -X POST "$baseUrl/auth/login" -H "Content-Type: application/json" -d '{\"email\":\"admin@stud.acs.upb.ro\",\"password\":\"Admin1234!\"}' 2>$null

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ API is reachable" -ForegroundColor Green
} else {
    Write-Host "✗ API not reachable - backend may not be running" -ForegroundColor Red
}

Write-Host "Note: Full testing requires backend to be running with data" -ForegroundColor Yellow
