package com.klu.hastane.pattern.observer;

import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.OlayTipi;

import java.time.LocalDateTime;

public class RandevuOlayi {

    private final Randevu randevu;
    private final OlayTipi olayTipi;
    private final Kullanici islemYapan;
    private final String detayMesaj;
    private final LocalDateTime zaman;

    public RandevuOlayi(Randevu randevu, OlayTipi olayTipi, Kullanici islemYapan, String detayMesaj) {
        this.randevu = randevu;
        this.olayTipi = olayTipi;
        this.islemYapan = islemYapan;
        this.detayMesaj = detayMesaj;
        this.zaman = LocalDateTime.now();
    }

    public Randevu getRandevu() {
        return randevu;
    }

    public OlayTipi getOlayTipi() {
        return olayTipi;
    }

    public Kullanici getIslemYapan() {
        return islemYapan;
    }

    public String getDetayMesaj() {
        return detayMesaj;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }
}
