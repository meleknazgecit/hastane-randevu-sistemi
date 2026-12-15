package com.klu.hastane.pattern.template;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.OlayTipi;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.exception.YetkisizIslemException;
import com.klu.hastane.pattern.observer.RandevuOlayYoneticisi;
import com.klu.hastane.pattern.observer.RandevuOlayi;
import com.klu.hastane.pattern.singleton.SistemKuralYoneticisi;
import com.klu.hastane.repository.RandevuRepository;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Component
public class RandevuOlusturmaIslemi extends RandevuIslemi {

    private final RandevuZamanDogrulayici zamanDogrulayici;

    public RandevuOlusturmaIslemi(RandevuRepository randevuRepository,
                                  RandevuOlayYoneticisi olayYoneticisi,
                                  RandevuZamanDogrulayici zamanDogrulayici) {
        super(randevuRepository, olayYoneticisi);
        this.zamanDogrulayici = zamanDogrulayici;
    }

    @Override
    protected void yetkiKontrolEt(RandevuIslemBaglami baglam) {
        Rol rol = baglam.getIslemYapan().getRol();
        if (rol == Rol.DOKTOR) {
            throw new YetkisizIslemException("Doktor rolü hasta adına yeni randevu oluşturamaz.");
        }
        if (rol == Rol.HASTA && !baglam.getHasta().getId().equals(baglam.getIslemYapan().getId())) {
            throw new YetkisizIslemException("Hastalar yalnızca kendi adlarına randevu oluşturabilir.");
        }
    }

    @Override
    protected void dogrula(RandevuIslemBaglami baglam) {
        if (!baglam.getDoktor().isAktif()) {
            throw new IsKuraliException("Seçilen doktor şu anda aktif değildir.");
        }

        zamanDogrulayici.tarihVeSlotDogrula(
                baglam.getDoktor(),
                baglam.getRandevuTarihi(),
                baglam.getBaslangicSaati(),
                baglam.getBitisSaati(),
                null
        );

        SistemKuralYoneticisi kurallar = SistemKuralYoneticisi.getInstance();
        List<Randevu> hastaGunRandevulari = randevuRepository
                .filtreliListele(null, baglam.getHasta().getId(), baglam.getRandevuTarihi(), baglam.getRandevuTarihi())
                .stream()
                .filter(r -> r.getDurum() == RandevuDurumu.PLANLANDI || r.getDurum() == RandevuDurumu.ONAYLANDI)
                .toList();

        if (hastaGunRandevulari.size() >= kurallar.getHastaGunlukMaksAktifRandevu()) {
            throw new IsKuraliException("Aynı gün için en fazla " + kurallar.getHastaGunlukMaksAktifRandevu() + " aktif randevu alabilirsiniz.");
        }

        if (kurallar.isAyniBransGunlukTekRandevu()) {
            boolean ayniBransVar = hastaGunRandevulari.stream()
                    .anyMatch(r -> r.getBrans().getId().equals(baglam.getDoktor().getBrans().getId()));
            if (ayniBransVar) {
                throw new IsKuraliException("Aynı gün içerisinde aynı branştan yalnızca bir aktif randevu alabilirsiniz.");
            }
        }
    }

    @Override
    protected Randevu islemiUygula(RandevuIslemBaglami baglam) {
        Randevu randevu = new Randevu();
        String kisaKod = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        randevu.setRandevuKodu("RND-" + Year.now().getValue() + "-" + kisaKod);
        randevu.setHasta(baglam.getHasta());
        randevu.setDoktor(baglam.getDoktor());
        randevu.setBrans(baglam.getDoktor().getBrans());
        randevu.setRandevuTarihi(baglam.getRandevuTarihi());
        randevu.setBaslangicSaati(baglam.getBaslangicSaati());
        randevu.setBitisSaati(baglam.getBitisSaati());
        randevu.setDurum(RandevuDurumu.PLANLANDI);
        randevu.setSikayet(baglam.getSikayet());
        return randevu;
    }

    @Override
    protected RandevuOlayi olayOlustur(RandevuIslemBaglami baglam, Randevu kaydedilen) {
        return new RandevuOlayi(
                kaydedilen,
                OlayTipi.OLUSTURULDU,
                baglam.getIslemYapan(),
                "Yeni randevu oluşturuldu (" + kaydedilen.getBrans().getAd() + ")."
        );
    }
}
