package com.klu.hastane.pattern.state;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.exception.GecersizDurumGecisiException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Component
public class IptalState implements RandevuDurumuState {

    @Override
    public RandevuDurumu getDurum() {
        return RandevuDurumu.IPTAL;
    }

    @Override
    public void onayla(Randevu randevu, String aciklama) {
        throw new GecersizDurumGecisiException("İptal edilmiş bir randevu onaylanamaz.");
    }

    @Override
    public void tamamla(Randevu randevu, String muayeneNotu) {
        throw new GecersizDurumGecisiException("İptal edilmiş bir randevu tamamlanamaz.");
    }

    @Override
    public void gelmediIsaretle(Randevu randevu, String aciklama) {
        throw new GecersizDurumGecisiException("İptal edilmiş bir randevu 'Gelmedi' olarak işaretlenemez.");
    }

    @Override
    public void iptalEt(Randevu randevu, String iptalNedeni) {
        throw new GecersizDurumGecisiException("Bu randevu zaten iptal edilmiş durumdadır.");
    }

    @Override
    public void saatGuncelle(Randevu randevu, LocalDate yeniTarih, LocalTime yeniBaslangic, LocalTime yeniBitis) {
        throw new GecersizDurumGecisiException("İptal edilmiş randevunun saati güncellenemez; lütfen yeni randevu oluşturun.");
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
