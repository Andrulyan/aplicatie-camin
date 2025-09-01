# Aplicație Camin - Dormitory Management System

Sistem complet de management pentru camine studentești dezvoltat în **Spring Boot 3 + Java Android**, cu funcționalități avansate de repartizare AI, forum social, ticketing și raportare.

## 🎯 Caracteristici Principale

- **Autentificare robustă** cu JWT + refresh token rotation
- **Import masiv** de date CSV (studenți, preferințe, cereri, pricing)
- **Repartizare AI** cu algoritmi baseline și optimizare preferințe
- **Sistem de tickets** pentru sesizări și probleme
- **Forum social** cu categorii, thread-uri și postări
- **Anunțuri și evenimente** cu signup și notificări
- **Recomandări AI** pentru evenimente, thread-uri și roommates
- **Contracte și plăți** cu export CSV/PDF
- **Dashboard admin** cu KPI-uri și monitorizare
- **Android app** nativă cu Material 3

## 🚀 Quick Start

### Prerequisites

- **Java 17+**
- **MySQL 8.0+**
- **Android Studio** (pentru Android app)
- **Node.js** (opțional, pentru Postman automation)

### 1. Setup Database

```sql
CREATE DATABASE camin_db;
CREATE USER 'root'@'localhost' IDENTIFIED BY 'parola9';
GRANT ALL PRIVILEGES ON camin_db.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Run Backend

```bash
# Clone & navigate
cd camin-backend

# Run with Maven
./mvnw spring-boot:run

# Or build & run JAR
./mvnw package -DskipTests
java -jar target/camin-backend-0.0.1-SNAPSHOT.jar
```

Backend va rula pe `http://localhost:8080`

**Swagger UI**: http://localhost:8080/swagger-ui/index.html

### 3. Import Seed Data

**Opțiunea 1: Bash Script (Linux/macOS/Git Bash)**
```bash
cd camin-backend/src/main/resources/seed
chmod +x import_seed.sh
./import_seed.sh
```

**Opțiunea 2: Manual cu Postman**
1. Importă colecția `Aplicatie_Camin_Postman_Collection.json`
2. Rulează `Auth → Admin Login`
3. Rulează toate requesturile din folderul `Import`:
   - Import Users (students_schema.csv)
   - Import Preferences (preferences_schema.csv) 
   - Import Requests (requests_schema.csv)
   - Import Pricing (pricing_schema.csv)
   - Import Rooms (rooms_schema_fix.csv)

**Opțiunea 3: PowerShell (Windows)**
```powershell
# Set environment variables
$env:BASE_URL = "http://localhost:8080"
$env:ADMIN_EMAIL = "iulian.din@stud.acs.upb.ro"
$env:ADMIN_PASS = "Admin1234!"

# Login and get token
$loginResponse = Invoke-RestMethod -Uri "$env:BASE_URL/api/v1/auth/login" -Method POST -ContentType "application/json" -Body (@{
    email = $env:ADMIN_EMAIL
    password = $env:ADMIN_PASS
} | ConvertTo-Json)

$token = $loginResponse.accessToken

# Import data files
$headers = @{ Authorization = "Bearer $token" }
Invoke-RestMethod -Uri "$env:BASE_URL/api/v1/admin/import/users" -Method POST -Headers $headers -Form @{
    file = Get-Item "camin-backend/src/main/resources/seed/students_schema.csv"
}
```

### 4. Build Android APK

