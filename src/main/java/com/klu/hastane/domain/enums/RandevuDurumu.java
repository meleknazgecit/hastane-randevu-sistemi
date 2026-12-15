package com.klu.hastane.domain.enums;

public enum RandevuDurumu {
    PLANLANDI("Planlandı"),
    ONAYLANDI("Onaylandı"),
    TAMAMLANDI("Tamamlandı"),
    GELMEDI("Gelmedi"),
    IPTAL("İptal");

    private final String etiket;

    RandevuDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }
}
