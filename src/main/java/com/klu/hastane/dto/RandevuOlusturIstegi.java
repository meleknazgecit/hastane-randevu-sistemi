package com.klu.hastane.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class RandevuOlusturIstegi {

    private Long hastaId;

    @NotNull(message = "Doktor seçimi zorunludur.")
    private Long doktorId;

    @NotNull(message = "Randevu tarihi zorunludur.")
    private LocalDate randevuTarihi;

    @NotNull(message = "Başlangıç saati zorunludur.")
    private LocalTime baslangicSaati;

    private LocalTime bitisSaati;
    private String sikayet;

    public Long getHastaId() {
        return hastaId;
    }

    public void setHastaId(Long hastaId) {
        this.hastaId = hastaId;
    }

    public Long getDoktorId() {
        return doktorId;
    }

    public void setDoktorId(Long doktorId) {
        this.doktorId = doktorId;
    }

    public LocalDate getRandevuTarihi() {
        return randevuTarihi;
    }

    public void setRandevuTarihi(LocalDate randevuTarihi) {
        this.randevuTarihi = randevuTarihi;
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

    public String getSikayet() {
        return sikayet;
    }

    public void setSikayet(String sikayet) {
        this.sikayet = sikayet;
    }
}
