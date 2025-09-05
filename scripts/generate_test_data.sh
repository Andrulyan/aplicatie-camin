#!/bin/bash
# GENERATE TEST DATA FOR PREFERENCES TESTING

# Generate random preferences with different patterns
generate_random_preferences() {
    local pattern=${1:-"mixed"}
    local cleanliness=$(( (RANDOM % 10) + 1 ))
    local quiet_hours=$(( (RANDOM % 10) + 1 ))
    local smoker=$([ $((RANDOM % 2)) -eq 0 ] && echo "false" || echo "true")
    local ac_usage=$(( (RANDOM % 10) + 1 ))
    local sociability=$(( (RANDOM % 10) + 1 ))
    local bedtime=$(( (RANDOM % 4 + 1) * 2 + 1 )) # Maps to bedtime categories: 2,5,8,10
    
    case $pattern in
        "high_importance")
            # High importance pattern - most weights are 9
            cat << EOF
{
  "cleanliness": $cleanliness, "wCleanliness": 9,
  "quietHours": $quiet_hours, "wQuietHours": 9,
  "smoker": $smoker, "wSmoker": 9,
  "acUsage": $ac_usage, "wAcUsage": $ac_usage,
  "sociability": $sociability, "wSociability": 9,
  "bedtime": $bedtime, "wBedtime": 9
}
EOF
            ;;
        "natural")
            # Natural pattern - weights match preferences
            local smoker_weight=$( [[ $smoker == "false" ]] && echo 5 || echo 9 )
            cat << EOF
{
  "cleanliness": $cleanliness, "wCleanliness": $cleanliness,
  "quietHours": $quiet_hours, "wQuietHours": $quiet_hours,
  "smoker": $smoker, "wSmoker": $smoker_weight,
  "acUsage": $ac_usage, "wAcUsage": $ac_usage,
  "sociability": $sociability, "wSociability": $sociability,
  "bedtime": $bedtime, "wBedtime": $bedtime
}
EOF
            ;;
        "mixed")
            # Mixed pattern - some high importance, some natural
            local clean_weight=$([ $((RANDOM % 2)) -eq 0 ] && echo 9 || echo $cleanliness)
            local quiet_weight=$([ $((RANDOM % 2)) -eq 0 ] && echo 9 || echo $quiet_hours)
            local social_weight=$([ $((RANDOM % 2)) -eq 0 ] && echo 9 || echo $sociability)
            local smoker_weight=$([ $((RANDOM % 3)) -eq 0 ] && echo 9 || echo 5)
            
            cat << EOF
{
  "cleanliness": $cleanliness, "wCleanliness": $clean_weight,
  "quietHours": $quiet_hours, "wQuietHours": $quiet_weight,
  "smoker": $smoker, "wSmoker": $smoker_weight,
  "acUsage": $ac_usage, "wAcUsage": $ac_usage,
  "sociability": $sociability, "wSociability": $social_weight,
  "bedtime": $bedtime, "wBedtime": $bedtime
}
EOF
            ;;
        *)
            echo "Unknown pattern: $pattern. Use: high_importance, natural, or mixed"
            exit 1
            ;;
    esac
}

# Generate preferences for bedtime category testing
generate_bedtime_test_data() {
    local category=$1
    local bedtime_value
    local category_name
    
    case $category in
        1) bedtime_value=2; category_name="early" ;;
        2) bedtime_value=5; category_name="normal" ;;
        3) bedtime_value=8; category_name="late" ;;
        4) bedtime_value=10; category_name="very_late" ;;
        *) bedtime_value=5; category_name="normal" ;;
    esac
    
    cat << EOF
{
  "cleanliness": 6, "wCleanliness": 6,
  "quietHours": 7, "wQuietHours": 7,
  "smoker": false, "wSmoker": 5,
  "acUsage": 5, "wAcUsage": 5,
  "sociability": 8, "wSociability": 8,
  "bedtime": $bedtime_value, "wBedtime": 9,
  "_comment": "Bedtime category: $category_name ($bedtime_value)"
}
EOF
}

# Main execution
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    case ${1:-"help"} in
        "high_importance")
            generate_random_preferences "high_importance"
            ;;
        "natural") 
            generate_random_preferences "natural"
            ;;
        "mixed")
            generate_random_preferences "mixed"
            ;;
        "bedtime")
            generate_bedtime_test_data ${2:-2}
            ;;
        *)
            echo "Usage: $0 [high_importance|natural|mixed|bedtime [1-4]]"
            echo ""
            echo "Examples:"
            echo "  $0 high_importance  # Most preferences marked as important"
            echo "  $0 natural         # Weights match preference values"  
            echo "  $0 mixed           # Random mix of patterns"
            echo "  $0 bedtime 1       # Early bedtime category (21-22)"
            echo "  $0 bedtime 2       # Normal bedtime category (22:30-23:30)"
            echo "  $0 bedtime 3       # Late bedtime category (00-01)"
            echo "  $0 bedtime 4       # Very late bedtime category (01+)"
            ;;
    esac
fi
