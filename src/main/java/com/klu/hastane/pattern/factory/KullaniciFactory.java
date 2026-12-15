package com.klu.hastane.pattern.factory;

import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.exception.IsKuraliException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * ZORUNLU TASARIM DESENİ 2 - FACTORY DESENİ:
 * Kullanıcı rollerine göre (Hasta, Doktor, Personel) nesne üretimini kapsüller.
 * if-else veya switch-case kullanmadan polimorfik üretici haritası üzerinden çalışır.
 */
@Component
public class KullaniciFactory {

    private final Map<Rol, KullaniciUretici> ureticiler = new EnumMap<>(Rol.class);

    public KullaniciFactory(List<KullaniciUretici> ureticiListesi) {
        for (KullaniciUretici uretici : ureticiListesi) {
            ureticiler.put(uretici.getDesteklenenRol(), uretici);
        }
    }

    public Kullanici kullaniciOlustur(KullaniciOlusturmaIstegi istek) {
        if (istek == null || istek.getRol() == null) {
            throw new IsKuraliException("Kullanıcı rolü belirtilmelidir.");
        }
        KullaniciUretici uretici = ureticiler.get(istek.getRol());
        if (uretici == null) {
            throw new IsKuraliException("Desteklenmeyen kullanıcı rolü: " + istek.getRol());
        }
        return uretici.olustur(istek);
    }
}
