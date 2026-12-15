package com.klu.hastane.pattern.state;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.exception.GecersizDurumGecisiException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Component
public class GelmediState implements RandevuDurumuState {

    @Override
    public RandevuDurumu getDurum() {
        return RandevuDurumu.GELMEDI;
    }

    @Override
    public void onayla(Randevu randevu, String aciklama) {
        throw new GecersizDurumGecisiException("'Gelmedi' olarak işaretlenmiş bir randevu onaylanamaz.");
    }

    @Override
    public void tamamla(Randevu randevu, String muayeneNotu) {
        throw new GecersizDurumGecisiException("'Gelmedi' olarak işaretlenmiş bir randevu 'Tamamlandı' durumuna geçirilemez.");
    }

    @Override
    public void gelmediIsaretle(Randevu randevu, String aciklama) {
        throw new GecersizDurumGecisiException("Bu randevu zaten 'Gelmedi' durumundadır.");
    }

    @Override
    public void iptalEt(Randevu randevu, String iptalNedeni) {
        throw new GecersizDurumGecisiException("'Gelmedi' olarak kapanmış bir randevu iptal edilemez.");
    }

    @Override
    public void saatGuncelle(Randevu randevu, LocalDate yeniTarih, LocalTime yeniBaslangic, LocalTime yeniBitis) {
        throw new GecersizDurumGecisiException("'Gelmedi' durumundaki randevunun saati güncellenemez.");
    }

    @Override
    public boolean saatSlotunuBlokeEderMi() {
        return false;
    }

    @Override
    public Set<RandevuDurumu> izinliHedefDurumlar() {
        return Set.of();
    }
}
