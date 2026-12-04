<div align="center">
  <img src="src/main/resources/static/images/gymrats-logo.svg" alt="GymRats Logo" width="76" height="76" />
  <h1>GymRats – System Zarządzania Siłownią</h1>
  <p><strong>Kompletna aplikacja webowa w Java 21 i Spring Boot 3 do kompleksowej obsługi klubu fitness i siłowni</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Java-21-FFD100?style=flat-square&logo=openjdk&logoColor=202020" alt="Java 21" />
    <img src="https://img.shields.io/badge/Spring_Boot-3.5.0-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 3.5.0" />
    <img src="https://img.shields.io/badge/Spring_Security-6-6DB33F?style=flat-square&logo=springsecurity&logoColor=white" alt="Spring Security 6" />
    <img src="https://img.shields.io/badge/Database-H2-1E40AF?style=flat-square" alt="H2 Database" />
    <img src="https://img.shields.io/badge/Frontend-Thymeleaf_%2B_Bootstrap_5.3-7952B3?style=flat-square&logo=bootstrap&logoColor=white" alt="Thymeleaf + Bootstrap 5" />
  </p>
</div>

---

## Spis treści
1. [Opis projektu](#1-opis-projektu)
2. [Stack technologiczny](#2-stack-technologiczny)
3. [Architektura i struktura projektu](#3-architektura-i-struktura-projektu)
4. [Model bazy danych i relacje JPA](#4-model-bazy-danych-i-relacje-jpa)
5. [Bezpieczeństwo, role i uprawnienia](#5-bezpieczeństwo-role-i-uprawnienia)
6. [Opis funkcjonalności](#6-opis-funkcjonalności)
7. [Dokumentacja endpointów HTTP](#7-dokumentacja-endpointów-http)
8. [Dane startowe i konta testowe](#8-dane-startowe-i-konta-testowe)
9. [Instrukcja uruchomienia i konfiguracji](#9-instrukcja-uruchomienia-i-konfiguracji)
10. [Testy automatyczne](#10-testy-automatyczne)
11. [System wizualny i paleta kolorów](#11-system-wizualny-i-paleta-kolorów)

---

## 1. Opis projektu

**GymRats** to wielowarstwowa aplikacja webowa zrealizowana w klasycznej architekturze **Spring MVC**, przeznaczona do zarządzania klubem siłowym, karnetami członkowskimi, rezerwacjami treningów personalnych, opiniami klubowiczów oraz aktualnościami.

System obsługuje cztery poziomy dostępu (**Gość**, **Klubowicz `ROLE_USER`**, **Trener personalny `ROLE_TRAINER`** oraz **Administrator `ROLE_ADMIN`**), zapewniając spójny, responsywny interfejs użytkownika w ciemno-złotej stylistyce sportowej, walidację danych po stronie serwera z komunikatami w języku polskim oraz trwały zapis danych w lokalnej plikowej bazie danych **H2**.

---

## 2. Stack technologiczny

| Warstwa | Technologia / Biblioteka | Wersja / Szczegóły |
| :--- | :--- | :--- |
| **Język programowania** | Java (JDK) | `21` |
| **Framework główny** | Spring Boot | `3.5.0` |
| **Warstwa webowa** | Spring Web (Spring MVC) | Klasyczne kontrolery zwracające widoki HTML |
| **Dostęp do danych** | Spring Data JPA / Hibernate ORM | `6.6.x` |
| **Baza danych** | H2 Database Engine | Tryb plikowy `./data/gymdb` + konsola `/h2-console` |
| **Bezpieczeństwo** | Spring Security 6 + BCrypt | Hashowanie haseł `BCryptPasswordEncoder`, ochrona CSRF, autoryzacja ról |
| **Walidacja** | Jakarta Bean Validation | Walidacja formularzy DTO z polskimi komunikatami błędów |
| **Silnik szablonów** | Thymeleaf + `thymeleaf-extras-springsecurity6` | Dynamiczne widoki zależne od stanu uwierzytelnienia i roli |
| **Stylistyka UI** | Bootstrap 5.3 + Bootstrap Icons + CSS3 | Responsywny interfejs z autorską ikoną SVG i motywem *Sunflower Fields* |
| **Narzędzia budowania** | Apache Maven (`mvnw` Wrapper) + Lombok | Niewymagana oddzielna instalacja Mavena na stacji roboczej |
| **Testy** | JUnit 5 + Spring MockMvc + Spring Security Test | Testy integracyjne przepływów użytkownika i autoryzacji |

---

## 3. Architektura i struktura projektu

Aplikacja jest podzielona na czytelne warstwy odpowiedzialności zgodnie z wzorcem **Controller &rarr; Service &rarr; Repository &rarr; Model**, uzupełnione o obiekty transferu danych (**DTO**) oraz centralną konfigurację bezpieczeństwa i wyjątków.

```text
gym-web-app/
├── src/
│   ├── main/
│   │   ├── java/com/example/gymwebapp/
│   │   │   ├── GymWebAppApplication.java            # Punkt wejścia aplikacji Spring Boot
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java              # Reguły Spring Security, BCrypt, CSRF, H2
│   │   │   │   ├── DataInitializer.java             # Automatyczne ładowanie danych startowych
│   │   │   │   └── GlobalControllerAdvice.java      # Globalne atrybuty widoków i obsługa wyjątków
│   │   │   ├── controller/
│   │   │   │   ├── PublicController.java            # Podstrony publiczne (/, /cennik, /trenerzy...)
│   │   │   │   ├── AuthController.java              # Logowanie (/login) i rejestracja (/register)
│   │   │   │   ├── ReservationController.java       # Rezerwacja treningu (/rezerwacja)
│   │   │   │   ├── UserPanelController.java         # Panel klubowicza (/panel/**)
│   │   │   │   ├── TrainerPanelController.java      # Panel trenera (/trener/**)
│   │   │   │   └── AdminPanelController.java        # Panel administratora (/admin/**)
│   │   │   ├── service/
│   │   │   │   ├── CustomUserDetailsService.java    # Uwierzytelnianie użytkowników po e-mailu
│   │   │   │   ├── UserService.java                 # Rejestracja, role, hasła, usuwanie kaskadowe
│   │   │   │   ├── MembershipService.java           # Zakup, nadawanie, przedłużanie i anulowanie karnetów
│   │   │   │   ├── ReservationService.java          # Tworzenie i obsługa statusów rezerwacji
│   │   │   │   ├── ReviewService.java               # Opinie i wyliczanie średniej oceny klubu
│   │   │   │   └── NewsService.java                 # Zarządzanie wpisami aktualności
│   │   │   ├── repository/                          # Interfejsy Spring Data JPA (6 repozytoriów)
│   │   │   ├── model/                               # Encje JPA oraz typy wyliczeniowe (Enum)
│   │   │   └── dto/                                 # Obiekty formularzy z adnotacjami walidacji
│   │   └── resources/
│   │       ├── application.properties               # Konfiguracja serwera, JPA, H2 i Thymeleaf
│   │       ├── static/
│   │       │   ├── css/style.css                    # Arkusz stylów motywu GymRats
│   │       │   └── images/gymrats-logo.svg          # Wektorowe logo szczura z hantlem
│   │       └── templates/
│   │           ├── fragments/layout.html            # Wspólny head, dynamiczny NavBar, alerty, stopka
│   │           ├── index.html, pricing.html, ...    # Widoki publiczne i formularze autoryzacji
│   │           ├── panel.html                       # Widok panelu użytkownika
│   │           ├── trainer-panel.html               # Widok panelu trenera personalnego
│   │           └── admin-panel.html                 # Widok panelu administratora
│   └── test/
│       ├── java/com/example/gymwebapp/
│       │   └── GymWebAppApplicationTests.java       # Zestaw testów integracyjnych MockMvc
│       └── resources/application.properties         # Izolowana baza in-memory H2 na potrzeby testów
├── mvnw / mvnw.cmd                                  # Skrypty Maven Wrapper
└── pom.xml                                          # Deklaracja zależności i pluginów Maven
```

---

## 4. Model bazy danych i relacje JPA

Schemat bazy danych H2 jest generowany i aktualizowany automatycznie przez Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

```mermaid
erDiagram
    USERS ||--o| USER_MEMBERSHIPS : "posiada karnet"
    MEMBERSHIP_PLANS ||--o{ USER_MEMBERSHIPS : "definiuje plan"
    USERS ||--o{ REVIEWS : "wystawia opinie"
    USERS ||--o{ RESERVATIONS : "rezerwuje jako klient"
    USERS ||--o{ RESERVATIONS : "prowadzi jako trener"

    USERS {
        Long id PK
        String firstName
        String lastName
        String email UK
        String phone
        String password
        Role role
        String specialization
        String bio
        LocalDateTime createdAt
    }

    MEMBERSHIP_PLANS {
        Long id PK
        String name UK
        BigDecimal price
        Integer durationDays
        String benefitsDescription
        boolean featured
    }

    USER_MEMBERSHIPS {
        Long id PK
        Long user_id FK
        Long plan_id FK
        LocalDate startDate
        LocalDate endDate
    }

    RESERVATIONS {
        Long id PK
        Long client_id FK
        Long trainer_id FK
        LocalDateTime trainingDateTime
        String clientNote
        ReservationStatus status
        String trainerReply
        LocalDateTime createdAt
    }

    REVIEWS {
        Long id PK
        Long author_id FK
        Integer rating
        String content
        LocalDateTime createdAt
    }

    NEWS_ITEMS {
        Long id PK
        String title
        String category
        String content
        LocalDateTime publishedAt
    }
```

### Kluczowe założenia modelu danych
- **Dynamiczny status karnetu (`MembershipStatus`):** wyliczany na podstawie daty końcowej `endDate` (`AKTYWNY`, `WYGASŁY` lub `BRAK` w przypadku braku przypisanego rekordu `UserMembership`).
- **Statusy rezerwacji (`ReservationStatus`):** `OCZEKUJACA` (*OCZEKUJĄCA*), `ZAAKCEPTOWANA`, `ODRZUCONA`.
- **Bezpieczne usuwanie kaskadowe:** usunięcie konta użytkownika (zarówno samodzielne w `/panel`, jak i przez administratora w `/admin`) bezpiecznie usuwa powiązany karnet, opinie oraz rezerwacje (zarówno po stronie klienta, jak i trenera), bez naruszania więzów integralności kluczy obcych.

---

## 5. Bezpieczeństwo, role i uprawnienia

Konfiguracja w klasie `SecurityConfig` realizuje uwierzytelnianie oparte na sesji i formularzu logowania (`/login`), w którym identyfikatorem użytkownika jest **adres e-mail** (`usernameParameter("email")`), a hasła są przechowywane wyłącznie w postaci skrótów **BCrypt**.

| Rola | Dziedziczone możliwości | Uprawnienia w systemie |
| :--- | :--- | :--- |
| **Gość (niezalogowany)** | — | Przeglądanie podstron publicznych (`/`, `/cennik`, `/aktualnosci`, `/trenerzy`, `/opinie`, `/lokalizacja`), rejestracja i logowanie. Próba zakupu karnetu lub wejścia na `/rezerwacja` przekierowuje na `/login`. |
| **`ROLE_USER`** | Gość | Pełny dostęp do `/panel` oraz `/rezerwacja`: zakup i przedłużanie karnetu, rezerwacje trenerów, dodawanie i usuwanie własnych opinii, zmiana hasła, usunięcie własnego konta. |
| **`ROLE_TRAINER`** | `ROLE_USER` | Wszystkie funkcje zwykłego klubowicza (`/panel`) + dedykowany **Panel Trenera** (`/trener`): edycja wizytówki na stronie `/trenerzy` oraz akceptowanie/odrzucanie rezerwacji i wysyłanie odpowiedzi klientom. |
| **`ROLE_ADMIN`** | `ROLE_USER` | Wszystkie funkcje zwykłego klubowicza (`/panel`) + dedykowany **Panel Administratora** (`/admin`): zarządzanie kontami i rolami, nadawanie/przedłużanie/anulowanie karnetów, moderacja opinii oraz publikacja aktualności. |

### Zabezpieczenia dodatkowe
- **Ochrona CSRF:** aktywna dla wszystkich żądań modyfikujących stan (`POST`) z automatycznymi tokenami w formularzach Thymeleaf; wyłączona wyłącznie dla ścieżki `/h2-console/**`.
- **Nagłówki ramek (`X-Frame-Options`):** skonfigurowane na `SAMEORIGIN`, co umożliwia poprawne działanie konsoli H2 przy zachowaniu ochrony przed clickjackingiem.
- **Ochrona ostatniego administratora:** system blokuje możliwość usunięcia konta lub odebrania roli `ROLE_ADMIN`, jeśli w bazie danych pozostał tylko jeden administrator.

---

## 6. Opis funkcjonalności

### Podstrony publiczne i pasek nawigacji
- **Dynamiczny NavBar:** podświetla aktualnie otwartą zakładkę i dynamicznie prezentuje przyciski akcji zależnie od zalogowanej roli (`Zaloguj` / `Utwórz konto`, `Mój panel`, `Panel Trenera`, `Panel Admina`, `Wyloguj`).
- **Strona główna (`/`):** sekcja powitalna (Hero), statystyki klubu, wyliczana na żywo średnia ocena siłowni w skali 1–5 gwiazdek oraz 3 najnowsze wpisy z działu aktualności.
- **Cennik (`/cennik`):** karty planów karnetów pobierane z bazy H2 z wyróżnieniem najpopularniejszego planu i przyciskiem zakupu.
- **Aktualności (`/aktualnosci`):** tablica ogłoszeń i nowości sprzętowych/ofertowych wraz z opisem stref treningowych klubu.
- **Trenerzy (`/trenerzy`):** lista wszystkich użytkowników posiadających rolę `ROLE_TRAINER` wraz ze specjalizacją, biogramem i bezpośrednim linkiem `/rezerwacja?trainerId={id}` automatycznie zaznaczającym wybranego trenera w formularzu.
- **Opinie (`/opinie`):** publiczna lista recenzji klubowiczów z gwiazdkami, datą publikacji, formularzem szybkiego dodania opinii (dla zalogowanych) i opcją usunięcia własnego wpisu.
- **Lokalizacja (`/lokalizacja`):** dane teleadresowe, tabela godzin otwarcia klubu i strefy saun oraz interaktywna mapa OpenStreetMap (`iframe`).

### Panel Użytkownika (`/panel`)
- **Stan karnetu:** podgląd nazwy planu, statusu (`AKTYWNY` / `WYGASŁY` / `BRAK`), daty rozpoczęcia, daty ważności oraz liczby pozostałych dni.
- **Symulacja zakupu karnetu:** wybór dowolnego planu z bazy i natychmiastowa aktywacja od dzisiaj (gdy brak aktywnego karnetu) lub przedłużenie obecnego ważnego karnetu o liczbę dni wybranego planu.
- **Rezerwacje treningów:** formularz rezerwacji terminu u wybranego trenera (z walidacją przyszłej daty i godziny) oraz historia złożonych rezerwacji wraz z aktualnym statusem i odpowiedzią zwrotną od trenera.
- **Moje opinie:** dodawanie nowych recenzji (1–5) i usuwanie własnych opinii.
- **Ustawienia konta:** bezpieczna zmiana hasła (po weryfikacji dotychczasowego hasła) oraz trwałe usunięcie własnego konta z potwierdzeniem i automatycznym wylogowaniem sesji.

### Panel Trenera (`/trener`)
- **Wizytówka trenera:** edycja własnej specjalizacji oraz opisu doświadczenia – zmiany są natychmiast widoczne publicznie w zakładce `/trenerzy`.
- **Obsługa podopiecznych:** lista klientów, którzy zarezerwowali trening u danego trenera (imię, nazwisko, e-mail, telefon, termin, cel treningowy klienta), możliwość wpisania wiadomości zwrotnej dla klienta, jednoklikowej zmiany statusu na `ZAAKCEPTOWANA` lub `ODRZUCONA` oraz bezpośredniego kontaktu mailowego (`mailto:`).

### Panel Administratora (`/admin`)
- **Zarządzanie użytkownikami:** pełna tabela kont ze statusem karnetu, formularz tworzenia nowego konta z wybraną rolą, zmiana roli istniejącego użytkownika (`USER`, `TRAINER`, `ADMIN`) oraz kaskadowe usuwanie kont.
- **Zarządzanie karnetami:** ręczne nadanie nowego planu wybranemu użytkownikowi, przedłużenie karnetu o dowolną liczbę dni (`1–365`) lub natychmiastowe anulowanie aktywnego karnetu.
- **Moderacja opinii:** podgląd wszystkich recenzji w systemie z możliwością usunięcia dowolnego wpisu.
- **Zarządzanie aktualnościami:** publikowanie nowych wpisów z wyborem kategorii oraz usuwanie istniejących ogłoszeń.

---

## 7. Dokumentacja endpointów HTTP

| Metoda | Ścieżka URL | Wymagana rola | Kontroler | Opis działania |
| :---: | :--- | :--- | :--- | :--- |
| `GET` | `/` | Publiczny | `PublicController` | Strona główna z ofertą, średnią oceną i najnowszymi aktualnościami |
| `GET` | `/cennik` | Publiczny | `PublicController` | Lista planów karnetów z bazy H2 |
| `GET` | `/aktualnosci` | Publiczny | `PublicController` | Pełna lista aktualności i opis stref siłowni |
| `GET` | `/trenerzy` | Publiczny | `PublicController` | Lista trenerów personalnych (`ROLE_TRAINER`) |
| `GET` | `/opinie` | Publiczny | `PublicController` | Lista opinii użytkowników i średnia ocena |
| `GET` | `/lokalizacja` | Publiczny | `PublicController` | Dane kontaktowe, godziny otwarcia i mapa OpenStreetMap |
| `GET` | `/login` | Publiczny | `AuthController` | Formularz logowania adresem e-mail i hasłem |
| `POST` | `/login` | Publiczny | *Spring Security* | Uwierzytelnienie użytkownika |
| `POST` | `/logout` | Zalogowany | *Spring Security* | Zakończenie sesji i wylogowanie |
| `GET` | `/register` | Publiczny | `AuthController` | Formularz rejestracji nowego klubowicza |
| `POST` | `/register` | Publiczny | `AuthController` | Walidacja i utworzenie nowego konta `ROLE_USER` |
| `GET` | `/rezerwacja` | Zalogowany | `ReservationController` | Formularz rezerwacji treningu (obsługuje `?trainerId=`) |
| `POST` | `/rezerwacja` | Zalogowany | `ReservationController` | Zapis nowej rezerwacji ze statusem `OCZEKUJĄCA` |
| `GET` | `/panel` | Zalogowany | `UserPanelController` | Główny panel klubowicza |
| `POST` | `/panel/karnet/kup` | Zalogowany | `UserPanelController` | Symulacja zakupu – aktywacja lub przedłużenie karnetu |
| `POST` | `/panel/rezerwacja/dodaj` | Zalogowany | `UserPanelController` | Utworzenie rezerwacji bezpośrednio z panelu |
| `POST` | `/panel/opinie/dodaj` | Zalogowany | `UserPanelController` | Dodanie nowej opinii (1–5 gwiazdek) |
| `POST` | `/panel/opinie/usun/{id}` | Zalogowany | `UserPanelController` | Usunięcie własnej opinii |
| `POST` | `/panel/haslo/zmien` | Zalogowany | `UserPanelController` | Zmiana hasła po weryfikacji obecnego |
| `POST` | `/panel/konto/usun` | Zalogowany | `UserPanelController` | Kaskadowe usunięcie własnego konta i wylogowanie |
| `GET` | `/trener` | `ROLE_TRAINER` | `TrainerPanelController` | Panel trenera personalnego |
| `POST` | `/trener/profil` | `ROLE_TRAINER` | `TrainerPanelController` | Aktualizacja specjalizacji i opisu trenera |
| `POST` | `/trener/rezerwacje/{id}/status` | `ROLE_TRAINER` | `TrainerPanelController` | Akceptacja/odrzucenie rezerwacji i odpowiedź dla klienta |
| `GET` | `/admin` | `ROLE_ADMIN` | `AdminPanelController` | Panel administratora systemu |
| `POST` | `/admin/uzytkownicy/dodaj` | `ROLE_ADMIN` | `AdminPanelController` | Utworzenie nowego użytkownika z wybraną rolą |
| `POST` | `/admin/uzytkownicy/{id}/rola` | `ROLE_ADMIN` | `AdminPanelController` | Zmiana roli użytkownika (`USER` / `TRAINER` / `ADMIN`) |
| `POST` | `/admin/uzytkownicy/{id}/usun` | `ROLE_ADMIN` | `AdminPanelController` | Kaskadowe usunięcie konta użytkownika |
| `POST` | `/admin/karnety/nadaj` | `ROLE_ADMIN` | `AdminPanelController` | Ręczne nadanie planu karnetu użytkownikowi |
| `POST` | `/admin/karnety/przedluz` | `ROLE_ADMIN` | `AdminPanelController` | Przedłużenie karnetu użytkownika o podaną liczbę dni |
| `POST` | `/admin/karnety/{userId}/anuluj` | `ROLE_ADMIN` | `AdminPanelController` | Anulowanie aktywnego karnetu użytkownika |
| `POST` | `/admin/opinie/{id}/usun` | `ROLE_ADMIN` | `AdminPanelController` | Moderacyjne usunięcie opinii |
| `POST` | `/admin/aktualnosci/dodaj` | `ROLE_ADMIN` | `AdminPanelController` | Publikacja nowego wpisu w aktualnościach |
| `POST` | `/admin/aktualnosci/{id}/usun` | `ROLE_ADMIN` | `AdminPanelController` | Usunięcie wpisu z aktualności |

---

## 8. Dane startowe i konta testowe

Przy pierwszym uruchomieniu aplikacji (gdy baza H2 jest pusta) komponent `DataInitializer` automatycznie zasila bazę kompletem danych demonstracyjnych:

### Konta testowe

| Rola | Adres e-mail (login) | Hasło | Opis konta |
| :--- | :--- | :--- | :--- |
| **`ROLE_ADMIN`** | `admin@example.com` | `admin` | Domyślny administrator systemu |
| **`ROLE_TRAINER`** | `marek.kowalski@gym.pl` | `trener123` | Trener personalny – trójbój siłowy, hipertrofia i motoryka |
| **`ROLE_TRAINER`** | `anna.nowak@gym.pl` | `trener123` | Trenerka personalna – redukcja, trening funkcjonalny i mobility |
| **`ROLE_USER`** | `jan.wisniewski@example.com` | `user123` | Użytkownik posiadający **aktywny** *Karnet Open* |
| **`ROLE_USER`** | `katarzyna.zielinska@example.com` | `user123` | Użytkownik bez aktywnego karnetu (`BRAK`) |

### Pozostałe dane początkowe
- **3 plany karnetów:** *Karnet Morning* (`99 zł` / 30 dni), *Karnet Open* (`149 zł` / 30 dni – plan wyróżniony), *Karnet VIP* (`249 zł` / 30 dni).
- **3 aktualności klubowe** w kategoriach *Nowy sprzęt*, *Oferta* oraz *Strefa Wellness*.
- **3 opinie klubowiczów** oraz **2 przykładowe rezerwacje treningów personalnych** (jedna `ZAAKCEPTOWANA` z odpowiedzią trenera, druga `OCZEKUJĄCA`).

---

## 9. Instrukcja uruchomienia i konfiguracji

### Wymagania wstępne
- Zainstalowane środowisko **Java JDK 21** (zmienna `JAVA_HOME` wskazująca na katalog instalacji JDK 21).
- Dostęp do internetu przy pierwszym budowaniu w celu pobrania zależności Maven.

### Uruchomienie z linii poleceń (Windows PowerShell / CMD)
```powershell
git clone https://github.com/Vretu-Dev/GymWebApp.git
cd GymWebApp
.\mvnw.cmd spring-boot:run
```

### Uruchomienie z linii poleceń (Linux / macOS)
```bash
git clone https://github.com/Vretu-Dev/GymWebApp.git
cd GymWebApp
./mvnw spring-boot:run
```

### Uruchomienie w IntelliJ IDEA
1. Otwórz katalog projektu (`File -> Open...`) i wskaż plik `pom.xml`.
2. Upewnij się, że w `File -> Project Structure -> Project` wybrany jest **SDK 21**.
3. Uruchom klasę główną `com.example.gymwebapp.GymWebAppApplication`.

Po uruchomieniu aplikacja jest dostępna pod adresem:
- **Aplikacja webowa:** `http://localhost:8080`
- **Konsola bazy danych H2:** `http://localhost:8080/h2-console`

### Parametry logowania do konsoli H2 (`/h2-console`)
| Pole | Wartość |
| :--- | :--- |
| **Driver Class** | `org.h2.Driver` |
| **JDBC URL** | `jdbc:h2:file:./data/gymdb` |
| **User Name** | `sa` |
| **Password** | *(pozostaw puste)* |

> **Wskazówka:** Dane są zapisywane w katalogu `./data/gymdb.mv.db` (ignorowanym przez Git). Aby zresetować bazę do świeżych danych startowych z `DataInitializer`, wystarczy zatrzymać aplikację i usunąć folder `data/`.

---

## 10. Testy automatyczne

Projekt zawiera zestaw testów integracyjnych w klasie `GymWebAppApplicationTests` działających na odizolowanej bazie in-memory (`jdbc:h2:mem:testdb`), które weryfikują:
- poprawność inicjalizacji wszystkich danych startowych (`DataInitializer`),
- renderowanie wszystkich podstron publicznych (`HTTP 200`),
- przekierowanie niezalogowanego gościa na `/login` przy próbie rezerwacji lub zakupu karnetu (`HTTP 302`),
- logowanie przy użyciu parametru `email` z tokenem CSRF,
- separację uprawnień dla ról `ROLE_USER`, `ROLE_TRAINER` oraz `ROLE_ADMIN` (`HTTP 200` / `HTTP 403`),
- blokadę usunięcia ostatniego konta administratora,
- pełny cykl życia użytkownika: rejestracja &rarr; zakup karnetu &rarr; dodanie opinii &rarr; rezerwacja trenera &rarr; kaskadowe usunięcie własnego konta z wylogowaniem.

Uruchomienie testów:
```powershell
.\mvnw.cmd test
```

---

## 11. System wizualny i paleta kolorów

Interfejs **GymRats** wykorzystuje dedykowaną ikonę szczura z hantlem (`gymrats-logo.svg`) oraz kontrastową paletę **Sunflower Fields** z kolorem przewodnim **Gold**:

| Nazwa koloru | Kod HEX | Zastosowanie w interfejsie |
| :--- | :---: | :--- |
| **Gold** *(przewodni)* | `#FFD100` | Przyciski główne CTA, aktywne zakładki nawigacji, obramowania kart wyróżnionych, logo i ikony |
| **Bright Lemon** | `#FFEE32` | Stany `hover` przycisków, poświaty, gradienty awatarów i wyróżnienia |
| **Carbon Black** | `#202020` | Główne tło aplikacji, tła pól formularzy oraz kontrastowy tekst na złotych elementach |
| **Graphite** | `#333533` | Powierzchnie kart, sekcji statystyk i nagłówków podstron |
| **Dust Grey** | `#D6D6D6` | Tekst pomocniczy o wysokim kontraście, odznaki trenerskie i drugorzędne obramowania |
