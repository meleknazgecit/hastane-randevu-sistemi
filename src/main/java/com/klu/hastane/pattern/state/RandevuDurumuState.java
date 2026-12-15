package com.klu.hastane.pattern.state;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.RandevuDurumu;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/**
 * ZORUNLU TASARIM DESENİ 3 - STATE DESENİ:
 * Randevunun mevcut durumuna göre davranışını ve izinli durum geçişlerini belirler.
 */
public interface RandevuDurumuState {

    RandevuDurumu getDurum();

    void onayla(Randevu randevu, String aciklama);

    void tamamla(Randevu randevu, String muayeneNotu);

    void gelmediIsaretle(Randevu randevu, String aciklama);

    void iptalEt(Randevu randevu, String iptalNedeni);

    void saatGuncelle(Randevu randevu, LocalDate yeniTarih, LocalTime yeniBaslangic, LocalTime yeniBitis);

    boolean saatSlotunuBlokeEderMi();

    Set<RandevuDurumu> izinliHedefDurumlar();
}
