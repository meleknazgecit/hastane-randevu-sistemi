package com.klu.hastane.pattern.strategy;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Randevu;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * EK TASARIM DESENİ 1 - STRATEGY DESENİ:
 * Doktorun çalışma takvimine, branş kurallarına ve mevcut randevularına göre
 * müsait randevu saat aralıklarını hesaplama algoritmasını soyutlar.
 */
public interface SlotHesaplamaStratejisi {

    String getStratejiKodu();

    String getAciklama();

    List<MusaitSlotDto> musaitSlotlariHesapla(Doktor doktor,
                                              DoktorCalismaTakvimi takvim,
                                              LocalDate tarih,
                                              List<Randevu> blokeEdenRandevular);

    default List<MusaitSlotDto> araliktanSlotUret(DoktorCalismaTakvimi takvim,
                                                  LocalDate tarih,
                                                  List<Randevu> blokeEdenRandevular,
                                                  int slotDakika,
                                                  int molaDakika) {
        if (takvim == null || !takvim.isAktif()) {
            return List.of();
        }
        LocalDate bugun = LocalDate.now();
        if (tarih.isBefore(bugun)) {
            return List.of();
        }

        List<MusaitSlotDto> sonuc = new ArrayList<>();
        LocalTime imlec = takvim.getBaslangicSaati();
        LocalTime simdi = LocalTime.now();

        while (!imlec.plusMinutes(slotDakika).isAfter(takvim.getBitisSaati())) {
            final LocalTime slotBaslangic = imlec;
            final LocalTime slotBitis = slotBaslangic.plusMinutes(slotDakika);
            boolean gecmisSaat = tarih.equals(bugun) && !slotBaslangic.isAfter(simdi);
            boolean takvimUygun = takvim.zamanAraligiUygunMu(slotBaslangic, slotBitis);
            boolean cakismaVar = blokeEdenRandevular.stream()
                    .anyMatch(r -> r.zamanCakisiyorMu(slotBaslangic, slotBitis));

            if (!gecmisSaat && takvimUygun && !cakismaVar) {
                sonuc.add(new MusaitSlotDto(slotBaslangic, slotBitis, getStratejiKodu()));
            }
            imlec = slotBitis.plusMinutes(molaDakika);
        }
        return sonuc;
    }
}
