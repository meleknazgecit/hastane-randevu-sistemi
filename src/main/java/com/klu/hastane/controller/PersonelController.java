package com.klu.hastane.controller;

import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.dto.BransIstegi;
import com.klu.hastane.dto.CalismaTakvimiIstegi;
import com.klu.hastane.dto.DoktorKayitIstegi;
import com.klu.hastane.dto.DtoMapper;
import com.klu.hastane.dto.HastaKayitIstegi;
import com.klu.hastane.pattern.singleton.SistemKuralYoneticisi;
import com.klu.hastane.repository.RandevuRepository;
import com.klu.hastane.security.YetkiliRoller;
import com.klu.hastane.service.KullaniciYonetimService;
import com.klu.hastane.service.TakvimVeYogunlukService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personel")
@YetkiliRoller({Rol.PERSONEL})
public class PersonelController {

    private final KullaniciYonetimService yonetimService;
    private final TakvimVeYogunlukService takvimService;
    private final RandevuRepository randevuRepo;
    private final DtoMapper mapper;

    public PersonelController(KullaniciYonetimService yonetimService,
                              TakvimVeYogunlukService takvimService,
                              RandevuRepository randevuRepo,
                              DtoMapper mapper) {
        this.yonetimService = yonetimService;
        this.takvimService = takvimService;
        this.randevuRepo = randevuRepo;
        this.mapper = mapper;
    }

    @GetMapping("/hastalar")
    public List<Map<String, Object>> hastaAra(@RequestParam(required = false) String arama) {
        return yonetimService.hastalariAra(arama);
    }

    @PostMapping("/hastalar")
    public Map<String, Object> hastaEkle(@Valid @RequestBody HastaKayitIstegi body) {
        return yonetimService.hastaOlustur(body);
    }

    @PutMapping("/hastalar/{id}")
    public Map<String, Object> hastaGuncelle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return yonetimService.hastaGuncelle(id, body);
    }

    @DeleteMapping("/hastalar/{id}")
    public Map<String, String> hastaSil(@PathVariable Long id) {
        yonetimService.hastaSil(id);
        return Map.of("mesaj", "Hasta kaydı silindi.");
    }

    @GetMapping("/doktorlar")
    public List<Map<String, Object>> doktorAra(
            @RequestParam(required = false) String arama,
            @RequestParam(required = false) Long bransId) {
        return yonetimService.doktorlariAra(arama, bransId, false);
    }

    @PostMapping("/doktorlar")
    public Map<String, Object> doktorEkle(@Valid @RequestBody DoktorKayitIstegi body) {
        return yonetimService.doktorOlustur(body);
    }

    @PutMapping("/doktorlar/{id}")
    public Map<String, Object> doktorGuncelle(@PathVariable Long id, @Valid @RequestBody DoktorKayitIstegi body) {
        return yonetimService.doktorGuncelle(id, body);
    }

    @DeleteMapping("/doktorlar/{id}")
    public Map<String, String> doktorSil(@PathVariable Long id) {
        yonetimService.doktorSil(id);
        return Map.of("mesaj", "Doktor kaydı silindi.");
    }

    @PostMapping("/branslar")
    public Map<String, Object> bransEkle(@Valid @RequestBody BransIstegi body) {
        return yonetimService.bransOlustur(body);
    }

    @PutMapping("/branslar/{id}")
    public Map<String, Object> bransGuncelle(@PathVariable Long id, @Valid @RequestBody BransIstegi body) {
        return yonetimService.bransGuncelle(id, body);
    }

    @GetMapping("/doktorlar/{doktorId}/takvim")
    public List<Map<String, Object>> doktorTakvimi(@PathVariable Long doktorId) {
        return takvimService.doktorTakviminiGetir(doktorId);
    }

    @PutMapping("/doktorlar/{doktorId}/takvim")
    public List<Map<String, Object>> doktorTakvimGuncelle(
            @PathVariable Long doktorId,
            @Valid @RequestBody List<CalismaTakvimiIstegi> body) {
        return takvimService.doktorTakviminiGuncelle(doktorId, body);
    }

    @GetMapping("/randevular")
    public List<Map<String, Object>> randevuListele(
            @RequestParam(required = false) Long doktorId,
            @RequestParam(required = false) Long hastaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate baslangic,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bitis) {
        return randevuRepo.filtreliListele(doktorId, hastaId, baslangic, bitis)
                .stream()
                .map(mapper::randevuToMap)
                .toList();
    }

    @GetMapping("/yogunluk")
    public List<Map<String, Object>> yogunlukRaporu(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih) {
        LocalDate hedefTarih = (tarih != null) ? tarih : LocalDate.now();
        return takvimService.doktorYogunlukRaporu(hedefTarih);
    }

    @GetMapping("/kurallar")
    public Map<String, Object> kurallariGetir() {
        return SistemKuralYoneticisi.getInstance().getKuralOzeti();
    }

    @PutMapping("/kurallar")
    public Map<String, Object> kurallariGuncelle(@RequestBody Map<String, Object> body) {
        Integer slot = body.get("varsayilanSlotDakika") != null ? Integer.valueOf(body.get("varsayilanSlotDakika").toString()) : null;
        Integer ileriGun = body.get("maksimumIleriRandevuGunu") != null ? Integer.valueOf(body.get("maksimumIleriRandevuGunu").toString()) : null;
        Integer maksGunluk = body.get("hastaGunlukMaksAktifRandevu") != null ? Integer.valueOf(body.get("hastaGunlukMaksAktifRandevu").toString()) : null;
        Boolean tekBrans = body.get("ayniBransGunlukTekRandevu") != null ? Boolean.valueOf(body.get("ayniBransGunlukTekRandevu").toString()) : null;

        SistemKuralYoneticisi yonetici = SistemKuralYoneticisi.getInstance();
        yonetici.kurallariGuncelle(slot, ileriGun, maksGunluk, tekBrans);
        return yonetici.getKuralOzeti();
    }
}
