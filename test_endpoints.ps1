# Test script for PROMPT 4 endpoints
$baseUrl = "http://localhost:8080/api/v1"

Write-Host "Testing PROMPT 4 endpoints..." -ForegroundColor Green

# Wait for server to start
Write-Host "Waiting for server to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Test 1: Create admin user and login
Write-Host "`n1. Creating admin user..." -ForegroundColor Cyan
$registerBody = @{
    email = "admin@stud.acs.upb.ro"
    password = "Admin123!"
    fullName = "Test Admin"
    faculty = "ACS"
    field = "CTI"
    studyLevel = "L"
    year = 1
    fundingType = "BUDGET"
    gender = "M"
    exemption = "none"
    exemptionPct = 0
    role = "ADMIN"
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method POST -Body $registerBody -ContentType "application/json"
    Write-Host "Admin user created successfully" -ForegroundColor Green
} catch {
    Write-Host "Admin creation failed or already exists: $($_.Exception.Message)" -ForegroundColor Red
}

# Login as admin
Write-Host "`n2. Logging in as admin..." -ForegroundColor Cyan
$loginBody = @{
    email = "admin@stud.acs.upb.ro"
    password = "Admin123!"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
    $adminToken = $loginResponse.accessToken
    Write-Host "Admin login successful" -ForegroundColor Green
    
    $adminHeaders = @{
        "Authorization" = "Bearer $adminToken"
        "Content-Type" = "application/json"
    }
} catch {
    Write-Host "Admin login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Create student user
Write-Host "`n3. Creating student user..." -ForegroundColor Cyan
$studentRegisterBody = @{
    email = "student@stud.acs.upb.ro"
    password = "Student123!"
    fullName = "Test Student"
    faculty = "ACS"
    field = "IS"
    studyLevel = "L"
    year = 2
    fundingType = "TAXA"
    gender = "F"
    exemption = "none"
    exemptionPct = 0
} | ConvertTo-Json

try {
    $studentRegisterResponse = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method POST -Body $studentRegisterBody -ContentType "application/json" -Headers $adminHeaders
    Write-Host "Student user created successfully" -ForegroundColor Green
} catch {
    Write-Host "Student creation failed or already exists: $($_.Exception.Message)" -ForegroundColor Red
}

# Login as student
Write-Host "`n4. Logging in as student..." -ForegroundColor Cyan
$studentLoginBody = @{
    email = "student@stud.acs.upb.ro"
    password = "Student123!"
} | ConvertTo-Json

try {
    $studentLoginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $studentLoginBody -ContentType "application/json"
    $studentToken = $studentLoginResponse.accessToken
    Write-Host "Student login successful" -ForegroundColor Green
    
    $studentHeaders = @{
        "Authorization" = "Bearer $studentToken"
        "Content-Type" = "application/json"
    }
} catch {
    Write-Host "Student login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Get student ID
try {
    $studentProfile = Invoke-RestMethod -Uri "$baseUrl/auth/me" -Method GET -Headers $studentHeaders
    $studentId = $studentProfile.id
    Write-Host "Student ID: $studentId" -ForegroundColor Green
} catch {
    Write-Host "Failed to get student profile: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 5: GET preferences (should return defaults)
Write-Host "`n5. Testing GET /students/$studentId/preferences..." -ForegroundColor Cyan
try {
    $preferences = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/preferences" -Method GET -Headers $studentHeaders
    Write-Host "GET preferences successful: cleanliness=$($preferences.cleanliness), smoker=$($preferences.smoker)" -ForegroundColor Green
} catch {
    Write-Host "GET preferences failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 6: PUT preferences
Write-Host "`n6. Testing PUT /students/$studentId/preferences..." -ForegroundColor Cyan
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
    $updatedPreferences = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/preferences" -Method PUT -Body $preferencesBody -ContentType "application/json" -Headers $studentHeaders
    Write-Host "PUT preferences successful: cleanliness=$($updatedPreferences.cleanliness), smoker=$($updatedPreferences.smoker)" -ForegroundColor Green
} catch {
    Write-Host "PUT preferences failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 7: POST housing request
Write-Host "`n7. Testing POST /students/$studentId/housing-requests..." -ForegroundColor Cyan
$housingRequestBody = @{
    dormPref1 = "P3"
    dormPref2 = "P5"
    dormPref3 = "P6"
    roomSizePref = 2
    medicalNote = "Test medical note"
} | ConvertTo-Json

try {
    $housingRequest = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/housing-requests" -Method POST -Body $housingRequestBody -ContentType "application/json" -Headers $studentHeaders
    Write-Host "POST housing request successful: ID=$($housingRequest.id), status=$($housingRequest.status)" -ForegroundColor Green
} catch {
    Write-Host "POST housing request failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 8: GET student housing requests
Write-Host "`n8. Testing GET /students/$studentId/housing-requests..." -ForegroundColor Cyan
try {
    $studentRequests = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/housing-requests" -Method GET -Headers $studentHeaders
    Write-Host "GET student housing requests successful: Found $($studentRequests.Count) requests" -ForegroundColor Green
} catch {
    Write-Host "GET student housing requests failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 9: GET all housing requests (admin view)
Write-Host "`n9. Testing GET /housing-requests..." -ForegroundColor Cyan
try {
    $allRequests = Invoke-RestMethod -Uri "$baseUrl/housing-requests" -Method GET -Headers $adminHeaders
    Write-Host "GET all housing requests successful: Found $($allRequests.content.Count) requests, total elements: $($allRequests.totalElements)" -ForegroundColor Green
} catch {
    Write-Host "GET all housing requests failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 10: GET housing requests with filters
Write-Host "`n10. Testing GET /housing-requests with filters..." -ForegroundColor Cyan
try {
    $filteredRequests = Invoke-RestMethod -Uri "$baseUrl/housing-requests?status=SUBMITTED&gender=F" -Method GET -Headers $adminHeaders
    Write-Host "GET filtered housing requests successful: Found $($filteredRequests.content.Count) SUBMITTED requests from females" -ForegroundColor Green
} catch {
    Write-Host "GET filtered housing requests failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nAll tests completed!" -ForegroundColor Green
