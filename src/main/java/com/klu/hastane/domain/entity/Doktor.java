package com.klu.hastane.domain.entity;

import com.klu.hastane.domain.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "doktorlar")
public class Doktor extends Kullanici {

    @Column(name = "sicil_no", nullable = false, unique = true, length = 30)
    private String sicilNo;

    @Column(name = "unvan", nullable = false, length = 50)
    private String unvan;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "brans_id", nullable = false)
    private Brans brans;

    @Column(name = "poliklinik_odasi", nullable = false, length = 60)
    private String poliklinikOdasi;

    @Column(name = "muayene_suresi_dk", nullable = false)
    private int muayeneSuresiDk = 30;

    public Doktor() {
        setRol(Rol.DOKTOR);
    }

    public String getUnvanliTamAd() {
        return unvan + " " + getTamAd();
    }

    @Override
    public String getPanelBasligi() {
        return Rol.DOKTOR.getPanelBasligi();
    }

    @Override
    public List<String> getYetkiListesi() {
        return List.of(
                "TAKVIM_GORUNTULE",
                "CALISMA_SAATI_DUZENLE",
                "RANDEVU_DURUM_GUNCELLE",
                "MUAYENE_NOTU_EKLE"
        );
    }

    @Override
    public String getOzelNumara() {
        return sicilNo;
    }

    public String getSicilNo() {
        return sicilNo;
    }

    public void setSicilNo(String sicilNo) {
        this.sicilNo = sicilNo;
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

    public int getMuayeneSuresiDk() {
        return muayeneSuresiDk;
    }

    public void setMuayeneSuresiDk(int muayeneSuresiDk) {
        this.muayeneSuresiDk = muayeneSuresiDk;
    }
}
