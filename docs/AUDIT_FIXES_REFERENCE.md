# 🔍 AUDIT FIXES REFERENCE

**Generated:** 2025-01-10T15:10:00Z  
**Updated:** 2025-01-10T16:15:00Z  
**Purpose:** Repository pentru toate auditurile și fixurile identificate în chat-uri pentru referință viitoare

---

## 📋 A17 - ADMIN DASHBOARD CRASH AUDIT

### 🚨 **CRASH REPRODUCED: AdminDashboardDto$LatestRequestItem**

**Root Cause:** Non-Serializable objects trecute prin Bundle arguments în Fragments

#### 🔥 **Exact Location:**
```java
// File: LatestItemsFragment.java:30
args.putSerializable(ARG_ITEMS, (Serializable) items); // ❌ CRASH HERE
```

#### 📍 **Crash Trigger Points:**
```java
// File: AdminDashboardActivity.java:278-284
return LatestItemsFragment.newInstance(latestItems.getRequests(), ...);     // ❌ CRASH
return LatestItemsFragment.newInstance(latestItems.getTickets(), ...);      // ❌ CRASH  
return LatestItemsFragment.newInstance(latestItems.getOverduePayments(), ...); // ❌ CRASH
return LatestItemsFragment.newInstance(latestItems.getUpcomingEvents(), ...);  // ❌ CRASH
```

#### 🛠️ **FIX 1: Make Objects Serializable**
**File:** `frontend-android-app/src/main/java/com/proiect/camin/model/dto/AdminDashboardDto.java`

```java
// Add to all nested classes:
public static class LatestRequestItem implements Serializable {
    private static final long serialVersionUID = 1L;
    // existing fields...
}

public static class LatestTicketItem implements Serializable {
    private static final long serialVersionUID = 1L;
    // existing fields...
}

public static class LatestPaymentItem implements Serializable {
    private static final long serialVersionUID = 1L;
    // existing fields...
}

public static class LatestEventItem implements Serializable {
    private static final long serialVersionUID = 1L;
    // existing fields...
}
```

---

### 🚫 **ADMIN SCREENS MISSING BACK BUTTONS**

#### ❌ **Activities Missing onSupportNavigateUp():**

| Activity | File | Issue |
|----------|------|-------|
| **CreateEventActivity** | `ui/admin/CreateEventActivity.java` | setDisplayHomeAsUpEnabled(true) dar fără onSupportNavigateUp() |
| **ImportCsvActivity** | `ui/admin/ImportCsvActivity.java` | setDisplayHomeAsUpEnabled(true) dar fără onSupportNavigateUp() |
| **AiAssignmentActivity** | `ui/admin/AiAssignmentActivity.java` | setDisplayHomeAsUpEnabled(true) dar fără onSupportNavigateUp() |

#### 🛠️ **FIX 2: Add Back Button Navigation**
**Files:** `CreateEventActivity.java`, `ImportCsvActivity.java`, `AiAssignmentActivity.java`

```java
@Override
public boolean onSupportNavigateUp() {
    onBackPressed();
    return true;
}
```

#### ⚠️ **Activities Using Inconsistent Pattern:**

| Activity | File | Issue |
|----------|------|-------|
| **StudentManagementActivity** | `ui/admin/StudentManagementActivity.java` | Folosește onOptionsItemSelected în loc de onSupportNavigateUp() |
| **RoomManagementActivity** | `ui/admin/RoomManagementActivity.java` | Folosește onOptionsItemSelected în loc de onSupportNavigateUp() |
| **DormManagementActivity** | `ui/admin/DormManagementActivity.java` | Folosește onOptionsItemSelected în loc de onSupportNavigateUp() |

#### 🛠️ **FIX 3: Standardize Back Navigation**
**Replace în toate 3 activities:**

```java
// Remove from onOptionsItemSelected:
if (item.getItemId() == android.R.id.home) {
    onBackPressed();
    return true;
}

// Add standard method:
@Override
public boolean onSupportNavigateUp() {
    onBackPressed();
    return true;
}
```

