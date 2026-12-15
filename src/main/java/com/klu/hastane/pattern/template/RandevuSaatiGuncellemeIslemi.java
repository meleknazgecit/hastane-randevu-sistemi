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
public class RandevuSaatiGuncellemeIslemi extends RandevuIslemi {

    private final RandevuZamanDogrulayici zamanDogrulayici;
    private final RandevuDurumuStateRegistry stateRegistry;

    public RandevuSaatiGuncellemeIslemi(RandevuRepository randevuRepository,
                                        RandevuOlayYoneticisi olayYoneticisi,
                                        RandevuZamanDogrulayici zamanDogrulayici,
                                        RandevuDurumuStateRegistry stateRegistry) {
        super(randevuRepository, olayYoneticisi);
        this.zamanDogrulayici = zamanDogrulayici;
        this.stateRegistry = stateRegistry;
    }

    @Override
    protected void yetkiKontrolEt(RandevuIslemBaglami baglam) {
        Randevu r = baglam.getMevcutRandevu();
        Rol rol = baglam.getIslemYapan().getRol();
        if (rol == Rol.HASTA && !r.getHasta().getId().equals(baglam.getIslemYapan().getId())) {
            throw new YetkisizIslemException("Yalnızca kendi randevularınızı güncelleyebilirsiniz.");
        }
        if (rol == Rol.DOKTOR) {
            throw new YetkisizIslemException("Doktor rolü hasta randevu saatini değiştiremez.");
        }
    }

    @Override
    protected void dogrula(RandevuIslemBaglami baglam) {
        Randevu mevcut = baglam.getMevcutRandevu();
        zamanDogrulayici.tarihVeSlotDogrula(
                mevcut.getDoktor(),
                baglam.getRandevuTarihi(),
                baglam.getBaslangicSaati(),
                baglam.getBitisSaati(),
                mevcut.getId()
        );
    }

    @Override
    protected Randevu islemiUygula(RandevuIslemBaglami baglam) {
        Randevu mevcut = baglam.getMevcutRandevu();
        RandevuDurumuState state = stateRegistry.getState(mevcut.getDurum());
        state.saatGuncelle(mevcut, baglam.getRandevuTarihi(), baglam.getBaslangicSaati(), baglam.getBitisSaati());
        if (baglam.getSikayet() != null) {
            mevcut.setSikayet(baglam.getSikayet());
        }
        return mevcut;
    }

    @Override
    protected RandevuOlayi olayOlustur(RandevuIslemBaglami baglam, Randevu kaydedilen) {
        return new RandevuOlayi(
                kaydedilen,
                OlayTipi.GUNCELLENDI,
                baglam.getIslemYapan(),
                "Randevu tarihi/saati güncellendi; önceki saat dilimi müsait hale getirildi."
        );
    }
}
