# Flight Data Analysis

Bu proje, Istanbul-Nicosia uçuş verilerini toplar, analiz eder ve görselleştirir.

## Adımlar

### 1. Uçuş Verilerini Toplama

Test'i çalıştırarak uçuş verilerini CSV'ye kaydedin:

```bash
# Gauge test'ini çalıştır
gauge run specs/analysis.spec
```

Bu, `flight_data.csv` dosyasını oluşturur. Bu dosya şu sütunları içerir:
- Kalkış Saati
- Varış Saati
- Havayolu Adı
- Fiyat
- Uçuş Süresi
- Bağlantı Bilgisi

### 2. Python Analizi

Python scriptini çalıştırmadan önce gerekli kütüphaneleri yükleyin:

```bash
pip install -r requirements.txt
```

Ardından analiz scriptini çalıştırın:

```bash
python analyze_flight_data.py
```

### 3. Çıktılar

Script şunları oluşturur:

1. **Console Çıktısı**: Havayoluna göre fiyat istatistikleri
2. **Grafikler** (`flight_analysis_graphs/` klasöründe):
   - `average_price_by_airline.png`: Havayoluna göre ortalama fiyat grafiği
   - `price_distribution_by_airline.png`: Havayoluna göre fiyat dağılımı (box plot)
   - `price_density_by_airline.png`: Havayoluna göre fiyat yoğunluk grafiği (violin plot)
   - `count_and_price_by_airline.png`: Uçuş sayısı ve ortalama fiyat karşılaştırması
   - `price_statistics_table.png`: Detaylı istatistik tablosu
3. **Isı Haritaları (Heatmaps)** (`flight_analysis_graphs/` klasöründe):
   - `price_heatmap_time_periods.png`: Havayolu ve zaman dilimi (6 saatlik aralıklar) - Fiyat dağılımı
   - `price_heatmap_detailed_time_periods.png`: Havayolu ve zaman dilimi (3 saatlik aralıklar) - Detaylı fiyat dağılımı
   - `flight_count_heatmap_time_periods.png`: Havayolu ve zaman dilimi - Uçuş sayısı dağılımı
   - `price_heatmap_with_counts.png`: Havayolu ve zaman dilimi - Fiyat ve uçuş sayısı kombinasyonu
4. **CSV Çıktısı**: `airline_price_analysis.csv` - Havayoluna göre fiyat analizi

### 4. Isı Haritası (Heatmap) Özellikleri

Isı haritaları, gün boyunca farklı zaman dilimlerindeki fiyat dağılımını görselleştirir:

- **6 Saatlik Aralıklar**: 
  - 00:00-06:00 (Gece)
  - 06:00-12:00 (Sabah)
  - 12:00-18:00 (Öğleden Sonra)
  - 18:00-24:00 (Akşam)

- **3 Saatlik Aralıklar** (Detaylı):
  - 00:00-03:00, 03:00-06:00, 06:00-09:00, 09:00-12:00
  - 12:00-15:00, 15:00-18:00, 18:00-21:00, 21:00-24:00

- **Renk Kodlaması**: Daha koyu renkler daha yüksek fiyatları gösterir (YlOrRd colormap)
- **Annotasyonlar**: Her hücrede ortalama fiyat ve/veya uçuş sayısı gösterilir

## Analiz İçeriği

Script şu analizleri yapar:

- **Havayoluna göre fiyat analizi**: Ortalama, medyan, minimum, maksimum fiyat ve standart sapma
- **Görselleştirmeler**: Çeşitli grafik türleri ile fiyat dağılımı ve karşılaştırmaları
- **İstatistiksel özet**: Her havayolu için detaylı istatistikler

## Notlar

- CSV dosyası test çalıştırıldıktan sonra proje kök dizininde oluşturulur
- Python scripti UTF-8 encoding kullanır (Türkçe karakter desteği için)
- Grafikler yüksek çözünürlükte (300 DPI) kaydedilir