---

## 📋 A2 - HOUSING REQUEST AUDIT

### ❌ **MISSING: chooseOwnRoommate FIELD**

**Status:** **NOT FOUND** în Entity, DTOs sau Android models

#### 📍 **Searched Locations:**
```
✅ Backend Entity: HousingRequest.java - ❌ Field not found
✅ Backend DTOs: HousingRequestDto.java, HousingRequestCreateDto.java - ❌ Field not found  
✅ Android DTOs: HousingRequestDto.java, HousingRequestCreateDto.java - ❌ Field not found
✅ Codebase search: "chooseOwnRoommate" - ❌ No matches found
```

#### 🛠️ **FIX 1: Add chooseOwnRoommate Field**

**Database Migration:** Create `V35__add_choose_own_roommate_field.sql`
```sql
ALTER TABLE housing_requests 
ADD COLUMN choose_own_roommate BOOLEAN DEFAULT FALSE AFTER medical_note;
```

**Backend Entity:** `camin-backend/src/main/java/com/proiect/camin_backend/model/HousingRequest.java`
```java
@Column(name = "choose_own_roommate", nullable = false)
private Boolean chooseOwnRoommate = false;
```

**Backend DTOs:** Add field to `HousingRequestDto.java` and `HousingRequestCreateDto.java`
```java
private Boolean chooseOwnRoommate;
```

**Android DTOs:** Add field to both Android DTO files
```java
private Boolean chooseOwnRoommate;
// + getters/setters
```

**Android UI:** Add checkbox in `activity_housing_request.xml`
```xml
<CheckBox
    android:id="@+id/cbChooseOwnRoommate"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/choose_own_roommate"
    android:layout_marginTop="16dp" />
```

---

### 🚨 **POST ERROR: "Nu s-a putut trimite cererea"**

**Exact Location:** `HousingRequestActivity.java:195`

#### 📍 **Error Context:**
```java
// Line 186-196
studentApi.createHousingRequest(studentId, request).enqueue(new Callback<HousingRequestDto>() {
    @Override
    public void onResponse(Call<HousingRequestDto> call, Response<HousingRequestDto> response) {
        showLoading(false);
        if (response.isSuccessful()) {
            showSuccess("Cererea de cazare a fost trimisă cu succes");
            loadHousingRequests();
        } else {
            Log.e(TAG, "Failed to create housing request: " + response.code());
            showError("Nu s-a putut trimite cererea de cazare"); // ❌ GENERIC ERROR
        }
    }
```

#### 🔥 **Failure Causes Identified:**
1. **Student already has active request** → `RuntimeException: "Student already has an active housing request"`
2. **Student not found** → `RuntimeException: "Student not found"`
3. **Validation errors** → Bean validation failures
4. **JSON serialization error** → Preferences snapshot error (logged as warning)

#### 🛠️ **FIX 2: Improve Error Handling**
**File:** `frontend-android-app/src/main/java/com/proiect/camin/ui/housingrequest/HousingRequestActivity.java`

```java
} else {
    Log.e(TAG, "Failed to create housing request: " + response.code());
    
    // Parse error response for specific message
    String errorMessage = "Nu s-a putut trimite cererea de cazare";
    try {
        if (response.errorBody() != null) {
            String errorJson = response.errorBody().string();
            // Parse JSON and extract specific error message
            JSONObject error = new JSONObject(errorJson);
            if (error.has("message")) {
                errorMessage = error.getString("message");
            }
        }
    } catch (Exception e) {
        Log.w(TAG, "Could not parse error response", e);
    }
    
    // Show specific error or fallback to generic
    showError(errorMessage);
}
```

---

### ❌ **MISSING: Editing Deadline Configuration**

**Status:** **NOT FOUND** în configurations sau services

#### 📍 **Searched Locations:**
```
✅ application.properties - ❌ No housing request deadline config
✅ Config classes - ❌ No deadline configuration found
✅ HousingRequestService - ❌ No time-based validation
✅ Database migrations - ❌ No deadline columns
```

