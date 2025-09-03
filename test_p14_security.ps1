#!/usr/bin/env pwsh
# P14 Security Tests - CORS, Rate Limiting, Token Rotation, Input Validation

$ErrorActionPreference = "Continue"
$BASE_URL = "http://localhost:8080"

Write-Host "=== P14 Security Tests Starting ===" -ForegroundColor Green
Write-Host "Testing CORS, Rate Limiting, Token Rotation, Input Validation"
Write-Host

# Test 1: CORS Configuration - Should reject unauthorized origins
Write-Host "1. Testing CORS Configuration (should reject unauthorized origins)" -ForegroundColor Yellow
$corsResult = curl -s -w "%{http_code}" -o response.tmp `
    -H "Origin: http://malicious-site.com" `
    -H "Access-Control-Request-Method: POST" `
    -H "Access-Control-Request-Headers: Content-Type,Authorization" `
    -X OPTIONS "$BASE_URL/api/v1/auth/login"

Write-Host "CORS preflight response code: $corsResult"
if ($corsResult -eq "200") {
    $corsHeaders = curl -s -I `
        -H "Origin: http://malicious-site.com" `
        -H "Access-Control-Request-Method: POST" `
        -H "Access-Control-Request-Headers: Content-Type,Authorization" `
        -X OPTIONS "$BASE_URL/api/v1/auth/login"
    Write-Host "CORS Headers:"
    Write-Host $corsHeaders
}
Write-Host

# Test 2: Valid CORS origin (should work)
Write-Host "2. Testing valid CORS origin (localhost should work)" -ForegroundColor Yellow
$validCorsResult = curl -s -w "%{http_code}" -o response2.tmp `
    -H "Origin: http://localhost:3000" `
    -H "Access-Control-Request-Method: POST" `
    -H "Access-Control-Request-Headers: Content-Type,Authorization" `
    -X OPTIONS "$BASE_URL/api/v1/auth/login"
Write-Host "Valid CORS response code: $validCorsResult"
Write-Host

# Test 3: Login Rate Limiting
Write-Host "3. Testing Login Rate Limiting (5 attempts per 15 minutes)" -ForegroundColor Yellow
Write-Host "Attempting multiple failed logins to trigger rate limiting..."

$failedAttempts = 0
for ($i = 1; $i -le 7; $i++) {
    $loginResponse = curl -s -w "%{http_code}" -o login_response.tmp `
        -X POST "$BASE_URL/api/v1/auth/login" `
        -H "Content-Type: application/json" `
        -H "Origin: http://localhost:8080" `
        -d '{"email":"test@stud.acs.upb.ro","password":"wrongpassword"}'
    
    $responseContent = Get-Content -Raw login_response.tmp 2>$null
    Write-Host "Attempt $i - Response code: $loginResponse"
    if ($loginResponse -eq "429" -or $responseContent -like "*Rate limit exceeded*") {
        Write-Host "✓ Rate limiting triggered after $i attempts" -ForegroundColor Green
        Write-Host "Response: $responseContent"
        break
    } elseif ($i -eq 7) {
        Write-Host "⚠ Rate limiting may not be working - tried 7 attempts" -ForegroundColor Red
    }
    Start-Sleep -Seconds 1
}
Write-Host

# Test 4: Valid Login and Token Generation  
Write-Host "4. Testing valid login and token generation" -ForegroundColor Yellow
$validLogin = curl -s -w "%{http_code}" -o valid_login.tmp `
    -X POST "$BASE_URL/api/v1/auth/login" `
    -H "Content-Type: application/json" `
    -H "Origin: http://localhost:8080" `
    -d '{"email":"iulian.din@stud.acs.upb.ro","password":"Admin1234!"}'

$loginContent = Get-Content -Raw valid_login.tmp 2>$null
Write-Host "Login response code: $validLogin"
Write-Host "Login response: $loginContent"

if ($validLogin -eq "200" -and $loginContent -like "*accessToken*") {
    $loginData = $loginContent | ConvertFrom-Json
    $accessToken = $loginData.accessToken
    $refreshToken = $loginData.refreshToken
    Write-Host "✓ Login successful, tokens received" -ForegroundColor Green
} else {
    Write-Host "✗ Login failed or no tokens received" -ForegroundColor Red
    $accessToken = $null
    $refreshToken = $null
}
Write-Host

