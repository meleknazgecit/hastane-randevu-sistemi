package com.klu.hastane.pattern.state;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.exception.GecersizDurumGecisiException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Durum nesnelerini ve hedef durum geçiş aksiyonlarını if-else / switch-case
 * kullanmadan EnumMap üzerinden polimorfik olarak eşleştirir.
 */
@Component
public class RandevuDurumuStateRegistry {

    @FunctionalInterface
    public interface DurumGecisAksiyonu {
        void uygula(RandevuDurumuState mevcutState, Randevu randevu, String aciklama);
    }

    private final Map<RandevuDurumu, RandevuDurumuState> stateHaritasi = new EnumMap<>(RandevuDurumu.class);
    private final Map<RandevuDurumu, DurumGecisAksiyonu> gecisAksiyonlari = new EnumMap<>(RandevuDurumu.class);

    public RandevuDurumuStateRegistry(List<RandevuDurumuState> stateListesi) {
        for (RandevuDurumuState state : stateListesi) {
            stateHaritasi.put(state.getDurum(), state);
        }
        gecisAksiyonlari.put(RandevuDurumu.ONAYLANDI, RandevuDurumuState::onayla);
        gecisAksiyonlari.put(RandevuDurumu.TAMAMLANDI, RandevuDurumuState::tamamla);
        gecisAksiyonlari.put(RandevuDurumu.GELMEDI, RandevuDurumuState::gelmediIsaretle);
        gecisAksiyonlari.put(RandevuDurumu.IPTAL, RandevuDurumuState::iptalEt);
        gecisAksiyonlari.put(RandevuDurumu.PLANLANDI, (state, randevu, aciklama) -> {
            throw new GecersizDurumGecisiException("Geçmiş veya kapanmış bir randevu tekrar 'Planlandı' durumuna döndürülemez.");
        });
    }

    public RandevuDurumuState getState(RandevuDurumu durum) {
        RandevuDurumuState state = stateHaritasi.get(durum);
        if (state == null) {
            throw new GecersizDurumGecisiException("Tanımsız randevu durumu: " + durum);
        }
        return state;
    }

    public void durumGecisiUygula(Randevu randevu, RandevuDurumu hedefDurum, String aciklama) {
        RandevuDurumuState mevcutState = getState(randevu.getDurum());
        DurumGecisAksiyonu aksiyon = gecisAksiyonlari.get(hedefDurum);
        if (aksiyon == null) {
            throw new GecersizDurumGecisiException("Geçersiz hedef durum: " + hedefDurum);
        }
        aksiyon.uygula(mevcutState, randevu, aciklama);
    }

    public boolean slotBlokeEdiliyorMu(Randevu randevu) {
        return getState(randevu.getDurum()).saatSlotunuBlokeEderMi();
    }
}
