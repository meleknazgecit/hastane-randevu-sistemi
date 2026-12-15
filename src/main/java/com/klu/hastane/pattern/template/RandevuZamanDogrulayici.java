package com.klu.hastane.pattern.template;

import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.domain.enums.CalismaGunu;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.pattern.singleton.SistemKuralYoneticisi;
import com.klu.hastane.pattern.state.RandevuDurumuStateRegistry;
import com.klu.hastane.repository.DoktorCalismaTakvimiRepository;
import com.klu.hastane.repository.RandevuRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Randevu oluşturma ve güncelleme işlemlerinde ortak kullanılan
 * çalışma saati, kural ve çakışma doğrulayıcısı (tekrarı önler).
 */
@Component
public class RandevuZamanDogrulayici {

    private final DoktorCalismaTakvimiRepository takvimRepository;
    private final RandevuRepository randevuRepository;
    private final RandevuDurumuStateRegistry stateRegistry;

    public RandevuZamanDogrulayici(DoktorCalismaTakvimiRepository takvimRepository,
                                   RandevuRepository randevuRepository,
                                   RandevuDurumuStateRegistry stateRegistry) {
        this.takvimRepository = takvimRepository;
        this.randevuRepository = randevuRepository;
        this.stateRegistry = stateRegistry;
    }

    public void tarihVeSlotDogrula(Doktor doktor,
                                     LocalDate tarih,
                                     LocalTime baslangic,
                                     LocalTime bitis,
                                     Long haricTutulacakRandevuId) {
        if (!baslangic.isBefore(bitis)) {
            throw new IsKuraliException("Randevu bitiş saati başlangıç saatinden sonra olmalıdır.");
        }

        SistemKuralYoneticisi.getInstance().randevuTarihSaatKuraliniDogrula(tarih, baslangic);

        CalismaGunu gun = CalismaGunu.fromTarih(tarih);
        DoktorCalismaTakvimi takvim = takvimRepository.findByDoktorIdAndGun(doktor.getId(), gun)
                .orElseThrow(() -> new IsKuraliException(
                        doktor.getUnvanliTamAd() + " " + gun.getTurkceAd() + " günü çalışmamaktadır."));

        if (!takvim.zamanAraligiUygunMu(baslangic, bitis)) {
            throw new IsKuraliException(
                    "Seçilen saat aralığı doktorun çalışma saatleri (" + takvim.getEntityOzeti() + ") dışında veya öğle arasındadır.");
        }

        List<Randevu> gununRandevulari = randevuRepository
                .findByDoktorIdAndRandevuTarihiOrderByBaslangicSaatiAsc(doktor.getId(), tarih);

        boolean cakismaVar = gununRandevulari.stream()
                .filter(r -> haricTutulacakRandevuId == null || !r.getId().equals(haricTutulacakRandevuId))
                .filter(stateRegistry::slotBlokeEdiliyorMu)
                .anyMatch(r -> r.zamanCakisiyorMu(baslangic, bitis));

        if (cakismaVar) {
            throw new IsKuraliException("Seçilen doktor için bu tarih ve saat aralığında başka bir aktif randevu bulunmaktadır.");
        }
    }
}
