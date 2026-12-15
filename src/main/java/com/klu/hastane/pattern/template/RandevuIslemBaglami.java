package com.klu.hastane.pattern.template;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.Hasta;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.RandevuDurumu;

import java.time.LocalDate;
import java.time.LocalTime;

public class RandevuIslemBaglami {

    private Kullanici islemYapan;
    private Hasta hasta;
    private Doktor doktor;
    private Randevu mevcutRandevu;
    private LocalDate randevuTarihi;
    private LocalTime baslangicSaati;
    private LocalTime bitisSaati;
    private String sikayet;
    private RandevuDurumu hedefDurum;
    private String aciklama;

    public Kullanici getIslemYapan() {
        return islemYapan;
    }

    public void setIslemYapan(Kullanici islemYapan) {
        this.islemYapan = islemYapan;
    }

    public Hasta getHasta() {
        return hasta;
    }

    public void setHasta(Hasta hasta) {
        this.hasta = hasta;
    }

    public Doktor getDoktor() {
        return doktor;
    }

    public void setDoktor(Doktor doktor) {
        this.doktor = doktor;
    }

    public Randevu getMevcutRandevu() {
        return mevcutRandevu;
    }

    public void setMevcutRandevu(Randevu mevcutRandevu) {
        this.mevcutRandevu = mevcutRandevu;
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
