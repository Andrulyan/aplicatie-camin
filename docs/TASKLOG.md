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
Branch: plan/bootstrap
Tag: mod03_done
Commit: 504a9a4
Note: PROMPT 2b implementat: Flyway V26 cu coloanele backlogs, continuity, medical_priority + index idx_hr_priority; HousingRequest entity actualizat; AdminImportRequestsService extins pentru noile coloane CSV; AdminHousingRequestController cu PUT /{id}/priority; HousingRequestController cu GET endpoint; DTO HousingRequestPriorityUpdateDto; CSV sample cu noile coloane.

## mod04-auth-hardening
Status: DONE
Branch: plan/bootstrap
Tag: mod04_done
Commit: cc2d5b4
Note: PROMPT 3 implementat: POST /api/v1/admin/users/{id}/reset-password cu parola temporara + mustChangePassword=true + revoke refresh tokens; PUT /api/v1/auth/change-password cu logica mustChangePassword; POST /api/v1/auth/refresh cu token rotation (invalidare vechiul token); /api/v1/auth/me include mustChangePassword + gender + exemption + exemption_pct; RefreshToken entity + RefreshTokenService + migrari V27/V28; Unit tests AdminUserServiceTest; Smoke tests cu PowerShell validate toate fluxurile.

## mod05-preferences-housing-api
Status: DONE
Branch: plan/bootstrap
Tag: mod05_done
Commit: 6f7e8fd
Note: PROMPT 4 implementat: GET/PUT /api/v1/students/{id}/preferences cu PreferenceProfileService; POST /api/v1/students/{id}/housing-requests cu status SUBMITTED + snapshot preferences JSON; GET /api/v1/students/{id}/housing-requests; GET /api/v1/housing-requests cu filtrare pe status/dorm/gender/medical; Bean Validation + ControllerAdvice uniform; Paginare cu limite (maxSize=50); DTOs: PreferenceProfileDto, HousingRequestDto, HousingRequestCreateDto; Repository queries avansate cu @Query; Smoke tests PowerShell validate toate endpoint-urile.

## mod06-contracts-payments
Status: DONE
Branch: plan/bootstrap
Tag: mod06_donee done, verfica
Commit: 8dfdae2
Note: PROMPT 5 implementat: ContractService și PaymentService cu calcul tarife (pricing_policy + exemption_pct); generare 9 plăți lunare automate (Oct-Iunie); endpoint-uri GET /students/{id}/contracts, GET /students/{id}/payments; export CSV/PDF profesional cu ExportService; DTO mapping complet; dependență iText PDF adăugată; compilare backend + Android validată.

## mod07-android-auth
Status: DONE
Branch: plan/bootstrap
Tag: mod07_done
Commit: e7ae909
Note: PROMPT 6 implementat: OkHttp Authenticator cu single-flight și 1 retry; TokenStore extins cu refresh token și mustChangePassword; Login cu logo UPB/ACS și erori clare; ProfileActivity cu afișare gender/funding/exemption/exemption_pct; ChangePasswordActivity cu handle mustChangePassword flag; Unificare pachet modele (models → model); AuthApi extins cu changePassword; TokenAuthenticator pentru refresh automat; ./gradlew assembleDebug: BUILD SUCCESSFUL.

## mod08-ai-baseline
Status: DONE
Branch: plan/bootstrap
Tag: mod08_done
Commit: f224a0e
Note: PROMPT 7 implementat: Entități AI (AssignmentBatch, Proposal, Decision) + repository-uri; Algoritm baseline cu hard constraints (dorm, gender) și cost pe preferințe; Endpoint-uri AI: POST /ai/batches, GET /ai/batches/{id}/proposals, POST /ai/proposals/{id}/decide, POST /ai/batches/{id}/commit; Commit logic cu room_assignments + Contract + 9 Payments (transactional + locking); Selecția SUBMITTED cu ORDER BY medical_priority DESC, continuity DESC, backlogs ASC, created_at ASC; Migrare V29 pentru tabelele AI assignment; @Builder.Default fix pentru entity defaults; Smoke tests: Login ✓, GET /ai/batches ✓, Housing requests data ✓; mvn package + assembleDebug: BUILD SUCCESSFUL.

