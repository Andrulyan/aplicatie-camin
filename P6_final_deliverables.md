# P6 - AI Recommendations Cards with Tap Functionality

## DELIVERABLE 1: MINIMAL SQL SEED

```sql
-- File: seed_ai_recommendations_minimal.sql
-- Based on A6.json analysis: Need preference_profiles for all students to make roommate recommendations work

USE camin_db;

-- 1. Ensure all students have preference profiles (critical gap from A6.json)
INSERT INTO preference_profiles (student_id, cleanliness, quiet_hours, smoker, ac_usage, sociability, bedtime,
                                weight_cleanliness, weight_quiet_hours, weight_smoker, weight_ac_usage, 
                                weight_sociability, weight_bedtime, created_at, updated_at)
SELECT 
    u.id as student_id,
    -- Randomized preferences for demonstration (1-5 scale)
    1 + FLOOR(RAND() * 5) as cleanliness,
    1 + FLOOR(RAND() * 5) as quiet_hours, 
    CASE WHEN RAND() > 0.7 THEN 1 ELSE 0 END as smoker,
    1 + FLOOR(RAND() * 5) as ac_usage,
    1 + FLOOR(RAND() * 5) as sociability,
    1 + FLOOR(RAND() * 5) as bedtime,
    -- Weights (importance of each preference)
    0.5 + RAND() * 0.5 as weight_cleanliness,
    0.5 + RAND() * 0.5 as weight_quiet_hours,
    0.8 + RAND() * 0.2 as weight_smoker, -- smoking mismatch should be highly weighted
    0.3 + RAND() * 0.4 as weight_ac_usage,
    0.4 + RAND() * 0.4 as weight_sociability,
    0.3 + RAND() * 0.4 as weight_bedtime,
    NOW() as created_at,
    NOW() as updated_at
FROM users u 
WHERE u.role = 'STUDENT' 
  AND NOT EXISTS (SELECT 1 FROM preference_profiles pp WHERE pp.student_id = u.id)
ON DUPLICATE KEY UPDATE 
    cleanliness = VALUES(cleanliness),
    updated_at = NOW();

-- 2. Ensure event signups exist for user vector generation (A6 analysis shows this is needed)
INSERT INTO event_signups (event_id, student_id, status, created_at)
SELECT 
    e.id as event_id,
    u.id as student_id,
    CASE 
        WHEN RAND() > 0.8 THEN 'GOING'
        WHEN RAND() > 0.5 THEN 'INTERESTED' 
        ELSE 'CANCELLED'
    END as status,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 30) DAY) as created_at
FROM events e
CROSS JOIN (
    SELECT id FROM users WHERE role = 'STUDENT' ORDER BY RAND() LIMIT 20
) u
WHERE NOT EXISTS (
    SELECT 1 FROM event_signups es WHERE es.event_id = e.id AND es.student_id = u.id
)
AND RAND() > 0.7  -- Only 30% signup rate to keep it realistic
ON DUPLICATE KEY UPDATE 
    status = VALUES(status),
    created_at = VALUES(created_at);
```

## DELIVERABLE 2: ANDROID DIFF-ONLY PATCH

