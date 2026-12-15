# PRJ-3: Hastane Randevu Yönetim Sistemi

**Kırklareli Üniversitesi — Mühendislik Fakültesi — Yazılım Mühendisliği Bölümü**  
**Ders:** Yazılım Mimarisi ve Tasarımı (Dönem Projesi)

---

## 1. Projenin Amacı ve Kapsamı

Bu proje, hastaların branş ve doktor seçerek yalnızca müsait saat aralıklarında randevu oluşturabildiği, mevcut randevularını güncelleyip iptal edebildiği; doktorların günlük/haftalık randevu takvimlerini, muayene durumlarını ve çalışma saatlerini yönetebildiği; hastane personelinin ise hasta/doktor/branş kayıtlarını, doktor çalışma takvimlerini ve randevu yoğunluğunu yönetebildiği web tabanlı bir **Hastane Randevu Yönetim Sistemi** uygulamasıdır.

---

## 2. Kullanıcı Rolleri ve Rol Bazlı Yetkiler

| Rol | Erişebildiği Ekran | Yetkili Olduğu İşlemler |
| :--- | :--- | :--- |
| **Hasta (`HASTA`)** | `hasta.html` | Kayıt olma, giriş yapma, kendi profil/iletişim bilgilerini güncelleme, doktor arama, müsait saatlerden randevu alma, kendi mevcut/geçmiş randevularını görme, saat güncelleme, iptal etme, kendi bildirimlerini okuma. |
| **Doktor (`DOKTOR`)** | `doktor.html` | Giriş yapma, yalnızca kendine ait günlük/haftalık randevu takvimini ve ilgili hasta bilgilerini görme, randevu durumunu (`Tamamlandı`, `Gelmedi`, `İptal`) ve muayene notunu güncelleme, kendi branş/poliklinik bilgisini ve çalışma saatlerini düzenleme. |
| **Personel (`PERSONEL`)** | `personel.html` | Giriş yapma, hasta ve doktor CRUD + arama, branş tanımlama, doktor çalışma takvimi tanımlama, tarih/doktor/hasta filtreli randevu listeleme, doktor yoğunluk raporu görüntüleme, sistem randevu kurallarını (Singleton) ve sistem denetim loglarını yönetme. |

Güvenlik ve veri izolasyonu sunucu tarafında `TokenYoneticisi` (HMAC-SHA256), `KimlikDogrulamaInterceptor`, `@YetkiliRoller` anotasyonu ve servis katmanındaki sahiplik kontrolleri ile sağlanmaktadır.

---

## 3. Kullanılan Teknolojiler ve Mimari

- **Backend:** Java 17, Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Jakarta Validation)
- **Veritabanı:** MySQL (WampServer uyumlu, kalıcı ilişkisel veritabanı)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (Fetch API)
- **Geliştirme Ortamı:** Visual Studio Code (Extension Pack for Java & Spring Boot) / Maven

### Katmanlı Klasör Yapısı

```text
hastane-randevu-sistemi/
├── database/
│   └── hastane_randevu.sql              # WampServer MySQL şema ve başlangıç verileri
├── src/main/java/com/klu/hastane/
│   ├── HastaneRandevuApplication.java   # Spring Boot ana sınıfı
│   ├── controller/                      # REST API uç noktaları (Auth, Randevu, Doktor, Personel)
│   ├── domain/
│   │   ├── entity/                      # BaseEntity, Kullanici, Hasta, Doktor, Personel, Randevu...
│   │   └── enums/                       # Rol, RandevuDurumu, CalismaGunu, BildirimKanali, OlayTipi
│   ├── dto/                             # İstek DTO'ları ve DtoMapper
│   ├── exception/                       # Özel iş kuralı/durum hataları ve GlobalExceptionHandler
│   ├── pattern/
│   │   ├── singleton/                   # SistemKuralYoneticisi
│   │   ├── factory/                     # KullaniciFactory ve rol üreticileri
│   │   ├── observer/                    # RandevuOlayYoneticisi ve gözlemciler
│   │   ├── state/                       # RandevuDurumuState ve somut durum sınıfları
│   │   ├── strategy/                    # SlotHesaplamaStratejisi ve slot algoritmaları
│   │   ├── template/                    # Abstract Class: RandevuIslemi ve alt sınıfları
│   │   └── facade/                      # RandevuYonetimFacade
│   ├── repository/                      # Spring Data JPA Repository arayüzleri
│   ├── security/                        # SifreUtil, TokenYoneticisi, Interceptor, WebMvcConfig
│   └── service/                         # AuthService, KullaniciYonetimService, TakvimVeYogunlukService
└── src/main/resources/
    ├── application.properties           # WampServer MySQL bağlantı yapılandırması
    └── static/                          # index.html, hasta.html, doktor.html, personel.html, css/, js/
```

