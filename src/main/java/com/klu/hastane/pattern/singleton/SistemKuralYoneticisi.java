package com.klu.hastane.pattern.singleton;

import com.klu.hastane.exception.IsKuraliException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ZORUNLU TASARIM DESENİ 1 - SINGLETON DESENİ:
 * Sistem genelindeki hastane randevu kurallarını (maksimum ileri gün,
 * varsayılan muayene süresi, günlük hasta randevu limiti vb.) tek bir
 * örnek (instance) üzerinden yönetir ve tüm katmanlarda tutarlılık sağlar.
 */
public final class SistemKuralYoneticisi {

    private static volatile SistemKuralYoneticisi instance;

    private int varsayilanSlotDakika = 30;
    private int minimumSlotDakika = 15;
    private int maksimumIleriRandevuGunu = 60;
    private int hastaGunlukMaksAktifRandevu = 3;
    private boolean ayniBransGunlukTekRandevu = true;

    private SistemKuralYoneticisi() {
    }

    public static SistemKuralYoneticisi getInstance() {
        if (instance == null) {
            synchronized (SistemKuralYoneticisi.class) {
                if (instance == null) {
                    instance = new SistemKuralYoneticisi();
                }
            }
        }
        return instance;
    }

    public void randevuTarihSaatKuraliniDogrula(LocalDate tarih, LocalTime baslangic) {
        LocalDate bugun = LocalDate.now();
        if (tarih.isBefore(bugun)) {
            throw new IsKuraliException("Geçmiş bir tarih için randevu oluşturulamaz veya güncellenemez.");
        }
        if (tarih.isAfter(bugun.plusDays(maksimumIleriRandevuGunu))) {
            throw new IsKuraliException("En fazla " + maksimumIleriRandevuGunu + " gün sonrası için randevu alınabilir.");
        }
        if (tarih.equals(bugun) && !baslangic.isAfter(LocalTime.now())) {
            throw new IsKuraliException("Bugün için geçmiş bir saat dilimine randevu alınamaz.");
        }
    }

    public void muayeneSuresiDogrula(int dakika) {
        if (dakika < minimumSlotDakika || dakika > 120) {
            throw new IsKuraliException("Muayene süresi " + minimumSlotDakika + " ile 120 dakika arasında olmalıdır.");
        }
    }

    public synchronized void kurallariGuncelle(Integer varsayilanSlotDakika,
                                                Integer maksimumIleriRandevuGunu,
                                                Integer hastaGunlukMaksAktifRandevu,
                                                Boolean ayniBransGunlukTekRandevu) {
        if (varsayilanSlotDakika != null) {
            muayeneSuresiDogrula(varsayilanSlotDakika);
            this.varsayilanSlotDakika = varsayilanSlotDakika;
        }
        if (maksimumIleriRandevuGunu != null) {
            if (maksimumIleriRandevuGunu < 1 || maksimumIleriRandevuGunu > 365) {
                throw new IsKuraliException("Maksimum ileri randevu günü 1 ile 365 arasında olmalıdır.");
            }
            this.maksimumIleriRandevuGunu = maksimumIleriRandevuGunu;
        }
        if (hastaGunlukMaksAktifRandevu != null) {
            if (hastaGunlukMaksAktifRandevu < 1 || hastaGunlukMaksAktifRandevu > 10) {
                throw new IsKuraliException("Günlük maksimum aktif randevu sayısı 1 ile 10 arasında olmalıdır.");
            }
            this.hastaGunlukMaksAktifRandevu = hastaGunlukMaksAktifRandevu;
        }
        if (ayniBransGunlukTekRandevu != null) {
            this.ayniBransGunlukTekRandevu = ayniBransGunlukTekRandevu;
        }
    }

    public Map<String, Object> getKuralOzeti() {
        Map<String, Object> ozet = new LinkedHashMap<>();
        ozet.put("varsayilanSlotDakika", varsayilanSlotDakika);
        ozet.put("minimumSlotDakika", minimumSlotDakika);
        ozet.put("maksimumIleriRandevuGunu", maksimumIleriRandevuGunu);
        ozet.put("hastaGunlukMaksAktifRandevu", hastaGunlukMaksAktifRandevu);
        ozet.put("ayniBransGunlukTekRandevu", ayniBransGunlukTekRandevu);
        ozet.put("singletonHashCode", System.identityHashCode(this));
        return ozet;
    }

    public int getVarsayilanSlotDakika() {
        return varsayilanSlotDakika;
    }

    public int getMinimumSlotDakika() {
        return minimumSlotDakika;
    }

    public int getMaksimumIleriRandevuGunu() {
        return maksimumIleriRandevuGunu;
    }

    public int getHastaGunlukMaksAktifRandevu() {
        return hastaGunlukMaksAktifRandevu;
    }

    public boolean isAyniBransGunlukTekRandevu() {
        return ayniBransGunlukTekRandevu;
    }
}
