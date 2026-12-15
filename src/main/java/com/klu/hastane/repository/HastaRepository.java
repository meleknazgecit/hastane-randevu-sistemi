package com.klu.hastane.repository;

import com.klu.hastane.domain.entity.Hasta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HastaRepository extends JpaRepository<Hasta, Long> {

    Optional<Hasta> findByHastaNoIgnoreCase(String hastaNo);

    @Query("""
        SELECT h FROM Hasta h
        WHERE (:arama IS NULL OR :arama = ''
            OR LOWER(h.ad) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR LOWER(h.soyad) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR LOWER(CONCAT(h.ad, ' ', h.soyad)) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR LOWER(h.hastaNo) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR h.tcKimlikNo LIKE CONCAT('%', :arama, '%'))
        ORDER BY h.ad ASC, h.soyad ASC
        """)
    List<Hasta> araHastalar(@Param("arama") String arama);
}