```bash
cd frontend-android-app

# Build debug APK
./gradlew assembleDebug

# APK location: 
# app/build/outputs/apk/debug/app-debug.apk

# Install on device/emulator
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 📱 User Demo - Complete Workflow

### Student Journey

1. **Login** cu credențiale:
   - Email: `tiberiu.matei@stud.acs.upb.ro`
   - Password: `Start123!`

2. **Dashboard** - vezi overview personal cu:
   - Camera curentă (dacă repartizat)
   - Plăți pending/overdue
   - Notificări și anunțuri

3. **My Room** - vezi camera și colegii:
   ```
   GET /api/v1/students/{id}/current-room
   ```

4. **Contracts & Payments**:
   ```bash
   # Contracts
   GET /api/v1/students/{id}/contracts
   
   # Payments cu status
   GET /api/v1/students/{id}/payments
   
   # Export PDF/CSV
   GET /api/v1/students/{id}/payments/export?format=pdf
   ```

5. **Report Issue** (Tickets):
   ```json
   POST /api/v1/tickets
   {
     "category": "MAINTENANCE",
     "title": "Broken sink",
     "description": "Sink is leaking water...",
     "priority": "HIGH"
   }
   ```

6. **Forum & Social**:
   ```bash
   # Browse categories
   GET /api/v1/forum/categories
   
   # Read threads
   GET /api/v1/forum/categories/{id}/threads
   
   # Join discussion
   POST /api/v1/forum/threads/{id}/posts
   ```

7. **Events & Announcements**:
   ```bash
   # See upcoming events
   GET /api/v1/events?from=2024-12-01T00:00:00
   
   # Join event
   POST /api/v1/events/{id}/signup
   {"status": "GOING"}
   
   # Check announcements
   GET /api/v1/announcements
   ```

### Admin Journey

1. **Login** admin:
   - Email: `iulian.din@stud.acs.upb.ro`
   - Password: `Admin1234!`

2. **Dashboard** - KPI overview:
   ```bash
   GET /api/v1/admin/dashboard
   ```
   Răspuns:
   ```json
   {
     "students": {"total": 2500, "active": 2450},
     "rooms": {"total": 742, "occupied": 450, "occupancyPct": 60.6},
     "requests": {"submitted": 1860, "approved": 450},
     "tickets": {"open": 3, "inProgress": 2},
     "payments": {"overdueCount": 15, "overdueAmount": 4500.0},
     "events": {"upcoming7d": 2},
     "latest": {...}
   }
   ```

3. **AI Repartizare**:
   ```bash
   # Create batch pentru P22, male students
   POST /api/v1/ai/batches
   {
     "dormId": 1,
     "gender": "M", 
     "algo": "BASELINE"
   }
   
   # Review proposals
   GET /api/v1/ai/batches/{id}/proposals
   
   # Accept/reject proposals
   POST /api/v1/ai/proposals/{id}/decide
   {"decision": "ACCEPT"}
   
   # Commit assignments → create contracts & payments
   POST /api/v1/ai/batches/{id}/commit
   ```

4. **Ticket Management**:
   ```bash
   # View all tickets
   GET /api/v1/admin/tickets?status=OPEN&page=0&size=20
   
   # Update status
   PUT /api/v1/admin/tickets/{id}/status
   {"status": "IN_PROGRESS"}
   
   # Export CSV report
   GET /api/v1/admin/tickets/export?from=2024-01-01&to=2024-12-31
   ```

## 🤖 AI Recommendations Demo

Sistemul oferă 3 tipuri de recomandări AI:

### 1. Event Recommendations
```bash
GET /api/v1/ai/recommendations/events?studentId=2&limit=5
```
**Algoritm**: Content-based filtering pe tag-uri + user preferences

**Exemplu răspuns**:
```json
[
  {
    "itemId": 1,
    "title": "Gaming Night - CS2 Tournament", 
    "score": 0.85,
    "reasons": {
      "overlapTags": ["gaming", "esports"],
      "fromPreferences": {"sociability": "high"},
      "popularity": 0.7,
      "recency": 0.9
    }
  }
]
```

### 2. Forum Thread Recommendations
```bash
GET /api/v1/ai/recommendations/threads?studentId=2&limit=5
```
**Algoritm**: Topic similarity + user activity patterns

### 3. Roommate Compatibility 
```bash
GET /api/v1/ai/recommendations/roommates?studentId=2&dormId=1&gender=M&limit=10
```
**Algoritm**: L1/L2 distance pe preference profiles (cleanliness, quiet_hours, smoker, etc.)

**Exemplu răspuns**:
```json
[
  {
    "itemId": 15,
    "title": "Alexandru Bălan",
    "score": 0.92,
    "reasons": {
      "fromPreferences": {
        "cleanliness": "match",
        "quiet_hours": "similar", 
        "smoker": "compatible"
      },
      "compatibilityScore": 0.92
    }
  }
]
```

## 🎪 Forum & Events Demo

### Forum Usage
1. **Browse Categories**: General, Events, Support
2. **Create Thread**: "Gaming tournament organization"
3. **Post Reply**: Participate în discussions
4. **Admin Moderation**: Lock/Pin threads

### Events Workflow
1. **Admin creates** event cu tags: `["gaming", "tournament", "prizes"]`
2. **Students browse** upcoming events
3. **Join event** cu status: GOING/INTERESTED/CANCELLED
4. **Capacity tracking** - event limited la 20 participants

### Announcements
- **Cafeteria winter schedule**
- **Hot water maintenance notices**  
- **Photo contest announcements**

## 📊 Issue Reporting (Tickets) Demo

### Create Ticket
```bash
POST /api/v1/tickets
{
  "category": "MAINTENANCE",
  "title": "Internet connection problems",
  "description": "WiFi is very slow and disconnects frequently",
  "priority": "HIGH"
}
```

### Admin Response Flow
1. **Admin sees** ticket în dashboard
2. **Updates status** la IN_PROGRESS  
3. **Adds comment**: "IT team has been notified"
4. **Student receives** notification
5. **Ticket resolved** → status RESOLVED

### Categories Available
- `MAINTENANCE` - plumbing, electrical, internet
- `CLEANING` - common areas, bathrooms
- `NOISE` - loud music, disturbances  
- `SECURITY` - locks, access cards
- `OTHER` - general issues

## 🔧 Development & Testing

### Smoke Tests

Rulează testele pentru a verifica funcționalitatea:

```bash
# Backend smoke tests
cd camin-backend
./mvnw test

