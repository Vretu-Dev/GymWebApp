package com.example.gymwebapp.controller;

import com.example.gymwebapp.dto.ReviewDto;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.service.MembershipService;
import com.example.gymwebapp.service.NewsService;
import com.example.gymwebapp.service.ReviewService;
import com.example.gymwebapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class PublicController {

    private final MembershipService membershipService;
    private final NewsService newsService;
    private final UserService userService;
    private final ReviewService reviewService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("latestNews", newsService.getLatestNews());
        model.addAttribute("averageRating", reviewService.getAverageRating());
        model.addAttribute("reviewCount", reviewService.getReviewCount());
        model.addAttribute("plans", membershipService.getAllPlans());
        model.addAttribute("trainerCount", userService.getAllTrainers().size());
        return "index";
    }

    @GetMapping("/cennik")
    public String pricing(Model model) {
        model.addAttribute("plans", membershipService.getAllPlans());
        return "pricing";
    }

    @GetMapping("/aktualnosci")
    public String news(Model model) {
        model.addAttribute("newsItems", newsService.getAllNews());
        return "news";
    }

    @GetMapping("/trenerzy")
    public String trainers(Model model) {
        model.addAttribute("trainers", userService.getAllTrainers());
        return "trainers";
    }

    @GetMapping("/opinie")
    public String reviews(Model model, Authentication authentication) {
        model.addAttribute("reviews", reviewService.getAllReviews());
        model.addAttribute("averageRating", reviewService.getAverageRating());
        model.addAttribute("reviewCount", reviewService.getReviewCount());
        model.addAttribute("reviewDto", new ReviewDto());

        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            User currentUser = userService.getByEmail(authentication.getName());
            model.addAttribute("currentUserId", currentUser.getId());
        }
        return "reviews";
    }

    @GetMapping("/lokalizacja")
    public String location() {
        return "location";
    }

    @GetMapping("/error-403")
    public String accessDenied() {
        return "error-403";
    }
}
