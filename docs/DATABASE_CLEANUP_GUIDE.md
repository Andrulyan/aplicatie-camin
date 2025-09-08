# 🧹 Database Cleanup Guide - Căminul Studențesc

## 🎯 **Scopul acestui ghid**

Pentru testarea clean a sistemului de recomandări și repartizări, este necesar să cureți anumite date din baza de date, evitând să strici configurația de bază a sistemului.

---

## 🔄 **QUICK CLEANUP - Doar Assignment-urile**

### **⚠️ ATENȚIE**: Pentru testare rapidă, șterge DOAR:

```sql
-- 1. Șterge toate assignment-urile (room_assignments) - SAFE
DELETE FROM room_assignments;

-- 2. Reset status la cererile de cazare la SUBMITTED - SAFE
UPDATE housing_requests SET status = 'SUBMITTED' WHERE status IN ('ASSIGNED', 'PROPOSED');

-- 3. Reset ocuparea camerelor - SAFE
UPDATE rooms SET beds_occupied = 0;

-- 4. Șterge batch-urile AI (opțional) - SAFE
DELETE FROM proposals;
DELETE FROM assignment_batches;
```

**✅ Rezultat**: Toți studenții revin la status "SUBMITTED" și pot fi repartizați din nou.

---

## 🔍 **VERIFICĂRI ÎNAINTE DE CLEANUP**

### **Ce să verifici:**

```sql
-- Verifică assignment-urile active
SELECT ra.id, u.full_name, u.email, r.number, d.name as dorm_name, ra.from_date
FROM room_assignments ra
JOIN users u ON ra.student_id = u.id
JOIN rooms r ON ra.room_id = r.id
JOIN dorms d ON r.dorm_id = d.id
WHERE ra.to_date IS NULL OR ra.to_date > CURDATE()
ORDER BY ra.created_at DESC;

-- Verifică status-urile cererilor de cazare
SELECT hr.id, u.full_name, u.email, hr.status, hr.dorm_pref1, hr.dorm_pref2, hr.dorm_pref3
FROM housing_requests hr
JOIN users u ON hr.student_id = u.id
WHERE hr.status IN ('ASSIGNED', 'PROPOSED', 'SUBMITTED')
ORDER BY hr.updated_at DESC;

-- Verifică ocuparea camerelor
SELECT r.id, r.number, d.name as dorm_name, r.capacity, r.beds_occupied, r.available_beds
FROM rooms r
JOIN dorms d ON r.dorm_id = d.id
WHERE r.beds_occupied > 0
ORDER BY d.name, r.number;
```

---

## 🔧 **CLEANUP COMPLET - Pentru Reset Total**

### **🚨 DOAR dacă vrei să resetezi TOTUL:**

```sql
-- STEP 1: Cleanup assignment-uri și relații
DELETE FROM room_assignments;
DELETE FROM proposals;
DELETE FROM assignment_batches;

-- STEP 2: Reset housing requests
UPDATE housing_requests SET status = 'SUBMITTED';

-- STEP 3: Reset room occupancy
UPDATE rooms SET beds_occupied = 0;

-- STEP 4: Cleanup user sessions (opțional)
-- DOAR dacă vrei să forțezi re-login
-- DELETE FROM user_sessions WHERE user_id IN (SELECT id FROM users WHERE role = 'STUDENT');

-- STEP 5: Reset preference profiles la default (OPȚIONAL - doar dacă e nevoie)
-- UPDATE preference_profiles SET 
--     cleanliness = 5, quiet_hours = 5, smoker = false, ac_usage = 5, 
--     sociability = 5, bedtime = 5,
--     w_cleanliness = 5, w_quiet_hours = 5, w_smoker = 5, w_ac_usage = 5, 
--     w_sociability = 5, w_bedtime = 5;
```

---

## 📋 **CLEANUP SELECTIV - Doar pentru Anumți Studenți**

### **Pentru a testa cu studenți specifici:**