# API endpoint tests cu PowerShell
./test_ai_endpoints.ps1
./test_tickets_endpoints.ps1
```

**Exemple de teste**:
```bash
# Test tickets
curl -H "Authorization: Bearer $TOKEN" \
  "$BASE_URL/api/v1/tickets/mine"

# Test AI recommendations  
curl -H "Authorization: Bearer $TOKEN" \
  "$BASE_URL/api/v1/ai/recommendations/events?studentId=2"

# Test forum
curl -H "Authorization: Bearer $TOKEN" \
  "$BASE_URL/api/v1/forum/categories"
```

### Database Verification

```sql
-- Check seed data
SELECT COUNT(*) FROM users WHERE role = 'STUDENT';  -- Should be ~2500
SELECT COUNT(*) FROM housing_requests WHERE status = 'SUBMITTED';  -- Should be ~1860
SELECT COUNT(*) FROM rooms;  -- Should be ~742
SELECT COUNT(*) FROM events;  -- Should be 5+
SELECT COUNT(*) FROM tickets;  -- Should be 8+
```

### Performance Notes

- **Caching**: Dashboard KPI-uri cached 45s cu Caffeine
- **Pagination**: Toate listările cu limit 50 max
- **Rate limiting**: Tickets creation 5/hour per student
- **Optimistic locking**: AI batch commits cu room assignment locking

## 📂 Project Structure

```
aplicatie-camin/
├── camin-backend/                 # Spring Boot backend
│   ├── src/main/java/
│   │   ├── config/               # Security, CORS, Cache
│   │   ├── controller/           # REST endpoints  
│   │   ├── service/              # Business logic
│   │   ├── repository/           # JPA repositories
│   │   └── model/                # JPA entities
│   ├── src/main/resources/
│   │   ├── db/migration/         # Flyway migrations
│   │   └── seed/                 # CSV seed data
│   └── pom.xml
├── frontend-android-app/          # Android native app
│   ├── src/main/java/
│   │   ├── ui/                   # Activities & Fragments
│   │   ├── network/              # Retrofit API clients
│   │   ├── model/                # DTOs & entities
│   │   └── data/                 # TokenStore & repos
│   └── build.gradle
├── docs/                          # Documentation
│   ├── TASKLOG.md               # Development progress
│   ├── DECISIONS.md             # Technical decisions
│   └── csv/                     # Backup seed data
├── Aplicatie_Camin_Postman_Collection.json  # API collection
└── README.md                     # This file
```

## 🎮 Demo Scenarios

### Scenario 1: Complete Student Onboarding
1. Import student via CSV
2. Student logs in first time → must change password
3. Student fills preferences profile  
4. Student submits housing request
5. Admin runs AI repartizare
6. Student gets assigned → contract & payments created
7. Student can see room & roommates

### Scenario 2: Social Engagement
1. Student browses forum categories
2. Student joins "Gaming tournament" thread
3. Student sees AI recommendation for CS2 event
4. Student signs up for event as "GOING"
5. Student gets roommate recommendations
6. Student reports maintenance issue via tickets

### Scenario 3: Admin Operations
1. Admin views dashboard KPIs
2. Admin imports new batch of students  
3. Admin creates announcement about schedule changes
4. Admin runs AI batch pentru male students în P22
5. Admin reviews și accepts AI proposals  
6. Admin commits assignments → 450 contracts created
7. Admin monitors tickets și updates status

## 📞 API Documentation

**Swagger UI**: http://localhost:8080/swagger-ui/index.html

**Postman Collection**: Import `Aplicatie_Camin_Postman_Collection.json`

**Key Endpoints**:
- `POST /api/v1/auth/login` - Autentificare
- `GET /api/v1/admin/dashboard` - Admin KPIs
- `POST /api/v1/ai/batches` - AI repartizare
- `GET /api/v1/ai/recommendations/*` - Recomandări AI
- `POST /api/v1/tickets` - Raportare probleme
- `GET /api/v1/forum/categories` - Forum social
- `GET /api/v1/events` - Evenimente

## 🐛 Troubleshooting

### Common Issues

**1. Backend won't start**
```bash
# Check MySQL connection
mysql -u root -p -e "SHOW DATABASES;"

# Check port 8080 not in use
netstat -tulpn | grep 8080
```

**2. Android build fails** 
```bash
# Clean & rebuild
./gradlew clean
./gradlew assembleDebug

# Check Android SDK path
echo $ANDROID_HOME
```

**3. Seed import fails**
```bash
# Check file paths in import_seed.sh
ls -la camin-backend/src/main/resources/seed/*.csv

# Check admin credentials
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"iulian.din@stud.acs.upb.ro","password":"Admin1234!"}'
```

**4. AI recommendations empty**
```bash
# Ensure students have preferences
SELECT COUNT(*) FROM preference_profiles;

# Ensure events have tags
SELECT title, tags FROM events WHERE tags IS NOT NULL;
```

### Support

Pentru probleme sau întrebări:
- Verifică `docs/TASKLOG.md` pentru istoricul development-ului
- Consultă `docs/DECISIONS.md` pentru deciziile tehnice
- Rulează smoke tests pentru debugging

---

## 🎉 Success Metrics

După rularea completă vei avea:
- ✅ **2500+ studenți** importați cu preferințe complete
- ✅ **742 camere** cu gender policy configurată  
- ✅ **1860+ cereri** de cazare SUBMITTED
- ✅ **Sistema de tickets** funcțional cu 8+ tickets seed
- ✅ **Forum activ** cu 3 categorii, 6 thread-uri, 20+ postări
- ✅ **5 evenimente** cu signup functionality  
- ✅ **AI recomandări** pentru events/threads/roommates
- ✅ **Android APK** funcțional cu Material 3 UI
- ✅ **Admin dashboard** cu KPI-uri real-time

**Ready for production!** 🚀
