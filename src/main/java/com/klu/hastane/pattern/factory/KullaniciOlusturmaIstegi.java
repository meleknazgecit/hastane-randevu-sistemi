package com.klu.hastane.pattern.factory;

import com.klu.hastane.domain.entity.Brans;
import com.klu.hastane.domain.enums.Rol;

import java.time.LocalDate;

public class KullaniciOlusturmaIstegi {
    private Rol rol;
    private String kullaniciAdi;
    private String sifreHash;
    private String ad;
    private String soyad;
    private String email;
    private String telefon;
    private String tcKimlikNo;

    // Hasta alanları
    private LocalDate dogumTarihi;
    private String cinsiyet;
    private String kanGrubu;
    private String adres;

    // Doktor alanları
    private String unvan;
    private Brans brans;
    private String poliklinikOdasi;
    private Integer muayeneSuresiDk;

    // Personel alanları
    private String departman;
    private String gorevUnvani;

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public void setSifreHash(String sifreHash) {
        this.sifreHash = sifreHash;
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

    public LocalDate getDogumTarihi() {
        return dogumTarihi;
    }

    public void setDogumTarihi(LocalDate dogumTarihi) {
        this.dogumTarihi = dogumTarihi;
    }

    public String getCinsiyet() {
        return cinsiyet;
    }

    public void setCinsiyet(String cinsiyet) {
        this.cinsiyet = cinsiyet;
    }

    public String getKanGrubu() {
        return kanGrubu;
    }

    public void setKanGrubu(String kanGrubu) {
        this.kanGrubu = kanGrubu;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getUnvan() {
        return unvan;
    }

    public void setUnvan(String unvan) {
        this.unvan = unvan;
    }

    public Brans getBrans() {
        return brans;
    }

    public void setBrans(Brans brans) {
        this.brans = brans;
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

    public String getDepartman() {
        return departman;
    }

    public void setDepartman(String departman) {
        this.departman = departman;
    }

    public String getGorevUnvani() {
        return gorevUnvani;
    }

    public void setGorevUnvani(String gorevUnvani) {
        this.gorevUnvani = gorevUnvani;
    }
}