#### ✅ **Existing Time Configs Found:**
- JWT tokens: 2 hours access, 7 days refresh  
- Cache TTL: 45 seconds for dashboard
- Rate limiting: 5 tickets/hour, 25 login attempts/minute
- Payment due: 15th of each month

#### 🛠️ **FIX 3: Add Editing Deadline**

**Configuration:** `camin-backend/src/main/resources/application.properties`
```properties
# Housing Request Configuration
camin.housing-request.edit-deadline-hours=48
camin.housing-request.max-modifications=3
```

**Service Validation:** `camin-backend/src/main/java/com/proiect/camin_backend/service/HousingRequestService.java`
```java
@Value("${camin.housing-request.edit-deadline-hours:48}")
private int editDeadlineHours;

public HousingRequestDto updateForStudent(Long studentId, Long requestId, HousingRequestCreateDto dto) {
    HousingRequest request = // ... find request
    
    // Check if edit deadline has passed
    LocalDateTime deadline = request.getCreatedAt().plusHours(editDeadlineHours);
    if (LocalDateTime.now().isAfter(deadline)) {
        throw new IllegalStateException("Editing deadline has passed. Requests can only be modified within " 
            + editDeadlineHours + " hours of submission.");
    }
    
    // ... continue with update
}
```

---

## 📋 A3 - ROOMMATE RECOMMENDATION AUDIT

### ⚠️ **GENDER FILTERING: Type Mismatch Issue**

**Status:** **PARTIAL - String to Enum Comparison Problem**

#### 📍 **Issue Location:**
```java
// File: UserRepository.java:47-53
@Query("SELECT u FROM User u WHERE u.id != :excludeStudentId AND u.role = 'STUDENT' " +
       "AND (:gender IS NULL OR u.gender = :gender) " + // ❌ String compared to Enum
       "AND (:dormId IS NULL OR EXISTS (...)) " +
       "ORDER BY u.id")
List<User> findPotentialRoommates(@Param("excludeStudentId") Long excludeStudentId, 
                                 @Param("gender") String gender,  // ❌ String parameter
                                 @Param("dormId") Long dormId);
```

#### 🔥 **Problem Details:**
- **Parameter Type:** `String gender` (from controller)
- **Database Type:** `Gender enum` (in User entity)  
- **Comparison:** `u.gender = :gender` → String compared to Enum
- **Risk:** Query may fail or return unexpected results

#### 🛠️ **FIX 1: Gender Type Conversion**
**Option A - Change parameter to enum:**
```java
List<User> findPotentialRoommates(@Param("excludeStudentId") Long excludeStudentId, 
                                 @Param("gender") Gender gender, // ✅ Use enum
                                 @Param("dormId") Long dormId);
```

**Option B - Use string comparison in query:**
```java
"AND (:gender IS NULL OR CAST(u.gender AS string) = :gender)"
```

---

### ❌ **DORM INTERSECTION: Major Logic Gap**

**Status:** **MAJOR MISSING FUNCTIONALITY**

#### 📍 **Current Implementation:**
```java
// Current query only checks if candidates want the PROVIDED dormId
"AND (:dormId IS NULL OR EXISTS (SELECT hr FROM HousingRequest hr WHERE hr.student = u AND (hr.dormPref1 = :dormId OR hr.dormPref2 = :dormId OR hr.dormPref3 = :dormId)))"
```

#### 🔥 **Major Problems:**
1. **Single Dorm Only:** Caller must provide ONE dormId, but student has 3 preferences
2. **No Student Preferences:** Method doesn't fetch student's own housing request  
3. **No Intersection:** Doesn't compare student's [A,B,C] with candidate's [B,D,E] → should match on B
4. **Missing Priority:** No scoring boost for dormPref1 vs dormPref2 vs dormPref3 matches

#### 🛠️ **FIX 2: Proper Dorm Intersection Implementation**

