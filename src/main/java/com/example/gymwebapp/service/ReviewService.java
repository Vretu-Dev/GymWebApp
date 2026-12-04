package com.example.gymwebapp.service;

import com.example.gymwebapp.dto.ReviewDto;
import com.example.gymwebapp.model.Review;
import com.example.gymwebapp.model.User;
import com.example.gymwebapp.repository.ReviewRepository;
import com.example.gymwebapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Review> getUserReviews(User user) {
        return reviewRepository.findByAuthorOrderByCreatedAtDesc(user);
    }

    public double getAverageRating() {
        Double avg = reviewRepository.findAverageRating();
        if (avg == null) {
            return 0.0;
        }
        return Math.round(avg * 10.0) / 10.0;
    }

    public long getReviewCount() {
        return reviewRepository.count();
    }

    @Transactional
    public Review addReview(User author, ReviewDto dto) {
        User managedAuthor = userRepository.findById(author.getId())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika."));

        Review review = Review.builder()
                .author(managedAuthor)
                .rating(dto.getRating())
                .content(dto.getContent().trim())
                .build();

        return reviewRepository.save(review);
    }

    @Transactional
    public void deleteOwnReview(User author, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono opinii."));
        if (!review.getAuthor().getId().equals(author.getId())) {
            throw new IllegalStateException("Możesz usunąć wyłącznie własną opinię.");
        }
        reviewRepository.delete(review);
    }

    @Transactional
    public void deleteReviewByAdmin(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono opinii o podanym ID."));
        reviewRepository.delete(review);
    }
}
