package com.klu.hastane.pattern.observer;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer Subject (Yayıncı):
 * Tüm kayıtlı gözlemcileri yönetir ve randevu olaylarında bilgilendirir.
 */
@Component
public class RandevuOlayYoneticisi {

    private final List<RandevuObserver> gozlemciler = new CopyOnWriteArrayList<>();

    public RandevuOlayYoneticisi(List<RandevuObserver> baslangicGozlemcileri) {
        this.gozlemciler.addAll(baslangicGozlemcileri);
    }

    public void aboneEkle(RandevuObserver observer) {
        gozlemciler.add(observer);
    }

    public void aboneCikar(RandevuObserver observer) {
        gozlemciler.remove(observer);
    }

    public void bildir(RandevuOlayi olay) {
        for (RandevuObserver observer : gozlemciler) {
            observer.guncelle(olay);
        }
    }
}
