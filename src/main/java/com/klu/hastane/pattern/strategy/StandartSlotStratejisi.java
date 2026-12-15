package com.klu.hastane.pattern.strategy;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Randevu;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Doktorun tanımlı muayene süresine göre ardışık müsait slotları üretir.
 */
@Component
public class StandartSlotStratejisi implements SlotHesaplamaStratejisi {

    @Override
    public String getStratejiKodu() {
        return "STANDART";
    }

    @Override
    public String getAciklama() {
        return "Doktor muayene süresine göre standart ardışık randevu slotları";
    }

    @Override
    public List<MusaitSlotDto> musaitSlotlariHesapla(Doktor doktor,
                                                     DoktorCalismaTakvimi takvim,
                                                     LocalDate tarih,
                                                     List<Randevu> blokeEdenRandevular) {
        return araliktanSlotUret(takvim, tarih, blokeEdenRandevular, doktor.getMuayeneSuresiDk(), 0);
    }
}
