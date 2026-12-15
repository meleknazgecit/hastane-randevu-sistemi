package com.klu.hastane.dto;

import jakarta.validation.constraints.NotBlank;

public class BransIstegi {

    @NotBlank(message = "Branş adı zorunludur.")
    private String ad;

    @NotBlank(message = "Poliklinik adı zorunludur.")
    private String poliklinikAdi;

    private Integer varsayilanRandevuSuresiDk = 30;
    private String aciklama;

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

    public Integer getVarsayilanRandevuSuresiDk() {
        return varsayilanRandevuSuresiDk;
    }

    public void setVarsayilanRandevuSuresiDk(Integer varsayilanRandevuSuresiDk) {
        this.varsayilanRandevuSuresiDk = varsayilanRandevuSuresiDk;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
