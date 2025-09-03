# Performance Measurement Script for P13 - Observability
# Measures p50/p95 latency on 5 critical routes

param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$Iterations = 100,
    [string]$AdminEmail = "iulian.din@stud.acs.upb.ro",
    [string]$AdminPassword = "Admin1234!",
    [int]$StudentId = 1
)

Write-Host "Performance Measurement - P13 Observability" -ForegroundColor Green
Write-Host "Base URL: $BaseUrl" -ForegroundColor Yellow
Write-Host "Iterations: $Iterations" -ForegroundColor Yellow
Write-Host ""

# Function to calculate percentiles
function Calculate-Percentiles {
    param([array]$Times)
    
    $sorted = $Times | Sort-Object
    $count = $sorted.Count
    
    $p50Index = [Math]::Floor($count * 0.5)
    $p95Index = [Math]::Floor($count * 0.95)
    
    return @{
        P50 = $sorted[$p50Index]
        P95 = $sorted[$p95Index]
        Min = $sorted[0]
        Max = $sorted[-1]
        Avg = ($Times | Measure-Object -Average).Average
    }
}

# Function to measure endpoint performance
function Measure-Endpoint {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [hashtable]$Headers = @{},
        [string]$Body = $null,
        [int]$Count = $Iterations
    )
    
    Write-Host "Measuring $Name..." -ForegroundColor Cyan
    $times = @()
    $successCount = 0
    
    for ($i = 1; $i -le $Count; $i++) {
        try {
            $sw = [System.Diagnostics.Stopwatch]::StartNew()
            
            $requestParams = @{
                Uri = $Url
                Method = $Method
                Headers = $Headers
                UseBasicParsing = $true
            }
            
            if ($Body) {
                $requestParams.Body = $Body
                $requestParams.ContentType = "application/json"
            }
            
            $response = Invoke-WebRequest @requestParams
            $sw.Stop()
            
            if ($response.StatusCode -ge 200 -and $response.StatusCode -lt 400) {
                $times += $sw.ElapsedMilliseconds
                $successCount++
            }
            
            # Small delay to avoid overwhelming the server
            Start-Sleep -Milliseconds 10
            
        } catch {
            Write-Warning "Request $i failed: $($_.Exception.Message)"
        }
    }
    
    if ($times.Count -gt 0) {
        $stats = Calculate-Percentiles -Times $times
        
        Write-Host "Results for $Name" -ForegroundColor Green
        Write-Host "  Success Rate: $successCount/$Count ($([Math]::Round(($successCount / $Count) * 100, 2))%)"
        Write-Host "  P50: $($stats.P50)ms"
        Write-Host "  P95: $($stats.P95)ms"
        Write-Host "  Avg: $([Math]::Round($stats.Avg, 2))ms"
        Write-Host "  Min: $($stats.Min)ms"
        Write-Host "  Max: $($stats.Max)ms"
        Write-Host ""
        
        return $stats
    } else {
        Write-Error "No successful requests for $Name"
        return $null
    }
}

# Get admin token for authenticated requests
Write-Host "Authenticating admin user..." -ForegroundColor Yellow
try {
    $loginBody = @{
        email = $AdminEmail
        password = $AdminPassword
    } | ConvertTo-Json

    $loginResponse = Invoke-WebRequest -Uri "$BaseUrl/api/v1/auth/login" -Method POST -Body $loginBody -ContentType "application/json" -UseBasicParsing
    $loginData = $loginResponse.Content | ConvertFrom-Json
    $adminToken = $loginData.accessToken
    $adminHeaders = @{ Authorization = "Bearer $adminToken" }
    
    Write-Host "Admin authentication successful" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Error "Failed to authenticate admin: $($_.Exception.Message)"
    exit 1
}

# 1. POST /api/v1/auth/login - Authentication bottleneck
$loginStats = Measure-Endpoint -Name "Login Authentication" -Method "POST" -Url "$BaseUrl/api/v1/auth/login" -Body $loginBody -Count $Iterations

# 2. GET /api/v1/admin/dashboard - Heavy aggregation with cache
# First clear cache by making a request, then measure cold performance
Write-Host "Measuring dashboard performance (cold cache)..." -ForegroundColor Cyan
$dashboardStatsFirst = Measure-Endpoint -Name "Admin Dashboard (Cold)" -Method "GET" -Url "$BaseUrl/api/v1/admin/dashboard" -Headers $adminHeaders -Count 5

