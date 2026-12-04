package com.example.gymwebapp.controller;

import com.example.gymwebapp.dto.PasswordChangeDto;
import com.example.gymwebapp.dto.ReservationDto;
import com.example.gymwebapp.dto.ReviewDto;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.model.UserMembership;
import com.example.gymwebapp.service.MembershipService;
import com.example.gymwebapp.service.ReservationService;
import com.example.gymwebapp.service.ReviewService;
import com.example.gymwebapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/panel")
@RequiredArgsConstructor
public class UserPanelController {

    private final UserService userService;
    private final MembershipService membershipService;
    private final ReservationService reservationService;
    private final ReviewService reviewService;

    @GetMapping
    public String userPanel(@RequestParam(required = false) Long planId,
                            Authentication authentication,
                            Model model) {
        User user = userService.getByEmail(authentication.getName());
        populatePanelModel(model, user, planId);
        return "panel";
    }

    @PostMapping("/karnet/kup")
    public String purchaseMembership(@RequestParam Long planId,
                                     Authentication authentication,
                                     RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        UserMembership membership = membershipService.purchaseOrExtendPlan(user, planId);
        String formattedDate = membership.getEndDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        redirectAttributes.addFlashAttribute("successMessage",
                "Płatność zakończona sukcesem! Aktywowano/przedłużono plan „"
                        + membership.getPlan().getName() + "” (ważny do " + formattedDate + ").");
        return "redirect:/panel";
    }

    @PostMapping("/opinie/dodaj")
    public String addReview(@Valid @ModelAttribute("reviewDto") ReviewDto reviewDto,
                            BindingResult bindingResult,
                            @RequestParam(required = false, defaultValue = "panel") String source,
                            Authentication authentication,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        if (bindingResult.hasErrors()) {
            if ("opinie".equals(source)) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Nie udało się dodać opinii – upewnij się, że treść ma co najmniej 5 znaków i wybrano ocenę 1–5.");
                return "redirect:/opinie";
            }
            populatePanelModel(model, user, null);
            return "panel";
        }

        reviewService.addReview(user, reviewDto);
        redirectAttributes.addFlashAttribute("successMessage", "Dziękujemy! Twoja opinia została opublikowana.");
        if ("opinie".equals(source)) {
            return "redirect:/opinie";
        }
        return "redirect:/panel#opinie";
    }

    @PostMapping("/opinie/usun/{id}")
    public String deleteOwnReview(@PathVariable Long id,
                                  @RequestParam(required = false, defaultValue = "panel") String source,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        reviewService.deleteOwnReview(user, id);
        redirectAttributes.addFlashAttribute("successMessage", "Twoja opinia została usunięta.");
        if ("opinie".equals(source)) {
            return "redirect:/opinie";
        }
        return "redirect:/panel#opinie";
    }

    @PostMapping("/rezerwacja/dodaj")
    public String addReservationFromPanel(@Valid @ModelAttribute("reservationDto") ReservationDto reservationDto,
                                          BindingResult bindingResult,
                                          Authentication authentication,
                                          Model model,
                                          RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());

        if (reservationDto.getTrainingDate() != null && reservationDto.getTrainingTime() != null) {
            LocalDateTime dt = LocalDateTime.of(reservationDto.getTrainingDate(), reservationDto.getTrainingTime());
            if (dt.isBefore(LocalDateTime.now())) {
                bindingResult.rejectValue("trainingDate", "date.past", "Data i godzina treningu muszą być w przyszłości");
            }
        }

        if (bindingResult.hasErrors()) {
            populatePanelModel(model, user, null);
            return "panel";
        }

        reservationService.createReservation(user, reservationDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Rezerwacja treningu została utworzona i oczekuje na decyzję trenera.");
        return "redirect:/panel#rezerwacje";
    }

    @PostMapping("/haslo/zmien")
    public String changePassword(@Valid @ModelAttribute("passwordChangeDto") PasswordChangeDto passwordChangeDto,
                                 BindingResult bindingResult,
                                 Authentication authentication,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());

        if (passwordChangeDto.getNewPassword() != null && passwordChangeDto.getConfirmNewPassword() != null
                && !passwordChangeDto.getNewPassword().equals(passwordChangeDto.getConfirmNewPassword())) {
            bindingResult.rejectValue("confirmNewPassword", "password.mismatch", "Nowe hasło i jego potwierdzenie nie są identyczne");
        }

        if (bindingResult.hasErrors()) {
            populatePanelModel(model, user, null);
            return "panel";
        }

        try {
            userService.changePassword(user, passwordChangeDto);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("currentPassword", "password.invalid", ex.getMessage());
            populatePanelModel(model, user, null);
            return "panel";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Hasło do konta zostało pomyślnie zmienione.");
        return "redirect:/panel#ustawienia";
    }

    @PostMapping("/konto/usun")
    public String deleteOwnAccount(Authentication authentication,
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        try {
            userService.deleteOwnAccount(user);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/panel#ustawienia";
        }

        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/login?deleted=true";
    }

    private void populatePanelModel(Model model, User user, Long selectedPlanId) {
        model.addAttribute("user", user);
        model.addAttribute("membershipStatus", user.getMembershipStatus());
        model.addAttribute("membership", user.getMembership());
        model.addAttribute("plans", membershipService.getAllPlans());
        model.addAttribute("selectedPlanId", selectedPlanId);
        model.addAttribute("trainers", userService.getAllTrainers());
        model.addAttribute("myReservations", reservationService.getClientReservations(user));
        model.addAttribute("myReviews", reviewService.getUserReviews(user));
        model.addAttribute("minDate", LocalDate.now().toString());

        if (!model.containsAttribute("reviewDto")) {
            model.addAttribute("reviewDto", new ReviewDto());
        }
        if (!model.containsAttribute("reservationDto")) {
            ReservationDto resDto = new ReservationDto();
            resDto.setTrainingDate(LocalDate.now().plusDays(1));
            resDto.setTrainingTime(LocalTime.of(17, 0));
            model.addAttribute("reservationDto", resDto);
        }
        if (!model.containsAttribute("passwordChangeDto")) {
            model.addAttribute("passwordChangeDto", new PasswordChangeDto());
        }
    }
}
