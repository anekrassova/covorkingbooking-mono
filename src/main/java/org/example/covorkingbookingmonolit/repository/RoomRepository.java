package org.example.covorkingbookingmonolit.repository;

import org.example.covorkingbookingmonolit.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {}
