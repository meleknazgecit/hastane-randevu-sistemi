package com.klu.hastane.pattern.state;

import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.exception.GecersizDurumGecisiException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Component
public class OnaylandiState implements RandevuDurumuState {

    @Override
    public RandevuDurumu getDurum() {
        return RandevuDurumu.ONAYLANDI;
    }

    @Override
    public void onayla(Randevu randevu, String aciklama) {
        throw new GecersizDurumGecisiException("Bu randevu zaten onaylanmış durumdadır.");
    }

    @Override
    public void tamamla(Randevu randevu, String muayeneNotu) {
        randevu.setDurum(RandevuDurumu.TAMAMLANDI);
        if (muayeneNotu != null && !muayeneNotu.isBlank()) {
            randevu.setMuayeneNotu(muayeneNotu.trim());
        }
    }

    @Override
    public void gelmediIsaretle(Randevu randevu, String aciklama) {
        randevu.setDurum(RandevuDurumu.GELMEDI);
        if (aciklama != null && !aciklama.isBlank()) {
            randevu.setMuayeneNotu(aciklama.trim());
        }
    }

    @Override
    public void iptalEt(Randevu randevu, String iptalNedeni) {
        randevu.setDurum(RandevuDurumu.IPTAL);
        randevu.setIptalNedeni((iptalNedeni == null || iptalNedeni.isBlank())
                ? "Kullanıcı talebi ile iptal edildi."
                : iptalNedeni.trim());
    }

    @Override
    public void saatGuncelle(Randevu randevu, LocalDate yeniTarih, LocalTime yeniBaslangic, LocalTime yeniBitis) {
        randevu.setRandevuTarihi(yeniTarih);
        randevu.setBaslangicSaati(yeniBaslangic);
        randevu.setBitisSaati(yeniBitis);
    }

    @Override
    public boolean saatSlotunuBlokeEderMi() {
        return true;
    }

    @Override
    public Set<RandevuDurumu> izinliHedefDurumlar() {
        return Set.of(RandevuDurumu.TAMAMLANDI, RandevuDurumu.GELMEDI, RandevuDurumu.IPTAL);
    }
}
