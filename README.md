# Sinema Bilet Satış Sistemi

Nesne Tabanlı Programlama 3 / Görsel Programlama dersi grup projesi.
Java 17 + Swing + SQLite (JDBC) ile yazılmış masaüstü uygulaması.

## Çalıştırma

### IntelliJ IDEA ile (önerilen)
1. **File → Open** ile bu klasördeki `pom.xml` dosyasını seçip **Open as Project** deyin.
2. Sağ alttaki Maven bağımlılıkları indirilene kadar bekleyin (`sqlite-jdbc`).
3. `src/main/java/sinema/Main.java` dosyasını açıp `main` metodunun yanındaki ▶ düğmesine basın.

### Komut satırından (Maven kuruluysa)
```
mvn compile exec:java
```
Tek dosyalık çalıştırılabilir jar üretmek için:
```
mvn package
java -jar target/sinema-bilet-sistemi-1.0-jar-with-dependencies.jar
```

İlk çalıştırmada programın çalıştığı klasörde `sinema.db` oluşur; tablolar ve örnek veriler
otomatik eklenir. Sıfırdan başlamak için bu dosyayı silmeniz yeterli.

## Deneme hesapları

| Rol            | E-posta              | Şifre    | Giriş türü |
|----------------|----------------------|----------|------------|
| Yönetici       | admin@sinema.com     | admin123 | Personel   |
| Gişe görevlisi | gise@sinema.com      | gise123  | Personel   |
| Müşteri        | musteri@sinema.com   | 1234     | Müşteri    |

Giriş ekranındaki **Kayıt Ol** ile yeni müşteri de oluşturulabilir.

## Kim ne yapabilir?
- **Müşteri:** film → seans → koltuk seçer, bilet tipini seçip kredi kartıyla öder; *Biletlerim*
  sekmesinden biletlerini görür ve başlamamış seansların biletlerini iptal eder.
- **Gişe görevlisi:** bir müşteri seçip onun adına bilet satar (nakit veya kart). Sattığı her bilet
  için maaşına prim eklenir.
- **Yönetici:** film, salon ve seans ekler/günceller/siler; çalışanları ve maaşlarını görür;
  raporları (toplam satış, filme göre satış, bilet tipi dağılımı) inceler.

## Fiyat kuralları
Temel fiyat 150 TL.
- Tam: 150 TL
- Öğrenci: %30 indirim → 105 TL
- VIP: +75 TL → 225 TL
- Çocuk: %50 indirim → 75 TL (13+ filmlerde satılmaz)

## Paketler
| Paket     | İçerik |
|-----------|--------|
| `model`   | Kisi (abstract) → Musteri, Calisan (abstract) → GiseGorevlisi, Yonetici; Bilet (abstract) → Tam/Ogrenci/Vip/CocukBilet; Odeme (abstract) → NakitOdeme, KrediKartiOdeme; Film, Salon, Koltuk, Seans |
| `arayuz`  | IOdenebilir, IIptalEdilebilir, IIndirimli |
| `dao`     | Tüm SQL burada (PreparedStatement + try-with-resources) |
| `servis`  | İş kuralları: GirisServisi, SatisServisi, RaporServisi, YonetimServisi |
| `ui`      | Swing ekranları (SQL içermez) |

## Veritabanı notları
- Koltuk doluluğu salonda değil, **seans bazında** `bilet` tablosundan hesaplanır.
- Aynı seansta aynı koltuk iki kez satılamaz: servis kontrolünün yanında
  `UNIQUE(seans_id, koltuk_sira, koltuk_no) WHERE iptal_mi = 0` indeksi vardır.
  İptal edilen biletin koltuğu yeniden satılabilir.
- Bilet ve ödeme kaydı tek bir transaction içinde yapılır.
- `bilet` tablosunda, gişe primini hesaplamak için ek olarak `satan_personel_id` kolonu vardır.