---

## 4. Abstract Class Yapıları ve Tasarım Desenleri

Projede `if-else` / `switch-case` taklidi yerine gerçek nesne yönelimli polimorfizm ve arayüzler kullanılmıştır.

### Kullanılan Abstract Class'lar
1. **`BaseEntity` (`domain.entity.BaseEntity`) & `Kullanici` (`domain.entity.Kullanici`)**
   - `BaseEntity`, tüm kalıcı tablolar için `id`, `olusturulmaTarihi`, `guncellenmeTarihi` yaşam döngüsü metotlarını ve soyut `getEntityOzeti()` sözleşmesini tanımlar.
   - `Kullanici` (`@Inheritance(strategy = InheritanceType.JOINED)`), `Hasta`, `Doktor` ve `Personel` sınıflarının ortak kullanıcı/iletişim alanlarını taşır; `getPanelBasligi()`, `getYetkiListesi()` ve `getOzelNumara()` davranışlarını alt sınıflara zorunlu kılar.
2. **`RandevuIslemi` (`pattern.template.RandevuIslemi`)**
   - Tüm randevu operasyonlarının ortak iş akışını şablon metot (`calistir`) içinde sabitleyen soyut sınıftır: *Yetki Kontrolü → Doğrulama → İşlemi Uygulama → Veritabanı Kaydı → Observer Bildirimi*.
   - Somut alt sınıfları: `RandevuOlusturmaIslemi`, `RandevuSaatiGuncellemeIslemi`, `RandevuDurumGuncellemeIslemi`, `RandevuIptalIslemi`.

### Kullanılan 6 Tasarım Deseni

| # | Tasarım Deseni | İlgili Sınıflar / Arayüzler | Amaç ve Çözdüğü Tasarım Sorunu |
| :-: | :--- | :--- | :--- |
| 1 | **Singleton** | `SistemKuralYoneticisi` | Randevu kurallarının (maksimum ileri gün, varsayılan slot süresi, günlük aktif randevu limiti) uygulama genelinde tek örnek üzerinden tutarlı yönetilmesini sağlar; farklı servislerde çelişkili sabitler kullanılmasını önler. |
| 2 | **Factory** | `KullaniciFactory`, `KullaniciUretici`, `HastaUretici`, `DoktorUretici`, `PersonelUretici` | Rol bazlı kullanıcı nesnesi oluşturma ve numara (`HST-...`, `DR-...`, `PRS-...`) üretme sorumluluğunu `EnumMap<Rol, KullaniciUretici>` üzerinden polimorfik olarak kapsüller. |
| 3 | **Observer** | `RandevuOlayYoneticisi`, `RandevuObserver`, `HastaBildirimObserver`, `DoktorBildirimObserver`, `SistemDenetimLogObserver` | Randevu oluşturulduğunda, güncellendiğinde, durumu değiştiğinde veya iptal edildiğinde hasta bildirimini, doktor bildirimini ve sistem denetim kaydını ana iş mantığına sıkı bağımlılık eklemeden otomatik tetikler. |
| 4 | **State** | `RandevuDurumuState`, `PlanlandiState`, `TamamlandiState`, `GelmediState`, `IptalState`, `RandevuDurumuStateRegistry` | Randevu durumlarının (`Planlandı`, `Tamamlandı`, `Gelmedi`, `İptal`) davranışını ve izinli geçişlerini kendi durum sınıflarına ayırır; tamamlanmış veya iptal edilmiş randevularda geçersiz durum/saat değişikliklerini engeller. |
| 5 | **Strategy** *(Ek Desen 1)* | `SlotHesaplamaStratejisi`, `StandartSlotStratejisi`, `BransOzelSlotStratejisi`, `HizliMuayeneSlotStratejisi`, `SlotHesaplamaBaglami` | Doktorun çalışma takvimine, öğle arasına ve mevcut randevularına göre uygun slot hesaplama algoritmasını çalışma zamanında değiştirilebilir hale getirir. |
| 6 | **Facade** *(Ek Desen 2)* | `RandevuYonetimFacade` | Çakışma kontrolü, çalışma saati doğrulaması, Singleton kural denetimi, State geçişi, Template iş akışı, JPA kaydı ve Observer tetikleme adımlarını Controller katmanı için tek bir yalın arayüz altında toplar. |

