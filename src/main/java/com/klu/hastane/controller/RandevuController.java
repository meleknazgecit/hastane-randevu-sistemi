package com.klu.hastane.controller;

import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.dto.DtoMapper;
import com.klu.hastane.dto.RandevuDurumIstegi;
import com.klu.hastane.dto.RandevuOlusturIstegi;
import com.klu.hastane.dto.RandevuSaatGuncelleIstegi;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.exception.KayitBulunamadiException;
import com.klu.hastane.exception.YetkisizIslemException;
import com.klu.hastane.pattern.facade.RandevuYonetimFacade;
import com.klu.hastane.pattern.strategy.MusaitSlotDto;
import com.klu.hastane.pattern.strategy.SlotHesaplamaBaglami;
import com.klu.hastane.repository.RandevuRepository;
import com.klu.hastane.security.KimlikDogrulamaInterceptor;
import com.klu.hastane.security.YetkiliRoller;
import com.klu.hastane.service.KullaniciYonetimService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RandevuController {

    private final RandevuYonetimFacade facade;
    private final RandevuRepository randevuRepo;
    private final KullaniciYonetimService yonetimService;
    private final SlotHesaplamaBaglami slotBaglami;
    private final DtoMapper mapper;

    public RandevuController(RandevuYonetimFacade facade,
                             RandevuRepository randevuRepo,
                             KullaniciYonetimService yonetimService,
                             SlotHesaplamaBaglami slotBaglami,
                             DtoMapper mapper) {
        this.facade = facade;
        this.randevuRepo = randevuRepo;
        this.yonetimService = yonetimService;
        this.slotBaglami = slotBaglami;
        this.mapper = mapper;
    }

    @GetMapping("/branslar")
    public List<Map<String, Object>> branslar() {
        return yonetimService.tumBranslar();
    }

    @GetMapping("/doktorlar")
    public List<Map<String, Object>> doktorAra(
            @RequestParam(required = false) String arama,
            @RequestParam(required = false) Long bransId) {
        return yonetimService.doktorlariAra(arama, bransId, true);
    }

    @GetMapping("/randevular/stratejiler")
    public List<Map<String, String>> stratejiler() {
        return slotBaglami.mevcutStratejiler();
    }

    @GetMapping("/randevular/musait-slotlar")
    public List<MusaitSlotDto> musaitSlotlar(
            @RequestParam Long doktorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih,
            @RequestParam(required = false, defaultValue = "STANDART") String strateji) {
        return facade.musaitSlotlariGetir(doktorId, tarih, strateji);
    }

    @PostMapping("/randevular")
    @YetkiliRoller({Rol.HASTA, Rol.PERSONEL})
    public Map<String, Object> olustur(
            @Valid @RequestBody RandevuOlusturIstegi body,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        Long hedefHastaId = (aktif.getRol() == Rol.HASTA) ? aktif.getId() : body.getHastaId();
        if (hedefHastaId == null) {
            throw new IsKuraliException("Personel randevu oluştururken hasta seçimi zorunludur.");
        }
        Randevu r = facade.randevuOlustur(
                hedefHastaId,
                body.getDoktorId(),
                body.getRandevuTarihi(),
                body.getBaslangicSaati(),
                body.getBitisSaati(),
                body.getSikayet(),
                aktif
        );
        return mapper.randevuToMap(r);
    }

    @GetMapping("/randevular/benim")
    @YetkiliRoller({Rol.HASTA})
    public List<Map<String, Object>> benimRandevularim(
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        return randevuRepo.findByHastaIdOrderByRandevuTarihiDescBaslangicSaatiDesc(aktif.getId())
                .stream()
                .map(mapper::randevuToMap)
                .toList();
    }

    @GetMapping("/randevular/{id}")
    public Map<String, Object> detay(
            @PathVariable Long id,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        Randevu r = randevuRepo.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Randevu bulunamadı."));
        boolean erisimVar = aktif.getRol() == Rol.PERSONEL
                || (aktif.getRol() == Rol.HASTA && r.getHasta().getId().equals(aktif.getId()))
                || (aktif.getRol() == Rol.DOKTOR && r.getDoktor().getId().equals(aktif.getId()));
        if (!erisimVar) {
            throw new YetkisizIslemException("Bu randevu detayını görüntüleme yetkiniz yok.");
        }
        return mapper.randevuToMap(r);
    }

    @PutMapping("/randevular/{id}/saat")
    @YetkiliRoller({Rol.HASTA, Rol.PERSONEL})
    public Map<String, Object> saatGuncelle(
            @PathVariable Long id,
            @Valid @RequestBody RandevuSaatGuncelleIstegi body,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        Randevu guncel = facade.randevuSaatiGuncelle(
                id, body.getRandevuTarihi(), body.getBaslangicSaati(), body.getBitisSaati(), body.getSikayet(), aktif);
        return mapper.randevuToMap(guncel);
    }

    @PostMapping("/randevular/{id}/onayla")
    @YetkiliRoller({Rol.HASTA, Rol.PERSONEL})
    public Map<String, Object> onayla(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        String aciklama = (body != null) ? body.get("aciklama") : null;
        return mapper.randevuToMap(facade.randevuOnayla(id, aciklama, aktif));
    }

    @PostMapping("/randevular/{id}/iptal")
    @YetkiliRoller({Rol.HASTA, Rol.DOKTOR, Rol.PERSONEL})
    public Map<String, Object> iptalEt(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        String neden = (body != null) ? body.get("iptalNedeni") : null;
        return mapper.randevuToMap(facade.randevuIptalEt(id, neden, aktif));
    }

    @PutMapping("/randevular/{id}/durum")
    @YetkiliRoller({Rol.DOKTOR, Rol.PERSONEL})
    public Map<String, Object> durumGuncelle(
            @PathVariable Long id,
            @Valid @RequestBody RandevuDurumIstegi body,
            @RequestAttribute(KimlikDogrulamaInterceptor.AKTIF_KULLANICI_ATTR) Kullanici aktif) {
        Randevu guncel = facade.randevuDurumGuncelle(id, body.getHedefDurum(), body.getAciklama(), aktif);
        return mapper.randevuToMap(guncel);
    }
}
