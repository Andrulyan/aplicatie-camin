=== PROMPT 3 — Auth hardening (reset + change + refresh rotation) ===
TASK:
- POST /api/v1/admin/users/{id}/reset-password -> parola temporara, mustChangePassword=true, revoke refresh tokens.
- PUT  /api/v1/auth/change-password {oldPassword?, newPassword} -> daca mustChangePassword=true nu cere oldPassword.
- POST /api/v1/auth/refresh -> access+refresh NOI, invalideaza refresh-ul vechi.
- /api/v1/auth/me -> include mustChangePassword, gender, exemption, exemption_pct.
- SecurityConfig: permitAll pe login/refresh/swagger.
Unit tests minime la reset service. Smoke test cu curl. DONE cand toate fluxurile merg.

- verifica ce sa facut si ce nu din astea de sus
