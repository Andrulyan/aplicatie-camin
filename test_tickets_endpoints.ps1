# Test Tickets System Endpoints
# PowerShell script to test the ticket system implementation

$BASE_URL = "http://localhost:8080/api/v1"
$ADMIN_TOKEN = ""
$STUDENT_TOKEN = ""

Write-Host "=== TESTING TICKETS SYSTEM ===" -ForegroundColor Cyan

# Function to make HTTP requests
function Invoke-ApiRequest {
    param(
        [string]$Method,
        [string]$Uri,
        [hashtable]$Headers = @{},
        [string]$Body = $null,
        [string]$ContentType = "application/json"
    )
    
    try {
        $response = if ($Body) {
            Invoke-RestMethod -Method $Method -Uri $Uri -Headers $Headers -Body $Body -ContentType $ContentType
        } else {
            Invoke-RestMethod -Method $Method -Uri $Uri -Headers $Headers
        }
        return @{ Success = $true; Data = $response; StatusCode = 200 }
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        $errorMessage = $_.Exception.Message
        return @{ Success = $false; Error = $errorMessage; StatusCode = $statusCode }
    }
}

# Test 1: Login as admin to get token
Write-Host "`n1. Admin Login..." -ForegroundColor Yellow
$loginBody = @{
    email = "admin@acs.upb.ro"
    password = "admin123"
} | ConvertTo-Json

$adminLoginResult = Invoke-ApiRequest -Method "POST" -Uri "$BASE_URL/auth/login" -Body $loginBody

if ($adminLoginResult.Success) {
    $ADMIN_TOKEN = $adminLoginResult.Data.accessToken
    Write-Host "   ✓ Admin login successful" -ForegroundColor Green
} else {
    Write-Host "   ✗ Admin login failed: $($adminLoginResult.Error)" -ForegroundColor Red
}

# Test 2: Login as student to get token
Write-Host "`n2. Student Login..." -ForegroundColor Yellow
$studentLoginBody = @{
    email = "student1@stud.acs.upb.ro"
    password = "password123"
} | ConvertTo-Json

$studentLoginResult = Invoke-ApiRequest -Method "POST" -Uri "$BASE_URL/auth/login" -Body $studentLoginBody

if ($studentLoginResult.Success) {
    $STUDENT_TOKEN = $studentLoginResult.Data.accessToken
    Write-Host "   ✓ Student login successful" -ForegroundColor Green
} else {
    Write-Host "   ✗ Student login failed: $($studentLoginResult.Error)" -ForegroundColor Red
}

if (-not $STUDENT_TOKEN -or -not $ADMIN_TOKEN) {
    Write-Host "Cannot proceed without tokens. Please check login credentials." -ForegroundColor Red
    exit 1
}

$studentHeaders = @{ "Authorization" = "Bearer $STUDENT_TOKEN" }
$adminHeaders = @{ "Authorization" = "Bearer $ADMIN_TOKEN" }

# Test 3: Student creates a ticket
Write-Host "`n3. Student creates ticket..." -ForegroundColor Yellow
$createTicketBody = @{
    title = "Test ticket from PowerShell"
    description = "This is a test ticket created via PowerShell script to verify the API endpoints work correctly."
    category = "MAINTENANCE"
} | ConvertTo-Json

$createResult = Invoke-ApiRequest -Method "POST" -Uri "$BASE_URL/tickets" -Headers $studentHeaders -Body $createTicketBody

if ($createResult.Success) {
    $TICKET_ID = $createResult.Data.id
    Write-Host "   ✓ Ticket created successfully with ID: $TICKET_ID" -ForegroundColor Green
} else {
    Write-Host "   ✗ Failed to create ticket: $($createResult.Error)" -ForegroundColor Red
}

# Test 4: Student gets their own tickets
Write-Host "`n4. Student gets own tickets..." -ForegroundColor Yellow
$myTicketsResult = Invoke-ApiRequest -Method "GET" -Uri "$BASE_URL/tickets/mine?page=0`&size=10" -Headers $studentHeaders

if ($myTicketsResult.Success) {
    $ticketCount = $myTicketsResult.Data.content.Count
    Write-Host "   ✓ Retrieved $ticketCount tickets for student" -ForegroundColor Green
} else {
    Write-Host "   ✗ Failed to get student tickets: $($myTicketsResult.Error)" -ForegroundColor Red
}

