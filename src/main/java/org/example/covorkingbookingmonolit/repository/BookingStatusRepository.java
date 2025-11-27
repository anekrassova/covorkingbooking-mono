package org.example.covorkingbookingmonolit.repository;

import org.example.covorkingbookingmonolit.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingStatusRepository extends JpaRepository<BookingStatus, Long> {}
