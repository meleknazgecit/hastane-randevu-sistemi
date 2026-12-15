package com.klu.hastane.dto;

import com.klu.hastane.domain.enums.CalismaGunu;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public class CalismaTakvimiIstegi {

    @NotNull(message = "Çalışma günü zorunludur.")
    private CalismaGunu gun;

    @NotNull(message = "Başlangıç saati zorunludur.")
    private LocalTime baslangicSaati;

    @NotNull(message = "Bitiş saati zorunludur.")
    private LocalTime bitisSaati;

    private LocalTime ogleBaslangic;
    private LocalTime ogleBitis;
    private boolean aktif = true;

    public CalismaGunu getGun() {
        return gun;
    }

    public void setGun(CalismaGunu gun) {
        this.gun = gun;
    }

    public LocalTime getBaslangicSaati() {
        return baslangicSaati;
    }

    public void setBaslangicSaati(LocalTime baslangicSaati) {
        this.baslangicSaati = baslangicSaati;
    }

    public LocalTime getBitisSaati() {
        return bitisSaati;
    }

    public void setBitisSaati(LocalTime bitisSaati) {
        this.bitisSaati = bitisSaati;
    }

    public LocalTime getOgleBaslangic() {
        return ogleBaslangic;
    }

    public void setOgleBaslangic(LocalTime ogleBaslangic) {
        this.ogleBaslangic = ogleBaslangic;
    }

    public LocalTime getOgleBitis() {
        return ogleBitis;
    }

    public void setOgleBitis(LocalTime ogleBitis) {
        this.ogleBitis = ogleBitis;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
