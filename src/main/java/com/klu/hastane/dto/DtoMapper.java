package com.klu.hastane.dto;

import com.klu.hastane.domain.entity.BildirimLogu;
import com.klu.hastane.domain.entity.Brans;
import com.klu.hastane.domain.entity.Doktor;
import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.entity.Hasta;
import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.entity.Personel;
import com.klu.hastane.domain.entity.Randevu;
import com.klu.hastane.pattern.state.RandevuDurumuStateRegistry;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DtoMapper {

    private final RandevuDurumuStateRegistry stateRegistry;

    public DtoMapper(RandevuDurumuStateRegistry stateRegistry) {
        this.stateRegistry = stateRegistry;
    }

    public Map<String, Object> kullaniciToMap(Kullanici k) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", k.getId());
        m.put("kullaniciAdi", k.getKullaniciAdi());
        m.put("ad", k.getAd());
        m.put("soyad", k.getSoyad());
        m.put("tamAd", k.getTamAd());
        m.put("email", k.getEmail());
        m.put("telefon", k.getTelefon());
        m.put("tcKimlikNo", k.getTcKimlikNo());
        m.put("rol", k.getRol().name());
        m.put("rolAdi", k.getRol().getGorunenAd());
        m.put("panelBasligi", k.getPanelBasligi());
        m.put("yetkiler", k.getYetkiListesi());
        m.put("ozelNumara", k.getOzelNumara());
        m.put("aktif", k.isAktif());

        if (k instanceof Hasta h) {
            m.put("hastaNo", h.getHastaNo());
            m.put("dogumTarihi", h.getDogumTarihi());
            m.put("cinsiyet", h.getCinsiyet());
            m.put("kanGrubu", h.getKanGrubu());
            m.put("adres", h.getAdres());
        } else if (k instanceof Doktor d) {
            m.put("sicilNo", d.getSicilNo());
            m.put("unvan", d.getUnvan());
            m.put("unvanliTamAd", d.getUnvanliTamAd());
            m.put("bransId", d.getBrans().getId());
            m.put("bransAdi", d.getBrans().getAd());
            m.put("poliklinikAdi", d.getBrans().getPoliklinikAdi());
            m.put("poliklinikOdasi", d.getPoliklinikOdasi());
            m.put("muayeneSuresiDk", d.getMuayeneSuresiDk());
        } else if (k instanceof Personel p) {
            m.put("personelNo", p.getPersonelNo());
            m.put("departman", p.getDepartman());
            m.put("gorevUnvani", p.getGorevUnvani());
        }
        return m;
    }

    public Map<String, Object> bransToMap(Brans b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", b.getId());
        m.put("ad", b.getAd());
        m.put("poliklinikAdi", b.getPoliklinikAdi());
        m.put("varsayilanRandevuSuresiDk", b.getVarsayilanRandevuSuresiDk());
        m.put("aciklama", b.getAciklama());
        return m;
    }

    public Map<String, Object> takvimToMap(DoktorCalismaTakvimi t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("doktorId", t.getDoktor().getId());
        m.put("gun", t.getGun().name());
        m.put("gunAdi", t.getGun().getTurkceAd());
        m.put("gunSira", t.getGun().getSira());
        m.put("baslangicSaati", t.getBaslangicSaati().toString().substring(0, 5));
        m.put("bitisSaati", t.getBitisSaati().toString().substring(0, 5));
        m.put("ogleBaslangic", t.getOgleBaslangic() != null ? t.getOgleBaslangic().toString().substring(0, 5) : null);
        m.put("ogleBitis", t.getOgleBitis() != null ? t.getOgleBitis().toString().substring(0, 5) : null);
        m.put("aktif", t.isAktif());
        return m;
    }

    public Map<String, Object> randevuToMap(Randevu r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("randevuKodu", r.getRandevuKodu());
        m.put("hastaId", r.getHasta().getId());
        m.put("hastaAdi", r.getHasta().getTamAd());
        m.put("hastaNo", r.getHasta().getHastaNo());
        m.put("hastaTelefon", r.getHasta().getTelefon());
        m.put("hastaKanGrubu", r.getHasta().getKanGrubu());
        m.put("doktorId", r.getDoktor().getId());
        m.put("doktorAdi", r.getDoktor().getUnvanliTamAd());
        m.put("doktorSicilNo", r.getDoktor().getSicilNo());
        m.put("poliklinikOdasi", r.getDoktor().getPoliklinikOdasi());
        m.put("bransId", r.getBrans().getId());
        m.put("bransAdi", r.getBrans().getAd());
        m.put("randevuTarihi", r.getRandevuTarihi().toString());
        m.put("baslangicSaati", r.getBaslangicSaati().toString().substring(0, 5));
        m.put("bitisSaati", r.getBitisSaati().toString().substring(0, 5));
        m.put("durum", r.getDurum().name());
        m.put("durumEtiketi", r.getDurum().getEtiket());
        m.put("izinliHedefDurumlar", stateRegistry.getState(r.getDurum()).izinliHedefDurumlar().stream()
                .map(Enum::name)
                .toList());
        m.put("sikayet", r.getSikayet());
        m.put("muayeneNotu", r.getMuayeneNotu());
        m.put("iptalNedeni", r.getIptalNedeni());
        m.put("olusturulmaTarihi", r.getOlusturulmaTarihi() != null ? r.getOlusturulmaTarihi().toString() : null);
        return m;
    }

    public Map<String, Object> bildirimToMap(BildirimLogu b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", b.getId());
        m.put("kanal", b.getKanal().name());
        m.put("olayTipi", b.getOlayTipi().name());
        m.put("mesaj", b.getMesaj());
        m.put("okundu", b.isOkundu());
        m.put("tarih", b.getOlusturulmaTarihi() != null ? b.getOlusturulmaTarihi().toString() : null);
        return m;
    }
}
