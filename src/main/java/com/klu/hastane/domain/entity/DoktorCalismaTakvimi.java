package com.klu.hastane.domain.entity;

import com.klu.hastane.domain.enums.CalismaGunu;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalTime;

@Entity
@Table(
    name = "doktor_calisma_takvimi",
    uniqueConstraints = @UniqueConstraint(name = "uk_doktor_gun", columnNames = {"doktor_id", "gun"})
)
public class DoktorCalismaTakvimi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doktor_id", nullable = false)
    private Doktor doktor;

    @Enumerated(EnumType.STRING)
    @Column(name = "gun", nullable = false, length = 20)
    private CalismaGunu gun;

    @Column(name = "baslangic_saati", nullable = false)
    private LocalTime baslangicSaati;

    @Column(name = "bitis_saati", nullable = false)
    private LocalTime bitisSaati;

    @Column(name = "ogle_baslangic")
    private LocalTime ogleBaslangic;

    @Column(name = "ogle_bitis")
    private LocalTime ogleBitis;

    @Column(name = "aktif", nullable = false)
    private boolean aktif = true;

    public boolean zamanAraligiUygunMu(LocalTime baslangic, LocalTime bitis) {
        if (!aktif) {
            return false;
        }
        if (baslangic.isBefore(baslangicSaati) || bitis.isAfter(bitisSaati)) {
            return false;
        }
        if (ogleBaslangic != null && ogleBitis != null) {
            boolean ogleCakisiyor = baslangic.isBefore(ogleBitis) && bitis.isAfter(ogleBaslangic);
            if (ogleCakisiyor) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getEntityOzeti() {
        return gun.getTurkceAd() + " " + baslangicSaati + " - " + bitisSaati;
    }

    public Doktor getDoktor() {
        return doktor;
    }

    public void setDoktor(Doktor doktor) {
        this.doktor = doktor;
    }

    public CalismaGunu getGun() {
        return gun;
    }

    public void setGun(CalismaGunu gun) {
        this.gun = gun;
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

    public LocalTime getOgleBaslangic() {
        return ogleBaslangic;
    }

    public void setOgleBaslangic(LocalTime ogleBaslangic) {
        this.ogleBaslangic = ogleBaslangic;
    }

    public LocalTime getOgleBitis() {
        return ogleBitis;
    }

    public void setOgleBitis(LocalTime ogleBitis) {
        this.ogleBitis = ogleBitis;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