---

## 5. UML Diyagramları

### 5.1. Use-Case Diyagramı (Rol ve İşlem Kapsamı)

```mermaid
flowchart LR
    H["Hasta"]
    D["Doktor"]
    P["Personel"]

    subgraph Sistem["Hastane Randevu Yönetim Sistemi"]
        UC1(["Kayıt Ol / Giriş Yap"])
        UC2(["Profil Güncelle"])
        UC3(["Doktor Ara"])
        UC4(["Müsait Slotlardan Randevu Al"])
        UC5(["Randevu Saat Güncelle / İptal Et"])
        UC6(["Günlük/Haftalık Takvim Görüntüle"])
        UC7(["Randevu Durumu & Muayene Notu Güncelle"])
        UC8(["Çalışma Saatlerini Düzenle"])
        UC9(["Hasta / Doktor / Branş Yönetimi"])
        UC10(["Randevu Filtrele & Yoğunluk Raporu"])
    end

    H --> UC1
    H --> UC2
    H --> UC3
    H --> UC4
    H --> UC5

    D --> UC1
    D --> UC6
    D --> UC7
    D --> UC8

    P --> UC1
    P --> UC9
    P --> UC10
    P --> UC5
```

### 5.2. Entity-Relationship (ER) Diyagramı

```mermaid
erDiagram
    BRANSLAR {
        BIGINT id PK
        VARCHAR ad UK
        VARCHAR poliklinik_adi
        INT varsayilan_randevu_suresi_dk
    }
    KULLANICILAR {
        BIGINT id PK
        VARCHAR kullanici_adi UK
        VARCHAR sifre_hash
        VARCHAR ad
        VARCHAR soyad
        VARCHAR email UK
        VARCHAR telefon
        VARCHAR tc_kimlik_no UK
        VARCHAR rol
        TINYINT aktif
    }
    HASTALAR {
        BIGINT id PK, FK
        VARCHAR hasta_no UK
        DATE dogum_tarihi
        VARCHAR cinsiyet
        VARCHAR kan_grubu
        VARCHAR adres
    }
    DOKTORLAR {
        BIGINT id PK, FK
        VARCHAR sicil_no UK
        VARCHAR unvan
        BIGINT brans_id FK
        VARCHAR poliklinik_odasi
        INT muayene_suresi_dk
    }
    PERSONELLER {
        BIGINT id PK, FK
        VARCHAR personel_no UK
        VARCHAR departman
        VARCHAR gorev_unvani
    }
    DOKTOR_CALISMA_TAKVIMI {
        BIGINT id PK
        BIGINT doktor_id FK
        VARCHAR gun
        TIME baslangic_saati
        TIME bitis_saati
        TIME ogle_baslangic
        TIME ogle_bitis
        TINYINT aktif
    }
    RANDEVULAR {
        BIGINT id PK
        VARCHAR randevu_kodu UK
        BIGINT hasta_id FK
        BIGINT doktor_id FK
        BIGINT brans_id FK
        DATE randevu_tarihi
        TIME baslangic_saati
        TIME bitis_saati
        VARCHAR durum
        VARCHAR sikayet
        VARCHAR muayene_notu
        VARCHAR iptal_nedeni
    }
    BILDIRIM_LOGLARI {
        BIGINT id PK
        BIGINT randevu_id FK
        BIGINT alici_kullanici_id FK
        VARCHAR kanal
        VARCHAR olay_tipi
        VARCHAR mesaj
        TINYINT okundu
    }

    KULLANICILAR ||--o| HASTALAR : "JOINED kalıtım"
    KULLANICILAR ||--o| DOKTORLAR : "JOINED kalıtım"
    KULLANICILAR ||--o| PERSONELLER : "JOINED kalıtım"
    BRANSLAR ||--o{ DOKTORLAR : "sahiptir"
    DOKTORLAR ||--o{ DOKTOR_CALISMA_TAKVIMI : "tanımlar"
    HASTALAR ||--o{ RANDEVULAR : "oluşturur"
    DOKTORLAR ||--o{ RANDEVULAR : "kabul eder"
    BRANSLAR ||--o{ RANDEVULAR : "kapsar"
    RANDEVULAR ||--o{ BILDIRIM_LOGLARI : "üretir"
    KULLANICILAR ||--o{ BILDIRIM_LOGLARI : "alır"
```

