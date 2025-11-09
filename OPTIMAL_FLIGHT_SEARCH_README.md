# Optimal Flight Search and Comparison

Bu proje, en uygun maliyetli uçuşları bulmak ve farklı tarihler/rotalar için sonuçları karşılaştırmak için geliştirilmiştir.

## Özellikler

### 1. En Uygun Maliyetli Uçuş Algoritması

`FlightOptimizer` sınıfı aşağıdaki algoritmaları içerir:

- **En Ucuz Uçuş**: Tüm uçuşlar arasından en düşük fiyatlı uçuşu bulur
- **En Ucuz Direkt Uçuş**: Sadece direkt uçuşlar arasından en düşük fiyatlı olanı bulur
- **Top N En Ucuz Uçuşlar**: En ucuz N uçuşu sıralı olarak döndürür
- **Optimal Uçuş (Ağırlıklı Algoritma)**: 
  - Fiyat ağırlığı (varsayılan: 0.7)
  - Direkt uçuş bonusu (varsayılan: 30.0)
  - Bağlantı sayısı cezası (her bağlantı için -10.0)
  - Maksimum bağlantı sayısı (varsayılan: 2)

### 2. Tekrarlanabilir Test Yapısı

Testler farklı tarihler ve rotalar için parametrik olarak çalıştırılabilir:

- Farklı rotalar: Istanbul -> Ankara, Istanbul -> Izmir, Istanbul -> Lefkosa, vb.
- Farklı tarihler: Her rota için farklı tarihler test edilebilir
- Otomatik karşılaştırma: Sonuçlar otomatik olarak JSON formatında kaydedilir

### 3. Sonuç Karşılaştırma

- JSON formatında sonuç saklama
- Farklı test çalışmalarını karşılaştırma
- Python scripti ile görselleştirme ve analiz

## Kullanım

### 1. Test Çalıştırma

#### Tek bir rota için:

```bash
gauge run specs/optimal-flight-search.spec --tags "optimal-flight-search"
```

#### Belirli bir test senaryosu için:

```bash
gauge run specs/optimal-flight-search.spec --tags "cost-analysis"
```

#### Tüm testleri çalıştırma:

```bash
gauge run specs/optimal-flight-search.spec
```

### 2. Sonuçlar

Test çalıştırıldıktan sonra aşağıdaki dosyalar oluşturulur:

#### JSON Sonuç Dosyaları

- `flight_results_<origin>_<destination>_<date>_<timestamp>.json`: Her test çalışması için detaylı sonuçlar
  - En ucuz uçuş
  - En ucuz direkt uçuş
  - Optimal uçuş (ağırlıklı algoritma)
  - Top 5 en ucuz uçuş
  - Fiyat istatistikleri (min, max, ortalama, medyan)
  - Tüm uçuşların listesi

#### Karşılaştırma Dosyaları

- `flight_comparison_<timestamp>.json`: İki test çalışması arasındaki karşılaştırma

### 3. Python ile Karşılaştırma ve Analiz

Tüm sonuçları karşılaştırmak ve görselleştirmek için:

```bash
python compare_flight_results.py
```

Bu script:

1. Tüm `flight_results_*.json` dosyalarını yükler
2. Rotaları, tarihleri ve fiyatları karşılaştırır
3. Görselleştirmeler oluşturur:
   - En ucuz uçuşlar karşılaştırması
   - Optimal uçuşlar karşılaştırması
   - Fiyat istatistikleri karşılaştırması
4. `flight_comparison_summary.json` dosyasına özet kaydeder

#### Çıktılar

- `flight_comparison_graphs/cheapest_flights_comparison.png`: En ucuz uçuşlar karşılaştırması
- `flight_comparison_graphs/optimal_flights_comparison.png`: Optimal uçuşlar karşılaştırması
- `flight_comparison_graphs/price_statistics_comparison.png`: Fiyat istatistikleri karşılaştırması
- `flight_comparison_summary.json`: Karşılaştırma özeti

## Test Senaryoları

### Senaryo 1: Istanbul -> Nicosia

```gauge
* Find optimal cost-effective flights for route from "Istanbul" to "Lefkosa" on "05.01.2026"
```

