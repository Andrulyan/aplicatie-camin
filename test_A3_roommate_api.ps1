# A3 Roommate Recommendations API Test
# Test the enhanced roommate recommendations endpoint

Write-Host "=== A3 ROOMMATE RECOMMENDATIONS TEST ===" -ForegroundColor Green

$baseUrl = "http://localhost:8080"
$studentId = 1  # Test student ID

# Test the enhanced roommate recommendations endpoint
Write-Host "`nTesting enhanced roommate recommendations API..." -ForegroundColor Yellow

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/v1/ai/recommendations/roommates?studentId=$studentId&limit=5" -Method GET
    
    Write-Host "✅ API Response received successfully" -ForegroundColor Green
    Write-Host "Number of recommendations: $($response.Count)" -ForegroundColor Cyan
    
    if ($response.Count -gt 0) {
        Write-Host "`n--- SAMPLE RECOMMENDATION ---" -ForegroundColor Yellow
        $sample = $response[0]
        Write-Host "Student: $($sample.title)"
        Write-Host "Compatibility Score: $([math]::Round($sample.score * 100, 1))%"
        
        # Check for dorm intersection info
        if ($sample.reasons.dormPreferencesCoincide) {
            Write-Host "✅ Dorm Preferences: $($sample.reasons.dormMessage)" -ForegroundColor Green
        } else {
            Write-Host "⚠️  Dorm Preferences: $($sample.reasons.dormMessage)" -ForegroundColor Yellow
        }
        
        # Show top reasons
        if ($sample.reasons.topWeightedReasons) {
            Write-Host "Top Compatibility Factors:"
            foreach ($factor in $sample.reasons.topWeightedReasons) {
                $impactKey = "$factor" + "WeightedImpact"
                $impact = $sample.reasons.$impactKey
                if ($impact) {
                    Write-Host "  - $factor`: impact $([math]::Round($impact, 1))"
                }
            }
        }
        
        Write-Host "`n--- ENHANCED FEATURES VERIFICATION ---" -ForegroundColor Yellow
        
        # Verify dorm intersection logic
        $dormFeatures = @("dormIntersection", "dormPreferencesCoincide", "dormMessage")
        foreach ($feature in $dormFeatures) {
            if ($sample.reasons.$feature -ne $null) {
                Write-Host "✅ $feature`: Present" -ForegroundColor Green
            } else {
                Write-Host "❌ $feature`: Missing" -ForegroundColor Red
            }
        }
        
        # Verify weighted reasons
        if ($sample.reasons.topWeightedReasons) {
            Write-Host "✅ topWeightedReasons: Present (count: $($sample.reasons.topWeightedReasons.Count))" -ForegroundColor Green
        } else {
            Write-Host "❌ topWeightedReasons: Missing" -ForegroundColor Red
        }
    }
    
    # Verify limit is enforced (max 5)
    if ($response.Count -le 5) {
        Write-Host "`n✅ Limit enforcement: Working (returned $($response.Count)/5 max)" -ForegroundColor Green
    } else {
        Write-Host "`n❌ Limit enforcement: Failed (returned $($response.Count) > 5)" -ForegroundColor Red
    }
    
} catch {
    Write-Host "❌ API Test Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== TEST COMPLETE ===" -ForegroundColor Green
Write-Host "`nTo fully test the Android integration:"
Write-Host "1. Fix the pre-existing compilation issues in HousingRequestDto/Activity"
Write-Host "2. Build and install the APK"
Write-Host "3. Navigate to Feed > Recommendations > Click on roommate recommendation"
Write-Host "4. Should open the new RoommateRecommendationsActivity with enhanced UI"