### 5.3. Class Diyagramı (Abstract Class'lar ve İlişkili Sınıflar)

```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        -Long id
        -LocalDateTime olusturulmaTarihi
        -LocalDateTime guncellenmeTarihi
        +getEntityOzeti()* String
    }

    class Kullanici {
        <<abstract>>
        -String kullaniciAdi
        -String ad
        -String soyad
        -Rol rol
        +getTamAd() String
        +getPanelBasligi()* String
        +getYetkiListesi()* List~String~
        +getOzelNumara()* String
    }

    class Hasta {
        -String hastaNo
        -String kanGrubu
    }

    class Doktor {
        -String sicilNo
        -String unvan
        -Brans brans
        -int muayeneSuresiDk
    }

    class Personel {
        -String personelNo
        -String departman
    }

    class RandevuIslemi {
        <<abstract>>
        +calistir(RandevuIslemBaglami) Randevu
        #yetkiKontrolEt(RandevuIslemBaglami)* void
        #dogrula(RandevuIslemBaglami)* void
        #islemiUygula(RandevuIslemBaglami)* Randevu
        #olayOlustur(RandevuIslemBaglami, Randevu)* RandevuOlayi
    }

    class RandevuOlusturmaIslemi
    class RandevuSaatiGuncellemeIslemi
    class RandevuDurumGuncellemeIslemi
    class RandevuIptalIslemi

    class RandevuDurumuState {
        <<interface>>
        +tamamla(Randevu, String)
        +gelmediIsaretle(Randevu, String)
        +iptalEt(Randevu, String)
        +saatGuncelle(Randevu, LocalDate, LocalTime, LocalTime)
    }

    class SlotHesaplamaStratejisi {
        <<interface>>
        +musaitSlotlariHesapla(...) List~MusaitSlotDto~
    }

    class RandevuObserver {
        <<interface>>
        +guncelle(RandevuOlayi)
    }

    class RandevuYonetimFacade {
        +musaitSlotlariGetir(...)
        +randevuOlustur(...)
        +randevuSaatiGuncelle(...)
        +randevuDurumGuncelle(...)
        +randevuIptalEt(...)
    }

    BaseEntity <|-- Kullanici
    Kullanici <|-- Hasta
    Kullanici <|-- Doktor
    Kullanici <|-- Personel

    RandevuIslemi <|-- RandevuOlusturmaIslemi
    RandevuIslemi <|-- RandevuSaatiGuncellemeIslemi
    RandevuIslemi <|-- RandevuDurumGuncellemeIslemi
    RandevuIslemi <|-- RandevuIptalIslemi

    RandevuYonetimFacade --> RandevuIslemi
    RandevuYonetimFacade --> SlotHesaplamaStratejisi
    RandevuDurumGuncellemeIslemi --> RandevuDurumuState
    RandevuIslemi --> RandevuObserver : "RandevuOlayYoneticisi"
```

