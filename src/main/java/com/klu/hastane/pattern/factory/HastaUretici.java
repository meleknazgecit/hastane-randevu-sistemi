package com.klu.hastane.pattern.factory;

import com.klu.hastane.domain.entity.Hasta;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.UUID;

@Component
public class HastaUretici implements KullaniciUretici {

    @Override
    public Rol getDesteklenenRol() {
        return Rol.HASTA;
    }

    @Override
    public Kullanici olustur(KullaniciOlusturmaIstegi istek) {
        Hasta hasta = new Hasta();
        ortakAlanlariDoldur(hasta, istek);
        String kisaKod = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        hasta.setHastaNo("HST-" + Year.now().getValue() + "-" + kisaKod);
        hasta.setDogumTarihi(istek.getDogumTarihi());
        hasta.setCinsiyet(istek.getCinsiyet());
        hasta.setKanGrubu(istek.getKanGrubu());
        hasta.setAdres(istek.getAdres());
        return hasta;
    }
}
