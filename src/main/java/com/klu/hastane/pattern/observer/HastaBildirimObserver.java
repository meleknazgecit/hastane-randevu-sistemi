package com.klu.hastane.pattern.observer;

import com.klu.hastane.domain.entity.BildirimLogu;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.BildirimKanali;
import com.klu.hastane.repository.BildirimLoguRepository;
import org.springframework.stereotype.Component;

@Component
public class HastaBildirimObserver implements RandevuObserver {

    private final BildirimLoguRepository bildirimLoguRepository;

    public HastaBildirimObserver(BildirimLoguRepository bildirimLoguRepository) {
        this.bildirimLoguRepository = bildirimLoguRepository;
    }

    @Override
    public void guncelle(RandevuOlayi olay) {
        Randevu r = olay.getRandevu();
        BildirimLogu log = new BildirimLogu();
        log.setRandevu(r);
        log.setAliciKullanici(r.getHasta());
        log.setKanal(BildirimKanali.HASTA_BILDIRIM);
        log.setOlayTipi(olay.getOlayTipi());
        log.setMesaj(String.format("%s kodlu randevu (%s - %s %s): %s",
                r.getRandevuKodu(),
                r.getDoktor().getUnvanliTamAd(),
                r.getRandevuTarihi(),
                r.getBaslangicSaati().toString().substring(0, 5),
                olay.getDetayMesaj()));
        bildirimLoguRepository.save(log);
    }
}
