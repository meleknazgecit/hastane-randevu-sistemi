const hastaKullanici = API.rolKontrol("HASTA");
let seciliSlot = null;
let tumRandevular = [];

if (hastaKullanici) {
    document.getElementById("kullaniciEtiket").textContent = `${hastaKullanici.tamAd} (${hastaKullanici.hastaNo})`;
    document.getElementById("hastaUstBilgi").textContent = hastaKullanici.panelBasligi;
    document.getElementById("rTarih").value = new Date().toISOString().split("T")[0];
    API.sekmeAyarla("#hastaTabs");
    baslangicVerileriniYukle();
}

async function baslangicVerileriniYukle() {
    try {
        await Promise.all([
            branslariYukle(),
            stratejileriYukle(),
            profilYukle(),
            randevularimiYukle(),
            doktorlariAra(),
            bildirimleriYukle()
        ]);
    } catch (err) {
        API.mesajGoster("hastaMesaj", err.message, "error");
    }
}

async function branslariYukle() {
    const branslar = await API.istek("/api/branslar");
    const rBrans = document.getElementById("rBrans");
    const dBrans = document.getElementById("dBransFiltre");
    rBrans.innerHTML = branslar.map(b => `<option value="${b.id}">${API.escapeHtml(b.ad)}</option>`).join("");
    dBrans.innerHTML = `<option value="">Tüm Branşlar</option>` + rBrans.innerHTML;
    rBrans.addEventListener("change", bransaGoreDoktorYukle);
    await bransaGoreDoktorYukle();
}

async function bransaGoreDoktorYukle() {
    const bransId = document.getElementById("rBrans").value;
    const doktorlar = await API.istek(`/api/doktorlar?bransId=${bransId || ""}`);
    const rDoktor = document.getElementById("rDoktor");
    if (doktorlar.length === 0) {
        rDoktor.innerHTML = `<option value="">Bu branşta aktif doktor yok</option>`;
    } else {
        rDoktor.innerHTML = doktorlar.map(d =>
            `<option value="${d.id}">${API.escapeHtml(d.unvanliTamAd)} (${API.escapeHtml(d.poliklinikOdasi)})</option>`
        ).join("");
    }
    seciliSlot = null;
    document.getElementById("slotListesi").innerHTML = `<span class="muted">Müsait saatleri görmek için butona tıklayın.</span>`;
}

async function stratejileriYukle() {
    const liste = await API.istek("/api/randevular/stratejiler");
    const select = document.getElementById("rStrateji");
    select.innerHTML = liste.map(s => `<option value="${s.kod}">${API.escapeHtml(s.kod)} - ${API.escapeHtml(s.aciklama)}</option>`).join("");
}

async function musaitSlotlariYukle() {
    API.mesajTemizle("hastaMesaj");
    const doktorId = document.getElementById("rDoktor").value;
    const tarih = document.getElementById("rTarih").value;
    const strateji = document.getElementById("rStrateji").value;
    const alan = document.getElementById("slotListesi");
    seciliSlot = null;

    if (!doktorId || !tarih) {
        API.mesajGoster("hastaMesaj", "Lütfen doktor ve tarih seçiniz.", "error");
        return;
    }

    try {
        const slotlar = await API.istek(`/api/randevular/musait-slotlar?doktorId=${doktorId}&tarih=${tarih}&strateji=${strateji}`);
        if (slotlar.length === 0) {
            alan.innerHTML = `<span class="muted">Seçilen tarihte bu doktor için müsait saat bulunmamaktadır.</span>`;
            return;
        }
        alan.innerHTML = slotlar.map((s, idx) =>
            `<button type="button" class="slot-btn" data-idx="${idx}" onclick="slotSec(this, '${s.baslangicSaati}', '${s.bitisSaati}')">${API.escapeHtml(s.etiket)}</button>`
        ).join("");
    } catch (err) {
        API.mesajGoster("hastaMesaj", err.message, "error");
    }
}

