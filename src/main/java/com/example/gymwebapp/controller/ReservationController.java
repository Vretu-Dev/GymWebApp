package com.example.gymwebapp.controller;

import com.example.gymwebapp.dto.ReservationDto;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.service.ReservationService;
import com.example.gymwebapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final UserService userService;

    @GetMapping("/rezerwacja")
    public String reservationPage(@RequestParam(required = false) Long trainerId,
                                  Authentication authentication,
                                  Model model) {
        User currentUser = userService.getByEmail(authentication.getName());

        if (!model.containsAttribute("reservationDto")) {
            ReservationDto dto = new ReservationDto();
            dto.setTrainerId(trainerId);
            dto.setTrainingDate(LocalDate.now().plusDays(1));
            dto.setTrainingTime(LocalTime.of(17, 0));
            model.addAttribute("reservationDto", dto);
        }

        model.addAttribute("trainers", userService.getAllTrainers());
        model.addAttribute("myReservations", reservationService.getClientReservations(currentUser));
        model.addAttribute("minDate", LocalDate.now().toString());
        return "reservation";
    }

    @PostMapping("/rezerwacja")
    public String createReservation(@Valid @ModelAttribute("reservationDto") ReservationDto reservationDto,
                                    BindingResult bindingResult,
                                    Authentication authentication,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByEmail(authentication.getName());

        if (reservationDto.getTrainingDate() != null && reservationDto.getTrainingTime() != null) {
            LocalDateTime dt = LocalDateTime.of(reservationDto.getTrainingDate(), reservationDto.getTrainingTime());
            if (dt.isBefore(LocalDateTime.now())) {
                bindingResult.rejectValue("trainingDate", "date.past", "Data i godzina treningu muszą być w przyszłości");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("trainers", userService.getAllTrainers());
            model.addAttribute("myReservations", reservationService.getClientReservations(currentUser));
            model.addAttribute("minDate", LocalDate.now().toString());
            return "reservation";
        }

        reservationService.createReservation(currentUser, reservationDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Rezerwacja treningu personalnego została wysłana! Status rezerwacji sprawdzisz poniżej.");
        return "redirect:/panel#rezerwacje";
    }
}
