package com.klu.hastane.security;

import com.klu.hastane.domain.entity.Kullanici;
import com.klu.hastane.domain.enums.Rol;
import com.klu.hastane.exception.YetkisizIslemException;
import com.klu.hastane.repository.KullaniciRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class KimlikDogrulamaInterceptor implements HandlerInterceptor {

    public static final String AKTIF_KULLANICI_ATTR = "girisYapanKullanici";

    private final TokenYoneticisi tokenYoneticisi;
    private final KullaniciRepository kullaniciRepository;

    public KimlikDogrulamaInterceptor(TokenYoneticisi tokenYoneticisi, KullaniciRepository kullaniciRepository) {
        this.tokenYoneticisi = tokenYoneticisi;
        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String token = tokenCozumle(request);
        TokenYoneticisi.TokenBilgisi bilgi = tokenYoneticisi.tokenDogrula(token);

        Kullanici kullanici = kullaniciRepository.findById(bilgi.kullaniciId())
                .orElseThrow(() -> new YetkisizIslemException("Kullanıcı oturumu geçersiz."));

        if (!kullanici.isAktif()) {
            throw new YetkisizIslemException("Hesabınız pasif durumdadır. Lütfen hastane personeli ile iletişime geçin.");
        }

        YetkiliRoller rolYetkisi = handlerMethod.getMethodAnnotation(YetkiliRoller.class);
        if (rolYetkisi == null) {
            rolYetkisi = handlerMethod.getBeanType().getAnnotation(YetkiliRoller.class);
        }

        if (rolYetkisi != null) {
            Rol kullaniciRolu = kullanici.getRol();
            boolean izinli = Arrays.asList(rolYetkisi.value()).contains(kullaniciRolu);
            if (!izinli) {
                throw new YetkisizIslemException("Bu işlem için yetkiniz bulunmamaktadır. Gerekli rol: " + Arrays.toString(rolYetkisi.value()));
            }
        }

        request.setAttribute(AKTIF_KULLANICI_ATTR, kullanici);
        return true;
    }

    private String tokenCozumle(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7).trim();
        }
        String custom = request.getHeader("X-Auth-Token");
        if (custom != null && !custom.isBlank()) {
            return custom.trim();
        }
        throw new YetkisizIslemException("Bu alana erişmek için giriş yapmalısınız.");
    }
}
