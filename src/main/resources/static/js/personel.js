const personelKullanici = API.rolKontrol("PERSONEL");
const GUNLER = [
    { kod: "PAZARTESI", ad: "Pazartesi" },
    { kod: "SALI", ad: "Salı" },
    { kod: "CARSAMBA", ad: "Çarşamba" },
    { kod: "PERSEMBE", ad: "Perşembe" },
    { kod: "CUMA", ad: "Cuma" },
    { kod: "CUMARTESI", ad: "Cumartesi" },
    { kod: "PAZAR", ad: "Pazar" }
];

if (personelKullanici) {
    document.getElementById("kullaniciEtiket").textContent = `${personelKullanici.tamAd} (${personelKullanici.personelNo})`;
    document.getElementById("personelUstBilgi").textContent = `${personelKullanici.departman} - ${personelKullanici.gorevUnvani}`;
    document.getElementById("yTarih").value = new Date().toISOString().split("T")[0];
    API.sekmeAyarla("#personelTabs");
    baslangicYukle();
}

async function baslangicYukle() {
    try {
        await Promise.all([
            yogunlukYukle(),
            kurallariYukle(),
            branslariYukle(),
            hastalariYukle(),
            doktorlariYukle(),
            randevulariListele(),
            loglariYukle()
        ]);
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
}

async function yogunlukYukle() {
    const tarih = document.getElementById("yTarih").value;
    const liste = await API.istek(`/api/personel/yogunluk?tarih=${tarih}`);
    document.getElementById("yogunlukBody").innerHTML = liste.map(s => `
        <tr>
            <td><strong>${API.escapeHtml(s.doktorAdi)}</strong></td>
            <td>${API.escapeHtml(s.bransAdi)}</td>
            <td>${API.escapeHtml(s.poliklinikOdasi)}</td>
            <td>${API.escapeHtml(s.calismaSaatleri)}</td>
            <td>${s.planlanan}</td>
            <td>${s.tamamlanan}</td>
            <td>${s.gelmedi}</td>
            <td>${s.iptal}</td>
            <td>${s.kalanMusaitSlot}</td>
            <td><strong>%${s.dolulukYuzdesi}</strong></td>
        </tr>`).join("");
}

async function kurallariYukle() {
    const k = await API.istek("/api/personel/kurallar");
    document.getElementById("kSlot").value = k.varsayilanSlotDakika;
    document.getElementById("kIleriGun").value = k.maksimumIleriRandevuGunu;
    document.getElementById("kMaksGunluk").value = k.hastaGunlukMaksAktifRandevu;
    document.getElementById("kTekBrans").value = String(k.ayniBransGunlukTekRandevu);
    document.getElementById("singletonHash").textContent = `Singleton Instance ID: ${k.singletonHashCode}`;
}

document.getElementById("kuralForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    API.mesajTemizle("personelMesaj");
    try {
        await API.istek("/api/personel/kurallar", {
            method: "PUT",
            body: JSON.stringify({
                varsayilanSlotDakika: Number(document.getElementById("kSlot").value),
                maksimumIleriRandevuGunu: Number(document.getElementById("kIleriGun").value),
                hastaGunlukMaksAktifRandevu: Number(document.getElementById("kMaksGunluk").value),
                ayniBransGunlukTekRandevu: document.getElementById("kTekBrans").value === "true"
            })
        });
        API.mesajGoster("personelMesaj", "Sistem randevu kuralları (Singleton) güncellendi.", "success");
        await kurallariYukle();
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
});

async function branslariYukle() {
    const branslar = await API.istek("/api/branslar");
    const opts = branslar.map(b => `<option value="${b.id}">${API.escapeHtml(b.ad)}</option>`).join("");
    document.getElementById("ydBrans").innerHTML = opts;
    document.getElementById("dokBransFiltre").innerHTML = `<option value="">Tüm Branşlar</option>` + opts;

    document.getElementById("bransListeBody").innerHTML = branslar.map(b => `
        <tr>
            <td>${b.id}</td>
            <td><strong>${API.escapeHtml(b.ad)}</strong></td>
            <td>${API.escapeHtml(b.poliklinikAdi)}</td>
            <td>${b.varsayilanRandevuSuresiDk} dk</td>
            <td>${API.escapeHtml(b.aciklama || "-")}</td>
        </tr>`).join("");
}

document.getElementById("yeniBransForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    API.mesajTemizle("personelMesaj");
    try {
        await API.istek("/api/personel/branslar", {
            method: "POST",
            body: JSON.stringify({
                ad: document.getElementById("bAd").value,
                poliklinikAdi: document.getElementById("bPoliklinik").value,
                varsayilanRandevuSuresiDk: Number(document.getElementById("bSure").value),
                aciklama: document.getElementById("bAciklama").value || null
            })
        });
        e.target.reset();
        API.mesajGoster("personelMesaj", "Yeni branş tanımlandı.", "success");
        await branslariYukle();
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
});

async function hastalariYukle() {
    const arama = document.getElementById("hArama").value;
    const hastalar = await API.istek(`/api/personel/hastalar?arama=${encodeURIComponent(arama)}`);
    document.getElementById("fHasta").innerHTML = `<option value="">Tüm Hastalar</option>` +
        hastalar.map(h => `<option value="${h.id}">${API.escapeHtml(h.tamAd)} (${API.escapeHtml(h.hastaNo)})</option>`).join("");

    document.getElementById("hastaListeBody").innerHTML = hastalar.map(h => `
        <tr>
            <td>${API.escapeHtml(h.hastaNo)}</td>
            <td><strong>${API.escapeHtml(h.tamAd)}</strong></td>
            <td>${API.escapeHtml(h.tcKimlikNo)}</td>
            <td>${API.escapeHtml(h.telefon)}</td>
            <td>${API.escapeHtml(h.email)}</td>
            <td>${h.aktif ? "Aktif" : "Pasif"}</td>
            <td>
                <button class="btn btn-outline btn-sm" onclick="hastaDurumDegistir(${h.id}, ${!h.aktif})">${h.aktif ? "Pasife Al" : "Aktif Et"}</button>
                <button class="btn btn-danger btn-sm" onclick="hastaSil(${h.id})">Sil</button>
            </td>
        </tr>`).join("");
}

document.getElementById("yeniHastaForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    API.mesajTemizle("personelMesaj");
    try {
        await API.istek("/api/personel/hastalar", {
            method: "POST",
            body: JSON.stringify({
                kullaniciAdi: document.getElementById("yhKullaniciAdi").value,
                sifre: document.getElementById("yhSifre").value,
                tcKimlikNo: document.getElementById("yhTc").value,
                ad: document.getElementById("yhAd").value,
                soyad: document.getElementById("yhSoyad").value,
                email: document.getElementById("yhEmail").value,
                telefon: document.getElementById("yhTelefon").value,
                kanGrubu: document.getElementById("yhKan").value || null,
                adres: document.getElementById("yhAdres").value || null
            })
        });
        e.target.reset();
        API.mesajGoster("personelMesaj", "Yeni hasta kaydı oluşturuldu.", "success");
        await hastalariYukle();
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
});

async function hastaDurumDegistir(id, aktif) {
    await API.istek(`/api/personel/hastalar/${id}`, {
        method: "PUT",
        body: JSON.stringify({ aktif })
    });
    await hastalariYukle();
}

async function hastaSil(id) {
    if (!confirm("Hasta kaydını silmek istiyor musunuz?")) return;
    try {
        await API.istek(`/api/personel/hastalar/${id}`, { method: "DELETE" });
        API.mesajGoster("personelMesaj", "Hasta kaydı silindi.", "success");
        await hastalariYukle();
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
}

async function doktorlariYukle() {
    const arama = document.getElementById("dokArama").value;
    const bransId = document.getElementById("dokBransFiltre").value;
    const doktorlar = await API.istek(`/api/personel/doktorlar?arama=${encodeURIComponent(arama)}&bransId=${bransId || ""}`);

    document.getElementById("fDoktor").innerHTML = `<option value="">Tüm Doktorlar</option>` +
        doktorlar.map(d => `<option value="${d.id}">${API.escapeHtml(d.unvanliTamAd)} - ${API.escapeHtml(d.bransAdi)}</option>`).join("");

    document.getElementById("doktorListeBody").innerHTML = doktorlar.map(d => `
        <tr>
            <td>${API.escapeHtml(d.sicilNo)}</td>
            <td><strong>${API.escapeHtml(d.unvanliTamAd)}</strong></td>
            <td>${API.escapeHtml(d.bransAdi)}</td>
            <td>${API.escapeHtml(d.poliklinikOdasi)}</td>
            <td>${d.muayeneSuresiDk} dk</td>
            <td>${d.aktif ? "Aktif" : "Pasif"}</td>
            <td>
                <button class="btn btn-outline btn-sm" onclick="takvimModalAc(${d.id}, '${API.escapeHtml(d.unvanliTamAd)}')">Takvim</button>
                <button class="btn btn-danger btn-sm" onclick="doktorSil(${d.id})">Sil</button>
            </td>
        </tr>`).join("");
}

document.getElementById("yeniDoktorForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    API.mesajTemizle("personelMesaj");
    try {
        await API.istek("/api/personel/doktorlar", {
            method: "POST",
            body: JSON.stringify({
                kullaniciAdi: document.getElementById("ydKullaniciAdi").value,
                sifre: document.getElementById("ydSifre").value,
                tcKimlikNo: document.getElementById("ydTc").value,
                unvan: document.getElementById("ydUnvan").value,
                ad: document.getElementById("ydAd").value,
                soyad: document.getElementById("ydSoyad").value,
                email: document.getElementById("ydEmail").value,
                telefon: document.getElementById("ydTelefon").value,
                bransId: Number(document.getElementById("ydBrans").value),
                poliklinikOdasi: document.getElementById("ydOda").value || null,
                muayeneSuresiDk: Number(document.getElementById("ydSure").value)
            })
        });
        e.target.reset();
        API.mesajGoster("personelMesaj", "Yeni doktor kaydı ve varsayılan çalışma takvimi oluşturuldu.", "success");
        await Promise.all([doktorlariYukle(), yogunlukYukle()]);
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
});

async function doktorSil(id) {
    if (!confirm("Doktor kaydını silmek istiyor musunuz?")) return;
    try {
        await API.istek(`/api/personel/doktorlar/${id}`, { method: "DELETE" });
        API.mesajGoster("personelMesaj", "Doktor kaydı silindi.", "success");
        await Promise.all([doktorlariYukle(), yogunlukYukle()]);
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
}

async function takvimModalAc(doktorId, doktorAdi) {
    document.getElementById("tmDoktorId").value = doktorId;
    document.getElementById("takvimModalBaslik").textContent = `${doktorAdi} - Çalışma Takvimi`;
    const mevcut = await API.istek(`/api/personel/doktorlar/${doktorId}/takvim`);
    const harita = {};
    mevcut.forEach(t => { harita[t.gun] = t; });
    document.getElementById("tmBody").innerHTML = GUNLER.map(g => {
        const k = harita[g.kod] || { baslangicSaati: "09:00", bitisSaati: "17:00", ogleBaslangic: "12:00", ogleBitis: "13:00", aktif: false };
        return `
            <tr data-gun="${g.kod}">
                <td><strong>${g.ad}</strong></td>
                <td><input type="checkbox" class="tm-aktif" ${k.aktif ? "checked" : ""}></td>
                <td><input type="time" class="tm-bas" value="${k.baslangicSaati}"></td>
                <td><input type="time" class="tm-bit" value="${k.bitisSaati}"></td>
                <td><input type="time" class="tm-obas" value="${k.ogleBaslangic || ""}"></td>
                <td><input type="time" class="tm-obit" value="${k.ogleBitis || ""}"></td>
            </tr>`;
    }).join("");
    document.getElementById("takvimModal").classList.add("open");
}

function takvimModalKapat() {
    document.getElementById("takvimModal").classList.remove("open");
}

async function doktorTakvimiKaydet() {
    const doktorId = document.getElementById("tmDoktorId").value;
    const satirlar = document.querySelectorAll("#tmBody tr");
    const payload = Array.from(satirlar).map(tr => ({
        gun: tr.dataset.gun,
        aktif: tr.querySelector(".tm-aktif").checked,
        baslangicSaati: tr.querySelector(".tm-bas").value,
        bitisSaati: tr.querySelector(".tm-bit").value,
        ogleBaslangic: tr.querySelector(".tm-obas").value || null,
        ogleBitis: tr.querySelector(".tm-obit").value || null
    }));
    try {
        await API.istek(`/api/personel/doktorlar/${doktorId}/takvim`, {
            method: "PUT",
            body: JSON.stringify(payload)
        });
        takvimModalKapat();
        API.mesajGoster("personelMesaj", "Doktor çalışma takvimi güncellendi.", "success");
        await yogunlukYukle();
    } catch (err) {
        alert(err.message);
    }
}

async function randevulariListele() {
    const params = new URLSearchParams();
    const doktorId = document.getElementById("fDoktor").value;
    const hastaId = document.getElementById("fHasta").value;
    const bas = document.getElementById("fBaslangic").value;
    const bit = document.getElementById("fBitis").value;
    if (doktorId) params.set("doktorId", doktorId);
    if (hastaId) params.set("hastaId", hastaId);
    if (bas) params.set("baslangic", bas);
    if (bit) params.set("bitis", bit);

    const liste = await API.istek(`/api/personel/randevular?${params.toString()}`);
    document.getElementById("personelRandevuBody").innerHTML = liste.length === 0
        ? `<tr><td colspan="8" class="muted">Kriterlere uygun randevu bulunamadı.</td></tr>`
        : liste.map(r => `
            <tr>
                <td><strong>${API.escapeHtml(r.randevuKodu)}</strong></td>
                <td>${API.escapeHtml(r.randevuTarihi)}</td>
                <td>${API.escapeHtml(r.baslangicSaati)} - ${API.escapeHtml(r.bitisSaati)}</td>
                <td>${API.escapeHtml(r.hastaAdi)} (${API.escapeHtml(r.hastaNo)})</td>
                <td>${API.escapeHtml(r.doktorAdi)}</td>
                <td>${API.escapeHtml(r.bransAdi)}</td>
                <td><span class="badge badge-${r.durum}">${API.escapeHtml(r.durumEtiketi)}</span></td>
                <td>${(r.durum === "PLANLANDI" || r.durum === "ONAYLANDI")
                    ? `<button class="btn btn-danger btn-sm" onclick="personelRandevuIptal(${r.id})">İptal Et</button>`
                    : `<span class="muted">-</span>`}
                </td>
            </tr>`).join("");
}

function filtreSifirla() {
    document.getElementById("fDoktor").value = "";
    document.getElementById("fHasta").value = "";
    document.getElementById("fBaslangic").value = "";
    document.getElementById("fBitis").value = "";
    randevulariListele();
}

async function personelRandevuIptal(id) {
    const neden = prompt("İptal nedenini belirtiniz:");
    if (neden === null) return;
    try {
        await API.istek(`/api/randevular/${id}/iptal`, {
            method: "POST",
            body: JSON.stringify({ iptalNedeni: neden || "Personel tarafından iptal edildi." })
        });
        API.mesajGoster("personelMesaj", "Randevu iptal edildi ve slot serbest bırakıldı.", "success");
        await Promise.all([randevulariListele(), yogunlukYukle(), loglariYukle()]);
    } catch (err) {
        API.mesajGoster("personelMesaj", err.message, "error");
    }
}

async function loglariYukle() {
    const liste = await API.istek("/api/bildirimler");
    document.getElementById("logBody").innerHTML = liste.map(b => `
        <tr>
            <td>${API.escapeHtml((b.tarih || "").replace("T", " ").substring(0, 16))}</td>
            <td>${API.escapeHtml(b.kanal)}</td>
            <td>${API.escapeHtml(b.olayTipi)}</td>
            <td>${API.escapeHtml(b.mesaj)}</td>
        </tr>`).join("");
}
