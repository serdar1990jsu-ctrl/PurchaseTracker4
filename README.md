# Satın Alma Takip (Purchase & Supplier Account Manager)

İnşaat sektöründe satın alma departmanında çalışan personelin günlük satın alma, mağaza hesapları, malzeme, fatura, ödeme ve borç takibi işlemlerini telefonundan yönetebileceği profesyonel bir Android uygulaması.

## 🎯 Özellikler

### 📋 Mağaza / Tedarikçi Yönetimi
- Mağaza ekleme, düzenleme, silme
- Her mağazanın ayrı hesabı (TMT ve USD ayrı ayrı)
- Mağaza detay sayfasında: toplam alışveriş, toplam ödeme, kalan borçlar, fazla ödeme durumu
- Alışveriş ve ödeme geçmişi
- Fiş/fatura kayıtları

### 🛒 Alışveriş ve Fiş Oluşturma
- Mağaza seçimi, fiş numarası, tarih, para birimi
- **Bir fişe sınırsız malzeme ekleme**
- Her malzeme: ad, miktar, birim, birim fiyat, otomatik hesaplanan toplam
- Fiş genel toplamı otomatik hesaplama
- Fiş fotoğrafı ekleme (kamera/galeri)
- Kaydedilmiş fişleri düzenleme/silme (bakiye otomatik güncellenir)

### 📦 Malzeme Kataloğu
- Excel (XLSX) dosyasından toplu malzeme içe aktarma
- Tekrar eden malzemeleri atlama
- Malzeme arama, düzenleme, silme
- Fiş oluştururken malzeme adı yazıldığında otomatik öneri (autocomplete)
- Manuel malzeme ekleme

### 💱 Para Birimleri ve Döviz Kuru
- **TMT (Türkmenistan Manatı)** ve **USD (Amerikan Doları)** desteği
- Her işlem kendi para biriminde kaydedilir
- **Manuel kur girişi** - her işlem için ayrı kur
- Eski işlemlerin kuru sonradan değişmez
- Orijinal tutar, para birimi, işlem kuru, hesaplanan karşılık, tarih saklanır

### 💰 Ödeme ve Borç Kapatma Sistemi
- Mağazaya yapılan ödemeleri kaydetme
- **Çapraz para birimi ödemeleri**: USD borcunu TMT ile, TMT borcunu USD ile ödeyebilme
- Ödeme tutarı, para birimi, hangi borç kapatılacak, kullanılan kur
- Fazla ödeme/alacak durumu takibi
- Ödeme geçmişinde tarih, tutar, para birimi, kur görünür
- Eski kayıtlar silinmez/değişmez, geçmişten yeniden hesaplanabilir

### 📸 Fiş Fotoğrafı ve Kamera
- Uygulama içinden kamera açma ve fiş fotoğrafı çekme
- Galeriden fotoğraf seçme
- **Bir fişe birden fazla fotoğraf ekleme**
- Fotoğraflar uygulama depolama alanında saklanır
- Fiş silinirse fotoğraflar da kontrolle silinir

### 📊 Excel Dışa Aktarma ve Raporlama
- Tüm mağazalar, mağaza bazında alışverişler, malzeme detayları, fiş tarihleri, ödemeler, kurlar, kalan borçlar, fazla ödemeler
- Her mağazayı ayrı Excel raporu olarak dışa aktarma
- Dosyaları telefona kaydetme ve paylaşma

### 📑 Mağaza Hesap Raporu (Ekstre)
- Tarih, işlem türü, tutar, para birimi, kur, TMT karşılığı
- Rapor sonunda: TMT/USD borç bakiyesi, fazla ödeme, toplam alışveriş/ödeme sayısı

### 💾 Yedekleme ve Veri Güvenliği
- Yerel veritabanı (Room/SQLite) - çevrimdışı çalışır
- Veritabanı yedekleme (ZIP), fotoğraflar dahil
- Yedek dosyasını dışa aktarma ve paylaşma
- Yedekten geri yükleme
- Telefon değiştirildiğinde verileri taşıma

### 🔮 Geleceğe Hazır Mimarisi
- Çok kullanıcılı sistem için hazır altyapı
- İnternet bağlantısı zorunlu değil
- Hilt ile Dependency Injection
- Clean Architecture (Data/Domain/Presentation katmanları)

## 🛠 Teknik Detaylar

| Teknoloji | Sürüm |
|-----------|-------|
| Kotlin | 1.9.22 |
| Jetpack Compose | 2024.04.01 (Material3) |
| Room Database | 2.6.1 |
| Hilt (DI) | 2.48 |
| Navigation | 2.7.6 |
| Coroutines | 1.7.3 |
| Apache POI (Excel) | 5.2.5 |
| Coil (Image Loading) | 2.5.0 |
| Okio | 3.5.0 |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 34 (Android 14) |

## 📱 Ekranlar

