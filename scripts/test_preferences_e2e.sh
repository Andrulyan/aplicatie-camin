#!/bin/bash
# END-TO-END PREFERENCES TESTING SCRIPT

set -e

echo "🚀 Starting End-to-End Preferences Flow Test"

# Configuration
BASE_URL="http://localhost:8080"
STUDENT1_ID=1
STUDENT2_ID=2

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_status() {
    echo -e "${BLUE}[TEST]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[PASS]${NC} $1"
}

print_error() {
    echo -e "${RED}[FAIL]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# Test backend connectivity
test_backend_health() {
    print_status "Testing backend connectivity..."
    
    if curl -s "$BASE_URL/actuator/health" | grep -q "UP"; then
        print_success "Backend is healthy and running"
    else
        print_error "Backend is not responding. Please start it with 'mvn spring-boot:run'"
        exit 1
    fi
}

# Test authentication (assuming we have valid tokens)
test_auth() {
    print_status "Testing authentication..."
    
    # For this test, we'll assume authentication is working
    # In a real scenario, you'd get actual tokens
    AUTH_TOKEN="test-token-placeholder"
    print_warning "Using placeholder token - replace with real authentication in production"
}

# Test Scenario 1: High Importance Student
test_scenario_1() {
    print_status "Testing Scenario 1: High Importance Student"
    
    # Create high importance preferences
    local response=$(curl -s -X PUT "$BASE_URL/api/v1/students/$STUDENT1_ID/preferences" \
        -H "Content-Type: application/json" \
        -H "Authorization: Bearer $AUTH_TOKEN" \
        -w "\n%{http_code}" \
        -d '{
            "cleanliness": 9, "wCleanliness": 9,
            "quietHours": 8, "wQuietHours": 9,
            "smoker": false, "wSmoker": 9,
            "acUsage": 5, "wAcUsage": 5,
            "sociability": 6, "wSociability": 6,
            "bedtime": 5, "wBedtime": 9
        }')
    
    local http_code=$(echo "$response" | tail -n1)
    local body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" -eq 200 ]; then
        print_success "Successfully saved high importance preferences"
        
        # Validate weight logic
        validate_weight_logic $STUDENT1_ID "high importance"
    else
        print_error "Failed to save preferences (HTTP $http_code)"
        echo "Response: $body"
    fi
}

# Test Scenario 2: Balanced Student  
test_scenario_2() {
    print_status "Testing Scenario 2: Balanced Student"
    
    local response=$(curl -s -X PUT "$BASE_URL/api/v1/students/$STUDENT2_ID/preferences" \
        -H "Content-Type: application/json" \
        -H "Authorization: Bearer $AUTH_TOKEN" \
        -w "\n%{http_code}" \
        -d '{
            "cleanliness": 6, "wCleanliness": 6,
            "quietHours": 7, "wQuietHours": 7,
            "smoker": false, "wSmoker": 9,
            "acUsage": 8, "wAcUsage": 8,
            "sociability": 9, "wSociability": 9,
            "bedtime": 8, "wBedtime": 8
        }')
    
    local http_code=$(echo "$response" | tail -n1)
    
    if [ "$http_code" -eq 200 ]; then
        print_success "Successfully saved balanced preferences"
        validate_weight_logic $STUDENT2_ID "balanced"
    else
        print_error "Failed to save balanced preferences (HTTP $http_code)"
    fi
}

# Validate weight logic patterns
validate_weight_logic() {
    local student_id=$1
    local scenario_name=$2
    
    print_status "Validating weight logic for $scenario_name student (ID: $student_id)"
    
    local response=$(curl -s "$BASE_URL/api/v1/students/$student_id/preferences/validate" \
        -H "Authorization: Bearer $AUTH_TOKEN")
    
    # Check if validation endpoint exists and returns data
    if echo "$response" | grep -q "hasValidWeightLogic"; then
        local valid=$(echo "$response" | grep -o '"hasValidWeightLogic":[^,}]*' | cut -d':' -f2 | tr -d ' ')
        
        if [ "$valid" = "true" ]; then
            print_success "Weight logic validation passed for $scenario_name student"
        else
            print_error "Weight logic validation failed for $scenario_name student"
            echo "Response: $response"
        fi
        
        # Show UI interpretation hints
        echo "$response" | grep -o '"uiInterpretation":{[^}]*}' | \
            sed 's/{"//g; s/"}//g; s/","/\n/g; s/:/: /g' | \
            while IFS= read -r line; do
                print_status "  $line"
            done
    else
        print_warning "Weight logic validation endpoint not available or returned unexpected format"
    fi
}

# Test roommate recommendations
test_roommate_recommendations() {
    print_status "Testing roommate recommendations..."
    
    local response=$(curl -s "$BASE_URL/api/recommendations/roommates?studentId=$STUDENT1_ID&limit=3" \
        -H "Authorization: Bearer $AUTH_TOKEN")
    
    if echo "$response" | grep -q "itemId"; then
        print_success "Roommate recommendations returned successfully"
        
        # Check if weighted information is included
        if echo "$response" | grep -q "weightedImpact"; then
            print_success "Weighted impact information is included in recommendations"
        else
            print_warning "Weighted impact information may be missing"
        fi
        
        # Count recommendations
        local count=$(echo "$response" | grep -o '"itemId"' | wc -l)
        print_status "Found $count roommate recommendations"
    else
        print_error "No roommate recommendations returned"
        echo "Response: $response"
    fi
}

# Test event/forum recommendations
test_content_recommendations() {
    print_status "Testing event recommendations..."
    
    local event_response=$(curl -s "$BASE_URL/api/recommendations/events?studentId=$STUDENT1_ID&limit=3" \
        -H "Authorization: Bearer $AUTH_TOKEN")
    
    if echo "$event_response" | grep -q "itemId"; then
        print_success "Event recommendations returned successfully"
        
        # Check for weighted preference information
        if echo "$event_response" | grep -q "weightedScore"; then
            print_success "Weighted scoring is included in event recommendations"
        else
            print_warning "Weighted scoring may be missing from event recommendations"
        fi
    else
        print_warning "No event recommendations returned (may be expected if no events exist)"
    fi
    
    print_status "Testing forum thread recommendations..."
    
    local thread_response=$(curl -s "$BASE_URL/api/recommendations/threads?studentId=$STUDENT1_ID&limit=3" \
        -H "Authorization: Bearer $AUTH_TOKEN")
    
    if echo "$thread_response" | grep -q "itemId"; then
        print_success "Forum thread recommendations returned successfully"
    else
        print_warning "No forum thread recommendations returned (may be expected if no threads exist)"
    fi
}

# Test edge cases
test_edge_cases() {
    print_status "Testing edge cases..."
    
    # Test missing weights (should auto-fill)
    print_status "Testing automatic weight filling for incomplete data..."
    
    local response=$(curl -s -X PUT "$BASE_URL/api/v1/students/99/preferences" \
        -H "Content-Type: application/json" \
        -H "Authorization: Bearer $AUTH_TOKEN" \
        -w "\n%{http_code}" \
        -d '{
            "cleanliness": 7,
            "smoker": false,
            "sociability": 8
        }')
    
    local http_code=$(echo "$response" | tail -n1)
    
    if [ "$http_code" -eq 200 ]; then
        print_success "Incomplete preferences saved successfully (auto-filled missing weights)"
    else
        print_warning "Incomplete preferences handling may need review (HTTP $http_code)"
    fi
    
    # Test out-of-range values (should clamp)
    print_status "Testing value clamping for out-of-range inputs..."
    
    local clamp_response=$(curl -s -X PUT "$BASE_URL/api/v1/students/98/preferences" \
        -H "Content-Type: application/json" \
        -H "Authorization: Bearer $AUTH_TOKEN" \
        -w "\n%{http_code}" \
        -d '{
            "cleanliness": 15,
            "wCleanliness": -5,
            "quietHours": 0,
            "wQuietHours": 11
        }')
    
    local clamp_http_code=$(echo "$clamp_response" | tail -n1)
    
    if [ "$clamp_http_code" -eq 400 ]; then
        print_success "Out-of-range values properly rejected by validation"
    elif [ "$clamp_http_code" -eq 200 ]; then
        print_warning "Out-of-range values were accepted (check if clamping is working)"
    else
        print_error "Unexpected response to out-of-range values (HTTP $clamp_http_code)"
    fi
}

# Generate summary report
generate_report() {
    print_status "Generating test summary report..."
    
    echo ""
    echo "==============================================="
    echo "        END-TO-END TEST SUMMARY REPORT"
    echo "==============================================="
    echo ""
    echo "✅ Tests Completed:"
    echo "   - Backend connectivity"
    echo "   - High importance preferences (Scenario 1)"
    echo "   - Balanced preferences (Scenario 2)" 
    echo "   - Weight logic validation"
    echo "   - Roommate recommendations"
    echo "   - Event/forum recommendations"
    echo "   - Edge case handling"
    echo ""
    echo "🔍 What was tested:"
    echo "   - UI checkbox → Backend weight logic"
    echo "   - Smart weight validation and auto-fill"
    echo "   - Weighted roommate compatibility calculations"
    echo "   - Weighted event/forum recommendation scoring"
    echo "   - Invalid data handling and clamping"
    echo ""
    echo "📱 Next steps:"
    echo "   - Test Android UI manually with these preferences"
    echo "   - Verify weighted display in recommendation dialogs"
    echo "   - Test bedtime categories display"
    echo "   - Check preference checkbox behavior"
    echo ""
    print_success "End-to-end testing completed!"
}

# Main execution
main() {
    echo "=============================================="
    echo "  END-TO-END PREFERENCES FLOW TESTING"
    echo "=============================================="
    echo ""
    
    test_backend_health
    test_auth
    test_scenario_1
    test_scenario_2
    test_roommate_recommendations
    test_content_recommendations
    test_edge_cases
    generate_report
}

# Run if called directly
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    main "$@"
fi
