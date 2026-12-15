package com.klu.hastane.domain.entity;

import com.klu.hastane.domain.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.util.List;

/**
 * ZORUNLU ABSTRACT CLASS 1 (Kullanıcı Soyut Üst Sınıfı):
 * Hasta, Doktor ve Personel sınıflarının ortak alanlarını ve davranışlarını
 * barındırır; rol bazlı yetki ve görünüm sözleşmelerini alt sınıflara bırakır.
 */
@Entity
@Table(name = "kullanicilar")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Kullanici extends BaseEntity {

    @Column(name = "kullanici_adi", nullable = false, unique = true, length = 60)
    private String kullaniciAdi;

    @Column(name = "sifre_hash", nullable = false, length = 128)
    private String sifreHash;

    @Column(name = "ad", nullable = false, length = 80)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 80)
    private String soyad;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "telefon", nullable = false, length = 20)
    private String telefon;

    @Column(name = "tc_kimlik_no", nullable = false, unique = true, length = 11)
    private String tcKimlikNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private Rol rol;

    @Column(name = "aktif", nullable = false)
    private boolean aktif = true;

    public String getTamAd() {
        return ad + " " + soyad;
    }

    public void iletisimBilgileriniGuncelle(String email, String telefon) {
        if (email != null && !email.isBlank()) {
            this.email = email.trim();
        }
        if (telefon != null && !telefon.isBlank()) {
            this.telefon = telefon.trim();
        }
    }

    public abstract String getPanelBasligi();

    public abstract List<String> getYetkiListesi();

    public abstract String getOzelNumara();

    @Override
    public String getEntityOzeti() {
        return getRol().getGorunenAd() + ": " + getTamAd() + " (" + getOzelNumara() + ")";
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

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