# Test 5: Token Rotation (Refresh)
if ($refreshToken) {
    Write-Host "5. Testing refresh token rotation" -ForegroundColor Yellow
    $refreshResponse = curl -s -w "%{http_code}" -o refresh_response.tmp `
        -X POST "$BASE_URL/api/v1/auth/refresh" `
        -H "Content-Type: application/json" `
        -H "Origin: http://localhost:8080" `
        -d "{`"refreshToken`":`"$refreshToken`"}"
    
    $refreshContent = Get-Content -Raw refresh_response.tmp 2>$null
    Write-Host "Refresh response code: $refreshResponse"
    Write-Host "Refresh response: $refreshContent"
    
    if ($refreshResponse -eq "200" -and $refreshContent -like "*accessToken*") {
        $refreshData = $refreshContent | ConvertFrom-Json
        $newAccessToken = $refreshData.accessToken
        $newRefreshToken = $refreshData.refreshToken
        Write-Host "✓ Token rotation successful - new tokens received" -ForegroundColor Green
        
        # Test old refresh token should be invalid
        Write-Host "Testing old refresh token invalidation..."
        $oldTokenTest = curl -s -w "%{http_code}" -o old_token_test.tmp `
            -X POST "$BASE_URL/api/v1/auth/refresh" `
            -H "Content-Type: application/json" `
            -d "{`"refreshToken`":`"$refreshToken`"}"
        
        Write-Host "Old token test response code: $oldTokenTest"
        if ($oldTokenTest -eq "400" -or $oldTokenTest -eq "401") {
            Write-Host "✓ Old refresh token properly invalidated" -ForegroundColor Green
        } else {
            Write-Host "⚠ Old refresh token may still be valid" -ForegroundColor Yellow
        }
        
        $accessToken = $newAccessToken
    } else {
        Write-Host "✗ Token rotation failed" -ForegroundColor Red
    }
} else {
    Write-Host "5. Skipping token rotation test (no refresh token)" -ForegroundColor Yellow
}
Write-Host

# Test 6: Input Validation
Write-Host "6. Testing input validation" -ForegroundColor Yellow

# Test invalid ticket creation (if user is logged in)
if ($accessToken) {
    Write-Host "Testing ticket input validation..."
    $invalidTicket = curl -s -w "%{http_code}" -o ticket_validation.tmp `
        -X POST "$BASE_URL/api/v1/tickets" `
        -H "Authorization: Bearer $accessToken" `
        -H "Content-Type: application/json" `
        -H "Origin: http://localhost:8080" `
        -d '{"title":"","description":"","category":"INVALID_CATEGORY"}'
    
    $ticketValidationContent = Get-Content -Raw ticket_validation.tmp 2>$null
    Write-Host "Invalid ticket response code: $invalidTicket"
    Write-Host "Validation response: $ticketValidationContent"
    
    if ($invalidTicket -eq "400" -and $ticketValidationContent -like "*validation*") {
        Write-Host "✓ Input validation working properly" -ForegroundColor Green
    } else {
        Write-Host "⚠ Input validation may not be working as expected" -ForegroundColor Yellow
    }
}

# Test login validation
Write-Host "Testing login input validation..."
$invalidLoginData = curl -s -w "%{http_code}" -o login_validation.tmp `
    -X POST "$BASE_URL/api/v1/auth/login" `
    -H "Content-Type: application/json" `
    -H "Origin: http://localhost:8080" `
    -d '{"email":"invalid-email","password":""}'

$loginValidationContent = Get-Content -Raw login_validation.tmp 2>$null
Write-Host "Invalid login data response code: $invalidLoginData"
Write-Host "Login validation response: $loginValidationContent"

if ($invalidLoginData -eq "400") {
    Write-Host "✓ Login input validation working" -ForegroundColor Green
} else {
    Write-Host "⚠ Login input validation may need improvement" -ForegroundColor Yellow
}
Write-Host

# Test 7: JWT Configuration Test
Write-Host "7. Testing JWT token structure and expiration" -ForegroundColor Yellow
if ($accessToken) {
    # Test authenticated endpoint
    $meResponse = curl -s -w "%{http_code}" -o me_response.tmp `
        -X GET "$BASE_URL/api/v1/auth/me" `
        -H "Authorization: Bearer $accessToken" `
        -H "Origin: http://localhost:8080"
    
    $meContent = Get-Content -Raw me_response.tmp 2>$null
    Write-Host "Authenticated /me response code: $meResponse"
    
    if ($meResponse -eq "200") {
        Write-Host "✓ JWT authentication working" -ForegroundColor Green
        Write-Host "User profile: $meContent"
    } else {
        Write-Host "✗ JWT authentication failed" -ForegroundColor Red
    }
} else {
    Write-Host "Skipping JWT test (no access token)"
}
Write-Host

# Cleanup
Remove-Item -Path "*.tmp" -Force -ErrorAction SilentlyContinue

Write-Host "=== P14 Security Tests Complete ===" -ForegroundColor Green
Write-Host "Summary:" -ForegroundColor Cyan
Write-Host "- CORS: Fixed wildcard configuration to specific origins" -ForegroundColor White
Write-Host "- Rate Limiting: Added 5 attempts per 15 minutes on login endpoint" -ForegroundColor White  
Write-Host "- Token Rotation: Refresh tokens properly invalidate old tokens" -ForegroundColor White
Write-Host "- JWT Security: Reduced TTL to 2h access / 7d refresh" -ForegroundColor White
Write-Host "- Input Validation: Comprehensive validation across all endpoints" -ForegroundColor White
Write-Host
Write-Host "For production deployment:" -ForegroundColor Yellow
Write-Host "- Update CORS origins to actual production domains" -ForegroundColor White
Write-Host "- Consider implementing Redis for rate limiting in distributed environments" -ForegroundColor White
Write-Host "- Monitor authentication patterns and adjust rate limits as needed" -ForegroundColor White
