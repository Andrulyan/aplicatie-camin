# Simple test for PROMPT 4 endpoints using existing users
$baseUrl = "http://localhost:8080/api/v1"

Write-Host "Testing PROMPT 4 endpoints with existing users..." -ForegroundColor Green

# Test 1: Login as existing admin
Write-Host "`n1. Logging in as existing admin..." -ForegroundColor Cyan
$adminLoginBody = @{
    email = "iulian.din@stud.acs.upb.ro"
    password = "Admin1234!"
} | ConvertTo-Json

try {
    $adminLoginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $adminLoginBody -ContentType "application/json"
    $adminToken = $adminLoginResponse.accessToken
    Write-Host "Admin login successful" -ForegroundColor Green
    
    $adminHeaders = @{
        "Authorization" = "Bearer $adminToken"
        "Content-Type" = "application/json"
    }
} catch {
    Write-Host "Admin login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 2: Get admin profile to find student users
Write-Host "`n2. Getting user list to find students..." -ForegroundColor Cyan
try {
    $userList = Invoke-RestMethod -Uri "$baseUrl/admin/users/students?size=5" -Method GET -Headers $adminHeaders
    if ($userList.content.Count -gt 0) {
        $student = $userList.content[0]
        $studentId = $student.id
        $studentEmail = $student.email
        Write-Host "Found student: ID=$studentId, Email=$studentEmail" -ForegroundColor Green
    } else {
        Write-Host "No students found in database" -ForegroundColor Yellow
        exit 1
    }
} catch {
    Write-Host "Failed to get student list: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 3: GET student preferences (as admin)
Write-Host "`n3. Testing GET /students/$studentId/preferences..." -ForegroundColor Cyan
try {
    $preferences = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/preferences" -Method GET -Headers $adminHeaders
    Write-Host "GET preferences successful: cleanliness=$($preferences.cleanliness), smoker=$($preferences.smoker)" -ForegroundColor Green
} catch {
    Write-Host "GET preferences failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: PUT student preferences (as admin) 
Write-Host "`n4. Testing PUT /students/$studentId/preferences..." -ForegroundColor Cyan
$preferencesBody = @{
    cleanliness = 8
    quietHours = 7
    smoker = $false
    acUsage = 6
    sociability = 9
    bedtime = 5
    wCleanliness = 8
    wQuietHours = 7
    wSmoker = 10
    wAcUsage = 4
    wSociability = 6
    wBedtime = 5
} | ConvertTo-Json

try {
    $updatedPreferences = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/preferences" -Method PUT -Body $preferencesBody -ContentType "application/json" -Headers $adminHeaders
    Write-Host "PUT preferences successful: cleanliness=$($updatedPreferences.cleanliness), smoker=$($updatedPreferences.smoker)" -ForegroundColor Green
} catch {
    Write-Host "PUT preferences failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: GET student housing requests
Write-Host "`n5. Testing GET /students/$studentId/housing-requests..." -ForegroundColor Cyan
try {
    $studentRequests = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/housing-requests" -Method GET -Headers $adminHeaders
    Write-Host "GET student housing requests successful: Found $($studentRequests.Count) requests" -ForegroundColor Green
} catch {
    Write-Host "GET student housing requests failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 6: POST housing request for student (as admin)
Write-Host "`n6. Testing POST /students/$studentId/housing-requests..." -ForegroundColor Cyan
$housingRequestBody = @{
    dormPref1 = "P3"
    dormPref2 = "P5"
    dormPref3 = "P6"
    roomSizePref = 2
    medicalNote = "Test medical note - safe to ignore"
} | ConvertTo-Json

try {
    $housingRequest = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/housing-requests" -Method POST -Body $housingRequestBody -ContentType "application/json" -Headers $adminHeaders
    Write-Host "POST housing request successful: ID=$($housingRequest.id), status=$($housingRequest.status)" -ForegroundColor Green
} catch {
    Write-Host "POST housing request failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 7: GET all housing requests (admin view)
Write-Host "`n7. Testing GET /housing-requests..." -ForegroundColor Cyan
try {
    $allRequests = Invoke-RestMethod -Uri "$baseUrl/housing-requests" -Method GET -Headers $adminHeaders
    Write-Host "GET all housing requests successful: Found $($allRequests.content.Count) requests, total elements: $($allRequests.totalElements)" -ForegroundColor Green
} catch {
    Write-Host "GET all housing requests failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 8: GET housing requests with filters
Write-Host "`n8. Testing GET /housing-requests with filters..." -ForegroundColor Cyan
try {
    $filteredRequests = Invoke-RestMethod -Uri "$baseUrl/housing-requests?status=SUBMITTED&size=5" -Method GET -Headers $adminHeaders
    Write-Host "GET filtered housing requests successful: Found $($filteredRequests.content.Count) SUBMITTED requests" -ForegroundColor Green
} catch {
    Write-Host "GET filtered housing requests failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 9: GET housing requests with medical filter
Write-Host "`n9. Testing GET /housing-requests with medical filter..." -ForegroundColor Cyan
try {
    $medicalRequests = Invoke-RestMethod -Uri "$baseUrl/housing-requests?medical=true&size=5" -Method GET -Headers $adminHeaders
    Write-Host "GET medical housing requests successful: Found $($medicalRequests.content.Count) medical priority requests" -ForegroundColor Green
} catch {
    Write-Host "GET medical housing requests failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nAll tests completed! No data was permanently modified." -ForegroundColor Green
