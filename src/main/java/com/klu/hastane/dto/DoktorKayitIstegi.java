package com.klu.hastane.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class DoktorKayitIstegi {

    @NotBlank(message = "Kullanıcı adı zorunludur.")
    private String kullaniciAdi;

    private String sifre;

    @NotBlank(message = "Ad zorunludur.")
    private String ad;

    @NotBlank(message = "Soyad zorunludur.")
    private String soyad;

    @NotBlank(message = "E-posta zorunludur.")
    @Email(message = "Geçerli bir e-posta adresi giriniz.")
    private String email;

    @NotBlank(message = "Telefon zorunludur.")
    private String telefon;

    @NotBlank(message = "T.C. Kimlik Numarası zorunludur.")
    @Pattern(regexp = "\\d{11}", message = "T.C. Kimlik Numarası 11 haneli olmalıdır.")
    private String tcKimlikNo;

    private String unvan;

    @NotNull(message = "Branş seçimi zorunludur.")
    private Long bransId;

    private String poliklinikOdasi;
    private Integer muayeneSuresiDk;
    private Boolean aktif;

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getTcKimlikNo() {
        return tcKimlikNo;
    }

    public void setTcKimlikNo(String tcKimlikNo) {
        this.tcKimlikNo = tcKimlikNo;
    }

    public String getUnvan() {
        return unvan;
    }

    public void setUnvan(String unvan) {
        this.unvan = unvan;
    }

    public Long getBransId() {
        return bransId;
    }

    public void setBransId(Long bransId) {
        this.bransId = bransId;
    }

    public String getPoliklinikOdasi() {
        return poliklinikOdasi;
    }

    public void setPoliklinikOdasi(String poliklinikOdasi) {
        this.poliklinikOdasi = poliklinikOdasi;
    }

    public Integer getMuayeneSuresiDk() {
        return muayeneSuresiDk;
    }

    public void setMuayeneSuresiDk(Integer muayeneSuresiDk) {
        this.muayeneSuresiDk = muayeneSuresiDk;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }
}