```sql
-- Exemplu: Cleanup doar pentru alexandru.balan@stud.acs.upb.ro
SET @student_email = 'alexandru.balan@stud.acs.upb.ro';

-- 1. Găsește student ID
SELECT @student_id := id FROM users WHERE email = @student_email;

-- 2. Șterge assignment-urile sale
DELETE FROM room_assignments WHERE student_id = @student_id;

-- 3. Reset status cerere la SUBMITTED
UPDATE housing_requests SET status = 'SUBMITTED' 
WHERE student_id = @student_id AND status = 'ASSIGNED';

-- 4. Update room occupancy (manual - vezi ce camere erau ocupate)
-- UPDATE rooms SET beds_occupied = beds_occupied - 1 WHERE id = [ROOM_ID];
```

---

## 🎯 **TESTARE RECOMANDĂRI - Pas cu Pas**

### **Scenarii de testare:**

1. **Test Compatibilitate**:
   ```sql
   -- Verifică preferințele studenților pentru testare
   SELECT u.full_name, u.email, pp.cleanliness, pp.sociability, pp.smoker
   FROM users u 
   JOIN preference_profiles pp ON u.id = pp.student_id
   WHERE u.role = 'STUDENT'
   ORDER BY u.full_name;
   ```

2. **Test Dorm Intersection**:
   ```sql
   -- Verifică preferințele de cămin
   SELECT u.full_name, u.email, hr.dorm_pref1, hr.dorm_pref2, hr.dorm_pref3
   FROM users u 
   JOIN housing_requests hr ON u.id = hr.student_id
   WHERE u.role = 'STUDENT' AND hr.status = 'SUBMITTED'
   ORDER BY u.full_name;
   ```

3. **Test Assignment Prevention**:
   ```sql
   -- Verifică că nu există assignment-uri multiple
   SELECT student_id, COUNT(*) as assignment_count
   FROM room_assignments ra
   WHERE ra.to_date IS NULL OR ra.to_date > CURDATE()
   GROUP BY student_id
   HAVING assignment_count > 1;
   ```

---

## ⚠️ **CE SĂ NU ȘTERGI NICIODATĂ**

### **🚫 ATENȚIE - Nu șterge:**

- `users` - utilizatorii de bază
- `dorms` - căminele și configurația lor
- `rooms` - camerele și capacitățile lor  
- `preference_profiles` - profilurile de preferințe (doar dacă vrei să testezi cu preferințe noi)
- `settings` - configurările systemului
- Migrările Flyway (`flyway_schema_history`)

---

## 🧪 **COMENZI RAPIDE PENTRU TESTARE**

```bash
# Backend - restart clean
cd camin-backend
mvn clean spring-boot:run

# Android - rebuild
.\gradlew.bat clean assembleDebug
```

### **Test Rapid Recomandări:**

1. ✅ **Cleanup DB**: Run SQL cleanup de mai sus
2. 🏃 **Start Backend**: `mvn spring-boot:run`
3. 📱 **Test Android**: Testează cu alexandru.balan user
4. 🔄 **Test Refresh**: Testează butonul "Vreau altă recomandare"
5. 🚫 **Test Double-Click**: Verifică că nu se pot face assignment-uri multiple

---

## 🎯 **VERIFICARE FINALĂ**

După cleanup, rulează:

```sql
-- Totul trebui să fie 0
SELECT 'Room Assignments' as table_name, COUNT(*) as count FROM room_assignments
UNION ALL
SELECT 'Occupied Beds', SUM(beds_occupied) FROM rooms
UNION ALL  
SELECT 'Assigned Requests', COUNT(*) FROM housing_requests WHERE status = 'ASSIGNED'
UNION ALL
SELECT 'Active Proposals', COUNT(*) FROM proposals WHERE status = 'ACCEPTED';
```

**✅ Rezultat așteptat: Toate count-urile = 0**

---

*🎓 Gata pentru testare clean! Toate fix-urile noastre vor funcționa perfect acum.*
