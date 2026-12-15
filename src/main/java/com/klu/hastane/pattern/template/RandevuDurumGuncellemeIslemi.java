package com.klu.hastane.pattern.template;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.OlayTipi;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.exception.YetkisizIslemException;
import com.klu.hastane.pattern.observer.RandevuOlayYoneticisi;
import com.klu.hastane.pattern.observer.RandevuOlayi;
import com.klu.hastane.pattern.state.RandevuDurumuStateRegistry;
import com.klu.hastane.repository.RandevuRepository;
import org.springframework.stereotype.Component;

@Component
public class RandevuDurumGuncellemeIslemi extends RandevuIslemi {

    private final RandevuDurumuStateRegistry stateRegistry;

    public RandevuDurumGuncellemeIslemi(RandevuRepository randevuRepository,
                                         RandevuOlayYoneticisi olayYoneticisi,
                                         RandevuDurumuStateRegistry stateRegistry) {
        super(randevuRepository, olayYoneticisi);
        this.stateRegistry = stateRegistry;
    }

    @Override
    protected void yetkiKontrolEt(RandevuIslemBaglami baglam) {
        Randevu r = baglam.getMevcutRandevu();
        Rol rol = baglam.getIslemYapan().getRol();
        if (rol == Rol.HASTA) {
            throw new YetkisizIslemException("Hastalar randevu durumunu değiştiremez; yalnızca iptal veya saat güncellemesi yapabilir.");
        }
        if (rol == Rol.DOKTOR && !r.getDoktor().getId().equals(baglam.getIslemYapan().getId())) {
            throw new YetkisizIslemException("Doktorlar yalnızca kendi randevularının durumunu güncelleyebilir.");
        }
    }

    @Override
    protected void dogrula(RandevuIslemBaglami baglam) {
        if (baglam.getHedefDurum() == null) {
            throw new IsKuraliException("Hedef randevu durumu belirtilmelidir.");
        }
    }

    @Override
    protected Randevu islemiUygula(RandevuIslemBaglami baglam) {
        Randevu r = baglam.getMevcutRandevu();
        stateRegistry.durumGecisiUygula(r, baglam.getHedefDurum(), baglam.getAciklama());
        return r;
    }

    @Override
    protected RandevuOlayi olayOlustur(RandevuIslemBaglami baglam, Randevu kaydedilen) {
        return new RandevuOlayi(
                kaydedilen,
                OlayTipi.DURUM_DEGISTI,
                baglam.getIslemYapan(),
                "Randevu durumu '" + kaydedilen.getDurum().getEtiket() + "' olarak güncellendi."
        );
    }
}
