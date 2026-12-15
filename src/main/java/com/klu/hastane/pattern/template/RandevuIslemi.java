package com.klu.hastane.pattern.template;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.pattern.observer.RandevuOlayYoneticisi;
import com.klu.hastane.pattern.observer.RandevuOlayi;
import com.klu.hastane.repository.RandevuRepository;

/**
 * ZORUNLU ABSTRACT CLASS 2 (Şablon İş Akışı Sınıfı):
 * Tüm randevu işlemlerinin (oluşturma, saat güncelleme, durum güncelleme, iptal)
 * ortak yürütme adımlarını (Yetki -> Doğrulama -> Uygulama -> Kayıt -> Observer Bildirimi)
 * şablon metot (Template Method) olarak tanımlar.
 */
public abstract class RandevuIslemi {

    protected final RandevuRepository randevuRepository;
    private final RandevuOlayYoneticisi olayYoneticisi;

    protected RandevuIslemi(RandevuRepository randevuRepository, RandevuOlayYoneticisi olayYoneticisi) {
        this.randevuRepository = randevuRepository;
        this.olayYoneticisi = olayYoneticisi;
    }

    public final Randevu calistir(RandevuIslemBaglami baglam) {
        yetkiKontrolEt(baglam);
        dogrula(baglam);
        Randevu islenenRandevu = islemiUygula(baglam);
        Randevu kaydedilen = randevuRepository.save(islenenRandevu);
        RandevuOlayi olay = olayOlustur(baglam, kaydedilen);
        olayYoneticisi.bildir(olay);
        return kaydedilen;
    }

    protected abstract void yetkiKontrolEt(RandevuIslemBaglami baglam);

    protected abstract void dogrula(RandevuIslemBaglami baglam);

    protected abstract Randevu islemiUygula(RandevuIslemBaglami baglam);

    protected abstract RandevuOlayi olayOlustur(RandevuIslemBaglami baglam, Randevu kaydedilen);
}
