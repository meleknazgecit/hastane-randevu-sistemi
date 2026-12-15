package com.klu.hastane.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IsKuraliException.class)
    public ResponseEntity<Map<String, Object>> handleIsKurali(IsKuraliException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(GecersizDurumGecisiException.class)
    public ResponseEntity<Map<String, Object>> handleDurumGecisi(GecersizDurumGecisiException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(YetkisizIslemException.class)
    public ResponseEntity<Map<String, Object>> handleYetkisiz(YetkisizIslemException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(KayitBulunamadiException.class)
    public ResponseEntity<Map<String, Object>> handleBulunamadi(KayitBulunamadiException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String mesaj = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(" | "));
        return buildResponse(HttpStatus.BAD_REQUEST, mesaj.isBlank() ? "Doğrulama hatası." : mesaj);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenel(Exception ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen bir sistem hatası oluştu: " + ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String mesaj) {
        Map<String, Object> body = new HashMap<>();
        body.put("zaman", LocalDateTime.now().toString());
        body.put("durumKodu", status.value());
        body.put("hata", mesaj);
        return ResponseEntity.status(status).body(body);
    }
}
