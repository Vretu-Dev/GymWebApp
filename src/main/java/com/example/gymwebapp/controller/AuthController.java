package com.example.gymwebapp.controller;

import com.example.gymwebapp.dto.RegisterDto;
import com.example.gymwebapp.repository.UserRepository;
import com.example.gymwebapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerDto")) {
            model.addAttribute("registerDto", new RegisterDto());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerDto") RegisterDto registerDto,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        if (registerDto.getEmail() != null && !registerDto.getEmail().isBlank()
                && userRepository.existsByEmailIgnoreCase(registerDto.getEmail().trim())) {
            bindingResult.rejectValue("email", "email.duplicate", "Konto z podanym adresem e-mail już istnieje");
        }

        if (registerDto.getPassword() != null && registerDto.getConfirmPassword() != null
                && !registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Podane hasła nie są identyczne");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        userService.registerUser(registerDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Konto zostało pomyślnie utworzone! Zaloguj się używając swojego adresu e-mail.");
        return "redirect:/login";
    }
}