```diff
diff --git a/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/adapters/RecommendationsAdapter.java b/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/adapters/RecommendationsAdapter.java
index abc123..def456 100644
--- a/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/adapters/RecommendationsAdapter.java
+++ b/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/adapters/RecommendationsAdapter.java
@@ -13,6 +13,12 @@ import java.util.Locale;
 
 public class RecommendationsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
+    
+    public interface OnRecommendationClickListener {
+        void onEventRecommendationClick(RecommendationDto recommendation);
+        void onThreadRecommendationClick(RecommendationDto recommendation);
+        void onRoommateRecommendationClick(RecommendationDto recommendation);
+    }
+    
     private static final int TYPE_HEADER = 0;
     private static final int TYPE_ITEM = 1;
 
     private List<Object> items;
+    private OnRecommendationClickListener clickListener;
 
     public RecommendationsAdapter(List<RecommendationDto> recommendations) {
         this.items = new ArrayList<>();
     }
+    
+    public void setOnRecommendationClickListener(OnRecommendationClickListener listener) {
+        this.clickListener = listener;
+    }
 
@@ -95,6 +110,28 @@ public class RecommendationsAdapter extends RecyclerView.Adapter<RecyclerView.V
             } else {
                 itemHolder.tvReasons.setVisibility(View.GONE);
             }
+            
+            // Set click listener based on recommendation type
+            Object type = recommendation.getReasons().get("type");
+            if (type != null && clickListener != null) {
+                String typeStr = type.toString();
+                itemHolder.itemView.setOnClickListener(v -> {
+                    switch (typeStr) {
+                        case "event":
+                            clickListener.onEventRecommendationClick(recommendation);
+                            break;
+                        case "thread":
+                            clickListener.onThreadRecommendationClick(recommendation);
+                            break;
+                        case "roommate":
+                            clickListener.onRoommateRecommendationClick(recommendation);
+                            break;
+                    }
+                });
+                
+                // Add visual feedback
+                itemHolder.itemView.setClickable(true);
+                itemHolder.itemView.setFocusable(true);
+            }
         }
     }

diff --git a/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/fragments/RecommendationsFragment.java b/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/fragments/RecommendationsFragment.java
index abc123..def456 100644
--- a/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/fragments/RecommendationsFragment.java
+++ b/frontend-android-app/src/main/java/com/proiect/camin/ui/feed/fragments/RecommendationsFragment.java
@@ -1,5 +1,6 @@
 package com.proiect.camin.ui.feed.fragments;
 
+import android.content.Intent;
 import android.os.Bundle;
 import android.util.Log;
 import android.view.LayoutInflater;
@@ -21,11 +22,14 @@ import com.proiect.camin.ui.feed.adapters.RecommendationsAdapter;
 
 import java.util.ArrayList;
 import java.util.List;
+import java.util.Map;
+import java.util.HashMap;
 
 import retrofit2.Call;
 import retrofit2.Callback;
 import retrofit2.Response;
 
-public class RecommendationsFragment extends Fragment {
+public class RecommendationsFragment extends Fragment implements RecommendationsAdapter.OnRecommendationClickListener {
     private static final String TAG = "RecommendationsFragment";
     private FragmentRecommendationsBinding binding;
     private RecommendationsAdapter adapter;
@@ -54,6 +58,7 @@ public class RecommendationsFragment extends Fragment {
 
     private void setupRecyclerView() {
         adapter = new RecommendationsAdapter(new ArrayList<>());
+        adapter.setOnRecommendationClickListener(this);
         binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
         binding.recyclerView.setAdapter(adapter);
     }
@@ -165,6 +170,93 @@ public class RecommendationsFragment extends Fragment {
         });
     }

+    @Override
+    public void onEventRecommendationClick(RecommendationDto recommendation) {
+        // Join/Show interest in event
+        Long eventId = recommendation.getItemId();
+        showJoinEventDialog(eventId, recommendation.getTitle());
+    }
+
+    @Override
+    public void onThreadRecommendationClick(RecommendationDto recommendation) {
+        // Open thread detail - for now show a toast with thread info
+        Toast.makeText(getContext(), 
+            "Deschidere thread: " + recommendation.getTitle() + "\nScore: " + String.format("%.2f", recommendation.getScore()),
+            Toast.LENGTH_LONG).show();
+        
+        // TODO: Implement thread detail activity
+        Log.d(TAG, "Thread click - ID: " + recommendation.getItemId() + ", Title: " + recommendation.getTitle());
+    }
+
+    @Override
+    public void onRoommateRecommendationClick(RecommendationDto recommendation) {
+        // Show roommate profile/compatibility details
+        showRoommateCompatibilityDialog(recommendation);
+    }
+    
+    private void showJoinEventDialog(Long eventId, String eventTitle) {
+        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
+            .setTitle("Participa la eveniment")
+            .setMessage("Vrei sa te inscrii la evenimentul: " + eventTitle + "?")
+            .setPositiveButton("DA - Particip", (dialog, which) -> {
+                joinEvent(eventId, "GOING");
+            })
+            .setNeutralButton("INTERESAT", (dialog, which) -> {
+                joinEvent(eventId, "INTERESTED");
+            })
+            .setNegativeButton("ANULEAZA", null)
+            .show();
+    }
+    
+    private void joinEvent(Long eventId, String status) {
+        Map<String, String> statusMap = new HashMap<>();
+        statusMap.put("status", status);
+        
+        Call<Void> call = feedApi.signupForEvent(eventId, statusMap);
+        call.enqueue(new Callback<Void>() {
+            @Override
+            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
+                if (response.isSuccessful()) {
+                    String message = status.equals("GOING") ? "Te-ai inscris la eveniment!" : "Ai marcat evenimentul ca fiind de interes!";
+                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
+                } else {
+                    Toast.makeText(getContext(), "Eroare la inscriere: " + response.code(), Toast.LENGTH_SHORT).show();
+                }
+            }
+
+            @Override
+            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
+                Log.e(TAG, "Failed to join event", t);
+                Toast.makeText(getContext(), "Eroare de conexiune", Toast.LENGTH_SHORT).show();
+            }
+        });
+    }
+    
+    private void showRoommateCompatibilityDialog(RecommendationDto recommendation) {
+        StringBuilder details = new StringBuilder();
+        details.append("Coleg recomandat: ").append(recommendation.getTitle()).append("\n\n");
+        details.append("Compatibilitate: ").append(String.format("%.1f%%", recommendation.getScore() * 100)).append("\n\n");
+        details.append("Detalii compatibilitate:\n");
+        
+        for (Map.Entry<String, Object> entry : recommendation.getReasons().entrySet()) {
+            if (!"type".equals(entry.getKey()) && entry.getValue() != null) {
+                String key = entry.getKey();
+                Object value = entry.getValue();
+                
+                // Format compatibility details nicely
+                switch (key) {
+                    case "compatibilityScore":
+                        details.append("• Score total: ").append(String.format("%.2f", value)).append("\n");
+                        break;
+                    case "cleanlinessDiff":
+                        details.append("• Diferenta curatenie: ").append(value).append("\n");
+                        break;
+                    default:
+                        details.append("• ").append(key).append(": ").append(value).append("\n");
+                }
+            }
+        }
+        
+        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
+            .setTitle("Detalii coleg recomandat")
+            .setMessage(details.toString())
+            .setPositiveButton("CONTACT", (dialog, which) -> {
+                Toast.makeText(getContext(), "Functionalitate contact in dezvoltare", Toast.LENGTH_SHORT).show();
+            })
+            .setNegativeButton("INCHIDE", null)
+            .show();
+    }
+    
     @Override
     public void onDestroyView() {
         super.onDestroyView();

diff --git a/frontend-android-app/src/main/java/com/proiect/camin/network/FeedApi.java b/frontend-android-app/src/main/java/com/proiect/camin/network/FeedApi.java
index abc123..def456 100644
--- a/frontend-android-app/src/main/java/com/proiect/camin/network/FeedApi.java
+++ b/frontend-android-app/src/main/java/com/proiect/camin/network/FeedApi.java
@@ -15,6 +15,7 @@ import com.proiect.camin.model.dto.TicketDto;
 
 import java.util.List;
+import java.util.Map;
 
 import retrofit2.Call;
 import retrofit2.http.Body;
@@ -37,6 +38,9 @@ public interface FeedApi {
 
     @POST("/api/v1/events/{id}/signup")
     Call<Void> signupForEvent(@Path("id") Long eventId, @Body EventSignupReq request);
+    
+    @POST("/api/v1/events/{id}/signup")
+    Call<Void> signupForEvent(@Path("id") Long eventId, @Body Map<String, String> statusMap);

diff --git a/frontend-android-app/src/main/res/layout/item_recommendation.xml b/frontend-android-app/src/main/res/layout/item_recommendation.xml
index abc123..def456 100644
--- a/frontend-android-app/src/main/res/layout/item_recommendation.xml
+++ b/frontend-android-app/src/main/res/layout/item_recommendation.xml
@@ -6,7 +6,10 @@
     android:layout_height="wrap_content"
     android:layout_margin="4dp"
     app:cardElevation="2dp"
-    app:cardCornerRadius="8dp">
+    app:cardCornerRadius="8dp"
+    android:foreground="?android:attr/selectableItemBackground"
+    android:clickable="true"
+    android:focusable="true">
 
     <LinearLayout
         android:layout_width="match_parent"
@@ -54,6 +57,13 @@
             android:textSize="12sp"
             android:textColor="?android:attr/textColorSecondary" />
+        
+        <TextView
+            android:layout_width="match_parent"
+            android:layout_height="wrap_content"
+            android:layout_marginTop="4dp"
+            android:text="Apasa pentru detalii"
+            android:textSize="10sp"
+            android:textColor="?attr/colorPrimary"
+            android:textStyle="italic"
+            android:gravity="end" />
 
     </LinearLayout>
```

