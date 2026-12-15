package com.klu.hastane.pattern.strategy;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Randevu;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Kontrol/sonuç gösterme muayeneleri için 15 dakikalık hızlı slot üretir.
 */
@Component
public class HizliMuayeneSlotStratejisi implements SlotHesaplamaStratejisi {

    private static final int HIZLI_SLOT_DAKIKA = 15;

    @Override
    public String getStratejiKodu() {
        return "HIZLI_KONTROL";
    }

    @Override
    public String getAciklama() {
        return "15 dakikalık hızlı kontrol ve sonuç değerlendirme slotları";
    }

    @Override
    public List<MusaitSlotDto> musaitSlotlariHesapla(Doktor doktor,
                                                     DoktorCalismaTakvimi takvim,
                                                     LocalDate tarih,
                                                     List<Randevu> blokeEdenRandevular) {
        return araliktanSlotUret(takvim, tarih, blokeEdenRandevular, HIZLI_SLOT_DAKIKA, 0);
    }
}
