package com.gymmanager.app.admin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GymAdminRepository extends JpaRepository<GymAdmin, Long> {
    Optional<GymAdmin> findByUsername(String username);
}
