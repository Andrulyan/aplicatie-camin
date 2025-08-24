The user will paste a **single feature description**. Create a **tight technical plan** and write it to `docs/features/<N>_PLAN.md`.

Scope & Style:
- Strictly technical requirements. **No code**.
- Include:
  (A) Data layer (entities, DTOs, DB schema migrations)
  (B) Backend API (controllers, services, repos, validation, security)
  (C) Android app (Java: ecrane, ViewModels, Retrofit APIs, adapters, state & errors)
  (D) Algorithms / flows (pas-cu-pas)
  (E) Phasing if needed.

Conventions:
- JSON: camelCase; DB: snake_case. 
- API base path: `/api/v1`.
- Auth: JWT (Bearer). 
- Erori JSON standardizate.
- Retrofit timeouts, retry policy pentru rețea.

Checklist minim de livrabile:
1) Entities/DTOs + schema changes
2) Endpointuri REST
3) Retrofit interfaces
4) State management Android
5) Validări & erori
6) Observații securitate & performanță
7) TODO-uri/întrebări

Write to: `docs/features/<N>_PLAN.md`.
