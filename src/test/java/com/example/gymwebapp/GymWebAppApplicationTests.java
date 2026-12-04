package com.example.gymwebapp;

import com.example.gymwebapp.model.*;
import com.example.gymwebapp.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GymWebAppApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MembershipPlanRepository membershipPlanRepository;

    @Autowired
    private NewsItemRepository newsItemRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    void dataInitializerLoadsRequiredSeedData() {
        assertThat(userRepository.findByEmailIgnoreCase("admin@example.com"))
                .isPresent()
                .get()
                .extracting(User::getRole)
                .isEqualTo(Role.ROLE_ADMIN);

        assertThat(userRepository.findByRoleOrderByLastNameAsc(Role.ROLE_TRAINER)).hasSize(2);
        assertThat(userRepository.findByRoleOrderByLastNameAsc(Role.ROLE_USER)).hasSize(2);
        assertThat(membershipPlanRepository.count()).isEqualTo(3);
        assertThat(newsItemRepository.count()).isEqualTo(3);
        assertThat(reviewRepository.count()).isEqualTo(3);

        User activeMember = userRepository.findByEmailIgnoreCase("jan.wisniewski@example.com").orElseThrow();
        assertThat(activeMember.getMembershipStatus()).isEqualTo(MembershipStatus.AKTYWNY);
    }

    @Test
    void publicPagesRenderSuccessfullyForGuest() throws Exception {
        String[] publicUrls = {"/", "/cennik", "/aktualnosci", "/trenerzy", "/opinie", "/lokalizacja", "/login", "/register"};
        for (String url : publicUrls) {
            mockMvc.perform(get(url))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void guestAttemptingReservationOrPurchaseRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/rezerwacja"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/panel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        MembershipPlan plan = membershipPlanRepository.findAll().getFirst();
        mockMvc.perform(post("/panel/karnet/kup")
                        .param("planId", plan.getId().toString())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void formLoginWorksWithEmailParameterForAdmin() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", "admin@example.com").password("password", "admin"))
                .andExpect(authenticated().withUsername("admin@example.com").withRoles("ADMIN"));
    }

    @Test
    @WithMockUser(username = "jan.wisniewski@example.com", roles = {"USER"})
    void userRoleAccessesPanelAndReservationButForbiddenOnTrainerAndAdmin() throws Exception {
        mockMvc.perform(get("/panel")).andExpect(status().isOk());
        mockMvc.perform(get("/rezerwacja")).andExpect(status().isOk());
        mockMvc.perform(get("/trener")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "marek.kowalski@gym.pl", roles = {"TRAINER"})
    void trainerRoleAccessesBothUserPanelAndTrainerPanel() throws Exception {
        mockMvc.perform(get("/panel")).andExpect(status().isOk());
        mockMvc.perform(get("/trener")).andExpect(status().isOk());
        mockMvc.perform(get("/admin")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
    void adminRoleAccessesUserPanelAndAdminPanelAndBlocksDeletingLastAdmin() throws Exception {
        mockMvc.perform(get("/panel")).andExpect(status().isOk());
        mockMvc.perform(get("/admin")).andExpect(status().isOk());

        User admin = userRepository.findByEmailIgnoreCase("admin@example.com").orElseThrow();
        mockMvc.perform(post("/admin/uzytkownicy/" + admin.getId() + "/usun").with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(userRepository.findByEmailIgnoreCase("admin@example.com")).isPresent();
    }

    @Test
    void registerPurchaseReserveAndCascadeDeleteUserFlow() throws Exception {
        // 1. Rejestracja nowego użytkownika
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("firstName", "Piotr")
                        .param("lastName", "Testowy")
                        .param("email", "piotr.testowy@example.com")
                        .param("phone", "")
                        .param("password", "sekret123")
                        .param("confirmPassword", "sekret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User created = userRepository.findByEmailIgnoreCase("piotr.testowy@example.com").orElseThrow();
        assertThat(created.getRole()).isEqualTo(Role.ROLE_USER);

        // 2. Zakup karnetu, wystawienie opinii, rezerwacja treningu i usunięcie własnego konta
        MembershipPlan plan = membershipPlanRepository.findAll().getFirst();
        User trainer = userRepository.findByRoleOrderByLastNameAsc(Role.ROLE_TRAINER).getFirst();

        mockMvc.perform(post("/panel/karnet/kup")
                        .with(csrf())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("piotr.testowy@example.com").roles("USER"))
                        .param("planId", plan.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/panel"));

        mockMvc.perform(post("/panel/opinie/dodaj")
                        .with(csrf())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("piotr.testowy@example.com").roles("USER"))
                        .param("rating", "5")
                        .param("content", "Świetna siłownia testowa!"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/rezerwacja")
                        .with(csrf())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("piotr.testowy@example.com").roles("USER"))
                        .param("trainerId", trainer.getId().toString())
                        .param("trainingDate", LocalDate.now().plusDays(3).toString())
                        .param("trainingTime", "16:30")
                        .param("clientNote", "Cel testowy"))
                .andExpect(status().is3xxRedirection());

        // 3. Kaskadowe usunięcie własnego konta + automatyczne wylogowanie
        mockMvc.perform(post("/panel/konto/usun")
                        .with(csrf())
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("piotr.testowy@example.com").roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?deleted=true"));

        assertThat(userRepository.findByEmailIgnoreCase("piotr.testowy@example.com")).isEmpty();
        assertThat(reservationRepository.findAll())
                .noneMatch(r -> "piotr.testowy@example.com".equalsIgnoreCase(r.getClient().getEmail()));
    }
}
