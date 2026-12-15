package com.klu.hastane.pattern.factory;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.pattern.singleton.SistemKuralYoneticisi;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DoktorUretici implements KullaniciUretici {

    @Override
    public Rol getDesteklenenRol() {
        return Rol.DOKTOR;
    }

    @Override
    public Kullanici olustur(KullaniciOlusturmaIstegi istek) {
        if (istek.getBrans() == null) {
            throw new IsKuraliException("Doktor oluşturmak için branş seçimi zorunludur.");
        }
        Doktor doktor = new Doktor();
        ortakAlanlariDoldur(doktor, istek);
        String kisaKod = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        doktor.setSicilNo("DR-" + kisaKod);
        doktor.setUnvan((istek.getUnvan() == null || istek.getUnvan().isBlank()) ? "Uzm. Dr." : istek.getUnvan().trim());
        doktor.setBrans(istek.getBrans());
        doktor.setPoliklinikOdasi((istek.getPoliklinikOdasi() == null || istek.getPoliklinikOdasi().isBlank())
                ? istek.getBrans().getPoliklinikAdi()
                : istek.getPoliklinikOdasi().trim());

        int sure = istek.getMuayeneSuresiDk() != null
                ? istek.getMuayeneSuresiDk()
                : istek.getBrans().getVarsayilanRandevuSuresiDk();
        SistemKuralYoneticisi.getInstance().muayeneSuresiDogrula(sure);
        doktor.setMuayeneSuresiDk(sure);
        return doktor;
    }
}
