package com.klu.hastane.controller;

import com.klu.hastane.domain.entity.BildirimLogu;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.dto.DtoMapper;
import com.klu.hastane.dto.GirisIstegi;
import com.klu.hastane.dto.HastaKayitIstegi;
import com.klu.hastane.dto.ProfilGuncelleIstegi;
import com.klu.hastane.exception.KayitBulunamadiException;
import com.klu.hastane.exception.YetkisizIslemException;
import com.klu.hastane.repository.BildirimLoguRepository;
import com.klu.hastane.security.KimlikDogrulamaInterceptor;
import com.klu.hastane.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthVeProfilController {

    private final AuthService authService;
    private final BildirimLoguRepository bildirimRepo;
    private final DtoMapper mapper;

    public AuthVeProfilController(AuthService authService,
                                  BildirimLoguRepository bildirimRepo,
                                  DtoMapper mapper) {
        this.authService = authService;
        this.bildirimRepo = bildirimRepo;
        this.mapper = mapper;
    }

    @PostMapping("/auth/giris")
    public Map<String, Object> giris(@Valid @RequestBody GirisIstegi body) {
        return authService.girisYap(body);
    }

    @PostMapping("/auth/kayit")
    public Map<String, Object> kayit(@Valid @RequestBody HastaKayitIstegi body) {
        return authService.hastaKayitOl(body);
    }

    @GetMapping("/profil")
    public Map<String, Object> profilGetir(
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        return mapper.kullaniciToMap(aktif);
    }

    @PutMapping("/profil")
    public Map<String, Object> profilGuncelle(
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif,
            @Valid @RequestBody ProfilGuncelleIstegi body) {
        return authService.profilGuncelle(aktif, body);
    }

    @GetMapping("/bildirimler")
    public List<Map<String, Object>> bildirimler(
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        List<BildirimLogu> kayitlar = (aktif.getRol() == Rol.PERSONEL)
                ? bildirimRepo.findTop50ByOrderByOlusturulmaTarihiDesc()
                : bildirimRepo.findTop30ByAliciKullaniciIdOrderByOlusturulmaTarihiDesc(aktif.getId());
        return kayitlar.stream().map(mapper::bildirimToMap).toList();
    }

    @PutMapping("/bildirimler/{id}/okundu")
    public Map<String, Object> okunduIsaretle(
            @PathVariable Long id,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        BildirimLogu kayit = bildirimRepo.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Bildirim bulunamadı."));
        boolean sahibiMi = kayit.getAliciKullanici() != null
                && kayit.getAliciKullanici().getId().equals(aktif.getId());
        if (!sahibiMi && aktif.getRol() != Rol.PERSONEL) {
            throw new YetkisizIslemException("Bu bildirimi güncelleme yetkiniz yok.");
        }
        kayit.setOkundu(true);
        return mapper.bildirimToMap(bildirimRepo.save(kayit));
    }
}
