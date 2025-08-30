# TASKLOG — Aplicatie Camin

## mod00-planning
Status: DONE
Branch: plan/bootstrap
Tag: mod00_done
Commit: 3fb4dde
Note: Confirmat planul pe module, DECISIONS stabilite, MCP configurat.

## mod01-db
Status: DONE
Branch: main (branch-ul folosit pentru migrări)
Tag: mod01_done
Commit: 3fb4dde
Note: Migrari V13..V25 + entitati JPA (gender/exemption, pricing_policy, preference_profiles, housing_requests, contracts, payments, room_assignments, indexuri/unique).

## mod02-import-csv
Status: DONE
Branch: plan/bootstrap
Tag: mod02_done
Commit: 33702fc
Note: AdminImportService extins cu gender, exemption, exemption_pct; AdminImportPreferencesService, AdminImportRequestsService, AdminImportPricingService implementate; endpoint-uri POST /api/v1/admin/import/{users,preferences,requests,pricing}; fișiere CSV sample în resources/seed/.

## mod03-priority-fields
Status: DONE
Branch: main
Tag: mod03_done
Commit: [commit_hash]
Note: PROMPT 2b implementat: Flyway V26 cu coloanele backlogs, continuity, medical_priority + index idx_hr_priority; HousingRequest entity actualizat; AdminImportRequestsService extins pentru noile coloane CSV; AdminHousingRequestController cu PUT /{id}/priority; HousingRequestController cu GET endpoint; DTO HousingRequestPriorityUpdateDto; CSV sample cu noile coloane.
