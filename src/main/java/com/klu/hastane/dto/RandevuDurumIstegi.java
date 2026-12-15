package com.klu.hastane.dto;

import com.klu.hastane.domain.enums.RandevuDurumu;
import jakarta.validation.constraints.NotNull;

public class RandevuDurumIstegi {

    @NotNull(message = "Hedef durum zorunludur.")
    private RandevuDurumu hedefDurum;

    private String aciklama;

    public RandevuDurumu getHedefDurum() {
        return hedefDurum;
    }

    public void setHedefDurum(RandevuDurumu hedefDurum) {
        this.hedefDurum = hedefDurum;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
