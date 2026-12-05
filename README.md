# FitTracker

Aplikacja mobilna na Androida do planowania i rejestrowania treningów. Pozwala tworzyć plany treningowe (ręcznie lub z pomocą generatora), prowadzić dziennik wykonanych treningów, śledzić aktywność biegową i rowerową z GPS oraz analizować postępy.

> **Autor:** Jan Kuliński 95402 Szymon Hącel 93850
>
> **Repozytorium Git:** https://github.com/JankoooGH/FitTracker

## Spis treści

1. [Cel i zakres aplikacji](#1-cel-i-zakres-aplikacji)
2. [Specyfikacja wymagań](#2-specyfikacja-wymagań)
3. [Architektura aplikacji](#3-architektura-aplikacji)
4. [Diagram przypadków użycia](#4-diagram-przypadków-użycia)
5. [Model bazy danych](#5-model-bazy-danych)
6. [Zrzuty ekranu](#6-zrzuty-ekranu)
7. [Wykorzystane biblioteki i technologie](#7-wykorzystane-biblioteki-i-technologie)
8. [Instrukcja instalacji i uruchomienia](#8-instrukcja-instalacji-i-uruchomienia)
9. [Testy i ich wyniki](#9-testy-i-ich-wyniki)
10. [Prezentacja działającej aplikacji](#10-prezentacja-działającej-aplikacji)
11. [Bezpieczeństwo, dostępność i ograniczenia](#11-bezpieczeństwo-dostępność-i-ograniczenia)

---

## 1. Cel i zakres aplikacji

### Cel

Celem projektu jest zaprojektowanie, zaimplementowanie, przetestowanie i udokumentowanie zaawansowanej aplikacji mobilnej na platformę Android. FitTracker pomaga osobie trenującej zaplanować treningi, zapisywać wykonane serie i obciążenia oraz obserwować postępy w czasie.

### Zakres funkcjonalny

| Moduł (ekran) | Zakres |
|---|---|
| **Logowanie i rejestracja** | Konto lokalne chronione hasłem, walidacja e-maila i hasła, opcja „Zapamiętaj mnie", wylogowanie z menu profilu (awatar z inicjałami użytkownika w nagłówku każdego ekranu) |
| **Dziennik** | Rozpoczęcie treningu z planu lub bez planu, zapis serii (powtórzenia, ciężar), podgląd poprzedniego wyniku ćwiczenia, historia treningów, podgląd i usuwanie wpisów, czyszczenie historii |
| **Plany** | Tworzenie, edycja i usuwanie planów, wybór ćwiczeń według partii ciała (7 kategorii), własne ćwiczenia, podgląd ćwiczenia z obrazem, generator planu na podstawie poziomu, celu, liczby dni, sprzętu i uwag |
| **Aktywność** | Śledzenie biegu lub jazdy na rowerze z GPS (dystans, czas, trasa), tryb demonstracyjny bez GPS, zapis aktywności do historii |
| **Statystyki** | Sumaryczny czas i dystans, statystyki tygodniowe, postęp w wybranym ćwiczeniu, przełącznik przypomnień |

### Poza zakresem

Synchronizacja z chmurą, logowanie przez konta zewnętrzne, współdzielenie planów między użytkownikami, powiadomienia push. Dane są przechowywane lokalnie na urządzeniu, osobno dla każdego konta.

---

## 2. Specyfikacja wymagań

### 2.1 Wymagania funkcjonalne

| ID | Wymaganie | Realizacja |
|---|---|---|
| FR-01 | Rejestracja i logowanie użytkownika | `AuthScreen`, `AuthPreferences`, `AuthValidator` |
| FR-02 | Walidacja formularzy (e-mail, hasło, powtórzenie hasła, nazwa planu, serie, powtórzenia, ciężar, godzina) | `AuthValidator`, `WorkoutPlansViewModel`, `JournalViewModel` |
| FR-03 | CRUD planów treningowych | `WorkoutPlansScreen`, `ExerciseRepository`, `WorkoutPlanDao` |
| FR-04 | Dodawanie, odczyt i usuwanie wpisów historii treningów | `JournalScreen`, `ActiveWorkoutScreen`, `CompletedWorkoutDao` |
| FR-05 | Generowanie planu treningowego na podstawie parametrów | `ExerciseRepository.generateAiPlan` |
| FR-06 | Śledzenie aktywności GPS oraz tryb demonstracyjny | `ActivityScreen`, `ActivityViewModel` |
| FR-07 | Statystyki i postęp w ćwiczeniach | `StatisticsScreen`, `StatisticsViewModel` |
| FR-08 | Wieloekranowy interfejs z nawigacją (min. 4 ekrany) | Navigation Compose: Dziennik, Plany, Aktywność, Statystyki + ekran logowania |
| FR-09 | Trwałość danych po ponownym uruchomieniu | Room (SQLite) |
| FR-10 | Oddzielne dane dla każdego użytkownika | filtrowanie po `userId` w każdym zapytaniu DAO |
| FR-11 | Obsługa błędów i komunikaty dla użytkownika | `Snackbar`, `try/catch` w ViewModelach, ekran błędu szyfrowania |
| FR-12 | Wyświetlanie obrazów ćwiczeń z sieci (z obsługą ładowania i błędu) | Coil 3 (`SubcomposeAsyncImage`, `coil-gif`) |

### 2.2 Wymagania niefunkcjonalne

| ID | Wymaganie | Realizacja |
|---|---|---|
| NFR-01 | Architektura MVVM, jednokierunkowy przepływ danych | `ViewModel` + `StateFlow`/`UiState`, repozytorium, DAO |
| NFR-02 | Jetpack Compose i Material Design 3 | `androidx.compose.material3`, motyw `FitTrackerTheme` |
| NFR-03 | Praca asynchroniczna poza wątkiem głównym | Kotlin Coroutines, `Flow`, funkcje `suspend`, Room |
| NFR-04 | Odporność na zmianę konfiguracji | `ViewModel`, `rememberSaveable`, nawigacja z zapisem stanu |
| NFR-05 | Responsywność (różne rozmiary ekranu) | `NavigationBar` na telefonach, `NavigationRail` na szerokich ekranach (`WindowSizeClass`), ograniczona szerokość treści |
| NFR-06 | Bezpieczeństwo danych | hasła: PBKDF2 z solą, sesja w `EncryptedSharedPreferences`, `allowBackup=false` |
| NFR-07 | Dostępność | opisy elementów interaktywnych (`contentDescription`), minimalne obszary dotyku 48 dp, kolory sprawdzone pod kątem kontrastu |
| NFR-08 | Czytelny i modularny kod | podział na pakiety `data`, `model`, `ui`, `util` |
| NFR-09 | Testowalność | wstrzykiwanie repozytorium przez fabrykę ViewModeli, testy jednostkowe i UI |
| NFR-10 | Wersje Androida | `minSdk 29`, `targetSdk 37` |

---

## 3. Architektura aplikacji

Aplikacja stosuje wzorzec **MVVM** z repozytorium i lokalną bazą danych Room.

```mermaid
flowchart TB
    subgraph UI["Warstwa UI (Jetpack Compose + Material 3)"]
        MA[MainActivity]
        AS[AuthScreen]
        HS["HomeScreen<br/>(NavHost, NavigationBar / NavigationRail)"]
        JS[JournalScreen<br/>ActiveWorkoutScreen]
        WS[WorkoutPlansScreen]
        ACS[ActivityScreen]
        SS[StatisticsScreen]
    end

    subgraph VM["Warstwa prezentacji (ViewModel + StateFlow)"]
        F[FitTrackerViewModelFactory]
        JVM[JournalViewModel]
        WVM[WorkoutPlansViewModel]
        AVM[ActivityViewModel]
        SVM[StatisticsViewModel]
    end

    subgraph DATA["Warstwa danych"]
        APP[FitTrackerApp]
        REPO[ExerciseRepository]
        CAT["ExerciseCatalog<br/>(statyczny katalog ćwiczeń)"]
        AUTH["AuthPreferences + AuthValidator<br/>(EncryptedSharedPreferences, PBKDF2)"]
        subgraph ROOM["Room"]
            DB[(AppDatabase)]
            PD[WorkoutPlanDao]
            CD[CompletedWorkoutDao]
        end
    end

    EXT1[(Obrazy ćwiczeń<br/>przez HTTP, Coil)]
    EXT2[(GPS<br/>LocationManager)]

    MA --> AS
    MA --> HS
    HS --> JS & WS & ACS & SS
    JS --> JVM
    WS --> WVM
    ACS --> AVM
    SS --> SVM
    F --> JVM & WVM & AVM & SVM
    F --> APP
    APP --> REPO
    JVM & WVM & AVM & SVM --> REPO
    REPO --> PD & CD
    PD & CD --> DB
    REPO --> CAT
    AS --> AUTH
    F --> AUTH
    WS -. obrazy .-> EXT1
    AVM -. lokalizacja .-> EXT2
```

### Zasady architektury

- **UI** jest bezstanowe. Obserwuje `UiState` z ViewModelu i zgłasza do niego zdarzenia (jednokierunkowy przepływ danych).
- **ViewModel** zawiera logikę prezentacji i walidację, pracuje w `viewModelScope`, a stan udostępnia jako `StateFlow`.
- **Repozytorium** (`ExerciseRepository`) jest jedynym punktem dostępu do danych. Przyjmuje DAO i `userId` w konstruktorze, dzięki czemu można je testować z atrapą bazy.
- **Fabryka** (`FitTrackerViewModelFactory`) tworzy ViewModele z repozytorium przypisanym do zalogowanego użytkownika. ViewModele są kluczowane po `userId`, więc po zmianie konta nie zostają dane poprzedniego użytkownika.
- **Konta użytkowników** (hash hasła, sesja) są w `EncryptedSharedPreferences`. **Dane treningowe** są w Room.

### Struktura pakietów

```
pl.twojanazwa.fittracker
├── data
│   ├── local            # Room: encje, DAO, AppDatabase, konwertery, mappery
│   ├── AuthPreferences  # sesja i konta (szyfrowane)
│   ├── AuthValidator    # walidacja i hashowanie haseł
│   ├── ExerciseCatalog  # katalog ćwiczeń i partii ciała
│   └── ExerciseRepository
├── model                # modele domenowe (WorkoutPlan, CompletedWorkout, ...)
├── ui
│   ├── auth  home  journal  workout  activity  statistics
│   ├── theme            # kolory, typografia, FitTrackerTheme
│   └── FitTrackerViewModelFactory
├── util                 # UiText, userInitials
├── FitTrackerApp        # Application, dostęp do bazy i repozytorium
└── MainActivity
```

---

## 4. Diagram przypadków użycia

```mermaid
flowchart LR
    U((Użytkownik))

    subgraph Konto
        UC1[Zarejestrować konto]
        UC2[Zalogować się]
        UC3[Wylogować się]
    end

    subgraph Plany
        UC4[Utworzyć plan]
        UC5[Edytować plan]
        UC6[Usunąć plan]
        UC7[Wygenerować plan<br/>z parametrów]
        UC8[Obejrzeć ćwiczenie]
    end

    subgraph Dziennik
        UC9[Rozpocząć trening]
        UC10[Zapisać serię]
        UC11[Zakończyć trening]
        UC12[Przeglądać historię]
        UC13[Usunąć wpis / wyczyścić historię]
    end

    subgraph Aktywność
        UC14[Śledzić bieg / rower GPS]
        UC15[Użyć trybu demonstracyjnego]
    end

    subgraph Statystyki
        UC16[Przeglądać statystyki]
        UC17[Sprawdzić postęp w ćwiczeniu]
    end

    U --> UC1 & UC2 & UC3
    U --> UC4 & UC5 & UC6 & UC7 & UC8
    U --> UC9 & UC10 & UC11 & UC12 & UC13
    U --> UC14 & UC15
    U --> UC16 & UC17

    UC9 -. include .-> UC10
    UC11 -. include .-> UC12
    UC14 -. extend .-> UC15
```

---

## 5. Model bazy danych

Baza **Room (SQLite)**, nazwa `fittracker_database`, wersja 1, schemat eksportowany do `app/schemas/`. Konta użytkowników nie są w Room: ich hasła (jako hash z solą) i sesja trafiają do `EncryptedSharedPreferences`. Powiązanie z kontem zapewnia kolumna `userId` (e-mail).

```mermaid
erDiagram
    USER_ACCOUNT ||--o{ WORKOUT_PLANS : "userId"
    USER_ACCOUNT ||--o{ COMPLETED_WORKOUTS : "userId"

    USER_ACCOUNT {
        string email "klucz, EncryptedSharedPreferences"
        string passwordHash "PBKDF2 + sól"
        string name
    }

    WORKOUT_PLANS {
        string id PK
        string userId
        string title
        string dayOfWeek
        string time
        boolean isAiGenerated
        string aiDescription "nullable"
        int estimatedTimeMinutes
        string exercisesJson "lista WorkoutExercise"
    }

    COMPLETED_WORKOUTS {
        string id PK
        string userId
        string title
        string dateText
        int durationMinutes
        double volumeKg "nullable"
        double distanceKm "nullable"
        string loggedSetsJson "lista LoggedSet"
    }
```

- Listy ćwiczeń i serii są zapisywane jako JSON (Gson, konwertery Room) w kolumnach `exercisesJson` i `loggedSetsJson`.
- Każde zapytanie `SELECT` i `DELETE` jest zawężone do `userId`, więc użytkownicy nie widzą swoich danych nawzajem.
- Katalog ćwiczeń (7 partii ciała) jest statyczny, trzymany w kodzie (`ExerciseCatalog`), nie w bazie.

---

## 6. Zrzuty ekranu

> Uzupełnij po zrobieniu zrzutów z emulatora lub telefonu. Umieść pliki w `docs/screenshots/`.

| Logowanie | Dziennik | Aktywny trening |
|---|---|---|
| ![Logowanie](docs/screenshots/01-login.png) | ![Dziennik](docs/screenshots/02-journal.png) | ![Trening](docs/screenshots/03-active-workout.png) |

| Plany treningowe | Edycja planu | Podgląd ćwiczenia |
|---|---|---|
| ![Plany](docs/screenshots/04-plans.png) | ![Edycja](docs/screenshots/05-plan-edit.png) | ![Ćwiczenie](docs/screenshots/06-exercise-preview.png) |

| Aktywność GPS | Statystyki | Tryb szeroki (tablet) |
|---|---|---|
| ![Aktywność](docs/screenshots/07-activity.png) | ![Statystyki](docs/screenshots/08-statistics.png) | ![Tablet](docs/screenshots/09-tablet.png) |

---

## 7. Wykorzystane biblioteki i technologie

| Obszar | Technologia | Wersja | Zastosowanie |
|---|---|---|---|
| Język | Kotlin | 2.0.21 | całość kodu |
| Budowanie | Android Gradle Plugin, Gradle (Kotlin DSL), version catalog | AGP 9.4.1 | `gradle/libs.versions.toml` |
| UI | Jetpack Compose (BOM) | 2026.02.01 | interfejs deklaratywny |
| UI | Material Design 3 (`material3`, `material-icons-extended`) | z BOM | komponenty i motyw |
| UI | Compose Material3 Adaptive | 1.0.0 | `WindowSizeClass`, układ responsywny |
| Nawigacja | Navigation Compose | 2.8.5 | `NavHost`, zapis stanu zakładek |
| Architektura | Lifecycle ViewModel, Lifecycle Runtime | 2.8.7 / 2.9.4 | ViewModel, `viewModelScope` |
| Asynchroniczność | Kotlin Coroutines, `Flow`/`StateFlow` | — | praca poza wątkiem głównym, strumienie danych |
| Baza danych | Room (SQLite), KSP | 2.6.1 / 2.0.21-1.0.28 | trwałość danych |
| Serializacja | Gson | 2.10.1 | zapis list w kolumnach JSON |
| Bezpieczeństwo | AndroidX Security Crypto | 1.1.0 | `EncryptedSharedPreferences`, `MasterKey` AES-256 |
| Bezpieczeństwo | PBKDF2WithHmacSHA256 (JCA) | — | hashowanie haseł z solą |
| Obrazy | Coil 3 (`coil-compose`, `coil-network-okhttp`, `coil-gif`) | 3.1.0 | ładowanie obrazów i animowanych GIF-ów |
| Lokalizacja | `LocationManager` (GPS) | — | śledzenie aktywności |
| Testy jednostkowe | JUnit 4, kotlinx-coroutines-test, Turbine, MockK | 4.13.2 / 1.9.0 / 1.2.0 / 1.13.12 | testy logiki |
| Testy UI | Compose UI Test (`ui-test-junit4`), AndroidX Test, Espresso | z BOM / 1.3.0 / 3.7.0 | testy interfejsu |

**SDK:** `minSdk 29` (Android 10), `targetSdk 37`, `compileSdk 37`.

---

## 8. Instrukcja instalacji i uruchomienia

### Wymagania

- Android Studio w aktualnej stabilnej wersji (zgodnej z AGP 9.4.1)
- JDK 17 lub nowszy (wbudowany w Android Studio wystarczy)
- Android SDK 37 (instalowany z SDK Managera)
- Emulator lub telefon z Androidem 10 (API 29) lub nowszym
- Dostęp do internetu (pobranie zależności Gradle; w aplikacji do wyświetlania obrazów ćwiczeń)

### Uruchomienie z Android Studio

1. Sklonuj repozytorium:
   ```bash
   git clone https://github.com/JankoooGH/FitTracker
   cd FitTracker
   ```
2. Otwórz folder w Android Studio (**File → Open**) i poczekaj na synchronizację Gradle.
3. Wybierz urządzenie (emulator lub telefon z włączonym debugowaniem USB).
4. Kliknij **Run ▶** (konfiguracja `app`).
5. Przy pierwszym uruchomieniu zarejestruj konto (e-mail, hasło min. 8 znaków z literą i cyfrą).

### Uruchomienie z wiersza poleceń

```bash
# kompilacja wersji debug
./gradlew assembleDebug

# instalacja na podłączonym urządzeniu / emulatorze
./gradlew installDebug
```

### Uprawnienia

| Uprawnienie | Do czego |
|---|---|
| `INTERNET` | pobieranie obrazów ćwiczeń |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | śledzenie aktywności GPS (zgoda wymagana w czasie działania) |

Po odmowie uprawnienia lokalizacji aplikacja uruchamia **tryb demonstracyjny**, który symuluje ruch bez użycia GPS. W emulatorze lokalizację można ustawić w **Extended controls → Location**.

### Rozwiązywanie problemów

- **Błąd pamięci przy budowaniu:** zwiększ `org.gradle.jvmargs` w `gradle.properties` (domyślnie `-Xmx2048m`) i zamknij niepotrzebne programy.
- **Komunikat o błędzie szyfrowania po starcie:** urządzenie nie ma poprawnie działającego Android Keystore. Użyj emulatora z obrazem Google APIs lub innego urządzenia.

---

## 9. Testy i ich wyniki

### 9.1 Uruchamianie

```bash
# testy jednostkowe (JVM)
./gradlew testDebugUnitTest

# testy interfejsu (wymagają emulatora lub urządzenia)
./gradlew connectedDebugAndroidTest
```

Raporty HTML: `app/build/reports/tests/testDebugUnitTest/index.html` oraz `app/build/reports/androidTests/connected/index.html`.

### 9.2 Testy jednostkowe (23)

| Klasa testowa | Liczba | Co sprawdza |
|---|---|---|
| `AuthPreferencesTest` | 5 | poprawne i niepoprawne e-maile, poprawne i niepoprawne hasła, zgodność hasha i soli |
| `AuthRepositorySessionTest` | 1 | po wylogowaniu i zalogowaniu innego użytkownika repozytorium ma inny `userId` |
| `ExerciseRepositoryTest` | 5 | generator planu dla 3 i 7 dni, zapis planu, usunięcie planu, `clearHistory` usuwa tylko dane bieżącego użytkownika |
| `UserUtilsTest` | 4 | inicjały użytkownika z imienia i z e-maila, imię jednoczłonowe, wartość domyślna `?` |
| `JournalViewModelTest` | 2 | stan początkowy, statystyki tygodniowe z przykładowej historii |
| `StatisticsViewModelTest` | 3 | zerowe sumy dla pustej historii, suma godzin i dystansu, przełącznik przypomnień |
| `WorkoutPlansViewModelTest` | 3 | odrzucenie planu bez nazwy, zapis poprawnego planu, usunięcie planu |

Testy ViewModeli i repozytorium działają na atrapie DAO w pamięci (bez Androida) oraz na `StandardTestDispatcher` (`MainDispatcherRule`).

### 9.3 Testy interfejsu (7)

| Klasa testowa | Liczba | Co sprawdza |
|---|---|---|
| `AuthScreenTest` | 2 | komunikat przy niepoprawnym e-mailu, komunikat przy zbyt krótkim haśle |
| `HomeScreenNavigationTest` | 2 | przełączanie zakładek (zaznaczenie aktywnej zakładki), wylogowanie z menu profilu |
| `WorkoutPlansScreenTest` | 3 | brak zapisu planu bez nazwy (zostaje ekran edycji), dodanie planu z ćwiczeniem (pojawia się na liście), dodanie i usunięcie planu |

### 9.4 Wyniki

Ostatnie uruchomienie: 5 grudnia 2026, Gradle 9.6.0. Testy UI wykonane na fizycznym urządzeniu Samsung SM-M536B (Android 16), połączonym przez `adb`.

| Zestaw | Wykonane | Zaliczone | Niezaliczone | Pominięte | Czas |
|---|---|---|---|---|---|
| Testy jednostkowe (`testDebugUnitTest`) | 23 | 23 | 0 | 0 | 5,0 s |
| Testy interfejsu (`connectedDebugAndroidTest`) | 7 | 7 | 0 | 0 | 22,1 s |

Skuteczność obu zestawów: **100%**.

### 9.5 Testy manualne

| # | Scenariusz | Oczekiwany wynik | Wynik |
|---|---|---|---|
| 1 | Rejestracja z niepoprawnym e-mailem lub słabym hasłem | komunikat błędu, brak konta | [ ] |
| 2 | Dodanie planu, zamknięcie aplikacji (zabicie procesu), ponowne uruchomienie | plan nadal na liście | [ ] |
| 3 | Zapis serii i zakończenie treningu | wpis w historii i statystykach | [ ] |
| 4 | Wylogowanie i logowanie na drugie konto | puste dane drugiego konta | [ ] |
| 5 | Obrót ekranu na każdej zakładce i w trakcie edycji planu | stan i wpisane dane zachowane | [ ] |
| 6 | Odmowa uprawnienia GPS | uruchomiony tryb demonstracyjny, komunikat | [ ] |
| 7 | Brak internetu przy podglądzie ćwiczenia | komunikat „Nie udało się wczytać obrazu" | [ ] |
| 8 | Uruchomienie na tablecie / w trybie poziomym | `NavigationRail`, treść o ograniczonej szerokości | [ ] |
| 9 | Włączony TalkBack, powiększona czcionka | elementy mają opisy, układ się nie łamie | [ ] |

---

## 10. Prezentacja działającej aplikacji

Aplikacja jest prezentowana na fizycznym urządzeniu autora (Samsung SM-M536B, Android 16). Prowadzący może ją uruchomić samodzielnie z kodu źródłowego w Android Studio na emulatorze lub własnym telefonie, według instrukcji z [sekcji 8](#8-instrukcja-instalacji-i-uruchomienia).

- **Zalecany emulator:** Pixel (API 34 lub nowszy) z obrazem Google APIs, uruchomiony z Android Studio.

---

## 11. Bezpieczeństwo, dostępność i ograniczenia

### Bezpieczeństwo

- Hasła nie są przechowywane w postaci jawnej: PBKDF2WithHmacSHA256 z losową solą, porównanie w stałym czasie.
- Konta i sesja w `EncryptedSharedPreferences` (klucz AES-256 w Android Keystore). W razie błędu szyfrowania aplikacja nie przechodzi na pamięć nieszyfrowaną, tylko informuje użytkownika.
- `android:allowBackup="false"`, więc dane aplikacji nie trafiają do kopii zapasowej.
- Każdy odczyt i usunięcie danych jest ograniczone do `userId` zalogowanego użytkownika.
- Walidacja danych wejściowych w warstwie ViewModel, nie tylko w UI.

### Dostępność

- Opisy (`contentDescription`) dla ikon interaktywnych i obrazów ćwiczeń, ikony czysto dekoracyjne bez opisu.
- Minimalny rozmiar elementów dotykowych 48 dp.
- Kolory tekstu i obramowań dobrane pod kontrast WCAG AA.

### Znane ograniczenia

- Dane są tylko lokalne (brak synchronizacji i odzyskiwania hasła).
- Obrazy ćwiczeń wymagają internetu.
- Śledzenie GPS działa, gdy aplikacja jest na pierwszym planie (brak usługi działającej w tle).
- Część komunikatów jest wpisana w kodzie, nie w `strings.xml` (aplikacja jest tylko po polsku).
- Generator planów działa lokalnie na podstawie reguł i katalogu ćwiczeń, nie korzysta z zewnętrznego modelu AI.

---

## Licencja

Projekt wykonany w celach edukacyjnych.