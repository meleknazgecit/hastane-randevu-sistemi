package com.klu.hastane.pattern.state;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.exception.GecersizDurumGecisiException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Component
public class TamamlandiState implements RandevuDurumuState {

    @Override
    public RandevuDurumu getDurum() {
        return RandevuDurumu.TAMAMLANDI;
    }

    @Override
    public void onayla(Randevu randevu, String aciklama) {
        throw new GecersizDurumGecisiException("Tamamlanmış bir randevu onaylanamaz.");
    }

    @Override
    public void tamamla(Randevu randevu, String muayeneNotu) {
        throw new GecersizDurumGecisiException("Bu randevu zaten 'Tamamlandı' durumundadır.");
    }

    @Override
    public void gelmediIsaretle(Randevu randevu, String aciklama) {
        throw new GecersizDurumGecisiException("'Tamamlandı' durumundaki randevu 'Gelmedi' olarak değiştirilemez.");
    }

    @Override
    public void iptalEt(Randevu randevu, String iptalNedeni) {
        throw new GecersizDurumGecisiException("'Tamamlandı' durumundaki randevu iptal edilemez.");
    }

    @Override
    public void saatGuncelle(Randevu randevu, LocalDate yeniTarih, LocalTime yeniBaslangic, LocalTime yeniBitis) {
        throw new GecersizDurumGecisiException("Tamamlanmış bir randevunun tarih ve saati değiştirilemez.");
    }

    @Override
    public boolean saatSlotunuBlokeEderMi() {
        return true;
    }

    @Override
    public Set<RandevuDurumu> izinliHedefDurumlar() {
        return Set.of();
    }
}
