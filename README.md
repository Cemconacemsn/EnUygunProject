# Enuygun Test Automation Framework

Bu proje, Enuygun web sitesi için Gauge framework kullanılarak geliştirilmiş kapsamlı bir test otomasyon projesidir. Proje, web UI testleri, API testleri, uçuş verisi analizi ve optimal uçuş arama algoritmaları içermektedir.

## 🚀 Özellikler

### 1. Web UI Testleri
- **Uçuş Arama Testleri**: Rota seçimi, tarih filtreleme, zaman aralığı filtreleme
- **Ödeme Servis Ücreti Testleri**: Paket seçimi, ekstra hizmetler, fiyat doğrulama
- **Uçuş Verisi Analizi**: Uçuş verilerinin CSV'ye aktarılması ve analizi

### 2. API Testleri
- **PetStore API CRUD İşlemleri**: Create, Read, Update, Delete operasyonları
- **Negatif Test Senaryoları**: Hata durumlarının test edilmesi
- **Response Time Validation**: API yanıt süresi doğrulaması

### 3. Veri Analizi ve Görselleştirme
- **CSV Veri Export**: Uçuş verilerinin CSV formatında kaydedilmesi
- **Python Analiz Scriptleri**: Pandas, Matplotlib, Seaborn ile veri analizi
- **Grafik Oluşturma**: Fiyat dağılımı, havayolu karşılaştırmaları, ısı haritaları

### 4. Optimal Uçuş Arama
- **En Ucuz Uçuş Algoritması**: Fiyat bazlı uçuş seçimi
- **Optimal Uçuş Algoritması**: Fiyat, direkt uçuş, bağlantı sayısına göre ağırlıklı skorlama
- **Sonuç Karşılaştırma**: Farklı test çalışmalarının karşılaştırılması

## 📋 Gereksinimler

### Temel Gereksinimler
- **Java 17** veya üzeri
- **Maven 3.6+**
- **Gauge Framework**
- **Chrome, Firefox veya Edge** tarayıcılarından biri
- **Python 3.x** (veri analizi için)
- **pip** (Python paket yöneticisi)

### Python Kütüphaneleri
- pandas >= 1.5.0
- matplotlib >= 3.5.0
- seaborn >= 0.12.0
- numpy >= 1.21.0

## 🛠️ Kurulum

### 1. Gauge Framework Kurulumu

#### macOS
```bash
brew install gauge
```

#### Linux
```bash
curl -SsL https://downloads.gauge.org/stable | sh
```

