-- =====================================================================
-- KIRKLARELİ ÜNİVERSİTESİ - YAZILIM MİMARİSİ VE TASARIMI DÖNEM PROJESİ
-- PRJ-3: HASTANE RANDEVU YÖNETİM SİSTEMİ
-- WampServer (MySQL 5.7+ / 8.0+) Veritabanı Kurulum ve Örnek Veri Scripti
-- =====================================================================

CREATE DATABASE IF NOT EXISTS hastane_randevu_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_turkish_ci;

USE hastane_randevu_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS bildirim_loglari;
DROP TABLE IF EXISTS randevular;
DROP TABLE IF EXISTS doktor_calisma_takvimi;
DROP TABLE IF EXISTS hastalar;
DROP TABLE IF EXISTS doktorlar;
DROP TABLE IF EXISTS personeller;
DROP TABLE IF EXISTS kullanicilar;
DROP TABLE IF EXISTS branslar;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. BRANŞLAR TABLOSU
-- ---------------------------------------------------------------------
CREATE TABLE branslar (
    id BIGINT NOT NULL AUTO_INCREMENT,
    ad VARCHAR(100) NOT NULL,
    poliklinik_adi VARCHAR(120) NOT NULL,
    varsayilan_randevu_suresi_dk INT NOT NULL DEFAULT 30,
    aciklama VARCHAR(255) NULL,
    olusturulma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    guncellenme_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_brans_ad (ad)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ---------------------------------------------------------------------
-- 2. KULLANICILAR TABLOSU (Abstract Kullanici üst sınıfı)
-- ---------------------------------------------------------------------
CREATE TABLE kullanicilar (
    id BIGINT NOT NULL AUTO_INCREMENT,
    kullanici_adi VARCHAR(60) NOT NULL,
    sifre_hash VARCHAR(128) NOT NULL,
    ad VARCHAR(80) NOT NULL,
    soyad VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL,
    telefon VARCHAR(20) NOT NULL,
    tc_kimlik_no VARCHAR(11) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1,
    olusturulma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    guncellenme_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_kullanici_adi (kullanici_adi),
    UNIQUE KEY uk_kullanici_email (email),
    UNIQUE KEY uk_kullanici_tc (tc_kimlik_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ---------------------------------------------------------------------
-- 3. HASTALAR TABLOSU (Kullanici alt sınıfı - JOINED kalıtım)
-- ---------------------------------------------------------------------
CREATE TABLE hastalar (
    id BIGINT NOT NULL,
    hasta_no VARCHAR(30) NOT NULL,
    dogum_tarihi DATE NULL,
    cinsiyet VARCHAR(20) NULL,
    kan_grubu VARCHAR(10) NULL,
    adres VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_hasta_no (hasta_no),
    CONSTRAINT fk_hasta_kullanici FOREIGN KEY (id) REFERENCES kullanicilar (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ---------------------------------------------------------------------
-- 4. DOKTORLAR TABLOSU (Kullanici alt sınıfı - JOINED kalıtım)
-- ---------------------------------------------------------------------
CREATE TABLE doktorlar (
    id BIGINT NOT NULL,
    sicil_no VARCHAR(30) NOT NULL,
    unvan VARCHAR(50) NOT NULL,
    brans_id BIGINT NOT NULL,
    poliklinik_odasi VARCHAR(60) NOT NULL,
    muayene_suresi_dk INT NOT NULL DEFAULT 30,
    PRIMARY KEY (id),
    UNIQUE KEY uk_doktor_sicil (sicil_no),
    KEY idx_doktor_brans (brans_id),
    CONSTRAINT fk_doktor_kullanici FOREIGN KEY (id) REFERENCES kullanicilar (id) ON DELETE CASCADE,
    CONSTRAINT fk_doktor_brans FOREIGN KEY (brans_id) REFERENCES branslar (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ---------------------------------------------------------------------
-- 5. PERSONELLER TABLOSU (Kullanici alt sınıfı - JOINED kalıtım)
-- ---------------------------------------------------------------------
CREATE TABLE personeller (
    id BIGINT NOT NULL,
    personel_no VARCHAR(30) NOT NULL,
    departman VARCHAR(80) NOT NULL,
    gorev_unvani VARCHAR(80) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_personel_no (personel_no),
    CONSTRAINT fk_personel_kullanici FOREIGN KEY (id) REFERENCES kullanicilar (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ---------------------------------------------------------------------
-- 6. DOKTOR ÇALIŞMA TAKVİMİ TABLOSU
-- ---------------------------------------------------------------------
CREATE TABLE doktor_calisma_takvimi (
    id BIGINT NOT NULL AUTO_INCREMENT,
    doktor_id BIGINT NOT NULL,
    gun VARCHAR(20) NOT NULL,
    baslangic_saati TIME NOT NULL,
    bitis_saati TIME NOT NULL,
    ogle_baslangic TIME NULL,
    ogle_bitis TIME NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1,
    olusturulma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    guncellenme_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_doktor_gun (doktor_id, gun),
    CONSTRAINT fk_takvim_doktor FOREIGN KEY (doktor_id) REFERENCES doktorlar (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ---------------------------------------------------------------------
-- 7. RANDEVULAR TABLOSU
-- ---------------------------------------------------------------------
CREATE TABLE randevular (
    id BIGINT NOT NULL AUTO_INCREMENT,
    randevu_kodu VARCHAR(30) NOT NULL,
    hasta_id BIGINT NOT NULL,
    doktor_id BIGINT NOT NULL,
    brans_id BIGINT NOT NULL,
    randevu_tarihi DATE NOT NULL,
    baslangic_saati TIME NOT NULL,
    bitis_saati TIME NOT NULL,
    durum VARCHAR(20) NOT NULL,
    sikayet VARCHAR(500) NULL,
    muayene_notu VARCHAR(1000) NULL,
    iptal_nedeni VARCHAR(255) NULL,
    olusturulma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    guncellenme_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_randevu_kodu (randevu_kodu),
    KEY idx_randevu_doktor_tarih (doktor_id, randevu_tarihi),
    KEY idx_randevu_hasta (hasta_id),
    CONSTRAINT fk_randevu_hasta FOREIGN KEY (hasta_id) REFERENCES hastalar (id),
    CONSTRAINT fk_randevu_doktor FOREIGN KEY (doktor_id) REFERENCES doktorlar (id),
    CONSTRAINT fk_randevu_brans FOREIGN KEY (brans_id) REFERENCES branslar (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ---------------------------------------------------------------------
-- 8. BİLDİRİM VE DENETİM LOGLARI TABLOSU (Observer Deseni Çıktıları)
-- ---------------------------------------------------------------------
CREATE TABLE bildirim_loglari (
    id BIGINT NOT NULL AUTO_INCREMENT,
    randevu_id BIGINT NULL,
    alici_kullanici_id BIGINT NULL,
    kanal VARCHAR(30) NOT NULL,
    olay_tipi VARCHAR(40) NOT NULL,
    mesaj VARCHAR(500) NOT NULL,
    okundu TINYINT(1) NOT NULL DEFAULT 0,
    olusturulma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    guncellenme_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_bildirim_alici (alici_kullanici_id),
    CONSTRAINT fk_bildirim_randevu FOREIGN KEY (randevu_id) REFERENCES randevular (id) ON DELETE SET NULL,
    CONSTRAINT fk_bildirim_alici FOREIGN KEY (alici_kullanici_id) REFERENCES kullanicilar (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- =====================================================================
-- BAŞLANGIÇ VERİLERİ (SEED DATA)
-- Tüm demo hesapların varsayılan şifresi: 123456
-- SHA-256('123456') = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
-- =====================================================================

INSERT INTO branslar (id, ad, poliklinik_adi, varsayilan_randevu_suresi_dk, aciklama) VALUES
(1, 'Dahiliye (İç Hastalıkları)', 'A Blok 1. Kat Dahiliye Polikliniği', 30, 'Genel iç hastalıkları tanı ve takip polikliniği'),
(2, 'Kardiyoloji', 'A Blok 2. Kat Kalp Merkezi', 30, 'Kalp ve damar hastalıkları polikliniği'),
(3, 'Göz Hastalıkları', 'B Blok 1. Kat Göz Polikliniği', 20, 'Göz muayenesi ve görme sağlığı polikliniği'),
(4, 'Ortopedi ve Travmatoloji', 'B Blok 2. Kat Ortopedi Polikliniği', 30, 'Kas, eklem ve iskelet sistemi polikliniği');

-- Personel (ID: 1)
INSERT INTO kullanicilar (id, kullanici_adi, sifre_hash, ad, soyad, email, telefon, tc_kimlik_no, rol, aktif) VALUES
(1, 'personel', SHA2('123456', 256), 'Zeynep', 'Kaya', 'zeynep.kaya@kluhastane.edu.tr', '05321000001', '10000000001', 'PERSONEL', 1);

INSERT INTO personeller (id, personel_no, departman, gorev_unvani) VALUES
(1, 'PRS-001', 'Hasta Kabul ve Randevu Yönetimi', 'Hastane İdari Personeli');

-- Doktorlar (ID: 2, 3, 4)
INSERT INTO kullanicilar (id, kullanici_adi, sifre_hash, ad, soyad, email, telefon, tc_kimlik_no, rol, aktif) VALUES
(2, 'dr.ahmet', SHA2('123456', 256), 'Ahmet', 'Yılmaz', 'ahmet.yilmaz@kluhastane.edu.tr', '05321000002', '20000000001', 'DOKTOR', 1),
(3, 'dr.elif',  SHA2('123456', 256), 'Elif',  'Demir',  'elif.demir@kluhastane.edu.tr',  '05321000003', '20000000002', 'DOKTOR', 1),
(4, 'dr.murat', SHA2('123456', 256), 'Murat', 'Çelik',  'murat.celik@kluhastane.edu.tr', '05321000004', '20000000003', 'DOKTOR', 1);

INSERT INTO doktorlar (id, sicil_no, unvan, brans_id, poliklinik_odasi, muayene_suresi_dk) VALUES
(2, 'DR-101', 'Uzm. Dr.', 1, 'Poliklinik A-101', 30),
(3, 'DR-102', 'Prof. Dr.', 2, 'Poliklinik A-204', 30),
(4, 'DR-103', 'Op. Dr.', 3, 'Poliklinik B-102', 20);

-- Hastalar (ID: 5, 6)
INSERT INTO kullanicilar (id, kullanici_adi, sifre_hash, ad, soyad, email, telefon, tc_kimlik_no, rol, aktif) VALUES
(5, 'hasta.ayse', SHA2('123456', 256), 'Ayşe', 'Öztürk', 'ayse.ozturk@ornek.com', '05551000005', '30000000001', 'HASTA', 1),
(6, 'hasta.can',  SHA2('123456', 256), 'Can',  'Arslan', 'can.arslan@ornek.com',  '05551000006', '30000000002', 'HASTA', 1);

INSERT INTO hastalar (id, hasta_no, dogum_tarihi, cinsiyet, kan_grubu, adres) VALUES
(5, 'HST-2026-0001', '1998-05-14', 'Kadın', 'A Rh+', 'Karakaş Mah. İstasyon Cad. No:12 Kırklareli'),
(6, 'HST-2026-0002', '1995-11-22', 'Erkek', '0 Rh+', 'İstasyon Mah. Cumhuriyet Blv. No:45 Kırklareli');

-- Doktor Çalışma Takvimleri (Hafta içi 09:00-17:00, öğle arası 12:00-13:00)
INSERT INTO doktor_calisma_takvimi (doktor_id, gun, baslangic_saati, bitis_saati, ogle_baslangic, ogle_bitis, aktif) VALUES
(2, 'PAZARTESI', '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(2, 'SALI',      '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(2, 'CARSAMBA',  '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(2, 'PERSEMBE',  '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(2, 'CUMA',      '09:00:00', '16:00:00', '12:00:00', '13:00:00', 1),

(3, 'PAZARTESI', '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(3, 'SALI',      '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(3, 'CARSAMBA',  '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(3, 'PERSEMBE',  '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),
(3, 'CUMA',      '09:00:00', '17:00:00', '12:00:00', '13:00:00', 1),

(4, 'PAZARTESI', '09:00:00', '16:00:00', '12:00:00', '13:00:00', 1),
(4, 'CARSAMBA',  '09:00:00', '16:00:00', '12:00:00', '13:00:00', 1),
(4, 'CUMA',      '09:00:00', '16:00:00', '12:00:00', '13:00:00', 1);

-- Örnek Randevular (Geçmiş, İptal ve Gelecek)
INSERT INTO randevular (id, randevu_kodu, hasta_id, doktor_id, brans_id, randevu_tarihi, baslangic_saati, bitis_saati, durum, sikayet, muayene_notu, iptal_nedeni) VALUES
(1, 'RND-2026-1001', 5, 2, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), '10:00:00', '10:30:00', 'TAMAMLANDI', 'Halsizlik ve baş ağrısı', 'Kan tahlili istendi, vitamin takviyesi önerildi.', NULL),
(2, 'RND-2026-1002', 6, 3, 2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '14:00:00', '14:30:00', 'GELMEDI', 'Rutin EKG kontrolü', 'Hasta randevu saatinde poliklinikte bulunmadı.', NULL),
(3, 'RND-2026-1003', 5, 3, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '10:30:00', '11:00:00', 'PLANLANDI', 'Çarpıntı şikayeti', NULL, NULL),
(4, 'RND-2026-1004', 6, 2, 1, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '11:00:00', '11:30:00', 'IPTAL', 'Genel kontrol', NULL, 'Hasta iş programı nedeniyle iptal etti.');

-- Örnek Observer Bildirim Logları
INSERT INTO bildirim_loglari (randevu_id, alici_kullanici_id, kanal, olay_tipi, mesaj, okundu) VALUES
(1, 5, 'HASTA_BILDIRIM', 'DURUM_DEGISTI', 'RND-2026-1001 kodlu randevunuz Uzm. Dr. Ahmet Yılmaz tarafından TAMAMLANDI olarak güncellendi.', 1),
(3, 5, 'HASTA_BILDIRIM', 'OLUSTURULDU', 'RND-2026-1003 kodlu randevunuz Prof. Dr. Elif Demir ile oluşturuldu.', 0),
(3, 3, 'DOKTOR_BILDIRIM', 'OLUSTURULDU', 'Ayşe Öztürk adlı hasta için yeni randevu planlandı (RND-2026-1003).', 0),
(4, NULL, 'SISTEM_LOG', 'IPTAL_EDILDI', 'RND-2026-1004 kodlu randevu iptal edildi ve saat dilimi serbest bırakıldı.', 1);
