package com.klu.hastane.pattern.factory;

import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.entity.Personel;
import com.klu.hastane.domain.enums.Rol;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PersonelUretici implements KullaniciUretici {

    @Override
    public Rol getDesteklenenRol() {
        return Rol.PERSONEL;
    }

    @Override
    public Kullanici olustur(KullaniciOlusturmaIstegi istek) {
        Personel personel = new Personel();
        ortakAlanlariDoldur(personel, istek);
        String kisaKod = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        personel.setPersonelNo("PRS-" + kisaKod);
        personel.setDepartman((istek.getDepartman() == null || istek.getDepartman().isBlank())
                ? "Hasta Kabul ve Randevu Yönetimi"
                : istek.getDepartman().trim());
        personel.setGorevUnvani((istek.getGorevUnvani() == null || istek.getGorevUnvani().isBlank())
                ? "Hastane İdari Personeli"
                : istek.getGorevUnvani().trim());
        return personel;
    }
}
