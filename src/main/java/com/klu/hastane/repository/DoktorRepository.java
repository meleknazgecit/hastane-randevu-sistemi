package com.klu.hastane.repository;

import com.klu.hastane.domain.entity.Doktor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoktorRepository extends JpaRepository<Doktor, Long> {

    List<Doktor> findByBransIdAndAktifTrueOrderByAdAsc(Long bransId);

    @Query("""
        SELECT d FROM Doktor d
        WHERE (:bransId IS NULL OR d.brans.id = :bransId)
          AND (:arama IS NULL OR :arama = ''
            OR LOWER(d.ad) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR LOWER(d.soyad) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR LOWER(CONCAT(d.ad, ' ', d.soyad)) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR LOWER(d.brans.ad) LIKE LOWER(CONCAT('%', :arama, '%'))
            OR LOWER(d.sicilNo) LIKE LOWER(CONCAT('%', :arama, '%')))
        ORDER BY d.brans.ad ASC, d.ad ASC, d.soyad ASC
        """)
    List<Doktor> araDoktorlar(@Param("arama") String arama, @Param("bransId") Long bransId);
}
