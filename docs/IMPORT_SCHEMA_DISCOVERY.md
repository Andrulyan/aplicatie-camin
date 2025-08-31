# IMPORT SCHEMA DISCOVERY

## Overview
Acest document descrie exact ce headere CSV așteaptă fiecare importer din proiect, bazat pe analiza codului sursă și fișierelor CSV sample.

## 1. AdminImportService (Students/Users)

### Required Headers
- `email` - Email-ul studentului (trebuie să se termine cu @stud.acs.upb.ro)

### Optional Headers (cu default values)
- `fullName` - Numele complet (default: nu are, required în cod)
- `faculty` - Facultatea (default: "ACS")
- `field` - Specializarea (default: "IS")
- `studyLevel` - Nivelul de studii (default: "L")
- `year` - Anul de studiu (default: 1)
- `fundingType` - Tipul de finanțare (default: "BUDGET")
- `role` - Rolul utilizatorului (default: "STUDENT")
- `password` - Parola (default: "Start123!")
- `gender` - Genul (default: "M")
- `exemption` - Tipul de excepție (default: "none")
- `exemption_pct` - Procentul de excepție (default: 0)

### Aliasuri acceptate
- `gender`: "M", "MALE", "MASCULIN" → M; "F", "FEMALE", "FEMININ" → F
- `fundingType`: "BUDGET", "B" → BUDGET; "TAXA", "T" → TAXA
- `exemption`: "none", "niciuna" → none; "orfan1", "orfan_1" → orfan1; "orfan2", "orfan_2" → orfan2; "cadru_didactic", "cadru", "profesor" → cadru_didactic; "social", "sociala" → social

## 2. AdminImportRoomsService

### Required Headers
- `dormName` - Numele căminului
- `roomNumber` - Numărul camerei
- `type` - Tipul camerei (DOUBLE, SINGLE, etc.)
- `capacity` - Capacitatea camerei
- `roomGenderPolicy` - Politica de gen (MALE, FEMALE, MIXED)
- `monthlyRent` - Chiria lunară

### Optional Headers
- `address` - Adresa căminului
- `floor` - Etajul (default: null)
- `active` - Dacă camera este activă (default: true)
- `hasBathroom` - Dacă camera are baie (default: false)
- `hasKitchen` - Dacă camera are bucătărie (default: false)

### Note
- Serviciul creează automat căminul dacă nu există
- Actualizează camera dacă există deja (dormName + roomNumber)

## 3. AdminImportPreferencesService

### Required Headers
- `email` - Email-ul studentului (trebuie să existe în baza de date)

### Optional Headers (cu default values)
- `cleanliness` - Preferința de curățenie (default: 5, range: 1-10)
- `quiet_hours` - Preferința pentru orele de liniște (default: 5, range: 1-10)
- `smoker` - Dacă fumează (default: false)
- `ac_usage` - Preferința pentru AC (default: 5, range: 1-10)
- `sociability` - Preferința de sociabilitate (default: 5, range: 1-10)
- `bedtime` - Preferința pentru ora de culcare (default: 5, range: 1-10)
- `w_cleanliness` - Importanța curățeniei (default: 5, range: 1-10)
- `w_quiet_hours` - Importanța liniștii (default: 5, range: 1-10)
- `w_smoker` - Importanța fumatului (default: 5, range: 1-10)
- `w_ac_usage` - Importanța AC-ului (default: 5, range: 1-10)
- `w_sociability` - Importanța sociabilității (default: 5, range: 1-10)
- `w_bedtime` - Importanța orei de culcare (default: 5, range: 1-10)

### Aliasuri acceptate
- `smoker`: "true", "1", "yes", "da" → true; "false", "0", "no", "nu" → false

## 4. AdminImportRequestsService

### Required Headers
- `email` - Email-ul studentului (trebuie să existe în baza de date)

### Optional Headers (cu default values)
- `dormPref1` - Prima preferință de cămin (default: null)
- `dormPref2` - A doua preferință de cămin (default: null)
- `dormPref3` - A treia preferință de cămin (default: null)
- `roomSizePref` - Preferința pentru dimensiunea camerei (default: null)
- `medicalNote` - Nota medicală (default: null)
- `status` - Statusul cererii (default: "SUBMITTED")
- `backlogs` - Numărul de restanțe (default: 0)
- `continuity` - Dacă dorește continuitate (default: false)
- `medicalPriority` - Dacă are prioritate medicală (default: false)
- `created_at` - Data creării (default: now)

### Note
- Serviciul face UPSERT: update dacă există cerere pentru student, create dacă nu există
- Creează snapshot al preferințelor curente dacă există

## 5. AdminImportPricingService

### Required Headers
- `fundingType` - Tipul de finanțare (BUDGET sau TAXA)
- `basePrice` - Prețul de bază (trebuie să fie > 0)

### Aliasuri acceptate
- `fundingType`: "BUDGET", "B" → BUDGET; "TAXA", "T" → TAXA

### Note
- Serviciul face UPSERT: update dacă există policy pentru fundingType, create dacă nu există

## Concluzii

### Headere comune
- Toate serviciile folosesc `email` ca identificator principal
- Majoritatea câmpurilor sunt opționale cu valori default
- Doar câteva câmpuri sunt realmente required (email, numele camerei, etc.)

### Aliasuri existente
- Serviciile au deja implementate aliasuri pentru gen, tipul de finanțare, excepții
- Formatul este consistent: verifică multiple valori și mapează la enum-uri

### Compatibilitate
- Toate serviciile sunt backwards-compatible
- Nu există redenumiri de coloane care să rupă funcționalitatea existentă
