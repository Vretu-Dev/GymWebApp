package com.example.gymwebapp.config;

import com.example.gymwebapp.model.*;
import com.example.gymwebapp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MembershipPlanRepository membershipPlanRepository;
    private final UserMembershipRepository userMembershipRepository;
    private final NewsItemRepository newsItemRepository;
    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Baza danych zawiera już dane startowe – pomijam inicjalizację.");
            return;
        }

        log.info("Inicjalizacja danych startowych w bazie H2...");

        // 1. Plany karnetów (3 plany)
        MembershipPlan morningPlan = MembershipPlan.builder()
                .name("Karnet Morning")
                .price(new BigDecimal("99.00"))
                .durationDays(30)
                .benefitsDescription("Wejście do klubu w godzinach 06:00–15:00 przez 7 dni w tygodniu. Pełny dostęp do strefy wolnych ciężarów, maszyn izotonicznych oraz strefy cardio. Idealny wybór dla osób trenujących przed pracą lub zajęciami.")
                .featured(false)
                .build();

        MembershipPlan openPlan = MembershipPlan.builder()
                .name("Karnet Open")
                .price(new BigDecimal("149.00"))
                .durationDays(30)
                .benefitsDescription("Nielimitowany dostęp do wszystkich stref siłowni w pełnych godzinach otwarcia (7 dni w tygodniu). W cenie zajęcia grupowe fitness, strefa CrossFit, klatki trójbojowe oraz dostęp do fińskiej sauny suchej.")
                .featured(true)
                .build();

        MembershipPlan vipPlan = MembershipPlan.builder()
                .name("Karnet VIP")
                .price(new BigDecimal("249.00"))
                .durationDays(30)
                .benefitsDescription("Pakiet bez kompromisów: pełny dostęp Open 7 dni w tygodniu, 1 indywidualna konsultacja trenerska i analiza składu ciała co miesiąc, strefa Wellness & Sauna, ręcznik klubowy, napoje izotoniczne oraz 2 wejściówki dla znajomego.")
                .featured(false)
                .build();

        membershipPlanRepository.saveAll(List.of(morningPlan, openPlan, vipPlan));

        // 2. Konto Administratora (admin@example.com / admin)
        User admin = User.builder()
                .firstName("Adam")
                .lastName("Administrator")
                .email("admin@example.com")
                .phone("+48 600 100 100")
                .password(passwordEncoder.encode("admin"))
                .role(Role.ROLE_ADMIN)
                .createdAt(LocalDateTime.now().minusDays(60))
                .build();

        // 3. Konta Trenerów (2 trenerów z wypełnioną specjalizacją i opisem)
        User trainer1 = User.builder()
                .firstName("Marek")
                .lastName("Kowalski")
                .email("marek.kowalski@gym.pl")
                .phone("+48 501 234 567")
                .password(passwordEncoder.encode("trener123"))
                .role(Role.ROLE_TRAINER)
                .specialization("Trójbój siłowy, hipertrofia i przygotowanie motoryczne")
                .bio("Certyfikowany trener personalny z 9-letnim stażem oraz medalista mistrzostw Polski w trójboju siłowym. Specjalizuję się w nauce poprawnej techniki bojów wielostawowych, budowaniu masy mięśniowej oraz bezpiecznym powrocie do formy po kontuzjach.")
                .createdAt(LocalDateTime.now().minusDays(45))
                .build();

        User trainer2 = User.builder()
                .firstName("Anna")
                .lastName("Nowak")
                .email("anna.nowak@gym.pl")
                .phone("+48 502 876 543")
                .password(passwordEncoder.encode("trener123"))
                .role(Role.ROLE_TRAINER)
                .specialization("Redukcja tkanki tłuszczowej, trening funkcjonalny i mobility")
                .bio("Magister wychowania fizycznego oraz certyfikowany instruktor treningu funkcjonalnego i ketli. Pomagam skutecznie zredukować wagę, wzmocnić mięśnie głębokie core i wyeliminować bóle kręgosłupa wynikające z pracy siedzącej.")
                .createdAt(LocalDateTime.now().minusDays(40))
                .build();

        // 4. Konta zwykłych użytkowników (2 użytkowników, z czego jeden ma aktywny karnet)
        User user1 = User.builder()
                .firstName("Jan")
                .lastName("Wiśniewski")
                .email("jan.wisniewski@example.com")
                .phone("+48 605 111 222")
                .password(passwordEncoder.encode("user123"))
                .role(Role.ROLE_USER)
                .createdAt(LocalDateTime.now().minusDays(20))
                .build();

        User user2 = User.builder()
                .firstName("Katarzyna")
                .lastName("Zielińska")
                .email("katarzyna.zielinska@example.com")
                .phone("+48 609 333 444")
                .password(passwordEncoder.encode("user123"))
                .role(Role.ROLE_USER)
                .createdAt(LocalDateTime.now().minusDays(12))
                .build();

        userRepository.saveAll(List.of(admin, trainer1, trainer2, user1, user2));

        // Aktywny karnet dla pierwszego użytkownika (Jan Wiśniewski)
        UserMembership activeMembership = UserMembership.builder()
                .user(user1)
                .plan(openPlan)
                .startDate(LocalDate.now().minusDays(5))
                .endDate(LocalDate.now().plusDays(25))
                .build();
        user1.setMembership(activeMembership);
        userMembershipRepository.save(activeMembership);

        // 5. Aktualności (3 wpisy)
        NewsItem news1 = NewsItem.builder()
                .title("Nowa strefa Hammer Strength i 4 pomosty olimpijskie już dostępne!")
                .category("Nowy sprzęt")
                .content("Powiększyliśmy strefę wolnych ciężarów o 120 m²! Na klubowiczów czekają nowe maszyny półwolne Hammer Strength, profesjonalne sztangi olimpijskie Eleiko oraz cztery amortyzowane pomosty do podnoszenia ciężarów i martwego ciągu.")
                .publishedAt(LocalDateTime.now().minusDays(2))
                .build();

        NewsItem news2 = NewsItem.builder()
                .title("Zajęcia grupowe Cross-Conditioning oraz Zdrowy Kręgosłup w cenie Karnetu Open")
                .category("Oferta")
                .content("Wprowadzamy zaktualizowany grafik zajęć grupowych! Codziennie rano i wieczorem prowadzimy treningi obwodowe, kettlebell, stretching oraz Zdrowy Kręgosłup pod okiem naszych licencjonowanych trenerów.")
                .publishedAt(LocalDateTime.now().minusDays(6))
                .build();

        NewsItem news3 = NewsItem.builder()
                .title("Strefa Regeneracji – fińska sauna sucha i konsultacje składu ciała Tanita")
                .category("Strefa Wellness")
                .content("Po intensywnym treningu zadbaj o pełną regenerację układu nerwowego i mięśniowego. Nasza odnowiona strefa saun jest czynna codziennie od 16:00 do 22:30, a w recepcji możesz umówić bezpłatny pomiar składu ciała.")
                .publishedAt(LocalDateTime.now().minusDays(11))
                .build();

        newsItemRepository.saveAll(List.of(news1, news2, news3));

        // 6. Opinie użytkowników (3 przykładowe opinie)
        Review review1 = Review.builder()
                .author(user1)
                .rating(5)
                .content("Najlepiej wyposażona siłownia w okolicy! Duża liczba stojaków do przysiadów, świetna wentylacja i brak tłoku nawet w godzinach szczytu. Współpraca z trenerem Markiem to strzał w dziesiątkę.")
                .createdAt(LocalDateTime.now().minusDays(8))
                .build();

        Review review2 = Review.builder()
                .author(user2)
                .rating(5)
                .content("Bardzo czysta przestrzeń, nowoczesne bieżnie w strefie cardio i przemiła obsługa na recepcji. Trenerka Ania potrafi zmotywować każdego, nawet na pierwszym treningu w życiu!")
                .createdAt(LocalDateTime.now().minusDays(4))
                .build();

        Review review3 = Review.builder()
                .author(user1)
                .rating(4)
                .content("Po remoncie strefy saun i dołożeniu pomostów olimpijskich klub prezentuje poziom europejski. Zdecydowanie wart swojej ceny w Karnecie Open.")
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        reviewRepository.saveAll(List.of(review1, review2, review3));

        // 7. Przykładowe rezerwacje treningów personalnych
        Reservation res1 = Reservation.builder()
                .client(user1)
                .trainer(trainer1)
                .trainingDateTime(LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0))
                .clientNote("Chciałbym przeanalizować technikę martwego ciągu i rozpisać nowy blok siłowy.")
                .status(ReservationStatus.ZAAKCEPTOWANA)
                .trainerReply("Cześć Jan! Termin potwierdzony – weź płaskie buty i widzimy się przy pomostach o 18:00.")
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        Reservation res2 = Reservation.builder()
                .client(user2)
                .trainer(trainer2)
                .trainingDateTime(LocalDateTime.now().plusDays(4).withHour(10).withMinute(30).withSecond(0).withNano(0))
                .clientNote("Trening wprowadzający – redukcja wagi i bezpieczne ćwiczenia przy siedzącej pracy.")
                .status(ReservationStatus.OCZEKUJACA)
                .createdAt(LocalDateTime.now().minusHours(5))
                .build();

        reservationRepository.saveAll(List.of(res1, res2));

        log.info("Dane startowe zostały pomyślnie zapisane w bazie danych H2.");
    }
}
