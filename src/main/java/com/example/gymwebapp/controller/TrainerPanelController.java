package com.example.gymwebapp.controller;

import com.example.gymwebapp.dto.TrainerProfileDto;
import com.example.gymwebapp.model.ReservationStatus;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.service.ReservationService;
import com.example.gymwebapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/trener")
@RequiredArgsConstructor
public class TrainerPanelController {

    private final UserService userService;
    private final ReservationService reservationService;

    @GetMapping
    public String trainerPanel(Authentication authentication, Model model) {
        User trainer = userService.getByEmail(authentication.getName());
        if (!model.containsAttribute("trainerProfileDto")) {
            TrainerProfileDto dto = new TrainerProfileDto(
                    trainer.getSpecialization() != null ? trainer.getSpecialization() : "",
                    trainer.getBio() != null ? trainer.getBio() : ""
            );
            model.addAttribute("trainerProfileDto", dto);
        }
        model.addAttribute("trainer", trainer);
        model.addAttribute("reservations", reservationService.getTrainerReservations(trainer));
        return "trainer-panel";
    }

    @PostMapping("/profil")
    public String updateProfile(@Valid @ModelAttribute("trainerProfileDto") TrainerProfileDto trainerProfileDto,
                                BindingResult bindingResult,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        User trainer = userService.getByEmail(authentication.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("trainer", trainer);
            model.addAttribute("reservations", reservationService.getTrainerReservations(trainer));
            return "trainer-panel";
        }

        userService.updateTrainerProfile(trainer, trainerProfileDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Twój profil trenerski (specjalizacja i opis na stronie /trenerzy) został zaktualizowany.");
        return "redirect:/trener";
    }

    @PostMapping("/rezerwacje/{id}/status")
    public String updateReservationStatus(@PathVariable Long id,
                                          @RequestParam ReservationStatus status,
                                          @RequestParam(required = false) String trainerReply,
                                          Authentication authentication,
                                          RedirectAttributes redirectAttributes) {
        User trainer = userService.getByEmail(authentication.getName());
        reservationService.updateReservationByTrainer(trainer, id, status, trainerReply);
        redirectAttributes.addFlashAttribute("successMessage",
                "Zaktualizowano status rezerwacji na „" + status.getDisplayName() + "” oraz zapisano odpowiedź dla klienta.");
        return "redirect:/trener";
    }
}