### 5.4. Sequence Diyagramı (Hasta Randevu Oluşturma İş Akışı)

```mermaid
sequenceDiagram
    actor Hasta
    participant UI as Web Arayüzü (hasta.js)
    participant Ctrl as RandevuController
    participant Facade as RandevuYonetimFacade
    participant Islem as RandevuOlusturmaIslemi
    participant Kural as SistemKuralYoneticisi (Singleton)
    participant Repo as RandevuRepository (MySQL)
    participant Obs as RandevuOlayYoneticisi (Observer)

    Hasta->>UI: Branş, doktor, tarih ve müsait saat seçer
    UI->>Ctrl: POST /api/randevular (Bearer Token)
    Ctrl->>Facade: randevuOlustur(...)
    Facade->>Islem: calistir(baglam)
    Islem->>Islem: yetkiKontrolEt(baglam)
    Islem->>Kural: randevuTarihSaatKuraliniDogrula()
    Islem->>Repo: Çalışma takvimi & çakışma kontrolü
    alt Çakışma veya çalışma saati dışı
        Islem-->>UI: 400 Bad Request (Açık hata mesajı)
    else Geçerli
        Islem->>Repo: save(randevu)
        Islem->>Obs: bildir(RandevuOlayi: OLUSTURULDU)
        Obs-->>Repo: Hasta, Doktor ve Sistem logu kaydet
        Facade-->>Ctrl: Randevu
        Ctrl-->>UI: 200 OK (Randevu JSON)
    end
```

---

## 6. Kurulum ve Çalıştırma Adımları (WampServer + VS Code)

### 1. Veritabanı Kurulumu (WampServer)
1. **WampServer**'ı başlatın ve sistem tepsisindeki ikonun yeşil olduğundan emin olun (MySQL çalışıyor olmalı).
2. Tarayıcıdan `http://localhost/phpmyadmin` adresine gidin (kullanıcı: `root`, şifre: boş).
3. **İçe Aktar (Import)** sekmesinden `database/hastane_randevu.sql` dosyasını seçip çalıştırın.  
   *(Bu işlem `hastane_randevu_db` veritabanını, 8 tabloyu ve örnek başlangıç verilerini oluşturur.)*
4. Eğer MySQL şifreniz veya portunuz farklıysa `src/main/resources/application.properties` dosyasındaki `spring.datasource.*` satırlarını güncelleyin.

### 2. Uygulamayı Çalıştırma (VS Code veya Terminal)
1. VS Code içinde `hastane-randevu-sistemi` klasörünü açın (**Extension Pack for Java** kurulu olmalıdır).
2. `HastaneRandevuApplication.java` dosyasını açıp **Run** butonuna basın veya terminalde çalıştırın:
   ```bash
   mvn spring-boot:run
   ```
3. Tarayıcıdan `http://localhost:8080` adresini açın.

### 3. Hazır Demo Hesapları (Tüm Şifreler: `123456`)

| Rol | Kullanıcı Adı | E-posta / Özel No |
| :--- | :--- | :--- |
| **Hasta** | `hasta.ayse` | `HST-2026-0001` |
| **Hasta** | `hasta.can` | `HST-2026-0002` |
| **Doktor** | `dr.ahmet` | `DR-101` (Dahiliye) |
| **Doktor** | `dr.elif` | `DR-102` (Kardiyoloji) |
| **Doktor** | `dr.murat` | `DR-103` (Göz Hastalıkları) |
| **Personel** | `personel` | `PRS-001` |

---

## 7. Ekip Üyeleri

| Ad Soyad | Öğrenci Numarası | GitHub Profili |
| :--- | :--- | :--- |
| Eda Erol | 1240505002 | `https://github.com/edaaerol` |
| Melek Naz Geçit | 1240505015 | `https://github.com/melejnazgecit` |
