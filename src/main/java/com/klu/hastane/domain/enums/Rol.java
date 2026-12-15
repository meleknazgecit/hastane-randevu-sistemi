package com.klu.hastane.domain.enums;

public enum Rol {
    HASTA("Hasta", "Hasta Randevu Paneli"),
    DOKTOR("Doktor", "Doktor Muayene ve Takvim Paneli"),
    PERSONEL("Personel", "Hastane Yönetim ve Personel Paneli");

    private final String gorunenAd;
    private final String panelBasligi;

    Rol(String gorunenAd, String panelBasligi) {
        this.gorunenAd = gorunenAd;
        this.panelBasligi = panelBasligi;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    public String getPanelBasligi() {
        return panelBasligi;
    }
}
