package com.klu.hastane.pattern.facade;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Hasta;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.CalismaGunu;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.exception.KayitBulunamadiException;
import com.klu.hastane.pattern.state.RandevuDurumuStateRegistry;
import com.klu.hastane.pattern.strategy.MusaitSlotDto;
import com.klu.hastane.pattern.strategy.SlotHesaplamaBaglami;
import com.klu.hastane.pattern.template.RandevuDurumGuncellemeIslemi;
import com.klu.hastane.pattern.template.RandevuIptalIslemi;
import com.klu.hastane.pattern.template.RandevuIslemBaglami;
import com.klu.hastane.pattern.template.RandevuOlusturmaIslemi;
import com.klu.hastane.pattern.template.RandevuOnaylamaIslemi;
import com.klu.hastane.pattern.template.RandevuSaatiGuncellemeIslemi;
import com.klu.hastane.repository.DoktorCalismaTakvimiRepository;
import com.klu.hastane.repository.DoktorRepository;
import com.klu.hastane.repository.HastaRepository;
import com.klu.hastane.repository.RandevuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * EK TASARIM DESENİ 2 - FACADE DESENİ:
 * Randevu oluşturma, saat güncelleme, durum değiştirme, iptal ve müsait slot hesaplama
 * süreçlerindeki kural denetimi, çalışma takvimi doğrulaması, çakışma kontrolü,
 * durum geçişi (State), şablon iş akışı (Template Method), veritabanı kaydı ve
 * bildirim (Observer) adımlarını tek bir yalın arayüz altında toplar.
 */
@Service
public class RandevuYonetimFacade {

    private final HastaRepository hastaRepository;
    private final DoktorRepository doktorRepository;
    private final DoktorCalismaTakvimiRepository takvimRepository;
    private final RandevuRepository randevuRepository;
    private final RandevuDurumuStateRegistry stateRegistry;
    private final SlotHesaplamaBaglami slotHesaplamaBaglami;
    private final RandevuOlusturmaIslemi olusturmaIslemi;
    private final RandevuOnaylamaIslemi onaylamaIslemi;
    private final RandevuSaatiGuncellemeIslemi saatGuncellemeIslemi;
    private final RandevuDurumGuncellemeIslemi durumGuncellemeIslemi;
    private final RandevuIptalIslemi iptalIslemi;

    public RandevuYonetimFacade(HastaRepository hastaRepository,
                                DoktorRepository doktorRepository,
                                DoktorCalismaTakvimiRepository takvimRepository,
                                RandevuRepository randevuRepository,
                                RandevuDurumuStateRegistry stateRegistry,
                                SlotHesaplamaBaglami slotHesaplamaBaglami,
                                RandevuOlusturmaIslemi olusturmaIslemi,
                                RandevuOnaylamaIslemi onaylamaIslemi,
                                RandevuSaatiGuncellemeIslemi saatGuncellemeIslemi,
                                RandevuDurumGuncellemeIslemi durumGuncellemeIslemi,
                                RandevuIptalIslemi iptalIslemi) {
        this.hastaRepository = hastaRepository;
        this.doktorRepository = doktorRepository;
        this.takvimRepository = takvimRepository;
        this.randevuRepository = randevuRepository;
        this.stateRegistry = stateRegistry;
        this.slotHesaplamaBaglami = slotHesaplamaBaglami;
        this.olusturmaIslemi = olusturmaIslemi;
        this.onaylamaIslemi = onaylamaIslemi;
        this.saatGuncellemeIslemi = saatGuncellemeIslemi;
        this.durumGuncellemeIslemi = durumGuncellemeIslemi;
        this.iptalIslemi = iptalIslemi;
    }

    @Transactional(readOnly = true)
    public List<MusaitSlotDto> musaitSlotlariGetir(Long doktorId, LocalDate tarih, String stratejiKodu) {
        Doktor doktor = doktorRepository.findById(doktorId)
                .orElseThrow(() -> new KayitBulunamadiException("Doktor bulunamadı."));

        CalismaGunu gun = CalismaGunu.fromTarih(tarih);
        Optional<DoktorCalismaTakvimi> takvimOpt = takvimRepository.findByDoktorIdAndGun(doktorId, gun);
        if (takvimOpt.isEmpty() || !takvimOpt.get().isAktif()) {
            return List.of();
        }

        List<Randevu> blokeEdenler = randevuRepository
                .findByDoktorIdAndRandevuTarihiOrderByBaslangicSaatiAsc(doktorId, tarih)
                .stream()
                .filter(stateRegistry::slotBlokeEdiliyorMu)
                .toList();

        return slotHesaplamaBaglami.hesapla(stratejiKodu, doktor, takvimOpt.get(), tarih, blokeEdenler);
    }

