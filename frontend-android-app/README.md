# Camin Android App

Aplicatie Android pentru administrarea caminelor studentesti, implementata cu arhitectura MVVM si Retrofit.

## Caracteristici

- **Autentificare**: Login/Register cu validare
- **Arhitectura MVVM**: ViewModel + LiveData + Repository
- **Network**: Retrofit + OkHttp cu interceptor pentru token
- **Flavors**: Mock, Dev, Prod pentru diferite medii
- **Utilitar Gender Policy**: Verificare politica de gen pentru camere
- **Role-based UI**: Interfete diferite pentru ADMIN, MANAGER, STUDENT

## Structura Proiectului

```
com.proiect.camin/
├── data/
│   ├── TokenStore.java          # Gestionare token-uri SharedPreferences
│   └── AuthRepository.java      # Repository pentru autentificare
├── model/
│   ├── Dorm.java               # Model camin (P3, P5, P6, P22, P16)
│   ├── Room.java               # Model camera cu referinta la camin
│   ├── Student.java            # Model student cu gen si an
│   ├── Bed.java                # Model pat
│   └── dto/                    # DTO-uri pentru API
│       ├── LoginReq.java
│       ├── LoginRes.java
│       ├── UserDto.java
│       ├── RegisterReq.java
│       └── TokenRes.java
├── network/
│   ├── AuthApi.java            # Interfata API autentificare
│   ├── AuthInterceptor.java    # Interceptor pentru token
│   ├── RetrofitProvider.java   # Configurare Retrofit
│   └── mock/
│       └── FakeAuthApi.java    # Mock API pentru flavor mock
├── ui/
│   ├── splash/
│   │   ├── SplashActivity.java # Routing initial
│   │   └── activity_splash.xml
│   ├── login/
│   │   ├── LoginActivity.java  # Ecran autentificare
│   │   ├── LoginViewModel.java # ViewModel login
│   │   └── activity_login.xml
│   ├── register/
│   │   ├── RegisterActivity.java # Ecran inregistrare
│   │   ├── RegisterViewModel.java # ViewModel register
│   │   └── activity_register.xml
│   ├── dashboard/
│   │   ├── DashboardActivity.java # Dashboard principal
│   │   └── activity_dashboard.xml
│   └── components/
│       └── CaminSelectorView.java # Selector camin reutilizabil
└── util/
    └── GenderPolicy.java       # Utilitar verificare politica gen
```

## Flavors

### Mock
- Base URL: `http://10.0.2.2:8080`
- Foloseste `FakeAuthApi` pentru testare
- Credentiale demo:
  - `admin@camin.ro` / `Admin123!` → ADMIN
  - `manager@camin.ro` / `Manager123!` → MANAGER
  - `student@camin.ro` / `Student123!` → STUDENT

### Dev
- Base URL: `http://10.0.2.2:8080`
- Conectare la backend local

### Prod
- Base URL: `https://api.camin.ro`
- Conectare la backend de productie

## URL-uri API

- **Emulator**: `http://10.0.2.2:8080`
- **Genymotion**: `http://10.0.3.2:8080`
- **Dispozitiv fizic**: `http://<IP_PC>:8080`

## Endpoint-uri

- `POST /api/auth/login` - Autentificare
- `POST /api/auth/register` - Inregistrare
- `GET /api/auth/me` - Informatii utilizator curent
- `POST /api/auth/refresh` - Refresh token

## Politica de Gen (@verificare gender policy)

Utilitarul `GenderPolicy` verifica daca un student poate fi atribuit unei camere:

```java
GenderPolicy.Policy policy = new GenderPolicy.Policy(false, Arrays.asList("male"));
GenderPolicy.Check result = GenderPolicy.verificareGenderPolicy(policy, "female");
// result.ok = false, result.reason = "Camera nu permite acest gen"
```

## Build & Dependinte

```gradle
dependencies {
    implementation "androidx.appcompat:appcompat:1.7.0"
    implementation "androidx.lifecycle:lifecycle-viewmodel:2.8.4"
    implementation "androidx.lifecycle:lifecycle-livedata:2.8.4"
    implementation "com.google.android.material:material:1.12.0"
    implementation "com.squareup.retrofit2:retrofit:2.11.0"
    implementation "com.squareup.okhttp3:okhttp:4.12.0"
}
```

## ViewBinding

Activ in `build.gradle`:
```gradle
android {
    buildFeatures {
        viewBinding true
    }
}
```

## Testare

```bash
# Rulare teste unitare
./gradlew test

# Rulare teste instrumentate
./gradlew connectedAndroidTest
```

## TODO-uri

- [ ] Implementare ForgotPasswordActivity
- [ ] Implementare ResetPasswordActivity
- [ ] Implementare VerifyEmailActivity
- [ ] Implementare StudentsActivity
- [ ] Implementare RoomsActivity
- [ ] Implementare SettingsActivity
- [ ] Implementare functionalitate Delete/Edit Room cu referinta camin
- [ ] Implementare flux "Occupy bed" cu verificare politica gen

## Note

- Codul nu contine diacritice (conform cerintelor)
- Validari implementate in Java (fara librarii suplimentare)
- Interceptor de token adauga automat `Authorization: Bearer <token>`
- Mock flavor permite testarea fara backend
- Structura pregatita pentru extindere cu functionalitati noi
