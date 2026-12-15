package com.klu.hastane.security;

import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.exception.YetkisizIslemException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Component
public class TokenYoneticisi {

    private final byte[] gizliAnahtar;
    private final long gecerlilikMillis;

    public TokenYoneticisi(
            @Value("${app.security.token-secret}") String secret,
            @Value("${app.security.token-gecerlilik-dakika:480}") long gecerlilikDakika) {
        this.gizliAnahtar = secret.getBytes(StandardCharsets.UTF_8);
        this.gecerlilikMillis = gecerlilikDakika * 60_000L;
    }

    public record TokenBilgisi(Long kullaniciId, Rol rol) {
    }

    public String tokenUret(Kullanici kullanici) {
        long bitis = Instant.now().toEpochMilli() + gecerlilikMillis;
        String payload = kullanici.getId() + ":" + kullanici.getRol().name() + ":" + bitis;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String imza = imzala(encodedPayload);
        return encodedPayload + "." + imza;
    }

    public TokenBilgisi tokenDogrula(String token) {
        if (token == null || !token.contains(".")) {
            throw new YetkisizIslemException("Geçersiz veya eksik oturum anahtarı.");
        }
        String[] parcalar = token.split("\\.", 2);
        String encodedPayload = parcalar[0];
        String imza = parcalar[1];

        String beklenenImza = imzala(encodedPayload);
        if (!MessageDigest.isEqual(imza.getBytes(StandardCharsets.UTF_8), beklenenImza.getBytes(StandardCharsets.UTF_8))) {
            throw new YetkisizIslemException("Oturum imzası doğrulanamadı.");
        }

        String payload = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
        String[] alanlar = payload.split(":");
        if (alanlar.length != 3) {
            throw new YetkisizIslemException("Bozuk oturum verisi.");
        }

        long bitis = Long.parseLong(alanlar[2]);
        if (Instant.now().toEpochMilli() > bitis) {
            throw new YetkisizIslemException("Oturum süresi doldu, lütfen tekrar giriş yapın.");
        }

        return new TokenBilgisi(Long.parseLong(alanlar[0]), Rol.valueOf(alanlar[1]));
    }

    private String imzala(String veri) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(gizliAnahtar, "HmacSHA256"));
            byte[] sonuc = mac.doFinal(veri.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(sonuc);
        } catch (Exception e) {
            throw new IllegalStateException("Token imzalama hatası.", e);
        }
    }
}