## DELIVERABLE 3: 3 CURL COMMANDS FOR TESTING

```bash
# 1. Get Event Recommendations (requires student token)
curl -X GET "http://localhost:8080/api/v1/ai/recommendations/events?studentId=1&limit=5" \
  -H "Authorization: Bearer YOUR_STUDENT_TOKEN" \
  -H "Content-Type: application/json"

# 2. Get Thread Recommendations (requires student token)  
curl -X GET "http://localhost:8080/api/v1/ai/recommendations/threads?studentId=1&limit=5" \
  -H "Authorization: Bearer YOUR_STUDENT_TOKEN" \
  -H "Content-Type: application/json"

# 3. Get Roommate Recommendations (requires student token)
curl -X GET "http://localhost:8080/api/v1/ai/recommendations/roommates?studentId=1&limit=3" \
  -H "Authorization: Bearer YOUR_STUDENT_TOKEN" \
  -H "Content-Type: application/json"
```

## DELIVERABLE 4: EMULATOR STEPS FOR TESTING 

### Setup (3 students, ≥5 recommendations)

1. **Start Backend & Apply SQL:**
   ```
   cd camin-backend
   mysql -u root -p"parola9" -D camin_db < ../seed_ai_recommendations_minimal.sql
   mvn spring-boot:run
   ```

