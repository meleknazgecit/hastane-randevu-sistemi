package com.klu.hastane.dto;

import jakarta.validation.constraints.NotBlank;

public class GirisIstegi {

    @NotBlank(message = "Kullanıcı adı, e-posta veya hasta numarası zorunludur.")
    private String girisKimligi;

    @NotBlank(message = "Şifre alanı boş bırakılamaz.")
    private String sifre;

    public String getGirisKimligi() {
        return girisKimligi;
    }

    public void setGirisKimligi(String girisKimligi) {
        this.girisKimligi = girisKimligi;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }
}
