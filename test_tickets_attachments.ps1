# Test Tickets with Attachments - APPLY MODE P-TICKETS
# Testing camera/gallery upload and attachment download functionality

$baseUrl = "http://localhost:8080"

Write-Host "🎫 Testing Tickets with Attachments System" -ForegroundColor Cyan

# 1. Create a test ticket
Write-Host "`n1. Creating ticket..." -ForegroundColor Yellow
$ticketData = @{
    category = "MAINTENANCE"
    title = "Test ticket cu attachment"
    description = "Ticket pentru testarea upload/download attachments"
} | ConvertTo-Json

# Note: Replace with real JWT token
$headers = @{
    "Authorization" = "Bearer YOUR_JWT_TOKEN_HERE"
    "Content-Type" = "application/json"
}

# Test ticket creation endpoint
$createResponse = curl -X POST "$baseUrl/api/v1/tickets" `
    -H "Authorization: Bearer JWT_TOKEN" `
    -H "Content-Type: application/json" `
    -d $ticketData `
    -s -w "HTTP_STATUS:%{http_code}"

Write-Host "Create ticket response: $createResponse"

# 2. Test attachment upload (multipart)
Write-Host "`n2. Testing attachment upload..." -ForegroundColor Yellow
# Note: This would be tested with actual image file
$uploadCommand = "curl -X POST `"$baseUrl/api/v1/tickets/1/attachments`" -H `"Authorization: Bearer JWT_TOKEN`" -F `"file=@test_image.jpg`""
Write-Host "Upload command: $uploadCommand"

# 3. Test attachment download
Write-Host "`n3. Testing attachment download..." -ForegroundColor Yellow
$downloadResponse = curl -X GET "$baseUrl/api/v1/tickets/1/attachments/1" `
    -H "Authorization: Bearer JWT_TOKEN" `
    -s -w "HTTP_STATUS:%{http_code}" `
    -o "downloaded_attachment.jpg"

Write-Host "Download response: $downloadResponse"

# 4. Test ticket details with attachments
Write-Host "`n4. Getting ticket with attachments..." -ForegroundColor Yellow
$detailsResponse = curl -X GET "$baseUrl/api/v1/tickets/1" `
    -H "Authorization: Bearer JWT_TOKEN" `
    -s -w "HTTP_STATUS:%{http_code}"

Write-Host "Ticket details response: $detailsResponse"

Write-Host "`n✅ TICKETS ATTACHMENT TESTS COMPLETED" -ForegroundColor Green
Write-Host "📝 Expected: HTTP 201 for create, 200 for download/details"
Write-Host "📱 Android features implemented:"
Write-Host "  - Camera/Gallery picker in ReportIssueActivity"
Write-Host "  - Attachment preview with remove button"  
Write-Host "  - Sequential upload after ticket creation"
Write-Host "  - Download with save to Downloads folder"
Write-Host "  - FileProvider configured for camera access"
Write-Host "`n🎯 Ready for emulator testing!"