# Test 5: Student adds comment to ticket
if ($TICKET_ID) {
    Write-Host "`n5. Student adds comment to ticket..." -ForegroundColor Yellow
    $commentBody = @{
        message = "This is a test comment added via PowerShell script."
    } | ConvertTo-Json

    $commentResult = Invoke-ApiRequest -Method "POST" -Uri "$BASE_URL/tickets/$TICKET_ID/comments" -Headers $studentHeaders -Body $commentBody

    if ($commentResult.Success) {
        Write-Host "   ✓ Comment added successfully" -ForegroundColor Green
    } else {
        Write-Host "   ✗ Failed to add comment: $($commentResult.Error)" -ForegroundColor Red
    }
}

# Test 6: Admin gets all tickets
Write-Host "`n6. Admin gets all tickets..." -ForegroundColor Yellow
$allTicketsResult = Invoke-ApiRequest -Method "GET" -Uri "$BASE_URL/admin/tickets?page=0`&size=10" -Headers $adminHeaders

if ($allTicketsResult.Success) {
    $allTicketCount = $allTicketsResult.Data.content.Count
    Write-Host "   ✓ Admin retrieved $allTicketCount tickets" -ForegroundColor Green
} else {
    Write-Host "   ✗ Failed to get all tickets: $($allTicketsResult.Error)" -ForegroundColor Red
}

# Test 7: Admin updates ticket status
if ($TICKET_ID) {
    Write-Host "`n7. Admin updates ticket status..." -ForegroundColor Yellow
    $statusUpdateBody = @{
        status = "IN_PROGRESS"
    } | ConvertTo-Json

    $statusResult = Invoke-ApiRequest -Method "PUT" -Uri "$BASE_URL/admin/tickets/$TICKET_ID/status" -Headers $adminHeaders -Body $statusUpdateBody

    if ($statusResult.Success) {
        Write-Host "   ✓ Ticket status updated to IN_PROGRESS" -ForegroundColor Green
    } else {
        Write-Host "   ✗ Failed to update ticket status: $($statusResult.Error)" -ForegroundColor Red
    }
}

# Test 8: Admin adds comment
if ($TICKET_ID) {
    Write-Host "`n8. Admin adds comment to ticket..." -ForegroundColor Yellow
    $adminCommentBody = @{
        message = "Admin comment: We have received your ticket and are working on it."
    } | ConvertTo-Json

    $adminCommentResult = Invoke-ApiRequest -Method "POST" -Uri "$BASE_URL/admin/tickets/$TICKET_ID/comments" -Headers $adminHeaders -Body $adminCommentBody

    if ($adminCommentResult.Success) {
        Write-Host "   ✓ Admin comment added successfully" -ForegroundColor Green
    } else {
        Write-Host "   ✗ Failed to add admin comment: $($adminCommentResult.Error)" -ForegroundColor Red
    }
}

# Test 9: Admin exports tickets to CSV
Write-Host "`n9. Admin exports tickets to CSV..." -ForegroundColor Yellow
$exportResult = Invoke-ApiRequest -Method "GET" -Uri "$BASE_URL/admin/tickets/export" -Headers $adminHeaders

if ($exportResult.Success) {
    Write-Host "   ✓ CSV export successful" -ForegroundColor Green
    # Optionally save to file
    $exportResult.Data | Out-File -FilePath "tickets_export_test.csv" -Encoding UTF8
    Write-Host "   ✓ CSV saved to tickets_export_test.csv" -ForegroundColor Green
} else {
    Write-Host "   ✗ Failed to export CSV: $($exportResult.Error)" -ForegroundColor Red
}

# Test 10: Get specific ticket with details
if ($TICKET_ID) {
    Write-Host "`n10. Get ticket details..." -ForegroundColor Yellow
    $ticketDetailsResult = Invoke-ApiRequest -Method "GET" -Uri "$BASE_URL/tickets/$TICKET_ID" -Headers $studentHeaders

    if ($ticketDetailsResult.Success) {
        $commentsCount = $ticketDetailsResult.Data.comments.Count
        Write-Host "   ✓ Ticket details retrieved with $commentsCount comments" -ForegroundColor Green
    } else {
        Write-Host "   ✗ Failed to get ticket details: $($ticketDetailsResult.Error)" -ForegroundColor Red
    }
}

Write-Host "`n=== TICKETS SYSTEM TEST COMPLETED ===" -ForegroundColor Cyan
Write-Host "Review the results above to verify all endpoints work correctly." -ForegroundColor White
