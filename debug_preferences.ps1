# Debug preferences validation
$baseUrl = "http://localhost:8080/api/v1"

# Login as admin
$adminLoginBody = @{
    email = "iulian.din@stud.acs.upb.ro"
    password = "Admin1234!"
} | ConvertTo-Json

$adminLoginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method POST -Body $adminLoginBody -ContentType "application/json"
$adminToken = $adminLoginResponse.accessToken

$adminHeaders = @{
    "Authorization" = "Bearer $adminToken"
    "Content-Type" = "application/json"
}

# Get student
$userList = Invoke-RestMethod -Uri "$baseUrl/admin/users/students?size=1" -Method GET -Headers $adminHeaders
$studentId = $userList.content[0].id

Write-Host "Testing preferences for student ID: $studentId" -ForegroundColor Cyan

# Try with minimal valid data
$preferencesBody = @{
    studentId = $studentId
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

Write-Host "Request body: $preferencesBody" -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/students/$studentId/preferences" -Method PUT -Body $preferencesBody -Headers $adminHeaders
    Write-Host "Success: $($response | ConvertTo-Json)" -ForegroundColor Green
} catch {
    $errorDetails = $_.Exception.Response.GetResponseStream()
    $reader = [System.IO.StreamReader]::new($errorDetails)
    $responseBody = $reader.ReadToEnd()
    Write-Host "Error details: $responseBody" -ForegroundColor Red
}
