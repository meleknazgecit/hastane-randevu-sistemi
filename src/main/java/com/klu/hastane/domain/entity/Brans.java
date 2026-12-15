package com.klu.hastane.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "branslar")
public class Brans extends BaseEntity {

    @Column(name = "ad", nullable = false, unique = true, length = 100)
    private String ad;

    @Column(name = "poliklinik_adi", nullable = false, length = 120)
    private String poliklinikAdi;

    @Column(name = "varsayilan_randevu_suresi_dk", nullable = false)
    private int varsayilanRandevuSuresiDk = 30;

    @Column(name = "aciklama", length = 255)
    private String aciklama;

    @Override
    public String getEntityOzeti() {
        return ad + " (" + poliklinikAdi + ")";
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getPoliklinikAdi() {
        return poliklinikAdi;
    }

    public void setPoliklinikAdi(String poliklinikAdi) {
        this.poliklinikAdi = poliklinikAdi;
    }

    public int getVarsayilanRandevuSuresiDk() {
        return varsayilanRandevuSuresiDk;
    }

    public void setVarsayilanRandevuSuresiDk(int varsayilanRandevuSuresiDk) {
        this.varsayilanRandevuSuresiDk = varsayilanRandevuSuresiDk;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
