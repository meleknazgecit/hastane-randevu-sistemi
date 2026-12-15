package com.klu.hastane.repository;

import com.klu.hastane.domain.entity.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {

    @Query("SELECT k FROM Kullanici k WHERE LOWER(k.kullaniciAdi) = LOWER(:giris) OR LOWER(k.email) = LOWER(:giris)")
    Optional<Kullanici> findByKullaniciAdiOrEmail(@Param("giris") String giris);

    boolean existsByKullaniciAdiIgnoreCase(String kullaniciAdi);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByTcKimlikNo(String tcKimlikNo);
}
