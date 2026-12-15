package com.klu.hastane.repository;

import com.klu.hastane.domain.entity.BildirimLogu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BildirimLoguRepository extends JpaRepository<BildirimLogu, Long> {

    List<BildirimLogu> findTop30ByAliciKullaniciIdOrderByOlusturulmaTarihiDesc(Long kullaniciId);

    List<BildirimLogu> findTop50ByOrderByOlusturulmaTarihiDesc();
}
