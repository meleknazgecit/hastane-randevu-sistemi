package com.klu.hastane.pattern.factory;

import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;

/**
 * Factory Method / Abstract Factory sözleşmesi:
 * Her kullanıcı rolü için kendi üretim mantığını kapsüller.
 */
public interface KullaniciUretici {

    Rol getDesteklenenRol();

    Kullanici olustur(KullaniciOlusturmaIstegi istek);

    default void ortakAlanlariDoldur(Kullanici hedef, KullaniciOlusturmaIstegi istek) {
        hedef.setKullaniciAdi(istek.getKullaniciAdi().trim());
        hedef.setSifreHash(istek.getSifreHash());
        hedef.setAd(istek.getAd().trim());
        hedef.setSoyad(istek.getSoyad().trim());
        hedef.setEmail(istek.getEmail().trim());
        hedef.setTelefon(istek.getTelefon().trim());
        hedef.setTcKimlikNo(istek.getTcKimlikNo().trim());
        hedef.setAktif(true);
    }
}
