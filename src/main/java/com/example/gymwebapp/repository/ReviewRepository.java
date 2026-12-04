package com.example.gymwebapp.repository;

import com.example.gymwebapp.model.Review;
import com.example.gymwebapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findAllByOrderByCreatedAtDesc();

    List<Review> findByAuthorOrderByCreatedAtDesc(User author);

    @Query("SELECT AVG(r.rating) FROM Review r")
    Double findAverageRating();
}
