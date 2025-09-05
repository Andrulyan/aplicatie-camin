# END-TO-END PREFERENCES FLOW TEST

## 🧪 TEST SCENARIOS

### SCENARIO 1: High Importance Student (Checkbox Heavy User)
**Profile**: Student foarte exigent cu curățenia și liniștea

**Android UI Input:**
- 🧹 Curățenie: 9/10 + ☑️ Important pentru coleg
- 🔇 Liniște: 8/10 + ☑️ Important pentru coleg  
- 🚭 Fumător: NU + ☑️ Important pentru coleg
- ❄️ Aer condiționat: 5/10 + ☐ Nu e important
- 👥 Sociabilitate: 6/10 + ☐ Nu e important
- 🌙 Somn: Normal (22:30-23:30) + ☑️ Important pentru coleg

**Expected Backend Data:**
```json
{
  "cleanliness": 9, "wCleanliness": 9,
  "quietHours": 8, "wQuietHours": 9,
  "smoker": false, "wSmoker": 9,
  "acUsage": 5, "wAcUsage": 5,
  "sociability": 6, "wSociability": 6, 
  "bedtime": 5, "wBedtime": 9
}
```

### SCENARIO 2: Balanced Student (Mixed Preferences) 
**Profile**: Student moderat cu doar fumatul foarte important

**Android UI Input:**
- 🧹 Curățenie: 6/10 + ☐ Nu e important
- 🔇 Liniște: 7/10 + ☐ Nu e important
- 🚭 Fumător: NU + ☑️ FOARTE important 
- ❄️ Aer condiționat: 8/10 + ☐ Nu e important
- 👥 Sociabilitate: 9/10 + ☑️ Important pentru coleg
- 🌙 Somn: Târziu (00-01) + ☐ Nu e important

**Expected Backend Data:**
```json
{
  "cleanliness": 6, "wCleanliness": 6,
  "quietHours": 7, "wQuietHours": 7,
  "smoker": false, "wSmoker": 9,
  "acUsage": 8, "wAcUsage": 8,
  "sociability": 9, "wSociability": 9,
  "bedtime": 8, "wBedtime": 8
}
```

## 🧪 TEST COMMANDS

### Step 1: Build Applications
```bash
# Backend
cd camin-backend
mvn clean package -DskipTests

# Android
cd ../frontend-android-app  
./gradlew assembleDebug
```

### Step 2: Start Backend & Test Connection
```bash
# Start backend
cd camin-backend
mvn spring-boot:run

# Test health (separate terminal)
curl http://localhost:8080/actuator/health
```

### Step 3: Test Smart Weight Logic
```bash
# Test Scenario 1 - High Importance Student
curl -X PUT "http://localhost:8080/api/v1/students/1/preferences" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <STUDENT_TOKEN>" \
  -d '{
    "cleanliness": 9, "wCleanliness": 9,
    "quietHours": 8, "wQuietHours": 9, 
    "smoker": false, "wSmoker": 9,
    "acUsage": 5, "wAcUsage": 5,
    "sociability": 6, "wSociability": 6,
    "bedtime": 5, "wBedtime": 9
  }'

# Validate weight logic 
curl "http://localhost:8080/api/v1/students/1/preferences/validate" \
  -H "Authorization: Bearer <STUDENT_TOKEN>"
```

### Step 4: Test Roommate Recommendations
```bash
# Get roommate recommendations with weighted compatibility
curl "http://localhost:8080/api/recommendations/roommates?studentId=1&limit=5" \
  -H "Authorization: Bearer <STUDENT_TOKEN>"

# Expected: High compatibility penalties for smokers, messy students
```

### Step 5: Test Event/Forum Recommendations  
```bash
# Get event recommendations with weighted preferences
curl "http://localhost:8080/api/recommendations/events?studentId=1&limit=5" \
  -H "Authorization: Bearer <STUDENT_TOKEN>"

# Get forum recommendations
curl "http://localhost:8080/api/recommendations/threads?studentId=1&limit=5" \
  -H "Authorization: Bearer <STUDENT_TOKEN>"
```

### Step 6: Test Scenario 2 - Balanced Student
```bash
curl -X PUT "http://localhost:8080/api/v1/students/2/preferences" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <STUDENT2_TOKEN>" \
  -d '{
    "cleanliness": 6, "wCleanliness": 6,
    "quietHours": 7, "wQuietHours": 7,
    "smoker": false, "wSmoker": 9,
    "acUsage": 8, "wAcUsage": 8, 
    "sociability": 9, "wSociability": 9,
    "bedtime": 8, "wBedtime": 8
  }'

# Test roommate compatibility between Student 1 & 2
curl "http://localhost:8080/api/recommendations/roommates?studentId=2&limit=10" \
  -H "Authorization: Bearer <STUDENT2_TOKEN>"
```

