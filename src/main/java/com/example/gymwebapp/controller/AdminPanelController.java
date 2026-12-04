package com.example.gymwebapp.controller;

import com.example.gymwebapp.dto.AdminCreateUserDto;
import com.example.gymwebapp.dto.NewsItemDto;
import com.example.gymwebapp.model.Role;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.model.UserMembership;
import com.example.gymwebapp.repository.UserRepository;
import com.example.gymwebapp.service.MembershipService;
import com.example.gymwebapp.service.NewsService;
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

import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminPanelController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final MembershipService membershipService;
    private final ReviewService reviewService;
    private final NewsService newsService;

    @GetMapping
    public String adminPanel(Model model) {
        populateAdminModel(model);
        return "admin-panel";
    }

    @PostMapping("/uzytkownicy/dodaj")
    public String createUser(@Valid @ModelAttribute("createUserDto") AdminCreateUserDto createUserDto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (createUserDto.getEmail() != null && !createUserDto.getEmail().isBlank()
                && userRepository.existsByEmailIgnoreCase(createUserDto.getEmail().trim())) {
            bindingResult.rejectValue("email", "email.duplicate", "Użytkownik z tym adresem e-mail już istnieje");
        }

        if (bindingResult.hasErrors()) {
            populateAdminModel(model);
            return "admin-panel";
        }

        User created = userService.createUserByAdmin(createUserDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Utworzono nowe konto użytkownika: " + created.getFullName() + " (" + created.getRole().getDisplayName() + ").");
        return "redirect:/admin";
    }

    @PostMapping("/uzytkownicy/{id}/rola")
    public String changeRole(@PathVariable Long id,
                             @RequestParam Role role,
                             Authentication authentication,
                             HttpServletRequest request,
                             HttpServletResponse response,
                             RedirectAttributes redirectAttributes) {
        User currentAdmin = userService.getByEmail(authentication.getName());
        userService.changeUserRole(id, role);

        if (currentAdmin.getId().equals(id) && role != Role.ROLE_ADMIN) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            return "redirect:/login?logout=true";
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Zmieniono rolę użytkownika na: " + role.getDisplayName() + ".");
        return "redirect:/admin";
    }

    @PostMapping("/uzytkownicy/{id}/usun")
    public String deleteUser(@PathVariable Long id,
                             Authentication authentication,
                             HttpServletRequest request,
                             HttpServletResponse response,
                             RedirectAttributes redirectAttributes) {
        User currentAdmin = userService.getByEmail(authentication.getName());
        boolean deletingSelf = currentAdmin.getId().equals(id);

        userService.deleteUserByAdmin(id);

        if (deletingSelf) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            return "redirect:/login?deleted=true";
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Konto użytkownika oraz wszystkie powiązane dane zostały usunięte.");
        return "redirect:/admin";
    }

    @PostMapping("/karnety/nadaj")
    public String assignMembership(@RequestParam Long userId,
                                   @RequestParam Long planId,
                                   RedirectAttributes redirectAttributes) {
        UserMembership membership = membershipService.assignMembershipByAdmin(userId, planId);
        String formattedDate = membership.getEndDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        redirectAttributes.addFlashAttribute("successMessage",
                "Nadano karnet „" + membership.getPlan().getName() + "” użytkownikowi "
                        + membership.getUser().getFullName() + " (ważny do " + formattedDate + ").");
        return "redirect:/admin#karnety";
    }

    @PostMapping("/karnety/przedluz")
    public String extendMembership(@RequestParam Long userId,
                                   @RequestParam(required = false) Long planId,
                                   @RequestParam(defaultValue = "30") int days,
                                   RedirectAttributes redirectAttributes) {
        UserMembership membership = membershipService.extendMembershipByAdmin(userId, planId, days);
        String formattedDate = membership.getEndDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        redirectAttributes.addFlashAttribute("successMessage",
                "Przedłużono karnet użytkownika " + membership.getUser().getFullName()
                        + " o " + days + " dni (nowa data ważności: " + formattedDate + ").");
        return "redirect:/admin#karnety";
    }

    @PostMapping("/karnety/{userId}/anuluj")
    public String cancelMembership(@PathVariable Long userId,
                                   RedirectAttributes redirectAttributes) {
        User targetUser = userService.getById(userId);
        membershipService.cancelMembershipByAdmin(userId);
        redirectAttributes.addFlashAttribute("successMessage",
                "Anulowano karnet użytkownika " + targetUser.getFullName() + ".");
        return "redirect:/admin#karnety";
    }

    @PostMapping("/opinie/{id}/usun")
    public String deleteReview(@PathVariable Long id,
                               RedirectAttributes redirectAttributes) {
        reviewService.deleteReviewByAdmin(id);
        redirectAttributes.addFlashAttribute("successMessage", "Opinia została usunięta przez moderatora.");
        return "redirect:/admin#opinie";
    }

    @PostMapping("/aktualnosci/dodaj")
    public String addNews(@Valid @ModelAttribute("newsItemDto") NewsItemDto newsItemDto,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateAdminModel(model);
            return "admin-panel";
        }
        newsService.addNews(newsItemDto);
        redirectAttributes.addFlashAttribute("successMessage", "Opublikowano nową aktualność na stronie klubu.");
        return "redirect:/admin#aktualnosci";
    }

    @PostMapping("/aktualnosci/{id}/usun")
    public String deleteNews(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        newsService.deleteNews(id);
        redirectAttributes.addFlashAttribute("successMessage", "Wpis z aktualności został usunięty.");
        return "redirect:/admin#aktualnosci";
    }

    private void populateAdminModel(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("plans", membershipService.getAllPlans());
        model.addAttribute("reviews", reviewService.getAllReviews());
        model.addAttribute("newsItems", newsService.getAllNews());
        model.addAttribute("roles", Role.values());

        if (!model.containsAttribute("createUserDto")) {
            model.addAttribute("createUserDto", new AdminCreateUserDto());
        }
        if (!model.containsAttribute("newsItemDto")) {
            model.addAttribute("newsItemDto", new NewsItemDto());
        }
    }
}
