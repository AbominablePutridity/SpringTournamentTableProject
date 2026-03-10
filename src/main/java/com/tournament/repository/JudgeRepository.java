package com.tournament.repository;

import com.tournament.entity.Judge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JudgeRepository extends JpaRepository<Judge, Long> {
    Optional<Judge> findByEmail(String email);
    Optional<Judge> findByLicenseNumber(String licenseNumber);
    boolean existsByEmail(String email);
    boolean existsByLicenseNumber(String licenseNumber);
}
