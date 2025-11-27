package org.example.covorkingbookingmonolit.repository;

import org.example.covorkingbookingmonolit.entity.WorkPlaceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkPlaceStatusRepository extends JpaRepository<WorkPlaceStatus, Long> {}
