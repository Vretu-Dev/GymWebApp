package com.example.gymwebapp.service;

import com.example.gymwebapp.dto.AdminCreateUserDto;
import com.example.gymwebapp.dto.PasswordChangeDto;
import com.example.gymwebapp.dto.RegisterDto;
import com.example.gymwebapp.dto.TrainerProfileDto;
import com.example.gymwebapp.model.*;
import com.example.gymwebapp.repository.ReservationRepository;
import com.example.gymwebapp.repository.ReviewRepository;
import com.example.gymwebapp.repository.UserMembershipRepository;
import com.example.gymwebapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMembershipRepository userMembershipRepository;
    private final ReservationRepository reservationRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika o adresie e-mail: " + email));
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika o ID: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<User> getAllTrainers() {
        return userRepository.findByRoleOrderByLastNameAsc(Role.ROLE_TRAINER);
    }

    @Transactional
    public User registerUser(RegisterDto dto) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Konto z podanym adresem e-mail już istnieje.");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Podane hasła nie są identyczne.");
        }

        String phone = (dto.getPhone() != null && !dto.getPhone().isBlank()) ? dto.getPhone().trim() : null;

        User user = User.builder()
                .firstName(dto.getFirstName().trim())
                .lastName(dto.getLastName().trim())
                .email(normalizedEmail)
                .phone(phone)
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(Role.ROLE_USER)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public User createUserByAdmin(AdminCreateUserDto dto) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Użytkownik z podanym adresem e-mail już istnieje.");
        }

        String phone = (dto.getPhone() != null && !dto.getPhone().isBlank()) ? dto.getPhone().trim() : null;
        String spec = (dto.getSpecialization() != null && !dto.getSpecialization().isBlank())
                ? dto.getSpecialization().trim() : null;
        String bio = (dto.getBio() != null && !dto.getBio().isBlank())
                ? dto.getBio().trim() : null;

        if (dto.getRole() == Role.ROLE_TRAINER) {
            if (spec == null) {
                spec = "Trening siłowy i funkcjonalny";
            }
            if (bio == null) {
                bio = "Certyfikowany trener personalny w klubie GymRats. Indywidualne podejście do każdego podopiecznego.";
            }
        }

        User user = User.builder()
                .firstName(dto.getFirstName().trim())
                .lastName(dto.getLastName().trim())
                .email(normalizedEmail)
                .phone(phone)
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(dto.getRole())
                .specialization(spec)
                .bio(bio)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public void changeUserRole(Long userId, Role newRole) {
        User user = getById(userId);
        if (user.getRole() == Role.ROLE_ADMIN && newRole != Role.ROLE_ADMIN) {
            long adminCount = userRepository.countByRole(Role.ROLE_ADMIN);
            if (adminCount <= 1) {
                throw new IllegalStateException("Nie można odebrać uprawnień ostatniemu administratorowi w systemie!");
            }
        }

        user.setRole(newRole);
        if (newRole == Role.ROLE_TRAINER) {
            if (user.getSpecialization() == null || user.getSpecialization().isBlank()) {
                user.setSpecialization("Trening personalny i sylwetkowy");
            }
            if (user.getBio() == null || user.getBio().isBlank()) {
                user.setBio("Trener personalny w klubie GymRats. Zapraszam na wspólne treningi!");
            }
        }
        userRepository.save(user);
    }

    @Transactional
    public void updateTrainerProfile(User trainer, TrainerProfileDto dto) {
        User managed = getById(trainer.getId());
        managed.setSpecialization(dto.getSpecialization().trim());
        managed.setBio(dto.getBio().trim());
        userRepository.save(managed);
    }

    @Transactional
    public void changePassword(User user, PasswordChangeDto dto) {
        User managed = getById(user.getId());
        if (!passwordEncoder.matches(dto.getCurrentPassword(), managed.getPassword())) {
            throw new IllegalArgumentException("Obecne hasło jest nieprawidłowe.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
            throw new IllegalArgumentException("Nowe hasło oraz jego potwierdzenie nie są identyczne.");
        }
        managed.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(managed);
    }

    @Transactional
    public void deleteOwnAccount(User user) {
        User managed = getById(user.getId());
        if (managed.getRole() == Role.ROLE_ADMIN && userRepository.countByRole(Role.ROLE_ADMIN) <= 1) {
            throw new IllegalStateException("Nie można usunąć ostatniego konta administratora w systemie!");
        }
        deleteUserCascade(managed);
    }

    @Transactional
    public void deleteUserByAdmin(Long userId) {
        User managed = getById(userId);
        if (managed.getRole() == Role.ROLE_ADMIN && userRepository.countByRole(Role.ROLE_ADMIN) <= 1) {
            throw new IllegalStateException("Nie można usunąć ostatniego konta administratora w systemie!");
        }
        deleteUserCascade(managed);
    }

    private void deleteUserCascade(User managed) {
        List<Reservation> clientRes = reservationRepository.findByClientOrderByTrainingDateTimeDesc(managed);
        for (Reservation r : clientRes) {
            if (r.getTrainer() != null) {
                r.getTrainer().getTrainerReservations().remove(r);
            }
        }
        reservationRepository.deleteAll(clientRes);

        List<Reservation> trainerRes = reservationRepository.findByTrainerOrderByTrainingDateTimeAsc(managed);
        for (Reservation r : trainerRes) {
            if (r.getClient() != null) {
                r.getClient().getClientReservations().remove(r);
            }
        }
        reservationRepository.deleteAll(trainerRes);

        managed.getClientReservations().clear();
        managed.getTrainerReservations().clear();

        List<Review> userReviews = reviewRepository.findByAuthorOrderByCreatedAtDesc(managed);
        reviewRepository.deleteAll(userReviews);
        managed.getReviews().clear();

        if (managed.getMembership() != null) {
            UserMembership membership = managed.getMembership();
            managed.setMembership(null);
            userMembershipRepository.delete(membership);
        }

        userRepository.delete(managed);
        userRepository.flush();
    }
}