## 🎯 EXPECTED RESULTS

### Backend Validation Response:
```json
{
  "studentId": 1,
  "hasValidWeightLogic": true,
  "patterns": {
    "cleanliness": {
      "isHighImportance": true,
      "isNaturalPattern": false,
      "preferenceValue": 9,
      "weightValue": 9
    },
    "smoker": {
      "isHighImportance": true,
      "isNaturalPattern": false,
      "preferenceValue": false,
      "weightValue": 9
    },
    "acUsage": {
      "isHighImportance": false,
      "isNaturalPattern": true,
      "preferenceValue": 5,
      "weightValue": 5
    }
  },
  "uiInterpretation": {
    "cleanliness": "Checkbox was CHECKED (high importance)",
    "smoker": "Checkbox was CHECKED (high importance)",
    "acUsage": "Checkbox was UNCHECKED (natural weight)"
  }
}
```

### Roommate Recommendations Response:
```json
[
  {
    "itemId": 15,
    "title": "Maria Popescu", 
    "score": 0.85,
    "reasons": {
      "type": "roommate",
      "compatibilityScore": 0.85,
      "cleanlinessDiff": 0,
      "cleanlinessWeight": 9.0,
      "cleanlinessWeightedImpact": 0.0,
      "smokerMatch": true,
      "smokerWeight": 9.0,
      "quietHoursWeightedImpact": 12.5
    }
  }
]
```

### Event Recommendations Response:
```json
[
  {
    "itemId": 23,
    "title": "Workshop Organizare Dormitor",
    "score": 0.73,
    "reasons": {
      "type": "event", 
      "fromPreferences": {
        "cleanliness": 9,
        "cleanlinessWeight": 9,
        "cleanWeightedScore": 2.025,
        "socialWeightedScore": 1.08
      },
      "overlapTags": ["organizare", "curatenie"],
      "popularity": 0.6,
      "recency": 0.9
    }
  }
]
```

## 📱 ANDROID UI VERIFICATION

### Expected Android Display:
**Roommate Details Dialog:**
```
Coleg recomandat: Maria Popescu

Compatibilitate: 85.0%

Detalii compatibilitate:
• Curatenie: diferenta 0, importanta 9.0, impact 0.0
• Ore liniste: diferenta 2, importanta 8.5, impact 17.0  
• Fumator: compatibil, importanta 9.0
• Sociabilitate: diferenta 3, importanta 7.5, impact 22.5
```

**Event Details Dialog:**
```
Eveniment recomandat: Workshop Organizare Dormitor

Score compatibilitate: 73.0%

Pe baza preferintelor tale:
• Curatenie: 9, importanta 9.0, scor ponderat 2.0
• Sociabilitate: 6, importanta 6.0, scor ponderat 1.1

Factori suplimentari:
• Popularitate: 60.0%
• Recentete: 90.0%
```

## ⚠️ EDGE CASES TO TEST

### Invalid Data Handling:
```bash
# Test missing weights (should auto-fill)
curl -X PUT "http://localhost:8080/api/v1/students/3/preferences" \
  -d '{"cleanliness": 7, "smoker": false}'

# Test out-of-range values (should clamp)
curl -X PUT "http://localhost:8080/api/v1/students/4/preferences" \
  -d '{"cleanliness": 15, "wCleanliness": -5}'
```

### Legacy Data Compatibility:
```bash  
# Test old format with manual weights
curl -X PUT "http://localhost:8080/api/v1/students/5/preferences" \
  -d '{
    "cleanliness": 8, "wCleanliness": 3,
    "quietHours": 6, "wQuietHours": 7
  }'
```

## 🚀 PERFORMANCE TESTS

### Load Testing:
```bash
# Test 100 students with different preference patterns
for i in {1..100}; do
  curl -X PUT "http://localhost:8080/api/v1/students/$i/preferences" \
    -d "$(generate_random_preferences.sh)" &
done

# Test recommendation generation under load
for i in {1..50}; do
  curl "http://localhost:8080/api/recommendations/roommates?studentId=$i" &
done
```

### Memory Usage:
```bash
# Monitor memory during heavy recommendation processing
watch -n 1 'ps aux | grep java | grep camin-backend'
```