1. **Ana Sayfa** - Özet istatistikler, son işlemler, borçlu mağazalar, hızlı işlem butonları
2. **Mağazalar** - Mağaza listesi, arama, ekleme, detay görüntüleme
3. **Mağaza Detayı** - Hesap ekstresi, bakiye özeti, işlem geçmişi
4. **Yeni Alışveriş** - Fiş oluşturma, malzeme ekleme, fotoğraf, kaydetme
5. **Ödemeler** - Ödeme girişi, çapraz kur hesaplama, kaydetme
6. **Malzeme Listesi** - Katalog, arama, Excel içe/dışa aktarma
7. **Hesap Raporları** - Mağaza seçimi, tarih aralığı, detaylı ekstre
8. **Excel İşlemleri** - Çeşli dışa aktarma seçenekleri
9. **Yedekleme** - Yedek oluşturma, listeleme, geri yükleme, silme
10. **Ayarlar** - Varsayılan TMT kuru, tema seçimi (Açık/Koyu/Sistem)

## 🚀 Kurulum ve Derleme

### Android Studio / CodeAssist ile:

1. Projeyi açı: `File > Open > PurchaseTracker klasörünü seç`
2. Gradle sync bekle
3. `Build > Make Project` (Ctrl+F9)
4. `Build > Build Bundle(s) / APK(s) > Build APK(s)`
5. APK dosyası: `app/build/outputs/apk/debug/app-debug.apk`

### Command Line:

```bash
# Linux/Mac
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

APK konumu: `app/build/outputs/apk/debug/app-debug.apk`

## 📦 Proje Yapısı

```
PurchaseTracker/
├── app/
│   ├── src/main/
│   │   ├── java/com/purchasetracker/
│   │   │   ├── data/           # Veri katmanı
│   │   │   │   ├── entity/     # Room entity'leri
│   │   │   │   ├── dao/        # Data Access Objects
│   │   │   │   ├── database/   # Room veritabanı
│   │   │   │   ├── repository/ # Repository'ler
│   │   │   │   └── converter/  # Type converter'lar
│   │   │   ├── domain/         # Domain katmanı
│   │   │   │   ├── model/      # Domain modelleri
│   │   │   │   └── usecase/    # Use case'ler (iş mantığı)
│   │   │   ├── presentation/   # UI katmanı
│   │   │   │   ├── ui/         # Compose ekranları
│   │   │   │   ├── viewmodel/  # ViewModel'ler
│   │   │   │   └── navigation/ # Navigation graph
│   │   │   ├── util/           # Yardımcı sınıflar
│   │   │   │   ├── currency/   # Para birimi işlemleri
│   │   │   │   ├── excel/      # Excel import/export
│   │   │   │   ├── backup/     # Yedekleme
│   │   │   │   ├── camera/     # Kamera işlemleri
│   │   │   │   └── permission/ # İzinler
│   │   │   └── di/             # Hilt modülleri
│   │   ├── res/                # Kaynaklar
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

## 🔐 İzinler

Uygulama şu izinleri ister:
- `CAMERA` - Fiş fotoğrafı çekmek için
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` - Galeriden fotoğraf seçmek için
- `WRITE_EXTERNAL_STORAGE` (API 28 ve altı) - Dosya kaydetmek için
- `MANAGE_EXTERNAL_STORAGE` - Yedek dosyalarına erişim için

## 💡 Kullanım İpuçları

1. **İlk kullanımda**: Ayarlar > Varsayılan TMT Kuru'nu güncelleyin (örn: 19.0)
2. **Mağaza ekleyin**: Mağazalar sekmesinden "+" butonu ile
3. **Alışveriş yapın**: "Yeni Alışveriş" > Mağaza seç > Malzemeleri ekle > Kaydet
4. **Ödeme yapın**: "Ödemeler" > Mağaza seç > Tutar, para birimleri ve kur gir > Kaydet
5. **Malzeme kataloğu**: Excel'den içe aktarın veya manuel ekleyin
6. **Düzenli yedek alın**: Yedekleme sekmesinden "Yedek Oluştur" > Dosyayı paylaşın/kaşılayın

## 🐛 Bilinen Sınırlamalar

- İlk sürüm tek cihazda, çevrimdışı çalışır
- Çoklu kullanıcı / bulut senkronizasyonu henüz yok (mimari hazır)
- Excel içe aktarma sadece XLSX formatını destekler
- Para hesaplamalarında BigDecimal kullanılır (hassasiyet için)

## 📄 Lisans

Bu proje özel kullanım için geliştirilmiştir.

## 🤝 Destek

Sorunlar için GitHub Issues kullanın veya geliştirici ile iletişime geçin.

---

**Not**: Bu uygulama gerçek satın alma departmanı işlerinde günlük kullanılmak üzere tasarlanmıştır. Tüm hesaplamalar BigDecimal ile yapılır, veriler Room veritabanında kalıcı olarak saklanır, uygulama kapanınca/telefon yeniden başlatılınca veriler kaybolmaz.