**Step 1 - Get Student's Housing Request:**
```java
// Add to RecommendationService.recommendRoommates() after line 118
HousingRequest studentRequest = housingRequestRepository.findByStudentId(studentId).orElse(null);
if (studentRequest == null) return Collections.emptyList();

// Extract student's dorm preferences
List<String> studentDormPrefs = Arrays.asList(
    studentRequest.getDormPref1(),
    studentRequest.getDormPref2(), 
    studentRequest.getDormPref3()
).stream().filter(Objects::nonNull).collect(Collectors.toList());
```

**Step 2 - Enhanced Query with Intersection:**
```java
@Query("SELECT u FROM User u WHERE u.id != :excludeStudentId AND u.role = 'STUDENT' " +
       "AND u.gender = :studentGender " +
       "AND EXISTS (SELECT hr1 FROM HousingRequest hr1 WHERE hr1.student = u " +
       "AND EXISTS (SELECT hr2 FROM HousingRequest hr2 WHERE hr2.student.id = :studentId " +
       "AND (hr1.dormPref1 IN (hr2.dormPref1, hr2.dormPref2, hr2.dormPref3) " +
       "OR hr1.dormPref2 IN (hr2.dormPref1, hr2.dormPref2, hr2.dormPref3) " +
       "OR hr1.dormPref3 IN (hr2.dormPref1, hr2.dormPref2, hr2.dormPref3))))")
List<User> findPotentialRoommatesWithIntersection(@Param("excludeStudentId") Long excludeStudentId,
                                                 @Param("studentGender") Gender studentGender,
                                                 @Param("studentId") Long studentId);
```

**Step 3 - Add Dorm Priority Scoring:**
```java
// Add to compatibility calculation
private double calculateDormPreferenceBonus(HousingRequest studentRequest, HousingRequest candidateRequest) {
    double bonus = 0.0;
    List<String> studentPrefs = Arrays.asList(studentRequest.getDormPref1(), studentRequest.getDormPref2(), studentRequest.getDormPref3());
    List<String> candidatePrefs = Arrays.asList(candidateRequest.getDormPref1(), candidateRequest.getDormPref2(), candidateRequest.getDormPref3());
    
    // Check for matches with priority bonuses
    for (int i = 0; i < studentPrefs.size(); i++) {
        for (int j = 0; j < candidatePrefs.size(); j++) {
            if (Objects.equals(studentPrefs.get(i), candidatePrefs.get(j))) {
                // Higher bonus for higher priority matches
                double priorityMultiplier = (3.0 - i) * (3.0 - j) / 9.0; // 0.11 to 1.0
                bonus += priorityMultiplier * 0.1; // Up to 0.1 bonus
            }
        }
    }
    return Math.min(0.15, bonus); // Cap at 15% bonus
}
```

---

### ✅ **SCORING FORMULA: Well Implemented**

**Status:** **EXCELLENT - Ready for UI Display**

#### 📍 **Algorithm Details:**
**Location:** `RecommendationService.java:322-367` - `calculateRoommateCompatibility()`

#### 🧮 **Formula Breakdown:**

**Step 1 - Weighted L2 Distance:**
```java
// For each preference (cleanliness, quietHours, acUsage, sociability, bedtime)
double diff = abs(student.preference - candidate.preference);
double avgWeight = (student.weight + candidate.weight) / 2.0;
weightedDistance += avgWeight * (diff * diff);
totalWeight += avgWeight;
```

**Step 2 - Smoker Penalty:**
```java
// Boolean preference with major penalty
if (!student.smoker.equals(candidate.smoker)) {
    double avgSmokerWeight = (student.wSmoker + candidate.wSmoker) / 2.0;
    weightedDistance += avgSmokerWeight * 25.0; // Heavy penalty
}
```

**Step 3 - Convert to 0-1 Compatibility:**
```java
double normalizedDistance = sqrt(weightedDistance / totalWeight);
double compatibility = max(0.0, 1.0 - normalizedDistance / 10.0);
// 10.0 = max theoretical difference (preferences range 1-10)
```

#### 🎨 **UI Display Formula:**

