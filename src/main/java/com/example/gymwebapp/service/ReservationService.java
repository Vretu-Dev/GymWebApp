package com.example.gymwebapp.service;

import com.example.gymwebapp.dto.ReservationDto;
import com.example.gymwebapp.model.Reservation;
import com.example.gymwebapp.model.ReservationStatus;
import com.example.gymwebapp.model.Role;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.repository.ReservationRepository;
import com.example.gymwebapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public List<Reservation> getClientReservations(User client) {
        return reservationRepository.findByClientOrderByTrainingDateTimeDesc(client);
    }

    public List<Reservation> getTrainerReservations(User trainer) {
        return reservationRepository.findByTrainerOrderByTrainingDateTimeAsc(trainer);
    }

    @Transactional
    public Reservation createReservation(User client, ReservationDto dto) {
        User managedClient = userRepository.findById(client.getId())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono konta użytkownika."));
        User trainer = userRepository.findById(dto.getTrainerId())
                .orElseThrow(() -> new IllegalArgumentException("Wybrany trener nie istnieje."));

        if (trainer.getRole() != Role.ROLE_TRAINER) {
            throw new IllegalArgumentException("Wybrana osoba nie posiada uprawnień trenera personalnego.");
        }

        LocalDateTime trainingDateTime = LocalDateTime.of(dto.getTrainingDate(), dto.getTrainingTime());
        if (trainingDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Data i godzina treningu muszą być w przyszłości.");
        }

        String note = (dto.getClientNote() != null && !dto.getClientNote().isBlank())
                ? dto.getClientNote().trim() : null;

        Reservation reservation = Reservation.builder()
                .client(managedClient)
                .trainer(trainer)
                .trainingDateTime(trainingDateTime)
                .clientNote(note)
                .status(ReservationStatus.OCZEKUJACA)
                .build();

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation updateReservationByTrainer(User trainer, Long reservationId, ReservationStatus newStatus, String trainerReply) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wskazanej rezerwacji."));

        if (!reservation.getTrainer().getId().equals(trainer.getId())) {
            throw new IllegalStateException("Nie masz uprawnień do zarządzania tą rezerwacją.");
        }

        if (newStatus != ReservationStatus.ZAAKCEPTOWANA && newStatus != ReservationStatus.ODRZUCONA) {
            throw new IllegalArgumentException("Nieprawidłowy status rezerwacji.");
        }

        reservation.setStatus(newStatus);
        reservation.setTrainerReply((trainerReply != null && !trainerReply.isBlank()) ? trainerReply.trim() : null);
        return reservationRepository.save(reservation);
    }
}
