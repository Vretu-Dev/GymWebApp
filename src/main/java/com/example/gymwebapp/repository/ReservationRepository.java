package com.example.gymwebapp.repository;

import com.example.gymwebapp.model.Reservation;
import com.example.gymwebapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientOrderByTrainingDateTimeDesc(User client);

    List<Reservation> findByTrainerOrderByTrainingDateTimeAsc(User trainer);
}
