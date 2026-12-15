package com.klu.hastane.pattern.template;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.OlayTipi;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.exception.YetkisizIslemException;
import com.klu.hastane.pattern.observer.RandevuOlayYoneticisi;
import com.klu.hastane.pattern.observer.RandevuOlayi;
import com.klu.hastane.pattern.state.RandevuDurumuState;
import com.klu.hastane.pattern.state.RandevuDurumuStateRegistry;
import com.klu.hastane.repository.RandevuRepository;
import org.springframework.stereotype.Component;

@Component
public class RandevuOnaylamaIslemi extends RandevuIslemi {

    private final RandevuDurumuStateRegistry stateRegistry;

    public RandevuOnaylamaIslemi(RandevuRepository randevuRepository,
                                 RandevuOlayYoneticisi olayYoneticisi,
                                 RandevuDurumuStateRegistry stateRegistry) {
        super(randevuRepository, olayYoneticisi);
        this.stateRegistry = stateRegistry;
    }

    @Override
    protected void yetkiKontrolEt(RandevuIslemBaglami baglam) {
        Randevu r = baglam.getMevcutRandevu();
        Rol rol = baglam.getIslemYapan().getRol();
        if (rol == Rol.HASTA && !r.getHasta().getId().equals(baglam.getIslemYapan().getId())) {
            throw new YetkisizIslemException("Hastalar yalnızca kendi randevularını onaylayabilir.");
        }
        if (rol == Rol.DOKTOR) {
            throw new YetkisizIslemException("Doktor rolü hasta adına randevu onayı veremez.");
        }
    }

    @Override
    protected void dogrula(RandevuIslemBaglami baglam) {
        // Durum geçişi kuralları State nesnesi (PlanlandiState / OnaylandiState vb.) tarafından doğrulanır.
    }

    @Override
    protected Randevu islemiUygula(RandevuIslemBaglami baglam) {
        Randevu r = baglam.getMevcutRandevu();
        RandevuDurumuState mevcutState = stateRegistry.getState(r.getDurum());
        mevcutState.onayla(r, baglam.getAciklama());
        return r;
    }

    @Override
    protected RandevuOlayi olayOlustur(RandevuIslemBaglami baglam, Randevu kaydedilen) {
        return new RandevuOlayi(
                kaydedilen,
                OlayTipi.ONAYLANDI,
                baglam.getIslemYapan(),
                "Randevunuz onaylandı."
        );
    }
}
