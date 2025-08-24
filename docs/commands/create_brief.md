Please create a concise PRODUCT_BRIEF for the mobile app described below and write it to `docs/PRODUCT_BRIEF.md`.

Context:
- App: “Aplicație mobilă pentru administrarea căminelor studențești din ACS și rețea socială internă”.
- Stack: Android (Java, Android Studio) + Spring Boot (IntelliJ IDEA), DB: MySQL, API: REST + Retrofit (client Android). Push/Auth: optional Firebase.
- Constrângeri de business: diferențiere buget/taxă; excepții (orfan, cadre didactice etc. plătesc 0); admin poate ajusta tarife; reguli ACS pentru repartizare & continuitate.
- Funcționalități principale:
  1) Administrare cămine/camere (alocare, vizualizare capacitate), contracte, plăți.
  2) Raportare mentenanță + tracking rezolvare; feedback moderat de admin.
  3) Social: forum per cămin, buy/sell, evenimente, mesaje private & grup restrâns.
  4) Siguranță: buton de panică, raportare incidente, hărți evacuare.
- Detalii capacitate & structură cămine P3, P5, P6, P16, P22 – include-le la nivel de “Overview & Constraints” (nu intra în granularități de cameră în brief).

Your output should include:
1) Project overview / description (max 6-8 linii)
2) Target audience (1-2 linii)
3) Primary benefits / features (listă scurtă)
4) High-level tech/architecture (Android Java + Retrofit ↔ Spring Boot + MySQL; opțional Firebase)
5) Risks & constraints (1-2 linii).

Use as factual sources the attached spec: `@Aplicatie mobile Java sau Kotlin despre administrarea caminelor studentesti si retea sociala interna.docx`.

Write to: `docs/PRODUCT_BRIEF.md`.
