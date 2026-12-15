const API = (() => {
    const TOKEN_KEY = "klu_hastane_token";
    const USER_KEY = "klu_hastane_user";

    function tokenAl() {
        return sessionStorage.getItem(TOKEN_KEY);
    }

    function kullaniciAl() {
        const raw = sessionStorage.getItem(USER_KEY);
        return raw ? JSON.parse(raw) : null;
    }

    function oturumKaydet(token, kullanici) {
        sessionStorage.setItem(TOKEN_KEY, token);
        sessionStorage.setItem(USER_KEY, JSON.stringify(kullanici));
    }

    function cikisYap() {
        sessionStorage.removeItem(TOKEN_KEY);
        sessionStorage.removeItem(USER_KEY);
        window.location.href = "/index.html";
    }

    function rolSayfasinaYonlendir(rol) {
        const sayfalar = {
            HASTA: "/hasta.html",
            DOKTOR: "/doktor.html",
            PERSONEL: "/personel.html"
        };
        window.location.href = sayfalar[rol] || "/index.html";
    }

    function rolKontrol(beklenenRol) {
        const token = tokenAl();
        const kullanici = kullaniciAl();
        if (!token || !kullanici) {
            window.location.href = "/index.html";
            return null;
        }
        if (beklenenRol && kullanici.rol !== beklenenRol) {
            rolSayfasinaYonlendir(kullanici.rol);
            return null;
        }
        return kullanici;
    }

    async function istek(url, options = {}) {
        const headers = {
            "Content-Type": "application/json",
            ...(options.headers || {})
        };
        const token = tokenAl();
        if (token) {
            headers["Authorization"] = "Bearer " + token;
        }
        const yanit = await fetch(url, { ...options, headers });
        const metin = await yanit.text();
        let veri = null;
        try {
            veri = metin ? JSON.parse(metin) : null;
        } catch {
            veri = { hata: metin };
        }
        if (!yanit.ok) {
            if (yanit.status === 401 || yanit.status === 403) {
                const mesaj = veri?.hata || "Yetkisiz işlem.";
                if (mesaj.includes("giriş yapmalısınız") || mesaj.includes("süresi doldu")) {
                    cikisYap();
                }
                throw new Error(mesaj);
            }
            throw new Error(veri?.hata || "İşlem sırasında hata oluştu.");
        }
        return veri;
    }

    function mesajGoster(elementId, mesaj, tip = "success") {
        const el = document.getElementById(elementId);
        if (!el) return;
        el.textContent = mesaj;
        el.className = "alert show " + (tip === "error" ? "alert-error" : "alert-success");
        window.scrollTo({ top: 0, behavior: "smooth" });
    }

    function mesajTemizle(elementId) {
        const el = document.getElementById(elementId);
        if (el) el.className = "alert";
    }

    function sekmeAyarla(tabContainerSelector) {
        const butonlar = document.querySelectorAll(`${tabContainerSelector} .tab-btn`);
        butonlar.forEach(btn => {
            btn.addEventListener("click", () => {
                const hedef = btn.dataset.tab;
                butonlar.forEach(b => b.classList.remove("active"));
                document.querySelectorAll(".tab-panel").forEach(p => p.classList.remove("active"));
                btn.classList.add("active");
                const panel = document.getElementById(hedef);
                if (panel) panel.classList.add("active");
            });
        });
    }

    function escapeHtml(str) {
        if (str === null || str === undefined) return "";
        return String(str)
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;");
    }

    return {
        tokenAl,
        kullaniciAl,
        oturumKaydet,
        cikisYap,
        rolSayfasinaYonlendir,
        rolKontrol,
        istek,
        mesajGoster,
        mesajTemizle,
        sekmeAyarla,
        escapeHtml
    };
})();