function slotSec(btn, baslangic, bitis) {
    document.querySelectorAll("#slotListesi .slot-btn").forEach(b => b.classList.remove("selected"));
    btn.classList.add("selected");
    seciliSlot = { baslangic, bitis };
}

async function randevuOlustur() {
    API.mesajTemizle("hastaMesaj");
    const doktorId = document.getElementById("rDoktor").value;
    const tarih = document.getElementById("rTarih").value;
    const sikayet = document.getElementById("rSikayet").value;

    if (!doktorId || !tarih || !seciliSlot) {
        API.mesajGoster("hastaMesaj", "Lütfen doktor, tarih ve müsait saat seçiniz.", "error");
        return;
    }

    try {
        const kayit = await API.istek("/api/randevular", {
            method: "POST",
            body: JSON.stringify({
                doktorId: Number(doktorId),
                randevuTarihi: tarih,
                baslangicSaati: seciliSlot.baslangic,
                bitisSaati: seciliSlot.bitis,
                sikayet: sikayet || null
            })
        });
        API.mesajGoster("hastaMesaj", `${kayit.randevuKodu} kodlu randevunuz oluşturuldu.`, "success");
        document.getElementById("rSikayet").value = "";
        seciliSlot = null;
        await Promise.all([musaitSlotlariYukle(), randevularimiYukle(), bildirimleriYukle()]);
        olusturmaBasariModalAc(kayit);
    } catch (err) {
        API.mesajGoster("hastaMesaj", err.message, "error");
    }
}

function olusturmaBasariModalAc(r) {
    document.getElementById("modalBaslik").textContent = "Randevunuz Oluşturuldu";
    document.getElementById("modalIcerik").innerHTML = `
        <div class="alert alert-success show" style="margin-bottom:12px;">
            <strong>Randevunuz başarıyla oluşturuldu!</strong>
        </div>
        <p><strong>Randevu Kodu:</strong> ${API.escapeHtml(r.randevuKodu)}</p>
        <p><strong>Branş:</strong> ${API.escapeHtml(r.bransAdi)}</p>
        <p><strong>Doktor:</strong> ${API.escapeHtml(r.doktorAdi)}</p>
        <p><strong>Poliklinik:</strong> ${API.escapeHtml(r.poliklinikOdasi)}</p>
        <p><strong>Tarih / Saat:</strong> ${API.escapeHtml(r.randevuTarihi)} | ${API.escapeHtml(r.baslangicSaati)} - ${API.escapeHtml(r.bitisSaati)}</p>
        <p class="muted" style="margin-top:10px;">Bildirim kaydınız Bildirimler sekmesine eklenmiştir.</p>
    `;
    document.getElementById("detayModal").classList.add("open");
}

