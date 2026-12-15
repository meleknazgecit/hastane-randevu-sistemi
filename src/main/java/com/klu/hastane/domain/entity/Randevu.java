package com.klu.hastane.domain.entity;

import com.klu.hastane.domain.enums.RandevuDurumu;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "randevular")
public class Randevu extends BaseEntity {

    @Column(name = "randevu_kodu", nullable = false, unique = true, length = 30)
    private String randevuKodu;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hasta_id", nullable = false)
    private Hasta hasta;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doktor_id", nullable = false)
    private Doktor doktor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "brans_id", nullable = false)
    private Brans brans;

    @Column(name = "randevu_tarihi", nullable = false)
    private LocalDate randevuTarihi;

    @Column(name = "baslangic_saati", nullable = false)
    private LocalTime baslangicSaati;

    @Column(name = "bitis_saati", nullable = false)
    private LocalTime bitisSaati;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 20)
    private RandevuDurumu durum = RandevuDurumu.PLANLANDI;

    @Column(name = "sikayet", length = 500)
    private String sikayet;

    @Column(name = "muayene_notu", length = 1000)
    private String muayeneNotu;

    @Column(name = "iptal_nedeni", length = 255)
    private String iptalNedeni;

    public boolean zamanCakisiyorMu(LocalTime digerBaslangic, LocalTime digerBitis) {
        return this.baslangicSaati.isBefore(digerBitis) && this.bitisSaati.isAfter(digerBaslangic);
    }

    @Override
    public String getEntityOzeti() {
        return randevuKodu + " [" + randevuTarihi + " " + baslangicSaati + "] - " + durum.getEtiket();
    }

    public String getRandevuKodu() {
        return randevuKodu;
    }

    public void setRandevuKodu(String randevuKodu) {
        this.randevuKodu = randevuKodu;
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

    public Brans getBrans() {
        return brans;
    }

    public void setBrans(Brans brans) {
        this.brans = brans;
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

    public RandevuDurumu getDurum() {
        return durum;
    }

    public void setDurum(RandevuDurumu durum) {
        this.durum = durum;
    }

    public String getSikayet() {
        return sikayet;
    }

    public void setSikayet(String sikayet) {
        this.sikayet = sikayet;
    }

    public String getMuayeneNotu() {
        return muayeneNotu;
    }

    public void setMuayeneNotu(String muayeneNotu) {
        this.muayeneNotu = muayeneNotu;
    }

    public String getIptalNedeni() {
        return iptalNedeni;
    }

    public void setIptalNedeni(String iptalNedeni) {
        this.iptalNedeni = iptalNedeni;
    }
}
