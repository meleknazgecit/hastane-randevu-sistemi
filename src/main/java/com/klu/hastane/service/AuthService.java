package com.klu.hastane.service;

import com.klu.hastane.domain.entity.Hasta;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.dto.DtoMapper;
import com.klu.hastane.dto.GirisIstegi;
import com.klu.hastane.dto.HastaKayitIstegi;
import com.klu.hastane.dto.ProfilGuncelleIstegi;
import com.klu.hastane.exception.IsKuraliException;
import com.klu.hastane.exception.YetkisizIslemException;
import com.klu.hastane.pattern.factory.KullaniciFactory;
import com.klu.hastane.pattern.factory.KullaniciOlusturmaIstegi;
import com.klu.hastane.repository.HastaRepository;
import com.klu.hastane.repository.KullaniciRepository;
import com.klu.hastane.security.SifreUtil;
import com.klu.hastane.security.TokenYoneticisi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final HastaRepository hastaRepository;
    private final KullaniciFactory kullaniciFactory;
    private final TokenYoneticisi tokenYoneticisi;
    private final DtoMapper dtoMapper;

    public AuthService(KullaniciRepository kullaniciRepository,
                       HastaRepository hastaRepository,
                       KullaniciFactory kullaniciFactory,
                       TokenYoneticisi tokenYoneticisi,
                       DtoMapper dtoMapper) {
        this.kullaniciRepository = kullaniciRepository;
        this.hastaRepository = hastaRepository;
        this.kullaniciFactory = kullaniciFactory;
        this.tokenYoneticisi = tokenYoneticisi;
        this.dtoMapper = dtoMapper;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> girisYap(GirisIstegi istek) {
        String kimlik = istek.getGirisKimligi().trim();
        Kullanici kullanici = kullaniciRepository.findByKullaniciAdiOrEmail(kimlik)
                .or(() -> hastaRepository.findByHastaNoIgnoreCase(kimlik).map(h -> (Kullanici) h))
                .orElseThrow(() -> new YetkisizIslemException("Kullanıcı adı/e-posta veya şifre hatalı."));

        if (!SifreUtil.dogrula(istek.getSifre(), kullanici.getSifreHash())) {
            throw new YetkisizIslemException("Kullanıcı adı/e-posta veya şifre hatalı.");
        }
        if (!kullanici.isAktif()) {
            throw new YetkisizIslemException("Hesabınız pasif durumdadır.");
        }

        String token = tokenYoneticisi.tokenUret(kullanici);
        Map<String, Object> sonuc = new LinkedHashMap<>();
        sonuc.put("token", token);
        sonuc.put("kullanici", dtoMapper.kullaniciToMap(kullanici));
        return sonuc;
    }

    @Transactional
    public Map<String, Object> hastaKayitOl(HastaKayitIstegi istek) {
        benzersizlikDogrula(istek.getKullaniciAdi(), istek.getEmail(), istek.getTcKimlikNo(), null);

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

        Hasta kaydedilen = (Hasta) kullaniciRepository.save(kullaniciFactory.kullaniciOlustur(factoryIstek));
        String token = tokenYoneticisi.tokenUret(kaydedilen);

        Map<String, Object> sonuc = new LinkedHashMap<>();
        sonuc.put("token", token);
        sonuc.put("kullanici", dtoMapper.kullaniciToMap(kaydedilen));
        return sonuc;
    }

    @Transactional
    public Map<String, Object> profilGuncelle(Kullanici aktifKullanici, ProfilGuncelleIstegi istek) {
        Kullanici kullanici = kullaniciRepository.findById(aktifKullanici.getId())
                .orElseThrow(() -> new IsKuraliException("Kullanıcı bulunamadı."));

        if (!kullanici.getEmail().equalsIgnoreCase(istek.getEmail().trim())
                && kullaniciRepository.existsByEmailIgnoreCase(istek.getEmail().trim())) {
            throw new IsKuraliException("Bu e-posta adresi başka bir kullanıcı tarafından kullanılıyor.");
        }

        kullanici.setAd(istek.getAd().trim());
        kullanici.setSoyad(istek.getSoyad().trim());
        kullanici.iletisimBilgileriniGuncelle(istek.getEmail(), istek.getTelefon());

        if (istek.getYeniSifre() != null && !istek.getYeniSifre().isBlank()) {
            if (istek.getYeniSifre().length() < 4) {
                throw new IsKuraliException("Yeni şifre en az 4 karakter olmalıdır.");
            }
            kullanici.setSifreHash(SifreUtil.sha256Hex(istek.getYeniSifre()));
        }

        if (kullanici instanceof Hasta hasta) {
            hasta.setDogumTarihi(istek.getDogumTarihi());
            hasta.setCinsiyet(istek.getCinsiyet());
            hasta.setKanGrubu(istek.getKanGrubu());
            hasta.setAdres(istek.getAdres());
        }

        Kullanici guncel = kullaniciRepository.save(kullanici);
        return dtoMapper.kullaniciToMap(guncel);
    }

    public void benzersizlikDogrula(String kullaniciAdi, String email, String tcKimlikNo, Long haricId) {
        if (haricId == null) {
            if (kullaniciRepository.existsByKullaniciAdiIgnoreCase(kullaniciAdi.trim())) {
                throw new IsKuraliException("Bu kullanıcı adı zaten kayıtlı.");
            }
            if (kullaniciRepository.existsByEmailIgnoreCase(email.trim())) {
                throw new IsKuraliException("Bu e-posta adresi zaten kayıtlı.");
            }
            if (kullaniciRepository.existsByTcKimlikNo(tcKimlikNo.trim())) {
                throw new IsKuraliException("Bu T.C. Kimlik Numarası zaten kayıtlı.");
            }
        }
    }
}
