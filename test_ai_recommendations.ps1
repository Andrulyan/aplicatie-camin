# Test AI Recommendations endpoints
# Run with: .\test_ai_recommendations.ps1

$baseUrl = "http://localhost:8080/api/v1"
$testUser = "admin@stud.acs.upb.ro"
$testPassword = "Admin1234!"

Write-Host "=== Testing AI Recommendations Endpoints ===" -ForegroundColor Green

# 1. Login to get token
Write-Host "`n1. Logging in..." -ForegroundColor Yellow
$loginResponse = curl -s -X POST "$baseUrl/auth/login" `
    -H "Content-Type: application/json" `
    -d "{\"email\":\"$testUser\",\"password\":\"$testPassword\"}" | ConvertFrom-Json

if ($loginResponse.accessToken) {
    $token = $loginResponse.accessToken
    Write-Host "✓ Login successful" -ForegroundColor Green
} else {
    Write-Host "✗ Login failed" -ForegroundColor Red
    exit
}

# 2. Get first student ID
Write-Host "`n2. Getting student ID..." -ForegroundColor Yellow
$usersResponse = curl -s -X GET "$baseUrl/admin/users?role=STUDENT&page=0&size=1" `
    -H "Authorization: Bearer $token" | ConvertFrom-Json

if ($usersResponse.content -and $usersResponse.content.Count -gt 0) {
    $studentId = $usersResponse.content[0].id
    Write-Host "✓ Found student ID: $studentId" -ForegroundColor Green
} else {
    Write-Host "✗ No students found" -ForegroundColor Red
    exit
}

# 3. Test Events Recommendations
Write-Host "`n3. Testing Events Recommendations..." -ForegroundColor Yellow
$eventsRecommendations = curl -s -X GET "$baseUrl/ai/recommendations/events?studentId=$studentId&limit=5" `
    -H "Authorization: Bearer $token" | ConvertFrom-Json

if ($eventsRecommendations -and $eventsRecommendations.Count -ge 0) {
    Write-Host "✓ Events recommendations: $($eventsRecommendations.Count) results" -ForegroundColor Green
    foreach ($rec in $eventsRecommendations) {
        Write-Host "  - $($rec.title) (Score: $($rec.score))" -ForegroundColor Cyan
    }
} else {
    Write-Host "✗ Events recommendations failed" -ForegroundColor Red
}

# 4. Test Threads Recommendations
Write-Host "`n4. Testing Threads Recommendations..." -ForegroundColor Yellow
$threadsRecommendations = curl -s -X GET "$baseUrl/ai/recommendations/threads?studentId=$studentId&limit=5" `
    -H "Authorization: Bearer $token" | ConvertFrom-Json

if ($threadsRecommendations -and $threadsRecommendations.Count -ge 0) {
    Write-Host "✓ Threads recommendations: $($threadsRecommendations.Count) results" -ForegroundColor Green
    foreach ($rec in $threadsRecommendations) {
        Write-Host "  - $($rec.title) (Score: $($rec.score))" -ForegroundColor Cyan
    }
} else {
    Write-Host "✗ Threads recommendations failed" -ForegroundColor Red
}

# 5. Test Roommates Recommendations
Write-Host "`n5. Testing Roommates Recommendations..." -ForegroundColor Yellow
$roommatesRecommendations = curl -s -X GET "$baseUrl/ai/recommendations/roommates?studentId=$studentId&limit=5" `
    -H "Authorization: Bearer $token" | ConvertFrom-Json

if ($roommatesRecommendations -and $roommatesRecommendations.Count -ge 0) {
    Write-Host "✓ Roommates recommendations: $($roommatesRecommendations.Count) results" -ForegroundColor Green
    foreach ($rec in $roommatesRecommendations) {
        Write-Host "  - $($rec.title) (Score: $($rec.score))" -ForegroundColor Cyan
    }
} else {
    Write-Host "✗ Roommates recommendations failed" -ForegroundColor Red
}

Write-Host "`n=== AI Recommendations Test Complete ===" -ForegroundColor Green