async function randevularimiYukle() {
    tumRandevular = await API.istek("/api/randevular/benim");
    const aktif = tumRandevular.filter(r => r.durum === "PLANLANDI" || r.durum === "ONAYLANDI");
    const gecmis = tumRandevular.filter(r => r.durum !== "PLANLANDI" && r.durum !== "ONAYLANDI");

    const aktifBody = document.getElementById("aktifRandevularBody");
    aktifBody.innerHTML = aktif.length === 0
        ? `<tr><td colspan="8" class="muted">Planlanmış veya onaylanmış aktif randevunuz yok.</td></tr>`
        : aktif.map(r => `
            <tr>
                <td><strong>${API.escapeHtml(r.randevuKodu)}</strong></td>
                <td>${API.escapeHtml(r.randevuTarihi)}</td>
                <td>${API.escapeHtml(r.baslangicSaati)} - ${API.escapeHtml(r.bitisSaati)}</td>
                <td>${API.escapeHtml(r.bransAdi)}</td>
                <td>${API.escapeHtml(r.doktorAdi)}</td>
                <td>${API.escapeHtml(r.poliklinikOdasi)}</td>
                <td><span class="badge badge-${r.durum}">${API.escapeHtml(r.durumEtiketi)}</span></td>
                <td>
                    ${r.durum === "PLANLANDI" ? `<button class="btn btn-accent btn-sm" onclick="randevuOnayla(${r.id})">Onayla</button>` : ""}
                    <button class="btn btn-outline btn-sm" onclick="detayAc(${r.id})">Detay</button>
                    <button class="btn btn-warning btn-sm" onclick="saatGuncelleModalAc(${r.id})">Saat Değiştir</button>
                    <button class="btn btn-danger btn-sm" onclick="randevuIptal(${r.id})">İptal</button>
                </td>
            </tr>`).join("");

    const gecmisBody = document.getElementById("gecmisRandevularBody");
    gecmisBody.innerHTML = gecmis.length === 0
        ? `<tr><td colspan="8" class="muted">Geçmiş randevu kaydı bulunmuyor.</td></tr>`
        : gecmis.map(r => `
            <tr>
                <td><strong>${API.escapeHtml(r.randevuKodu)}</strong></td>
                <td>${API.escapeHtml(r.randevuTarihi)}</td>
                <td>${API.escapeHtml(r.baslangicSaati)} - ${API.escapeHtml(r.bitisSaati)}</td>
                <td>${API.escapeHtml(r.bransAdi)}</td>
                <td>${API.escapeHtml(r.doktorAdi)}</td>
                <td><span class="badge badge-${r.durum}">${API.escapeHtml(r.durumEtiketi)}</span></td>
                <td>${API.escapeHtml(r.muayeneNotu || r.iptalNedeni || "-")}</td>
                <td><button class="btn btn-outline btn-sm" onclick="detayAc(${r.id})">Detay</button></td>
            </tr>`).join("");
}

async function randevuOnayla(id) {
    API.mesajTemizle("hastaMesaj");
    try {
        await API.istek(`/api/randevular/${id}/onayla`, {
            method: "POST",
            body: JSON.stringify({})
        });
        API.mesajGoster("hastaMesaj", "Randevunuz onaylandı.", "success");
        await Promise.all([randevularimiYukle(), bildirimleriYukle()]);
    } catch (err) {
        API.mesajGoster("hastaMesaj", err.message, "error");
    }
}

async function randevuIptal(id) {
    const neden = prompt("İptal nedenini yazabilirsiniz (isteğe bağlı):");
    if (neden === null) return;
    try {
        await API.istek(`/api/randevular/${id}/iptal`, {
            method: "POST",
            body: JSON.stringify({ iptalNedeni: neden })
        });
        API.mesajGoster("hastaMesaj", "Randevu iptal edildi ve saat dilimi serbest bırakıldı.", "success");
        await Promise.all([randevularimiYukle(), bildirimleriYukle()]);
    } catch (err) {
        API.mesajGoster("hastaMesaj", err.message, "error");
    }
}

async function detayAc(id) {
    const r = await API.istek(`/api/randevular/${id}`);
    document.getElementById("modalBaslik").textContent = `Randevu Detayı (${r.randevuKodu})`;
    document.getElementById("modalIcerik").innerHTML = `
        <p><strong>Branş:</strong> ${API.escapeHtml(r.bransAdi)}</p>
        <p><strong>Doktor:</strong> ${API.escapeHtml(r.doktorAdi)} (${API.escapeHtml(r.poliklinikOdasi)})</p>
        <p><strong>Tarih / Saat:</strong> ${API.escapeHtml(r.randevuTarihi)} | ${API.escapeHtml(r.baslangicSaati)} - ${API.escapeHtml(r.bitisSaati)}</p>
        <p><strong>Durum:</strong> <span class="badge badge-${r.durum}">${API.escapeHtml(r.durumEtiketi)}</span></p>
        <p><strong>Şikayet:</strong> ${API.escapeHtml(r.sikayet || "-")}</p>
        <p><strong>Muayene Notu:</strong> ${API.escapeHtml(r.muayeneNotu || "-")}</p>
        <p><strong>İptal Nedeni:</strong> ${API.escapeHtml(r.iptalNedeni || "-")}</p>
    `;
    document.getElementById("detayModal").classList.add("open");
}

