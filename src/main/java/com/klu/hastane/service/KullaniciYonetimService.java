package com.klu.hastane.service;

import com.klu.hastane.domain.entity.Brans;
import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Hasta;
import com.klu.hastane.domain.enums.CalismaGunu;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.dto.BransIstegi;
import com.klu.hastane.dto.DoktorKayitIstegi;
import com.klu.hastane.dto.DtoMapper;
import com.klu.hastane.dto.HastaKayitIstegi;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.exception.KayitBulunamadiException;
import com.klu.hastane.pattern.factory.KullaniciFactory;
import com.klu.hastane.pattern.factory.KullaniciOlusturmaIstegi;
import com.klu.hastane.pattern.singleton.SistemKuralYoneticisi;
import com.klu.hastane.repository.BransRepository;
import com.klu.hastane.repository.DoktorCalismaTakvimiRepository;
import com.klu.hastane.repository.DoktorRepository;
import com.klu.hastane.repository.HastaRepository;
import com.klu.hastane.repository.RandevuRepository;
import com.klu.hastane.security.SifreUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Service
public class KullaniciYonetimService {

    private final HastaRepository hastaRepository;
    private final DoktorRepository doktorRepository;
    private final BransRepository bransRepository;
    private final DoktorCalismaTakvimiRepository takvimRepository;
    private final RandevuRepository randevuRepository;
    private final KullaniciFactory kullaniciFactory;
    private final AuthService authService;
    private final DtoMapper dtoMapper;

