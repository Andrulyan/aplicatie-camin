=== PROMPT 2 — Import CSV extins ===
TASK:
- Extinde AdminImportService: users => gender, exemption, exemption_pct (map tolerant).
- AdminImportPreferencesService: preferences.csv (email, cleanliness, quiet_hours, smoker, ac_usage, sociability, bedtime, w_*).
- AdminImportRequestsService: requests.csv (email, dormPref1, dormPref2, dormPref3, roomSizePref, medicalNote, status=SUBMITTED).
- AdminImportPricingService: pricing.csv (fundingType, basePrice) upsert.
Endpoints:
POST /api/v1/admin/import/students
POST /api/v1/admin/import/preferences
POST /api/v1/admin/import/requests
POST /api/v1/admin/import/pricing
Adauga in resources/seed/ fisiere sample si ruleaza importul.
DONE cand datele apar corect in DB.