function saatGuncelleModalAc(id) {
    const r = tumRandevular.find(x => x.id === id);
    if (!r) return;
    document.getElementById("modalBaslik").textContent = `Saat Güncelle (${r.randevuKodu})`;
    document.getElementById("modalIcerik").innerHTML = `
        <p class="muted" style="margin-bottom:10px;">${API.escapeHtml(r.doktorAdi)} - ${API.escapeHtml(r.bransAdi)}</p>
        <div class="form-group">
            <label for="yeniTarihInput">Yeni Tarih</label>
            <input id="yeniTarihInput" type="date" value="${r.randevuTarihi}">
        </div>
        <button type="button" class="btn btn-outline btn-sm" onclick="yeniSlotlariGetir(${r.doktorId})">Müsait Saatleri Göster</button>
        <div id="modalSlotlar" class="slot-grid" style="margin:12px 0;"></div>
        <input type="hidden" id="seciliYeniBaslangic">
        <input type="hidden" id="seciliYeniBitis">
        <button type="button" class="btn btn-accent" onclick="saatDegistirKaydet(${r.id})">Yeni Saati Kaydet</button>
    `;
    document.getElementById("detayModal").classList.add("open");
    yeniSlotlariGetir(r.doktorId);
}

async function yeniSlotlariGetir(doktorId) {
    const tarih = document.getElementById("yeniTarihInput").value;
    const alan = document.getElementById("modalSlotlar");
    const slotlar = await API.istek(`/api/randevular/musait-slotlar?doktorId=${doktorId}&tarih=${tarih}&strateji=STANDART`);
    if (slotlar.length === 0) {
        alan.innerHTML = `<span class="muted">Bu tarihte uygun slot bulunmuyor.</span>`;
        return;
    }
    alan.innerHTML = slotlar.map(s =>
        `<button type="button" class="slot-btn" onclick="modalSlotSec(this, '${s.baslangicSaati}', '${s.bitisSaati}')">${API.escapeHtml(s.etiket)}</button>`
    ).join("");
}

function modalSlotSec(btn, bas, bit) {
    document.querySelectorAll("#modalSlotlar .slot-btn").forEach(b => b.classList.remove("selected"));
    btn.classList.add("selected");
    document.getElementById("seciliYeniBaslangic").value = bas;
    document.getElementById("seciliYeniBitis").value = bit;
}

async function saatDegistirKaydet(randevuId) {
    const yeniTarih = document.getElementById("yeniTarihInput").value;
    const bas = document.getElementById("seciliYeniBaslangic").value;
    const bit = document.getElementById("seciliYeniBitis").value;
    if (!bas) {
        alert("Lütfen yeni bir saat seçiniz.");
        return;
    }
    try {
        await API.istek(`/api/randevular/${randevuId}/saat`, {
            method: "PUT",
            body: JSON.stringify({ randevuTarihi: yeniTarih, baslangicSaati: bas, bitisSaati: bit })
        });
        modalKapat();
        API.mesajGoster("hastaMesaj", "Randevu saati güncellendi, önceki saat serbest bırakıldı.", "success");
        await Promise.all([randevularimiYukle(), bildirimleriYukle()]);
    } catch (err) {
        alert(err.message);
    }
}

function modalKapat() {
    document.getElementById("detayModal").classList.remove("open");
}

