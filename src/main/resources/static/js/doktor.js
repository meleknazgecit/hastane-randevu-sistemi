const doktorKullanici = API.rolKontrol("DOKTOR");
const GUNLER = [
    { kod: "PAZARTESI", ad: "Pazartesi" },
    { kod: "SALI", ad: "Salı" },
    { kod: "CARSAMBA", ad: "Çarşamba" },
    { kod: "PERSEMBE", ad: "Perşembe" },
    { kod: "CUMA", ad: "Cuma" },
    { kod: "CUMARTESI", ad: "Cumartesi" },
    { kod: "PAZAR", ad: "Pazar" }
];
const DURUM_ETIKETLERI = {
    TAMAMLANDI: "Tamamlandı (Hasta Geldi)",
    GELMEDI: "Gelmedi",
    IPTAL: "İptal"
};

if (doktorKullanici) {
    document.getElementById("kullaniciEtiket").textContent = `${doktorKullanici.unvanliTamAd} (${doktorKullanici.sicilNo})`;
    document.getElementById("doktorUstBilgi").textContent = `${doktorKullanici.bransAdi} - ${doktorKullanici.poliklinikOdasi}`;
    document.getElementById("tTarih").value = new Date().toISOString().split("T")[0];
    API.sekmeAyarla("#doktorTabs");
    baslangicYukle();
}

async function baslangicYukle() {
    try {
        await Promise.all([
            randevuTakvimiYukle(),
            bilgilerimiYukle(),
            bildirimleriYukle()
        ]);
    } catch (err) {
        API.mesajGoster("doktorMesaj", err.message, "error");
    }
}

async function randevuTakvimiYukle() {
    const tip = document.getElementById("tTip").value;
    const tarih = document.getElementById("tTarih").value;
    const liste = await API.istek(`/api/doktor/takvim?tip=${tip}&tarih=${tarih}`);
    const body = document.getElementById("doktorRandevuBody");
    body.innerHTML = liste.length === 0
        ? `<tr><td colspan="9" class="muted">Seçilen aralıkta randevu bulunmamaktadır.</td></tr>`
        : liste.map(r => {
            const izinli = r.izinliHedefDurumlar || [];
            const buton = izinli.length > 0
                ? `<button class="btn btn-sm" onclick="durumModalAc(${r.id}, '${API.escapeHtml(r.randevuKodu)}', '${izinli.join(",")}')">Durum / Not</button>`
                : `<span class="muted">${API.escapeHtml(r.muayeneNotu || r.iptalNedeni || "Kapalı")}</span>`;
            return `
                <tr>
                    <td><strong>${API.escapeHtml(r.randevuKodu)}</strong></td>
                    <td>${API.escapeHtml(r.randevuTarihi)}</td>
                    <td>${API.escapeHtml(r.baslangicSaati)} - ${API.escapeHtml(r.bitisSaati)}</td>
                    <td>${API.escapeHtml(r.hastaAdi)}</td>
                    <td>${API.escapeHtml(r.hastaNo)}<br><span class="muted">${API.escapeHtml(r.hastaTelefon)}</span></td>
                    <td>${API.escapeHtml(r.hastaKanGrubu || "-")}</td>
                    <td>${API.escapeHtml(r.sikayet || "-")}</td>
                    <td><span class="badge badge-${r.durum}">${API.escapeHtml(r.durumEtiketi)}</span></td>
                    <td>${buton}</td>
                </tr>`;
        }).join("");
}

function durumModalAc(id, kod, izinliStr) {
    const izinli = izinliStr.split(",").filter(Boolean);
    document.getElementById("mRandevuId").value = id;
    document.getElementById("durumModalBaslik").textContent = `Durum Güncelle (${kod})`;
    document.getElementById("mHedefDurum").innerHTML = izinli
        .map(d => `<option value="${d}">${DURUM_ETIKETLERI[d] || d}</option>`)
        .join("");
    document.getElementById("mMuayeneNotu").value = "";
    document.getElementById("durumModal").classList.add("open");
}

