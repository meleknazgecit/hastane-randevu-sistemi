package com.klu.hastane.repository;

import com.klu.hastane.domain.entity.Randevu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RandevuRepository extends JpaRepository<Randevu, Long> {

    List<Randevu> findByHastaIdOrderByRandevuTarihiDescBaslangicSaatiDesc(Long hastaId);

    List<Randevu> findByDoktorIdAndRandevuTarihiOrderByBaslangicSaatiAsc(Long doktorId, LocalDate tarih);

    List<Randevu> findByDoktorIdAndRandevuTarihiBetweenOrderByRandevuTarihiAscBaslangicSaatiAsc(
            Long doktorId, LocalDate baslangic, LocalDate bitis);

    @Query("""
        SELECT r FROM Randevu r
        WHERE (:doktorId IS NULL OR r.doktor.id = :doktorId)
          AND (:hastaId IS NULL OR r.hasta.id = :hastaId)
          AND (:baslangicTarihi IS NULL OR r.randevuTarihi >= :baslangicTarihi)
          AND (:bitisTarihi IS NULL OR r.randevuTarihi <= :bitisTarihi)
        ORDER BY r.randevuTarihi DESC, r.baslangicSaati DESC
        """)
    List<Randevu> filtreliListele(@Param("doktorId") Long doktorId,
                                  @Param("hastaId") Long hastaId,
                                  @Param("baslangicTarihi") LocalDate baslangicTarihi,
                                  @Param("bitisTarihi") LocalDate bitisTarihi);
}
