package com.klu.hastane.domain.enums;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum CalismaGunu {
    PAZARTESI(DayOfWeek.MONDAY, "Pazartesi", 1),
    SALI(DayOfWeek.TUESDAY, "Salı", 2),
    CARSAMBA(DayOfWeek.WEDNESDAY, "Çarşamba", 3),
    PERSEMBE(DayOfWeek.THURSDAY, "Perşembe", 4),
    CUMA(DayOfWeek.FRIDAY, "Cuma", 5),
    CUMARTESI(DayOfWeek.SATURDAY, "Cumartesi", 6),
    PAZAR(DayOfWeek.SUNDAY, "Pazar", 7);

    private static final Map<DayOfWeek, CalismaGunu> DAY_OF_WEEK_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(CalismaGunu::getDayOfWeek, Function.identity()));

    private final DayOfWeek dayOfWeek;
    private final String turkceAd;
    private final int sira;

    CalismaGunu(DayOfWeek dayOfWeek, String turkceAd, int sira) {
        this.dayOfWeek = dayOfWeek;
        this.turkceAd = turkceAd;
        this.sira = sira;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public String getTurkceAd() {
        return turkceAd;
    }

    public int getSira() {
        return sira;
    }

    public static CalismaGunu fromTarih(LocalDate tarih) {
        return DAY_OF_WEEK_MAP.get(tarih.getDayOfWeek());
    }
}