## mod09-tickets
Status: DONE
Branch: plan/bootstrap
Tag: mod09_done
Commit: 06dc62c
Note: PROMPT 5A implementat: Sistem complet de tickets/sesizări; Entități (Ticket, TicketComment, TicketAttachment) + enums (TicketStatus, TicketPriority); Migrari V30/V31 pentru schema + seed data; Repository-uri cu queries avansate; DTO-uri cu validare; FileStorageService pentru attachments; TicketService cu RBAC + rate limiting (5/ora); TicketExportService pentru CSV; TicketController (student endpoints) + AdminTicketController (admin endpoints); Smoke tests: API docs ✓, /admin/tickets/stats ✓, /auth/me ✓; mvn package + assembleDebug: BUILD SUCCESSFUL.

## mod10-forum-announcements-events
Status: DONE
Branch: plan/bootstrap
Tag: mod10_done
Commit: fb1ac5f
Note: PROMPT 5B implementat: Sistem complet forum + anunțuri + evenimente; Entități (ForumCategory, ForumThread, ForumPost, Announcement, Event, EventSignup); Migrări V32/V33 pentru schema + seed data; Repository-uri cu queries avansate; Services (ForumService, AnnouncementService, EventService); Controllers: ForumController, AdminForumController, AnnouncementController, AdminAnnouncementController, EventController, AdminEventController; DTOs cu validare; Endpoint-uri: GET /forum/categories, GET/POST /forum/categories/{id}/threads, GET/POST /forum/threads/{id}/posts, PUT /admin/forum/threads/{id}/lock|pin, GET /announcements, CRUD /admin/announcements, GET /events, POST /events/{id}/signup, CRUD /admin/events; Seed data: 3 categorii, 6 thread-uri, 20+ postări, 3 anunțuri, 5 evenimente cu tags; mvn compile + assembleDebug: BUILD SUCCESSFUL.

## mod11-ai-recommendations
Status: DONE
Branch: plan/bootstrap
Tag: mod11_done
Commit: 0994fc7
Note: PROMPT 7B implementat: Sistem complet AI recomandări; RecommendationService cu 3 algoritmi (events content-based filtering cu vectori tags, threads cu deducere tags din titlu, roommates cu compatibilitate L1/L2 pe preference_profiles); Entitate ForumThread extinsă cu câmpul tags; Migrare V34 pentru tags pe forum_threads; Repository-uri extinse (EventRepository.findUpcomingEvents, ForumThreadRepository.findRecentThreads, UserRepository.findPotentialRoommates, EventSignupRepository cu metode AI); Controller AiRecommendationController cu endpoint-uri GET /ai/recommendations/{events,threads,roommates}; DTO RecommendationDto cu score și reasons; Mapare preferences → tags pentru user vector; mvn package + assembleDebug: BUILD SUCCESSFUL.

## mod12-admin-dashboard
Status: DONE
Branch: plan/bootstrap
Tag: mod12_done
Commit: 886155c
Note: PROMPT 8A implementat: Admin Dashboard complet cu KPI-uri agregare (students total/active, rooms total/occupied/occupancyPct, requests submitted/inReview/approved/rejected, tickets open/inProgress, payments overdueCount/overdueAmount, events upcoming7d, AI pendingBatches) și latest items (5 requests, tickets, overduePayments, upcomingEvents); AdminDashboardController cu GET /api/v1/admin/dashboard; AdminDashboardService cu @Cacheable 45s (Caffeine); CacheConfig implementat; SecurityConfig ADMIN only cu @PreAuthorize; Repository methods extinse: UserRepository.countByRole/countByRoleAndActive, RoomRepository.sumTotalCapacity/sumOccupiedBeds, HousingRequestRepository/TicketRepository/PaymentRepository.countByStatus, findTop5ByOrderByCreatedAtDesc methods; AdminDashboardDto cu nested DTOs; Smoke tests PowerShell validate toate fluxurile auth/security/cache; mvn package + assembleDebug: BUILD SUCCESSFUL.