async function doktorlariAra() {
    const arama = document.getElementById("dArama").value;
    const bransId = document.getElementById("dBransFiltre").value;
    const liste = await API.istek(`/api/doktorlar?arama=${encodeURIComponent(arama)}&bransId=${bransId || ""}`);
    const body = document.getElementById("doktorSonucBody");
    body.innerHTML = liste.length === 0
        ? `<tr><td colspan="6" class="muted">Eşleşen doktor bulunamadı.</td></tr>`
        : liste.map(d => `
            <tr>
                <td>${API.escapeHtml(d.sicilNo)}</td>
                <td><strong>${API.escapeHtml(d.unvanliTamAd)}</strong></td>
                <td>${API.escapeHtml(d.bransAdi)}</td>
                <td>${API.escapeHtml(d.poliklinikOdasi)}</td>
                <td>${d.muayeneSuresiDk} dk</td>
                <td><button class="btn btn-accent btn-sm" onclick="doktorSecRandevuyaGit(${d.bransId}, ${d.id})">Randevu Al</button></td>
            </tr>`).join("");
}

async function doktorSecRandevuyaGit(bransId, doktorId) {
    document.getElementById("rBrans").value = bransId;
    await bransaGoreDoktorYukle();
    document.getElementById("rDoktor").value = doktorId;
    document.querySelector('#hastaTabs .tab-btn[data-tab="randevuAlPanel"]').click();
    await musaitSlotlariYukle();
}

async function profilYukle() {
    const p = await API.istek("/api/profil");
    document.getElementById("pHastaNo").value = p.hastaNo || "";
    document.getElementById("pTc").value = p.tcKimlikNo || "";
    document.getElementById("pKullaniciAdi").value = p.kullaniciAdi || "";
    document.getElementById("pAd").value = p.ad || "";
    document.getElementById("pSoyad").value = p.soyad || "";
    document.getElementById("pEmail").value = p.email || "";
    document.getElementById("pTelefon").value = p.telefon || "";
    document.getElementById("pDogum").value = p.dogumTarihi || "";
    document.getElementById("pCinsiyet").value = p.cinsiyet || "";
    document.getElementById("pKan").value = p.kanGrubu || "";
    document.getElementById("pAdres").value = p.adres || "";
}

document.getElementById("profilForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    API.mesajTemizle("hastaMesaj");
    try {
        const guncel = await API.istek("/api/profil", {
            method: "PUT",
            body: JSON.stringify({
                ad: document.getElementById("pAd").value,
                soyad: document.getElementById("pSoyad").value,
                email: document.getElementById("pEmail").value,
                telefon: document.getElementById("pTelefon").value,
                dogumTarihi: document.getElementById("pDogum").value || null,
                cinsiyet: document.getElementById("pCinsiyet").value || null,
                kanGrubu: document.getElementById("pKan").value || null,
                adres: document.getElementById("pAdres").value || null,
                yeniSifre: document.getElementById("pYeniSifre").value || null
            })
        });
        API.oturumKaydet(API.tokenAl(), guncel);
        document.getElementById("pYeniSifre").value = "";
        API.mesajGoster("hastaMesaj", "Profil bilgileriniz güncellendi.", "success");
    } catch (err) {
        API.mesajGoster("hastaMesaj", err.message, "error");
    }
});

async function bildirimleriYukle() {
    const liste = await API.istek("/api/bildirimler");
    const body = document.getElementById("bildirimBody");
    body.innerHTML = liste.length === 0
        ? `<tr><td colspan="4" class="muted">Bildirim bulunmuyor.</td></tr>`
        : liste.map(b => `
            <tr>
                <td>${API.escapeHtml((b.tarih || "").replace("T", " ").substring(0, 16))}</td>
                <td>${API.escapeHtml(b.olayTipi)}</td>
                <td>${API.escapeHtml(b.mesaj)}</td>
                <td>${b.okundu ? "Okundu" : `<button class="btn btn-outline btn-sm" onclick="okunduYap(${b.id})">Okundu İşaretle</button>`}</td>
            </tr>`).join("");
}

async function okunduYap(id) {
    await API.istek(`/api/bildirimler/${id}/okundu`, { method: "PUT" });
    await bildirimleriYukle();
}
