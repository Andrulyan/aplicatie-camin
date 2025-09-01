# Test script for AI Assignment endpoints
# Temporary smoke tests to verify functionality

Write-Host "=== AI Assignment Endpoint Tests ==="

$baseUrl = "http://localhost:8080/api/v1"

# 1. Test health/status endpoint first
Write-Host "1. Testing server status..."
try {
    Invoke-RestMethod -Uri "$baseUrl/health" -Method GET -TimeoutSec 5
    Write-Host "✓ Server is responsive"
} catch {
    Write-Host "✗ Server not available. Start with: mvn spring-boot:run"
    exit 1
}

# 2. Test login (need valid credentials)
Write-Host "2. Testing login..."
$loginBody = @{
    email = "iulian.din@stud.acs.upb.ro"
    password = "Admin1234!"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.accessToken
    Write-Host "✓ Login successful"
} catch {
    Write-Host "✗ Login failed. Check admin credentials in database."
    exit 1
}

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# 3. Test create AI batch
Write-Host "3. Testing AI batch creation..."
$batchBody = @{
    dormId = 1
    gender = "M"
    algorithm = "BASELINE"
} | ConvertTo-Json

try {
    $batchResponse = Invoke-RestMethod -Uri "$baseUrl/ai/batches" -Method POST -Body $batchBody -Headers $headers
    $batchId = $batchResponse.id
    Write-Host "✓ AI batch created with ID: $batchId"
} catch {
    Write-Host "✗ AI batch creation failed: $($_.Exception.Message)"
    exit 1
}

# 4. Test get batch details
Write-Host "4. Testing get batch details..."
try {
    $batch = Invoke-RestMethod -Uri "$baseUrl/ai/batches/$batchId" -Method GET -Headers $headers
    Write-Host "✓ Batch details retrieved: Status = $($batch.status), Proposals = $($batch.totalProposals)"
} catch {
    Write-Host "✗ Get batch details failed: $($_.Exception.Message)"
}

# 5. Test get batch proposals
Write-Host "5. Testing get batch proposals..."
try {
    $proposals = Invoke-RestMethod -Uri "$baseUrl/ai/batches/$batchId/proposals" -Method GET -Headers $headers
    Write-Host "✓ Retrieved $($proposals.totalElements) proposals"
} catch {
    Write-Host "✗ Get proposals failed: $($_.Exception.Message)"
}

Write-Host "=== Tests completed ==="