    @Transactional
    public Randevu randevuOlustur(Long hastaId,
                                  Long doktorId,
                                  LocalDate tarih,
                                  LocalTime baslangicSaati,
                                  LocalTime bitisSaati,
                                  String sikayet,
                                  Kullanici islemYapan) {
        Hasta hasta = hastaRepository.findById(hastaId)
                .orElseThrow(() -> new KayitBulunamadiException("Hasta kaydı bulunamadı."));
        Doktor doktor = doktorRepository.findById(doktorId)
                .orElseThrow(() -> new KayitBulunamadiException("Doktor kaydı bulunamadı."));

        LocalTime hesaplananBitis = (bitisSaati != null)
                ? bitisSaati
                : baslangicSaati.plusMinutes(doktor.getMuayeneSuresiDk());

        RandevuIslemBaglami baglam = new RandevuIslemBaglami();
        baglam.setIslemYapan(islemYapan);
        baglam.setHasta(hasta);
        baglam.setDoktor(doktor);
        baglam.setRandevuTarihi(tarih);
        baglam.setBaslangicSaati(baslangicSaati);
        baglam.setBitisSaati(hesaplananBitis);
        baglam.setSikayet(sikayet);

        return olusturmaIslemi.calistir(baglam);
    }

    @Transactional
    public Randevu randevuOnayla(Long randevuId, String aciklama, Kullanici islemYapan) {
        Randevu mevcut = randevuRepository.findById(randevuId)
                .orElseThrow(() -> new KayitBulunamadiException("Randevu bulunamadı."));

        RandevuIslemBaglami baglam = new RandevuIslemBaglami();
        baglam.setIslemYapan(islemYapan);
        baglam.setMevcutRandevu(mevcut);
        baglam.setAciklama(aciklama);

        return onaylamaIslemi.calistir(baglam);
    }

    @Transactional
    public Randevu randevuSaatiGuncelle(Long randevuId,
                                        LocalDate yeniTarih,
                                        LocalTime yeniBaslangic,
                                        LocalTime yeniBitis,
                                        String sikayet,
                                        Kullanici islemYapan) {
        Randevu mevcut = randevuRepository.findById(randevuId)
                .orElseThrow(() -> new KayitBulunamadiException("Randevu bulunamadı."));

        LocalTime hesaplananBitis = (yeniBitis != null)
                ? yeniBitis
                : yeniBaslangic.plusMinutes(mevcut.getDoktor().getMuayeneSuresiDk());

        RandevuIslemBaglami baglam = new RandevuIslemBaglami();
        baglam.setIslemYapan(islemYapan);
        baglam.setMevcutRandevu(mevcut);
        baglam.setRandevuTarihi(yeniTarih);
        baglam.setBaslangicSaati(yeniBaslangic);
        baglam.setBitisSaati(hesaplananBitis);
        baglam.setSikayet(sikayet);

        return saatGuncellemeIslemi.calistir(baglam);
    }

    @Transactional
    public Randevu randevuDurumGuncelle(Long randevuId,
                                        RandevuDurumu hedefDurum,
                                        String aciklama,
                                        Kullanici islemYapan) {
        Randevu mevcut = randevuRepository.findById(randevuId)
                .orElseThrow(() -> new KayitBulunamadiException("Randevu bulunamadı."));

        RandevuIslemBaglami baglam = new RandevuIslemBaglami();
        baglam.setIslemYapan(islemYapan);
        baglam.setMevcutRandevu(mevcut);
        baglam.setHedefDurum(hedefDurum);
        baglam.setAciklama(aciklama);

        return durumGuncellemeIslemi.calistir(baglam);
    }

    @Transactional
    public Randevu randevuIptalEt(Long randevuId, String iptalNedeni, Kullanici islemYapan) {
        Randevu mevcut = randevuRepository.findById(randevuId)
                .orElseThrow(() -> new KayitBulunamadiException("Randevu bulunamadı."));

        RandevuIslemBaglami baglam = new RandevuIslemBaglami();
        baglam.setIslemYapan(islemYapan);
        baglam.setMevcutRandevu(mevcut);
        baglam.setAciklama(iptalNedeni);

        return iptalIslemi.calistir(baglam);
    }
}
