package org.example.covorkingbookingmonolit.repository;

import org.example.covorkingbookingmonolit.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    // проверка что пользователь уже составлял отзыа об этой локации
    boolean existsByUserIdAndLocationLocationId(Long userId, Long locationId);

    List<Review> findAllByUserId(Long userId);
}