    public KullaniciYonetimService(HastaRepository hastaRepository,
                                   DoktorRepository doktorRepository,
                                   BransRepository bransRepository,
                                   DoktorCalismaTakvimiRepository takvimRepository,
                                   RandevuRepository randevuRepository,
                                   KullaniciFactory kullaniciFactory,
                                   AuthService authService,
                                   DtoMapper dtoMapper) {
        this.hastaRepository = hastaRepository;
        this.doktorRepository = doktorRepository;
        this.bransRepository = bransRepository;
        this.takvimRepository = takvimRepository;
        this.randevuRepository = randevuRepository;
        this.kullaniciFactory = kullaniciFactory;
        this.authService = authService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> hastalariAra(String arama) {
        return hastaRepository.araHastalar(arama).stream()
                .map(dtoMapper::kullaniciToMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> hastaOlustur(HastaKayitIstegi istek) {
        authService.benzersizlikDogrula(istek.getKullaniciAdi(), istek.getEmail(), istek.getTcKimlikNo(), null);
        KullaniciOlusturmaIstegi factoryIstek = new KullaniciOlusturmaIstegi();
        factoryIstek.setRol(Rol.HASTA);
        factoryIstek.setKullaniciAdi(istek.getKullaniciAdi());
        factoryIstek.setSifreHash(SifreUtil.sha256Hex(istek.getSifre()));
        factoryIstek.setAd(istek.getAd());
        factoryIstek.setSoyad(istek.getSoyad());
        factoryIstek.setEmail(istek.getEmail());
        factoryIstek.setTelefon(istek.getTelefon());
        factoryIstek.setTcKimlikNo(istek.getTcKimlikNo());
        factoryIstek.setDogumTarihi(istek.getDogumTarihi());
        factoryIstek.setCinsiyet(istek.getCinsiyet());
        factoryIstek.setKanGrubu(istek.getKanGrubu());
        factoryIstek.setAdres(istek.getAdres());

        Hasta kaydedilen = hastaRepository.save((Hasta) kullaniciFactory.kullaniciOlustur(factoryIstek));
        return dtoMapper.kullaniciToMap(kaydedilen);
    }

    @Transactional
    public Map<String, Object> hastaGuncelle(Long id, Map<String, Object> govde) {
        Hasta h = hastaRepository.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Hasta bulunamadı."));
        if (govde.get("ad") != null) h.setAd(govde.get("ad").toString().trim());
        if (govde.get("soyad") != null) h.setSoyad(govde.get("soyad").toString().trim());
        h.iletisimBilgileriniGuncelle(
                govde.get("email") != null ? govde.get("email").toString() : null,
                govde.get("telefon") != null ? govde.get("telefon").toString() : null
        );
        if (govde.get("cinsiyet") != null) h.setCinsiyet(govde.get("cinsiyet").toString());
        if (govde.get("kanGrubu") != null) h.setKanGrubu(govde.get("kanGrubu").toString());
        if (govde.get("adres") != null) h.setAdres(govde.get("adres").toString());
        if (govde.get("aktif") != null) h.setAktif(Boolean.parseBoolean(govde.get("aktif").toString()));

        return dtoMapper.kullaniciToMap(hastaRepository.save(h));
    }

    @Transactional
    public void hastaSil(Long id) {
        Hasta h = hastaRepository.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Hasta bulunamadı."));
        if (!randevuRepository.findByHastaIdOrderByRandevuTarihiDescBaslangicSaatiDesc(id).isEmpty()) {
            throw new IsKuraliException("Randevu geçmişi bulunan hasta kaydı silinemez; bunun yerine pasif duruma getirebilirsiniz.");
        }
        hastaRepository.delete(h);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> doktorlariAra(String arama, Long bransId, boolean sadeceAktif) {
        return doktorRepository.araDoktorlar(arama, bransId).stream()
                .filter(d -> !sadeceAktif || d.isAktif())
                .map(dtoMapper::kullaniciToMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> doktorOlustur(DoktorKayitIstegi istek) {
        String hamSifre = (istek.getSifre() == null || istek.getSifre().isBlank()) ? "123456" : istek.getSifre();
        authService.benzersizlikDogrula(istek.getKullaniciAdi(), istek.getEmail(), istek.getTcKimlikNo(), null);
        Brans brans = bransRepository.findById(istek.getBransId())
                .orElseThrow(() -> new KayitBulunamadiException("Seçilen branş bulunamadı."));

        KullaniciOlusturmaIstegi factoryIstek = new KullaniciOlusturmaIstegi();
        factoryIstek.setRol(Rol.DOKTOR);
        factoryIstek.setKullaniciAdi(istek.getKullaniciAdi());
        factoryIstek.setSifreHash(SifreUtil.sha256Hex(hamSifre));
        factoryIstek.setAd(istek.getAd());
        factoryIstek.setSoyad(istek.getSoyad());
        factoryIstek.setEmail(istek.getEmail());
        factoryIstek.setTelefon(istek.getTelefon());
        factoryIstek.setTcKimlikNo(istek.getTcKimlikNo());
        factoryIstek.setUnvan(istek.getUnvan());
        factoryIstek.setBrans(brans);
        factoryIstek.setPoliklinikOdasi(istek.getPoliklinikOdasi());
        factoryIstek.setMuayeneSuresiDk(istek.getMuayeneSuresiDk());

        Doktor doktor = doktorRepository.save((Doktor) kullaniciFactory.kullaniciOlustur(factoryIstek));

        // Yeni doktor için varsayılan hafta içi çalışma takvimi tanımlanır
        List<CalismaGunu> haftaIci = List.of(
                CalismaGunu.PAZARTESI, CalismaGunu.SALI, CalismaGunu.CARSAMBA,
                CalismaGunu.PERSEMBE, CalismaGunu.CUMA
        );
        for (CalismaGunu gun : haftaIci) {
            DoktorCalismaTakvimi takvim = new DoktorCalismaTakvimi();
            takvim.setDoktor(doktor);
            takvim.setGun(gun);
            takvim.setBaslangicSaati(LocalTime.of(9, 0));
            takvim.setBitisSaati(LocalTime.of(17, 0));
            takvim.setOgleBaslangic(LocalTime.of(12, 0));
            takvim.setOgleBitis(LocalTime.of(13, 0));
            takvim.setAktif(true);
            takvimRepository.save(takvim);
        }

        return dtoMapper.kullaniciToMap(doktor);
    }

    @Transactional
    public Map<String, Object> doktorGuncelle(Long id, DoktorKayitIstegi istek) {
        Doktor d = doktorRepository.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Doktor bulunamadı."));
        Brans brans = bransRepository.findById(istek.getBransId())
                .orElseThrow(() -> new KayitBulunamadiException("Branş bulunamadı."));

        d.setAd(istek.getAd().trim());
        d.setSoyad(istek.getSoyad().trim());
        d.iletisimBilgileriniGuncelle(istek.getEmail(), istek.getTelefon());
        if (istek.getUnvan() != null && !istek.getUnvan().isBlank()) {
            d.setUnvan(istek.getUnvan().trim());
        }
        d.setBrans(brans);
        if (istek.getPoliklinikOdasi() != null && !istek.getPoliklinikOdasi().isBlank()) {
            d.setPoliklinikOdasi(istek.getPoliklinikOdasi().trim());
        }
        if (istek.getMuayeneSuresiDk() != null) {
            SistemKuralYoneticisi.getInstance().muayeneSuresiDogrula(istek.getMuayeneSuresiDk());
            d.setMuayeneSuresiDk(istek.getMuayeneSuresiDk());
        }
        if (istek.getAktif() != null) {
            d.setAktif(istek.getAktif());
        }

        return dtoMapper.kullaniciToMap(doktorRepository.save(d));
    }

    @Transactional
    public void doktorSil(Long id) {
        Doktor d = doktorRepository.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Doktor bulunamadı."));
        if (!randevuRepository.filtreliListele(id, null, null, null).isEmpty()) {
            throw new IsKuraliException("Randevu kaydı bulunan doktor silinemez; doktoru pasif duruma alabilirsiniz.");
        }
        doktorRepository.delete(d);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> tumBranslar() {
        return bransRepository.findAll().stream()
                .map(dtoMapper::bransToMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> bransOlustur(BransIstegi istek) {
        if (bransRepository.existsByAdIgnoreCase(istek.getAd().trim())) {
            throw new IsKuraliException("Bu isimde bir branş zaten mevcut.");
        }
        int sure = istek.getVarsayilanRandevuSuresiDk() != null ? istek.getVarsayilanRandevuSuresiDk() : 30;
        SistemKuralYoneticisi.getInstance().muayeneSuresiDogrula(sure);

        Brans brans = new Brans();
        brans.setAd(istek.getAd().trim());
        brans.setPoliklinikAdi(istek.getPoliklinikAdi().trim());
        brans.setVarsayilanRandevuSuresiDk(sure);
        brans.setAciklama(istek.getAciklama());
        return dtoMapper.bransToMap(bransRepository.save(brans));
    }

    @Transactional
    public Map<String, Object> bransGuncelle(Long id, BransIstegi istek) {
        Brans brans = bransRepository.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Branş bulunamadı."));
        int sure = istek.getVarsayilanRandevuSuresiDk() != null ? istek.getVarsayilanRandevuSuresiDk() : 30;
        SistemKuralYoneticisi.getInstance().muayeneSuresiDogrula(sure);

        brans.setAd(istek.getAd().trim());
        brans.setPoliklinikAdi(istek.getPoliklinikAdi().trim());
        brans.setVarsayilanRandevuSuresiDk(sure);
        brans.setAciklama(istek.getAciklama());
        return dtoMapper.bransToMap(bransRepository.save(brans));
    }
}
