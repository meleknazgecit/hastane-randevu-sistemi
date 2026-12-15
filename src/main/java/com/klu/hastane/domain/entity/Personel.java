package com.klu.hastane.domain.entity;

import com.klu.hastane.domain.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "personeller")
public class Personel extends Kullanici {

    @Column(name = "personel_no", nullable = false, unique = true, length = 30)
    private String personelNo;

    @Column(name = "departman", nullable = false, length = 80)
    private String departman;

    @Column(name = "gorev_unvani", nullable = false, length = 80)
    private String gorevUnvani;

    public Personel() {
        setRol(Rol.PERSONEL);
    }

    @Override
    public String getPanelBasligi() {
        return Rol.PERSONEL.getPanelBasligi();
    }

    @Override
    public List<String> getYetkiListesi() {
        return List.of(
                "HASTA_YONET",
                "DOKTOR_YONET",
                "BRANS_YONET",
                "TAKVIM_TANIMLA",
                "RANDEVU_LISTELE",
                "YOGUNLUK_RAPORU"
        );
    }

    @Override
    public String getOzelNumara() {
        return personelNo;
    }

    public String getPersonelNo() {
        return personelNo;
    }

    public void setPersonelNo(String personelNo) {
        this.personelNo = personelNo;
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
