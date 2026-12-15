package com.klu.hastane.domain.entity;

import com.klu.hastane.domain.enums.BildirimKanali;
import com.klu.hastane.domain.enums.OlayTipi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "bildirim_loglari")
public class BildirimLogu extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "randevu_id")
    private Randevu randevu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alici_kullanici_id")
    private Kullanici aliciKullanici;

    @Enumerated(EnumType.STRING)
    @Column(name = "kanal", nullable = false, length = 30)
    private BildirimKanali kanal;

    @Enumerated(EnumType.STRING)
    @Column(name = "olay_tipi", nullable = false, length = 40)
    private OlayTipi olayTipi;

    @Column(name = "mesaj", nullable = false, length = 500)
    private String mesaj;

    @Column(name = "okundu", nullable = false)
    private boolean okundu = false;

    @Override
    public String getEntityOzeti() {
        return "[" + kanal + " / " + olayTipi + "] " + mesaj;
    }

    public Randevu getRandevu() {
        return randevu;
    }

    public void setRandevu(Randevu randevu) {
        this.randevu = randevu;
    }

    public Kullanici getAliciKullanici() {
        return aliciKullanici;
    }

    public void setAliciKullanici(Kullanici aliciKullanici) {
        this.aliciKullanici = aliciKullanici;
    }

    public BildirimKanali getKanal() {
        return kanal;
    }

    public void setKanal(BildirimKanali kanal) {
        this.kanal = kanal;
    }

    public OlayTipi getOlayTipi() {
        return olayTipi;
    }

    public void setOlayTipi(OlayTipi olayTipi) {
        this.olayTipi = olayTipi;
    }

    public String getMesaj() {
        return mesaj;
    }

    public void setMesaj(String mesaj) {
        this.mesaj = mesaj;
    }

    public boolean isOkundu() {
        return okundu;
    }

    public void setOkundu(boolean okundu) {
        this.okundu = okundu;
    }
}
