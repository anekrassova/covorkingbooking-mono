package org.example.covorkingbookingmonolit.repository;

import org.example.covorkingbookingmonolit.entity.Room;
import org.example.covorkingbookingmonolit.entity.WorkPlace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkPlaceRepository extends JpaRepository<WorkPlace, Long> {
    Optional<Room> findRoomByPlaceId(Long placeId);
}
