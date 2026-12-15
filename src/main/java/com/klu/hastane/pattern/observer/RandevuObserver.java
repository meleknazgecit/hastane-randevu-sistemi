package com.klu.hastane.pattern.observer;

/**
 * ZORUNLU TASARIM DESENİ 4 - OBSERVER DESENİ:
 * Randevu yaşam döngüsü olaylarını dinleyen gözlemci arayüzü.
 */
public interface RandevuObserver {

    void guncelle(RandevuOlayi olay);
}
