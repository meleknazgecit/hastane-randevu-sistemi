package com.klu.hastane.pattern.observer;

import com.klu.hastane.domain.entity.BildirimLogu;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.BildirimKanali;
import com.klu.hastane.repository.BildirimLoguRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SistemDenetimLogObserver implements RandevuObserver {

    private static final Logger log = LoggerFactory.getLogger(SistemDenetimLogObserver.class);
    private final BildirimLoguRepository bildirimLoguRepository;

    public SistemDenetimLogObserver(BildirimLoguRepository bildirimLoguRepository) {
        this.bildirimLoguRepository = bildirimLoguRepository;
    }

    @Override
    public void guncelle(RandevuOlayi olay) {
        Randevu r = olay.getRandevu();
        String yapan = olay.getIslemYapan() != null ? olay.getIslemYapan().getEntityOzeti() : "Sistem";
        String mesaj = String.format("[%s] %s | İşlem yapan: %s | %s",
                olay.getOlayTipi(), r.getRandevuKodu(), yapan, olay.getDetayMesaj());

        log.info(mesaj);

        BildirimLogu kayit = new BildirimLogu();
        kayit.setRandevu(r);
        kayit.setAliciKullanici(null);
        kayit.setKanal(BildirimKanali.SISTEM_LOG);
        kayit.setOlayTipi(olay.getOlayTipi());
        kayit.setMesaj(mesaj.length() > 495 ? mesaj.substring(0, 495) : mesaj);
        kayit.setOkundu(true);
        bildirimLoguRepository.save(kayit);
    }
}
