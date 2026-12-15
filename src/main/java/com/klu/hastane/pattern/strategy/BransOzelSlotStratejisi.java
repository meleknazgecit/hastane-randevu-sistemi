package com.klu.hastane.pattern.strategy;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Randevu;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Branşın varsayılan muayene süresini kullanır ve muayeneler arası 5 dk dezenfeksiyon/hazırlık payı bırakır.
 */
@Component
public class BransOzelSlotStratejisi implements SlotHesaplamaStratejisi {

    private static final int HAZIRLIK_MOLA_DAKIKA = 5;

    @Override
    public String getStratejiKodu() {
        return "BRANS_OZEL";
    }

    @Override
    public String getAciklama() {
        return "Branş varsayılan süresi ve 5 dakika hazırlık aralığı ile slot üretimi";
    }

    @Override
    public List<MusaitSlotDto> musaitSlotlariHesapla(Doktor doktor,
                                                     DoktorCalismaTakvimi takvim,
                                                     LocalDate tarih,
                                                     List<Randevu> blokeEdenRandevular) {
        int bransSuresi = doktor.getBrans().getVarsayilanRandevuSuresiDk();
        return araliktanSlotUret(takvim, tarih, blokeEdenRandevular, bransSuresi, HAZIRLIK_MOLA_DAKIKA);
    }
}