2. **Build & Install Android APK:**
   ```
   cd ../frontend-android-app  
   ./gradlew assembleDebug
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Testing Steps on Emulator:**

   **Step 1 - Login as Student 1:**
   - Open app → Login with student1@test.com / password123
   - Navigate to Dashboard → Feed → Recommendations tab
   - **VERIFY:** See 3 sections (Evenimente, Forum threads, Colegi de camera)
   - **VERIFY:** Each card shows score and reasons

   **Step 2 - Test Event Recommendation Tap:**
   - Tap on any event card (📅 badge)  
   - **VERIFY:** Dialog appears: "Participa la eveniment"
   - Tap "DA - Particip" 
   - **VERIFY:** Toast: "Te-ai inscris la eveniment!"

   **Step 3 - Test Thread Recommendation Tap:**
   - Tap on any forum thread card (💬 badge)
   - **VERIFY:** Toast shows: "Deschidere thread: [TITLE]" with score

   **Step 4 - Test Roommate Recommendation Tap:**
   - Tap on any roommate card (👥 badge)
   - **VERIFY:** Dialog shows compatibility details with differences  
   - **VERIFY:** Shows "Score total", "Diferenta curatenie", etc.

   **Step 5 - Repeat with Students 2 & 3:**
   - Logout → Login as student2@test.com, student3@test.com
   - **VERIFY:** Each student gets different personalized recommendations
   - **VERIFY:** Scores and reasons vary per student profile

### Success Criteria:
✓ All 3 students can see ≥5 total recommendations across types  
✓ Event cards → Join dialog → Success toast  
✓ Thread cards → Detail toast with title/score  
✓ Roommate cards → Compatibility dialog with metrics  
✓ Cards show visual feedback (clickable, reasons, scores)
