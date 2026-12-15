package com.klu.hastane.pattern.strategy;

import java.time.LocalTime;

public class MusaitSlotDto {
    private LocalTime baslangicSaati;
    private LocalTime bitisSaati;
    private String etiket;
    private String stratejiKodu;

    public MusaitSlotDto() {
    }

    public MusaitSlotDto(LocalTime baslangicSaati, LocalTime bitisSaati, String stratejiKodu) {
        this.baslangicSaati = baslangicSaati;
        this.bitisSaati = bitisSaati;
        this.etiket = baslangicSaati.toString().substring(0, 5) + " - " + bitisSaati.toString().substring(0, 5);
        this.stratejiKodu = stratejiKodu;
    }

    public LocalTime getBaslangicSaati() {
        return baslangicSaati;
    }

    public void setBaslangicSaati(LocalTime baslangicSaati) {
        this.baslangicSaati = baslangicSaati;
    }

    public LocalTime getBitisSaati() {
        return bitisSaati;
    }

    public void setBitisSaati(LocalTime bitisSaati) {
        this.bitisSaati = bitisSaati;
    }

    public String getEtiket() {
        return etiket;
    }

    public void setEtiket(String etiket) {
        this.etiket = etiket;
    }

    public String getStratejiKodu() {
        return stratejiKodu;
    }

    public void setStratejiKodu(String stratejiKodu) {
        this.stratejiKodu = stratejiKodu;
    }
}
