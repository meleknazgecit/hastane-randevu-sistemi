package com.klu.hastane.pattern.strategy;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.exception.IsKuraliException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class SlotHesaplamaBaglami {

    private final Map<String, SlotHesaplamaStratejisi> stratejiler = new LinkedHashMap<>();

    public SlotHesaplamaBaglami(List<SlotHesaplamaStratejisi> stratejiListesi) {
        for (SlotHesaplamaStratejisi strateji : stratejiListesi) {
            stratejiler.put(strateji.getStratejiKodu(), strateji);
        }
    }

    public List<MusaitSlotDto> hesapla(String stratejiKodu,
                                       Doktor doktor,
                                       DoktorCalismaTakvimi takvim,
                                       LocalDate tarih,
                                       List<Randevu> blokeEdenRandevular) {
        String kod = (stratejiKodu == null || stratejiKodu.isBlank()) ? "STANDART" : stratejiKodu.trim().toUpperCase();
        SlotHesaplamaStratejisi strateji = stratejiler.get(kod);
        if (strateji == null) {
            throw new IsKuraliException("Geçersiz slot hesaplama stratejisi: " + kod);
        }
        return strateji.musaitSlotlariHesapla(doktor, takvim, tarih, blokeEdenRandevular);
    }

    public List<Map<String, String>> mevcutStratejiler() {
        return stratejiler.values().stream()
                .map(s -> Map.of("kod", s.getStratejiKodu(), "aciklama", s.getAciklama()))
                .toList();
    }
}