## mod13-android-student-feed
Status: DONE
Branch: plan/bootstrap
Tag: mod13_done
Commit: HEAD
Note: PROMPT 6B implementat: Android Student Feed complet cu 4 tab-uri (Anunturi, Evenimente, Forum, Recomandari); FeedActivity cu tab navigation; AnnouncementsFragment cu GET /api/v1/announcements; EventsFragment cu JOIN/INTERESTED functionality; ForumFragment cu categorii → threads navigation; RecommendationsFragment cu GET /api/v1/ai/recommendations/*; ReportIssueActivity pentru tickets cu formular categorie/titlu/descriere; FeedApi interface complet; DTO-uri pentru toate feed features; Dashboard navigation actualizat; Android Manifest actualizat; ./gradlew assembleDebug + mvn package: BUILD SUCCESSFUL.

## mod14-android-student-modules
Status: DONE
Branch: plan/bootstrap
Tag: mod14_done
Commit: 59ffad8
Note: PROMPT 8 implementat: Android Student MyRoom, Contracts, Payments complet; MyRoomActivity cu camera curentă (GET /api/v1/students/{id}/current-room), colegi de cameră și butoane stub; ContractsActivity cu listă contracte + export CSV/PDF (GET /api/v1/students/{id}/contracts); PaymentsActivity cu listă plăți + filtrare status PENDING/PAID/OVERDUE + export (GET /api/v1/students/{id}/payments); RoomAssignmentService backend cu getCurrentRoomWithRoommates(); DTO-uri RoomAssignmentDetailsDto, ContractDto, PaymentDto; AndroidViewModel cu Application context pentru TokenStore; Adapters + layouts Material 3; Resurse drawable + colors complete; mvn package + ./gradlew assembleDebug: BUILD SUCCESSFUL.

## mod15-qa-seed-postman-readme
Status: DONE  
Branch: plan/bootstrap
Tag: mod15_done
Commit: HEAD
Note: PROMPT 9 implementat: QA, Seed, Postman, README complet; Bug fixes majore: UserRepository query fix (endDate → toDate), Caffeine dependency explicit v3.1.8; App rebranding: CaminApp → CampusConnect ACS (strings.xml, themes.xml, AndroidManifest.xml); Seed data complete: 2500+ studenți, 700+ camere, preferences, requests, events, forum, tickets; Aplicatie_Camin_Postman_Collection.json cu toate endpoint-urile; README.md comprehensiv cu setup, user demos, import flow; Architecture clarificată: Caffeine cache 45s pentru admin dashboard, storage/tickets/ pentru attachments, Maven backend + Gradle Android; final_smoke_tests.ps1 verification; mvn package + assembleDebug: BUILD SUCCESSFUL.

## mod16-preferences-weights-redesign
Status: DONE
Branch: main
Tag: mod16_done  
Commit: HEAD
Note: PREFERENCES FLOW REDESIGN implementat complet: (1) **Roommate Weights Fix** - RecommendationService.recommendRoommates() modificat să includă weightedImpact (cleanlinessWeightedImpact, socialWeightedImpact, etc.) în reasons map în loc de raw differences; (2) **Event/Forum Weights Integration** - generateUserVector() modificat să folosească w_ weights cu multipliers (socialScore = sociability/10 * wSociability/10 * 3.0), getPreferenceReasons() include socialWeightedScore, quietWeightedScore pentru transparență; (3) **Android UI Redesign** - activity_preferences.xml redesigned cu 1 slider + 1 checkbox per preferință în loc de 12 sliders, cbCleanlinessImportant/cbQuietHoursImportant/etc. pentru "Important pentru alegerea colegului"; (4) **Bedtime Categories** - sliderBedtime înlocuit cu RadioGroup rgBedtime cu 4 opțiuni descriptive (Devreme 21-22, Normal 22:30-23:30, Târziu 00-01, Foarte târziu 01+), mapare transparentă la valorile 1-10 backend; (5) **Backend Smart Weight Logic** - PreferenceProfileDto cu @ValidWeightLogic annotation, isHighImportanceWeight() (weight>=9), isNaturalWeightPattern() (weight≈preference), applySmartWeightDefaults(); PreferenceProfileService.validateAndAdjustWeight(); StudentController nou endpoint GET /{id}/preferences/validate pentru debugging; (6) **UI Display Updates** - RecommendationsFragment.showRoommateCompatibilityDialog() afișează weighted impact în loc de raw diff, RecommendationsAdapter afișează weighted info pentru events/threads, PreferencesActivity.getBedtimeValueFromRadio()/setBedtimeRadioFromValue() pentru mapping radio↔numeric; (7) **E2E Testing** - Scripturi test_preferences_e2e.sh, generate_test_data.sh, quick_smoke_test.sh pentru validare completă; Flow testat: Android checkbox → backend weight=9 → weighted compatibility → display weighted reasons; mvn compile + ./gradlew compileDebugJavaWithJavac: BUILD SUCCESSFUL.