#### Windows
[Gauge resmi sitesinden](https://gauge.org/get-started/) indirip kurun.

### 2. Gauge Java Plugin Kurulumu

```bash
gauge install java
```

### 3. Gauge HTML Report Plugin Kurulumu

```bash
gauge install html-report
```

### 4. Proje Bağımlılıklarını Yükleme

```bash
mvn clean install
```

### 5. Python Bağımlılıklarını Yükleme

```bash
pip install -r requirements.txt
```

## 📁 Proje Yapısı

```
Deneme2-reportcase/
├── specs/                          # Test specification dosyaları (.spec)
│   ├── analysis.spec              # Uçuş verisi analizi testleri
│   ├── flight-search/             # Uçuş arama testleri
│   │   ├── flight-search.spec
│   │   └── flight-search.cpt
│   ├── payment-servise-fee/       # Ödeme servis ücreti testleri
│   │   ├── payment-service-fee.spec
│   │   └── payment-servise-fee.cpt
│   └── api-testing/               # API testleri
│       ├── pet-store.spec
│       └── pet-store.cpt
├── src/
│   └── test/
│       └── java/
│           └── com/
│               └── enuygun/
│                   ├── model/              # Veri modelleri
│                   │   ├── Flight.java
│                   │   └── Pet.java
│                   ├── step_impl/          # Step implementation dosyaları
│                   │   ├── BaseSteps.java
│                   │   ├── Driver.java
│                   │   ├── FlightSearchSteps.java
│                   │   ├── NavigationSteps.java
│                   │   ├── PaymentServiceFeeSteps.java
│                   │   └── PetStoreSteps.java
│                   └── utils/              # Yardımcı sınıflar
│                       ├── FlightOptimizer.java
│                       ├── LocatorReader.java
│                       ├── TestLogger.java
│                       └── TestReporter.java
├── env/                            # Environment konfigürasyonları
│   └── default/
│       └── java.properties
├── libs/                           # Ek Java kütüphaneleri
├── logs/                           # Test log dosyaları
├── reports/                        # Test raporları (HTML)
├── analyze_flight_data.py         # Uçuş verisi analiz scripti
├── compare_flight_results.py      # Uçuş sonuçlarını karşılaştırma scripti
├── requirements.txt               # Python bağımlılıkları
├── pom.xml                        # Maven konfigürasyonu
├── manifest.json                  # Gauge manifest dosyası
├── README.md                      # Bu dosya
├── FLIGHT_ANALYSIS_README.md      # Uçuş analizi detayları
└── OPTIMAL_FLIGHT_SEARCH_README.md # Optimal uçuş arama detayları
```

## 🧪 Test Senaryoları

### 1. Uçuş Arama Testleri

#### Temel Uçuş Arama ve Zaman Filtreleme
```bash
gauge run specs/flight-search/flight-search.spec --tags "flight-search,time-filter"
```

#### Fiyat Sıralama ve Havayolu Filtreleme
```bash
gauge run specs/flight-search/flight-search.spec --tags "flight-search,time-airline"
```

### 2. Ödeme Servis Ücreti Testleri

```bash
gauge run specs/payment-servise-fee/payment-service-fee.spec
```

Bu test şunları doğrular:
- FLEX paket seçimi
- Ekstra bagaj seçimi (15 kg)
- Standart destek seviyesi
- Bilet sigortası
- Seyahat sağlık iadesi
- Öncelikli iade garantisi
- Toplam fiyat doğrulaması

### 3. Uçuş Verisi Analizi

#### Veri Toplama
```bash
gauge run specs/analysis.spec
```

Bu test, Istanbul-Lefkosa rotası için uçuş verilerini toplar ve `flight_data.csv` dosyasına kaydeder.

#### Veri Analizi
```bash
python analyze_flight_data.py
```

Bu script şunları oluşturur:
- Havayoluna göre fiyat istatistikleri
- Fiyat dağılım grafikleri
- Isı haritaları (zaman dilimlerine göre fiyat dağılımı)
- `airline_price_analysis.csv` dosyası

Detaylar için `FLIGHT_ANALYSIS_README.md` dosyasına bakın.

### 4. API Testleri

#### PetStore API CRUD İşlemleri
```bash
gauge run specs/api-testing/pet-store.spec
```

#### Sadece Create İşlemleri
```bash
gauge run specs/api-testing/pet-store.spec --tags "create"
```

#### Negatif Testler
```bash
gauge run specs/api-testing/pet-store.spec --tags "negative"
```

### 5. Tüm Testleri Çalıştırma

```bash
gauge run specs
```

veya

```bash
mvn gauge:execute
```

## 🔧 Konfigürasyon

### Tarayıcı Seçimi

Tarayıcı, environment dosyasında veya environment variable ile belirlenebilir:

```bash
export BROWSER=chrome  # veya firefox, edge
gauge run specs
```

Veya `env/default/java.properties` dosyasında:
```properties
BROWSER=chrome
```

### Environment Seçimi

```bash
gauge run specs --env default
```

## 📊 Raporlama

Test sonuçları `reports/html-report/` klasöründe HTML formatında oluşturulur. Test çalıştıktan sonra bu klasördeki HTML dosyasını tarayıcıda açarak detaylı sonuçları görebilirsiniz.

```bash
# Raporu görüntüleme (macOS)
open reports/html-report/index.html

# Raporu görüntüleme (Linux)
xdg-open reports/html-report/index.html

# Raporu görüntüleme (Windows)
start reports/html-report/index.html
```

## 🎯 Optimal Uçuş Arama

Proje, en uygun maliyetli uçuşları bulmak için gelişmiş algoritmalar içerir:

### Algoritmalar

1. **En Ucuz Uçuş**: Tüm uçuşlar arasından en düşük fiyatlı uçuşu bulur
2. **En Ucuz Direkt Uçuş**: Sadece direkt uçuşlar arasından en düşük fiyatlı olanı bulur
3. **Top N En Ucuz Uçuşlar**: En ucuz N uçuşu sıralı olarak döndürür
4. **Optimal Uçuş (Ağırlıklı Algoritma)**:
   - Fiyat ağırlığı (varsayılan: 0.7)
   - Direkt uçuş bonusu (varsayılan: 30.0)
   - Bağlantı sayısı cezası (her bağlantı için -10.0)
   - Maksimum bağlantı sayısı (varsayılan: 2)

### Kullanım

```bash
# Optimal uçuş arama testleri
gauge run specs/optimal-flight-search.spec
```

Detaylar için `OPTIMAL_FLIGHT_SEARCH_README.md` dosyasına bakın.

## 📈 Veri Analizi ve Karşılaştırma

### Uçuş Sonuçlarını Karşılaştırma

Farklı test çalışmalarının sonuçlarını karşılaştırmak için:

```bash
python compare_flight_results.py
```

Bu script:
- Tüm `flight_results_*.json` dosyalarını yükler
- Rotaları, tarihleri ve fiyatları karşılaştırır
- Görselleştirmeler oluşturur
- `flight_comparison_summary.json` dosyasına özet kaydeder

## 🛠️ Yardımcı Araçlar

### TestLogger
Test adımlarını loglama için kullanılır.

### TestReporter
Test adımlarını raporlama için kullanılır.

### LocatorReader
Web element locator'larını JSON dosyasından okuma için kullanılır.

### FlightOptimizer
Optimal uçuş bulma algoritmalarını içerir.

## 🔍 Kullanılabilir Step'ler

### Navigasyon
- `Go to homepage` - Ana sayfaya git
- `Navigate to <url>` - Belirtilen URL'ye git
- `Navigate back` - Önceki sayfaya dön
- `Navigate forward` - Sonraki sayfaya git
- `Refresh page` - Sayfayı yenile

### Uçuş Arama
- `Select the outbound direction <origin> and the return direction <destination>` - Rota seçimi
- `Select departure date to <date>` - Gidiş tarihi seçimi
- `Select return date to <date>` - Dönüş tarihi seçimi
- `Search flights` - Uçuş arama
- `List flights with departure time between <startTime> and <endTime>` - Zaman aralığı filtreleme
- `Select <airline>` - Havayolu seçimi
- `Sort prices from lowest to highest` - Fiyat sıralama

### Ödeme ve Servis Ücreti
- `Flight selection from <origin> to <destination>` - Uçuş seçimi
- `Choose a <packageType> flight package` - Paket seçimi
- `Select <weight> kg additional luggage` - Ekstra bagaj seçimi
- `Select <supportLevel> support level` - Destek seviyesi seçimi
- `Ticket insurance selection <yes/no>` - Bilet sigortası seçimi
- `Travel health refund selection <yes/no>` - Seyahat sağlık iadesi seçimi
- `Priority return guarantee selection <yes/no>` - Öncelikli iade garantisi seçimi
- `Consistency of purchased services with the total price` - Fiyat doğrulama

### API Testleri
- `Create a record named <petName> in the <category> category with the status <status>, photo <photoUrl>, and tags <tags>` - Pet oluşturma
- `"<id>" idli animal information` - Pet bilgisi alma
- `"<id>" update the "<name>" and "<status>" of the animal` - Pet güncelleme
- `Delete the animal record with "<id>" IDs` - Pet silme

### Veri Analizi
- `Search for a one-way flight between <origin> and <destination>` - Tek yön uçuş arama
- `Set departure date to <date>` - Tarih ayarlama
- `Click search flights button` - Arama butonuna tıklama
- `Collect all flight data and save to CSV` - Uçuş verilerini CSV'ye kaydetme

## 🐛 Sorun Giderme

### WebDriver Hatası
Eğer WebDriver bulunamazsa, WebDriverManager otomatik olarak gerekli driver'ları indirecektir. İnternet bağlantınızın olduğundan emin olun.

### Gauge Komutları Bulunamıyor
Gauge'in PATH'e eklendiğinden emin olun:
```bash
which gauge
```

Eğer bulunamazsa, Gauge'i yeniden kurun veya PATH'e ekleyin.

### Testler Çalışmıyor
- Java sürümünüzü kontrol edin: `java -version` (Java 17+ olmalı)
- Maven bağımlılıklarının yüklendiğinden emin olun: `mvn dependency:resolve`
- Gauge plugin'inin yüklü olduğundan emin olun: `gauge --version`
- Gauge Java plugin'inin yüklü olduğundan emin olun: `gauge --version`

### Python Scriptleri Çalışmıyor
- Python sürümünüzü kontrol edin: `python --version` (Python 3.x olmalı)
- Gerekli paketlerin yüklü olduğundan emin olun: `pip install -r requirements.txt`
- CSV dosyasının mevcut olduğundan emin olun (test çalıştırıldıktan sonra oluşturulur)

### Test Sonuçları Bulunamıyor
- Testlerin başarıyla tamamlandığından emin olun
- JSON/CSV dosyalarının proje kök dizininde olduğunu kontrol edin
- Dosya izinlerini kontrol edin

## 📝 Yeni Step Ekleme

Yeni step'ler eklemek için `src/test/java/com/enuygun/step_impl/` klasöründe yeni bir Java sınıfı oluşturun veya mevcut sınıflara ekleyin:

```java
package com.enuygun.step_impl;

import com.thoughtworks.gauge.Step;

public class MySteps extends BaseSteps {
    
    @Step("My custom step with parameter <param>")
    public void myCustomStep(String param) {
        // Implementation
    }
}
```

## 🚀 Paralel Test Çalıştırma

Paralel test çalıştırmak için:

```bash
gauge run specs --parallel
```

Paralel çalıştırma için belirli sayıda thread belirlemek:

```bash
gauge run specs --parallel --nodes 4
```

## 📚 Ek Dokümantasyon

- **FLIGHT_ANALYSIS_README.md**: Uçuş verisi analizi detayları
- **OPTIMAL_FLIGHT_SEARCH_README.md**: Optimal uçuş arama algoritmaları ve kullanımı

## 🤝 Katkıda Bulunma

1. Yeni bir branch oluşturun
2. Değişikliklerinizi yapın
3. Testlerinizin çalıştığından emin olun
4. Pull request gönderin

## 📄 Lisans

Bu proje Enuygun tarafından geliştirilmiştir.

## 📞 İletişim

Sorularınız için lütfen proje yöneticisi ile iletişime geçin.
