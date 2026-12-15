package com.klu.hastane.controller;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.dto.CalismaTakvimiIstegi;
import com.klu.hastane.dto.DtoMapper;
import com.klu.hastane.exception.KayitBulunamadiException;
import com.klu.hastane.repository.DoktorRepository;
import com.klu.hastane.repository.RandevuRepository;
import com.klu.hastane.security.KimlikDogrulamaInterceptor;
import com.klu.hastane.security.YetkiliRoller;
import com.klu.hastane.service.TakvimVeYogunlukService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doktor")
@YetkiliRoller({Rol.DOKTOR})
public class DoktorController {

    private final DoktorRepository doktorRepo;
    private final RandevuRepository randevuRepo;
    private final TakvimVeYogunlukService takvimService;
    private final DtoMapper mapper;

    public DoktorController(DoktorRepository doktorRepo,
                            RandevuRepository randevuRepo,
                            TakvimVeYogunlukService takvimService,
                            DtoMapper mapper) {
        this.doktorRepo = doktorRepo;
        this.randevuRepo = randevuRepo;
        this.takvimService = takvimService;
        this.mapper = mapper;
    }

    @GetMapping("/bilgilerim")
    public Map<String, Object> bilgilerim(
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        Doktor doktor = doktorRepo.findById(aktif.getId())
                .orElseThrow(() -> new KayitBulunamadiException("Doktor kaydı bulunamadı."));
        Map<String, Object> sonuc = new LinkedHashMap<>();
        sonuc.put("doktor", mapper.kullaniciToMap(doktor));
        sonuc.put("takvim", takvimService.doktorTakviminiGetir(doktor.getId()));
        return sonuc;
    }

    @GetMapping("/takvim")
    public List<Map<String, Object>> randevuTakvimi(
            @RequestParam(defaultValue = "gunluk") String tip,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        LocalDate baslangic = (tarih != null) ? tarih : LocalDate.now();
        LocalDate bitis = "haftalik".equalsIgnoreCase(tip) ? baslangic.plusDays(6) : baslangic;
        return randevuRepo
                .findByDoktorIdAndRandevuTarihiBetweenOrderByRandevuTarihiAscBaslangicSaatiAsc(
                        aktif.getId(), baslangic, bitis)
                .stream()
                .map(mapper::randevuToMap)
                .toList();
    }

    @PutMapping("/calisma-takvimi")
    public List<Map<String, Object>> takvimGuncelle(
            @Valid @RequestBody List<CalismaTakvimiIstegi> istekler,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        return takvimService.doktorTakviminiGuncelle(aktif.getId(), istekler);
    }
}