**Main Compatibility Score:**
```javascript
const compatibilityPercentage = Math.round(compatibility * 100) + '%';

// Color coding:
if (compatibility >= 0.9) return 'green';      // 90-100% - Excellent  
if (compatibility >= 0.7) return 'lightgreen'; // 70-89%  - Good
if (compatibility >= 0.5) return 'yellow';     // 50-69%  - Moderate
if (compatibility >= 0.3) return 'orange';     // 30-49%  - Poor  
return 'red';                                   // 0-29%   - Very poor
```

**Detailed Breakdown:**
```javascript
// Individual preference impacts (lower = better)
const impacts = {
    cleanliness: reasons.cleanlinessWeightedImpact,
    quietHours: reasons.quietHoursWeightedImpact, 
    sociability: reasons.sociabilityWeightedImpact,
    bedtime: reasons.bedtimeWeightedImpact,
    acUsage: reasons.acUsageWeightedImpact,
    smokerPenalty: reasons.smokerMatch ? 0 : reasons.smokerWeightedPenalty
};

// Show weights for transparency
const weights = {
    cleanliness: `Your: ${reasons.cleanlinessWeight.student}, Theirs: ${reasons.cleanlinessWeight.candidate}`,
    // ... similar for other preferences
};
```

---

### 🧪 **TESTING SCENARIOS:**

**Gender Filter Test:**
1. `gender='M'` → only male candidates
2. `gender='F'` → only female candidates  
3. `gender=null` → both genders
4. Invalid string → handle gracefully

**Dorm Intersection Test:**
1. Student[A,B,C] + Candidate[B,D,E] → Match (intersection: B)
2. Student[A,B,C] + Candidate[D,E,F] → No match
3. Student[A,B,null] + Candidate[A,null,null] → Match (intersection: A)

**Scoring Test:**
1. Identical preferences → score ~1.0
2. Opposite preferences → score ~0.0  
3. Smoker vs non-smoker → major penalty
4. Mixed preferences → score 0.3-0.7

---

### 📂 **FILES TO MODIFY:**

```
Backend - Gender Fix:
├── repository/UserRepository.java ← Fix String to Gender enum comparison

Backend - Dorm Intersection:
├── service/RecommendationService.java ← Add student housing request lookup
├── repository/UserRepository.java ← Add intersection query method
├── repository/HousingRequestRepository.java ← Add findByStudentId method

Controller:
├── controller/AiRecommendationController.java ← Remove dormId parameter (auto-detect)
```

---

### 🎯 **PRIORITY LEVELS:**

- **🔴 HIGH (A17):** Serializable fix (blocks dashboard functionality)  
- **🔴 HIGH (A2):** chooseOwnRoommate missing field (core feature missing)
- **🟠 HIGH (A3):** Gender enum fix + Dorm intersection (algorithm correctness)
- **🟡 MEDIUM (A17):** Missing back buttons (UX issue)
- **🟡 MEDIUM (A2):** POST error logging (debugging issue)
- **🟢 LOW (A17):** Inconsistent back button pattern (code quality)
- **🟢 LOW (A2):** Editing deadline (policy enforcement)
- **🟢 LOW (A3):** Dorm priority scoring (enhancement)

---

## 📋 TEMPLATE PENTRU VIITOARE AUDITURI

```json
{
  "audit_id": "AXX_TOPIC_NAME",
  "type": "AUDIT_TYPE", 
  "summary": "Brief description",
  "issues_found": [...],
  "fixes_required": [...],
  "files_to_modify": [...],
  "code_snippets": {...},
  "testing_steps": [...]
}
```

---

**💾 SAVE LOCATIONS:**  
- `docs/handoff/A17_ADMIN_DASHBOARD_CRASH_AUDIT.json`
- `docs/handoff/A2_HOUSING_REQUEST_AUDIT.json`
- `docs/handoff/A3_ROOMMATE_RECOMMENDATION_AUDIT.json`  
**🔄 UPDATE:** Add new audits to this reference file for future context