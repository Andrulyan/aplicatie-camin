# AI Coding 101 – Prompturi adaptate pentru Android (Java) + Spring Boot

## 1) Scriere cod nou
Exemplu – Autentificare JWT end-to-end:
- Backend (Spring Boot): /auth/register, /login, /refresh; User, Role, JWT utils.
- Android: ecran Login/Register; Retrofit service; token storage.

## 2) Modificarea codului existent
Refactor:
- Separă validarea, DTO mapping, service calls.
- Extrage utilitare/adapters.

## 3) Troubleshooting
Fii specific: paste logs backend + Android.

## 4) Învățare / clarificări
Explain line by line (JWT, Retrofit).

---
### Reguli globale
- JSON camelCase, DB snake_case.
- JWT, erori standardizate.
- **Fără diacritice în cod**.
- În Android: tratează 401/403/5xx, timeouts, retries.