### Senaryo 2: Istanbul -> Ankara

```gauge
* Find optimal cost-effective flights for route from "Istanbul" to "Ankara" on "15.01.2026"
* Compare flight results with previous search results
```

### Senaryo 3: Istanbul -> Izmir

```gauge
* Find optimal cost-effective flights for route from "Istanbul" to "Izmir" on "20.01.2026"
* Compare flight results with previous search results
```

## Algoritma Detayları

### Optimal Uçuş Algoritması

Optimal uçuş, aşağıdaki kriterlere göre hesaplanır:

1. **Fiyat Skoru**: 
   - Normalize edilmiş fiyat (0-1 arası, 0 = en ucuz)
   - Skor = (1 - normalize_fiyat) * fiyat_ağırlığı * 100

2. **Direkt Uçuş Bonusu**: 
   - Direkt uçuşlar için +30.0 puan

3. **Bağlantı Cezası**: 
   - Her bağlantı için -10.0 puan

4. **Final Skor**: 
   - Fiyat skoru + Direkt uçuş bonusu - Bağlantı cezası

En yüksek skora sahip uçuş optimal uçuş olarak seçilir.

### Varsayılan Parametreler

- Fiyat ağırlığı: 0.7 (70%)
- Direkt uçuş bonusu: 30.0
- Maksimum bağlantı sayısı: 2

Bu parametreler `FlightOptimizer.findOptimalFlight()` metoduna geçirilerek özelleştirilebilir.

## Örnek Kullanım

### 1. Farklı Tarihler için Test

```bash
# İlk test
gauge run specs/optimal-flight-search.spec -s "Find optimal flights for Istanbul to Nicosia route"

# İkinci test (farklı tarih)
# specs/optimal-flight-search.spec dosyasında tarihi değiştirin
gauge run specs/optimal-flight-search.spec -s "Find optimal flights for Istanbul to Nicosia route"
```

### 2. Farklı Rotalar için Test

```bash
# Tüm rotaları test et
gauge run specs/optimal-flight-search.spec
```

### 3. Sonuçları Karşılaştır

```bash
# Tüm sonuçları karşılaştır ve görselleştir
python compare_flight_results.py
```

## JSON Sonuç Formatı

```json
{
  "origin": "Istanbul",
  "destination": "Ankara",
  "searchDate": "15.01.2026",
  "totalFlights": 25,
  "cheapestFlight": {
    "departureTime": "08:30",
    "arrivalTime": "10:15",
    "airlineName": "Turkish Airlines",
    "price": 450.0,
    "duration": "1h 45m",
    "connectionInfo": "Direkt",
    "isDirect": true,
    "connectionCount": 0
  },
  "cheapestDirectFlight": { ... },
  "optimalFlight": { ... },
  "top5CheapestFlights": [ ... ],
  "priceStatistics": {
    "min": 450.0,
    "max": 1200.0,
    "average": 675.5,
    "median": 650.0
  },
  "allFlights": [ ... ]
}
```

## Notlar

- Test sonuçları proje kök dizininde JSON dosyaları olarak kaydedilir
- Her test çalışması benzersiz bir timestamp ile kaydedilir
- Karşılaştırma yapmak için en az 2 test çalışması gerekir
- Python scripti tüm JSON dosyalarını otomatik olarak bulur ve karşılaştırır

## Bağımlılıklar

- Java 17+
- Gauge Framework
- Gson (JSON işleme)
- Python 3.x
- pandas
- matplotlib
- seaborn

## Sorun Giderme

### Test sonuçları bulunamıyor

- Testlerin başarıyla tamamlandığından emin olun
- JSON dosyalarının proje kök dizininde olduğunu kontrol edin

### Karşılaştırma çalışmıyor

- En az 2 test çalışması yapıldığından emin olun
- JSON dosyalarının doğru formatta olduğunu kontrol edin

### Python scripti hata veriyor

- Gerekli Python paketlerinin yüklü olduğundan emin olun: `pip install -r requirements.txt`
- JSON dosyalarının geçerli olduğunu kontrol edin