function durumModalKapat() {
    document.getElementById("durumModal").classList.remove("open");
}

async function durumGuncelleKaydet() {
    const id = document.getElementById("mRandevuId").value;
    const hedefDurum = document.getElementById("mHedefDurum").value;
    const aciklama = document.getElementById("mMuayeneNotu").value;
    try {
        await API.istek(`/api/randevular/${id}/durum`, {
            method: "PUT",
            body: JSON.stringify({ hedefDurum, aciklama })
        });
        durumModalKapat();
        API.mesajGoster("doktorMesaj", "Randevu durumu ve muayene bilgisi güncellendi.", "success");
        await Promise.all([randevuTakvimiYukle(), bildirimleriYukle()]);
    } catch (err) {
        alert(err.message);
    }
}

async function bilgilerimiYukle() {
    const veri = await API.istek("/api/doktor/bilgilerim");
    const d = veri.doktor;
    document.getElementById("doktorBilgiKutusu").innerHTML = `
        <div><strong>Sicil No:</strong><br>${API.escapeHtml(d.sicilNo)}</div>
        <div><strong>Branş:</strong><br>${API.escapeHtml(d.bransAdi)}</div>
        <div><strong>Poliklinik:</strong><br>${API.escapeHtml(d.poliklinikAdi)} (${API.escapeHtml(d.poliklinikOdasi)})</div>
        <div><strong>Varsayılan Muayene Süresi:</strong><br>${d.muayeneSuresiDk} dakika</div>
        <div><strong>E-posta:</strong><br>${API.escapeHtml(d.email)}</div>
        <div><strong>Telefon:</strong><br>${API.escapeHtml(d.telefon)}</div>
    `;

    const harita = {};
    (veri.takvim || []).forEach(t => { harita[t.gun] = t; });
    const body = document.getElementById("calismaTakvimBody");
    body.innerHTML = GUNLER.map(g => {
        const kayit = harita[g.kod] || { baslangicSaati: "09:00", bitisSaati: "17:00", ogleBaslangic: "12:00", ogleBitis: "13:00", aktif: false };
        return `
            <tr data-gun="${g.kod}">
                <td><strong>${g.ad}</strong></td>
                <td><input type="checkbox" class="t-aktif" ${kayit.aktif ? "checked" : ""}></td>
                <td><input type="time" class="t-bas" value="${kayit.baslangicSaati}"></td>
                <td><input type="time" class="t-bit" value="${kayit.bitisSaati}"></td>
                <td><input type="time" class="t-ogle-bas" value="${kayit.ogleBaslangic || ""}"></td>
                <td><input type="time" class="t-ogle-bit" value="${kayit.ogleBitis || ""}"></td>
            </tr>`;
    }).join("");
}

async function calismaTakviminiKaydet() {
    API.mesajTemizle("doktorMesaj");
    const satirlar = document.querySelectorAll("#calismaTakvimBody tr");
    const payload = Array.from(satirlar).map(tr => ({
        gun: tr.dataset.gun,
        aktif: tr.querySelector(".t-aktif").checked,
        baslangicSaati: tr.querySelector(".t-bas").value,
        bitisSaati: tr.querySelector(".t-bit").value,
        ogleBaslangic: tr.querySelector(".t-ogle-bas").value || null,
        ogleBitis: tr.querySelector(".t-ogle-bit").value || null
    }));

    try {
        await API.istek("/api/doktor/calisma-takvimi", {
            method: "PUT",
            body: JSON.stringify(payload)
        });
        API.mesajGoster("doktorMesaj", "Çalışma saatleriniz başarıyla güncellendi.", "success");
    } catch (err) {
        API.mesajGoster("doktorMesaj", err.message, "error");
    }
}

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
                <td>${b.okundu ? "Okundu" : `<button class="btn btn-outline btn-sm" onclick="okunduYap(${b.id})">Okundu</button>`}</td>
            </tr>`).join("");
}

async function okunduYap(id) {
    await API.istek(`/api/bildirimler/${id}/okundu`, { method: "PUT" });
    await bildirimleriYukle();
}
