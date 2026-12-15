package com.klu.hastane.repository;

import com.klu.hastane.domain.entity.Brans;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BransRepository extends JpaRepository<Brans, Long> {
    Optional<Brans> findByAdIgnoreCase(String ad);
    boolean existsByAdIgnoreCase(String ad);
}
