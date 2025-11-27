package org.example.covorkingbookingmonolit.service;

import org.example.covorkingbookingmonolit.entity.Location;
import org.example.covorkingbookingmonolit.entity.Review;
import org.example.covorkingbookingmonolit.entity.User;
import org.example.covorkingbookingmonolit.repository.BookingRepository;
import org.example.covorkingbookingmonolit.repository.LocationRepository;
import org.example.covorkingbookingmonolit.repository.ReviewRepository;
import org.example.covorkingbookingmonolit.repository.UserRepository;
import org.example.covorkingbookingmonolit.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private Long getUserIdFromToken(String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7).trim();
            System.out.println("token ("+token+")");
        }
        token = token.replaceAll("\\s+", "");

        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("Невалидный токен! --BookingService--");
        }
        return jwtUtil.extractUserId(token);
    }

    public Review addReview(String token, Long locationId, int rating, String comment) {
        Long userId = getUserIdFromToken(token);

        if (!bookingRepository.hasUserCompletedBooking(userId, locationId)) {
            throw new RuntimeException("Вы не можете оставить отзыв для этой локации, так как у вас нет завершенных бронирований.");
        }

        if (reviewRepository.existsByUserIdAndLocationLocationId(userId, locationId)) {
            throw new RuntimeException("Вы уже оставили отзыв для этой локации.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Локация не найдена"));

        Review review = new Review();
        review.setUser(user);
        review.setLocation(location);
        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }

    public void deleteReview(Long reviewId, String token) {
        Long userId = getUserIdFromToken(token);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Отзыв не найден"));

        if (!review.getUser().getId().equals(userId)) {
            throw new RuntimeException("Вы можете удалить только свой отзыв.");
        }

        reviewRepository.delete(review);
    }

    public List<Review> getUserReviews(String token) {
        Long userId = getUserIdFromToken(token);

        return reviewRepository.findAllByUserId(userId);
    }
}
