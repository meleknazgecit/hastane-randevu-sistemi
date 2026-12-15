package com.klu.hastane.domain.entity;

import com.klu.hastane.domain.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "hastalar")
public class Hasta extends Kullanici {

    @Column(name = "hasta_no", nullable = false, unique = true, length = 30)
    private String hastaNo;

    @Column(name = "dogum_tarihi")
    private LocalDate dogumTarihi;

    @Column(name = "cinsiyet", length = 20)
    private String cinsiyet;

    @Column(name = "kan_grubu", length = 10)
    private String kanGrubu;

    @Column(name = "adres", length = 255)
    private String adres;

    public Hasta() {
        setRol(Rol.HASTA);
    }

    @Override
    public String getPanelBasligi() {
        return Rol.HASTA.getPanelBasligi();
    }

    @Override
    public List<String> getYetkiListesi() {
        return List.of(
                "PROFIL_GORUNTULE",
                "PROFIL_GUNCELLE",
                "RANDEVU_OLUSTUR",
                "RANDEVU_IPTAL_GUNCELLE",
                "DOKTOR_ARA"
        );
    }

    @Override
    public String getOzelNumara() {
        return hastaNo;
    }

    public String getHastaNo() {
        return hastaNo;
    }

    public void setHastaNo(String hastaNo) {
        this.hastaNo = hastaNo;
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
}
