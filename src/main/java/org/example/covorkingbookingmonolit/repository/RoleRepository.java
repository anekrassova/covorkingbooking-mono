package org.example.covorkingbookingmonolit.repository;

import org.example.covorkingbookingmonolit.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
}
