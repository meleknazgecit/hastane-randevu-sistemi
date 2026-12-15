package com.klu.hastane.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;

/**
 * ZORUNLU ABSTRACT CLASS 1 (Kök Varlık Sınıfı):
 * Tüm kalıcı veritabanı varlıkları için ortak kimlik ve zaman damgası
 * davranışlarını tanımlar.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "olusturulma_tarihi", nullable = false, updatable = false)
    private LocalDateTime olusturulmaTarihi;

    @Column(name = "guncellenme_tarihi", nullable = false)
    private LocalDateTime guncellenmeTarihi;

    @PrePersist
    protected void onPrePersist() {
        LocalDateTime simdi = LocalDateTime.now();
        this.olusturulmaTarihi = simdi;
        this.guncellenmeTarihi = simdi;
    }

    @PreUpdate
    protected void onPreUpdate() {
        this.guncellenmeTarihi = LocalDateTime.now();
    }

    public abstract String getEntityOzeti();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getOlusturulmaTarihi() {
        return olusturulmaTarihi;
    }

    public void setOlusturulmaTarihi(LocalDateTime olusturulmaTarihi) {
        this.olusturulmaTarihi = olusturulmaTarihi;
    }

    public LocalDateTime getGuncellenmeTarihi() {
        return guncellenmeTarihi;
    }

    public void setGuncellenmeTarihi(LocalDateTime guncellenmeTarihi) {
        this.guncellenmeTarihi = guncellenmeTarihi;
    }
}