# Warm up cache
Write-Host "Warming up cache..." -ForegroundColor Yellow
try {
    Invoke-WebRequest -Uri "$BaseUrl/api/v1/admin/dashboard" -Method GET -Headers $adminHeaders -UseBasicParsing | Out-Null
    Start-Sleep -Seconds 1
} catch {}

# Measure cached performance
$dashboardStatsCached = Measure-Endpoint -Name "Admin Dashboard (Cached)" -Method "GET" -Url "$BaseUrl/api/v1/admin/dashboard" -Headers $adminHeaders -Count ($Iterations / 2)

# 3. GET /api/v1/students/{id}/current-room - Core student data lookup
$currentRoomStats = Measure-Endpoint -Name "Student Current Room" -Method "GET" -Url "$BaseUrl/api/v1/students/$StudentId/current-room" -Headers $adminHeaders -Count $Iterations

# 4. POST /api/v1/tickets - User-facing ticket creation
$ticketBody = @{
    category = "MAINTENANCE"
    title = "Performance Test Ticket"
    description = "This is a test ticket for performance measurement"
} | ConvertTo-Json

$ticketStats = Measure-Endpoint -Name "Ticket Creation" -Method "POST" -Url "$BaseUrl/api/v1/tickets" -Headers $adminHeaders -Body $ticketBody -Count ($Iterations / 2)

# 5. GET /api/v1/ai/recommendations/events - AI computation intensive
$recommendationsStats = Measure-Endpoint -Name "AI Recommendations" -Method "GET" -Url "$BaseUrl/api/v1/ai/recommendations/events?studentId=$StudentId&limit=10" -Headers $adminHeaders -Count ($Iterations / 2)

# Performance Summary Report
Write-Host "===============================================" -ForegroundColor Magenta
Write-Host "PERFORMANCE SUMMARY REPORT - P13 Observability" -ForegroundColor Magenta
Write-Host "===============================================" -ForegroundColor Magenta

# Define performance targets from A13.json
$targets = @{
    "Login" = @{ P50Target = 200; P95Target = 500 }
    "Dashboard_Cold" = @{ P50Target = 300; P95Target = 800 }
    "Dashboard_Cached" = @{ P50Target = 50; P95Target = 800 }
    "Current_Room" = @{ P50Target = 150; P95Target = 400 }
    "Tickets" = @{ P50Target = 250; P95Target = 600 }
    "AI_Recommendations" = @{ P50Target = 500; P95Target = 1200 }
}

function Check-Performance {
    param($Stats, $Target, $Name)
    
    if (-not $Stats) { return }
    
    $p50Status = if ($Stats.P50 -le $Target.P50Target) { "PASS" } else { "FAIL" }
    $p95Status = if ($Stats.P95 -le $Target.P95Target) { "PASS" } else { "FAIL" }
    
    Write-Host "$Name Performance:" -ForegroundColor White
    Write-Host "  P50: $($Stats.P50)ms (target: $($Target.P50Target)ms) - $p50Status" -ForegroundColor $(if ($p50Status -eq "PASS") { "Green" } else { "Red" })
    Write-Host "  P95: $($Stats.P95)ms (target: $($Target.P95Target)ms) - $p95Status" -ForegroundColor $(if ($p95Status -eq "PASS") { "Green" } else { "Red" })
    Write-Host ""
}

Check-Performance -Stats $loginStats -Target $targets.Login -Name "1. Login Authentication"
Check-Performance -Stats $dashboardStatsFirst -Target $targets.Dashboard_Cold -Name "2. Admin Dashboard (Cold)"
Check-Performance -Stats $dashboardStatsCached -Target $targets.Dashboard_Cached -Name "3. Admin Dashboard (Cached)"
Check-Performance -Stats $currentRoomStats -Target $targets.Current_Room -Name "4. Student Current Room"
Check-Performance -Stats $ticketStats -Target $targets.Tickets -Name "5. Ticket Creation"
Check-Performance -Stats $recommendationsStats -Target $targets.AI_Recommendations -Name "6. AI Recommendations"

Write-Host "Performance measurement completed!" -ForegroundColor Green
Write-Host "Check the following actuator endpoints for additional metrics:" -ForegroundColor Yellow
Write-Host "- Health: $BaseUrl/actuator/health" -ForegroundColor Cyan
Write-Host "- Metrics: $BaseUrl/actuator/metrics" -ForegroundColor Cyan
Write-Host "- Cache Stats: $BaseUrl/actuator/caches" -ForegroundColor Cyan
Write-Host "- Prometheus: $BaseUrl/actuator/prometheus" -ForegroundColor Cyan
