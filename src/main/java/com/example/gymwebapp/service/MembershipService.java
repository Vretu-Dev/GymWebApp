package com.example.gymwebapp.service;

import com.example.gymwebapp.model.MembershipPlan;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.model.UserMembership;
import com.example.gymwebapp.repository.MembershipPlanRepository;
import com.example.gymwebapp.repository.UserMembershipRepository;
import com.example.gymwebapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipService {

    private final MembershipPlanRepository membershipPlanRepository;
    private final UserMembershipRepository userMembershipRepository;
    private final UserRepository userRepository;

    public List<MembershipPlan> getAllPlans() {
        return membershipPlanRepository.findAllByOrderByPriceAsc();
    }

    public MembershipPlan getPlanById(Long planId) {
        return membershipPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wybranego planu karnetu."));
    }

    @Transactional
    public UserMembership purchaseOrExtendPlan(User currentUser, Long planId) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika."));
        MembershipPlan plan = getPlanById(planId);
        LocalDate today = LocalDate.now();

        UserMembership membership = user.getMembership();
        if (membership == null) {
            membership = UserMembership.builder()
                    .user(user)
                    .plan(plan)
                    .startDate(today)
                    .endDate(today.plusDays(plan.getDurationDays()))
                    .build();
            user.setMembership(membership);
        } else if (membership.isActive()) {
            membership.setPlan(plan);
            membership.setEndDate(membership.getEndDate().plusDays(plan.getDurationDays()));
        } else {
            membership.setPlan(plan);
            membership.setStartDate(today);
            membership.setEndDate(today.plusDays(plan.getDurationDays()));
        }

        return userMembershipRepository.save(membership);
    }

    @Transactional
    public UserMembership assignMembershipByAdmin(Long userId, Long planId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika."));
        MembershipPlan plan = getPlanById(planId);
        LocalDate today = LocalDate.now();

        UserMembership membership = user.getMembership();
        if (membership == null) {
            membership = UserMembership.builder()
                    .user(user)
                    .plan(plan)
                    .startDate(today)
                    .endDate(today.plusDays(plan.getDurationDays()))
                    .build();
            user.setMembership(membership);
        } else {
            membership.setPlan(plan);
            membership.setStartDate(today);
            membership.setEndDate(today.plusDays(plan.getDurationDays()));
        }

        return userMembershipRepository.save(membership);
    }

    @Transactional
    public UserMembership extendMembershipByAdmin(Long userId, Long planId, int days) {
        if (days <= 0 || days > 3650) {
            throw new IllegalArgumentException("Liczba dni przedłużenia musi mieścić się w przedziale 1–3650.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika."));

        LocalDate today = LocalDate.now();
        UserMembership membership = user.getMembership();

        if (membership != null && membership.isActive()) {
            if (planId != null) {
                membership.setPlan(getPlanById(planId));
            }
            membership.setEndDate(membership.getEndDate().plusDays(days));
            return userMembershipRepository.save(membership);
        }

        MembershipPlan plan;
        if (planId != null) {
            plan = getPlanById(planId);
        } else if (membership != null && membership.getPlan() != null) {
            plan = membership.getPlan();
        } else {
            plan = getAllPlans().stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("Brak dostępnych planów karnetów w bazie."));
        }

        if (membership == null) {
            membership = UserMembership.builder()
                    .user(user)
                    .plan(plan)
                    .startDate(today)
                    .endDate(today.plusDays(days))
                    .build();
            user.setMembership(membership);
        } else {
            membership.setPlan(plan);
            membership.setStartDate(today);
            membership.setEndDate(today.plusDays(days));
        }

        return userMembershipRepository.save(membership);
    }

    @Transactional
    public void cancelMembershipByAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika."));
        UserMembership membership = user.getMembership();
        if (membership != null) {
            user.setMembership(null);
            userMembershipRepository.delete(membership);
            userMembershipRepository.flush();
        }
    }
}
