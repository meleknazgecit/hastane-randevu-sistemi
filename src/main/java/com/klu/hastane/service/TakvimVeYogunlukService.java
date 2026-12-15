package com.klu.hastane.service;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.CalismaGunu;
import com.klu.hastane.domain.enums.RandevuDurumu;
import com.klu.hastane.dto.CalismaTakvimiIstegi;
import com.klu.hastane.dto.DtoMapper;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.exception.KayitBulunamadiException;
import com.klu.hastane.pattern.state.RandevuDurumuStateRegistry;
import com.klu.hastane.pattern.strategy.MusaitSlotDto;
import com.klu.hastane.pattern.strategy.SlotHesaplamaBaglami;
import com.klu.hastane.repository.DoktorCalismaTakvimiRepository;
import com.klu.hastane.repository.DoktorRepository;
import com.klu.hastane.repository.RandevuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TakvimVeYogunlukService {

    private final DoktorRepository doktorRepository;
    private final DoktorCalismaTakvimiRepository takvimRepository;
    private final RandevuRepository randevuRepository;
    private final RandevuDurumuStateRegistry stateRegistry;
    private final SlotHesaplamaBaglami slotHesaplamaBaglami;
    private final DtoMapper dtoMapper;

    public TakvimVeYogunlukService(DoktorRepository doktorRepository,
                                    DoktorCalismaTakvimiRepository takvimRepository,
                                    RandevuRepository randevuRepository,
                                    RandevuDurumuStateRegistry stateRegistry,
                                    SlotHesaplamaBaglami slotHesaplamaBaglami,
                                    DtoMapper dtoMapper) {
        this.doktorRepository = doktorRepository;
        this.takvimRepository = takvimRepository;
        this.randevuRepository = randevuRepository;
        this.stateRegistry = stateRegistry;
        this.slotHesaplamaBaglami = slotHesaplamaBaglami;
        this.dtoMapper = dtoMapper;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> doktorTakviminiGetir(Long doktorId) {
        return takvimRepository.findByDoktorIdOrderByIdAsc(doktorId).stream()
                .sorted(Comparator.comparingInt(t -> t.getGun().getSira()))
                .map(dtoMapper::takvimToMap)
                .toList();
    }

    @Transactional
    public List<Map<String, Object>> doktorTakviminiGuncelle(Long doktorId, List<CalismaTakvimiIstegi> istekler) {
        Doktor doktor = doktorRepository.findById(doktorId)
                .orElseThrow(() -> new KayitBulunamadiException("Doktor bulunamadı."));

        for (CalismaTakvimiIstegi istek : istekler) {
            if (!istek.getBaslangicSaati().isBefore(istek.getBitisSaati())) {
                throw new IsKuraliException(istek.getGun().getTurkceAd() + " için başlangıç saati bitiş saatinden önce olmalıdır.");
            }
            if (istek.getOgleBaslangic() != null && istek.getOgleBitis() != null
                    && !istek.getOgleBaslangic().isBefore(istek.getOgleBitis())) {
                throw new IsKuraliException(istek.getGun().getTurkceAd() + " için öğle arası saatleri tutarsızdır.");
            }

            DoktorCalismaTakvimi kayit = takvimRepository.findByDoktorIdAndGun(doktorId, istek.getGun())
                    .orElseGet(() -> {
                        DoktorCalismaTakvimi yeni = new DoktorCalismaTakvimi();
                        yeni.setDoktor(doktor);
                        yeni.setGun(istek.getGun());
                        return yeni;
                    });
            kayit.setBaslangicSaati(istek.getBaslangicSaati());
            kayit.setBitisSaati(istek.getBitisSaati());
            kayit.setOgleBaslangic(istek.getOgleBaslangic());
            kayit.setOgleBitis(istek.getOgleBitis());
            kayit.setAktif(istek.isAktif());
            takvimRepository.save(kayit);
        }
        return doktorTakviminiGetir(doktorId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> doktorYogunlukRaporu(LocalDate tarih) {
        CalismaGunu gun = CalismaGunu.fromTarih(tarih);
        List<Doktor> doktorlar = doktorRepository.findAll();

        return doktorlar.stream().map(doktor -> {
            Optional<DoktorCalismaTakvimi> takvimOpt = takvimRepository.findByDoktorIdAndGun(doktor.getId(), gun);
            List<Randevu> gunRandevulari = randevuRepository
                    .findByDoktorIdAndRandevuTarihiOrderByBaslangicSaatiAsc(doktor.getId(), tarih);

            long planlanan = gunRandevulari.stream()
                    .filter(r -> r.getDurum() == RandevuDurumu.PLANLANDI || r.getDurum() == RandevuDurumu.ONAYLANDI)
                    .count();
            long tamamlanan = gunRandevulari.stream().filter(r -> r.getDurum() == RandevuDurumu.TAMAMLANDI).count();
            long gelmedi = gunRandevulari.stream().filter(r -> r.getDurum() == RandevuDurumu.GELMEDI).count();
            long iptal = gunRandevulari.stream().filter(r -> r.getDurum() == RandevuDurumu.IPTAL).count();
            long aktifBloke = gunRandevulari.stream().filter(stateRegistry::slotBlokeEdiliyorMu).count();

            int kalanMusait = 0;
            String calismaSaatleri = "Çalışmıyor";
            if (takvimOpt.isPresent() && takvimOpt.get().isAktif()) {
                DoktorCalismaTakvimi t = takvimOpt.get();
                calismaSaatleri = t.getBaslangicSaati().toString().substring(0, 5) + " - " + t.getBitisSaati().toString().substring(0, 5);
                List<Randevu> blokeEdenler = gunRandevulari.stream().filter(stateRegistry::slotBlokeEdiliyorMu).toList();
                List<MusaitSlotDto> musaitler = slotHesaplamaBaglami.hesapla("STANDART", doktor, t, tarih, blokeEdenler);
                kalanMusait = musaitler.size();
            }

            long toplamKapasite = aktifBloke + kalanMusait;
            int dolulukYuzdesi = toplamKapasite > 0 ? (int) Math.round((aktifBloke * 100.0) / toplamKapasite) : 0;

            Map<String, Object> satir = new LinkedHashMap<>();
            satir.put("doktorId", doktor.getId());
            satir.put("doktorAdi", doktor.getUnvanliTamAd());
            satir.put("bransAdi", doktor.getBrans().getAd());
            satir.put("poliklinikOdasi", doktor.getPoliklinikOdasi());
            satir.put("calismaSaatleri", calismaSaatleri);
            satir.put("planlanan", planlanan);
            satir.put("tamamlanan", tamamlanan);
            satir.put("gelmedi", gelmedi);
            satir.put("iptal", iptal);
            satir.put("kalanMusaitSlot", kalanMusait);
            satir.put("dolulukYuzdesi", dolulukYuzdesi);
            return satir;
        }).toList();
    }
}
