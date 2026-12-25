================================================================================

              ŞEHİRLERARASI OTOBÜS BİLET SATIŞ VE YÖNETİM SİSTEMİ

================================================================================



1. PROJE HAKKINDA

--------------------------------------------------------------------------------

Bu proje, şehirlerarası otobüs seferlerinin yönetilmesini, yolcuların sefer
sorgulayıp koltuk seçerek bilet satın alabilmesini ve bilet iade işlemlerinin
kural tabanlı yürütülmesini sağlayan Java tabanlı bir uygulamadır.


Uygulama hem Konsol (CLI) hem de Swing Grafiksel Kullanıcı Arayüzü (GUI)
üzerinden birebir aynı menü seçenekleriyle çalışmaktadır.



2. SİSTEM GEREKSİNİMLERİ

--------------------------------------------------------------------------------

- Java Development Kit (JDK) 17 veya üzeri
- Herhangi bir harici kütüphane gerektirmez.

3. PROJE DİZİN VE PAKET YAPISI

--------------------------------------------------------------------------------

OtobusBiletSistemi/

├── README.txt                  -> Proje kullanım ve derleme kılavuzu

├── veri/                       -> Kalıcı verilerin tutulduğu metin dosyaları

│   ├── tasitlar.txt            -> Kayıtlı otobüs ve lüks otobüs verileri

│   ├── seferler.txt            -> Aktif sefer kayıtları

│   ├── yolcular.txt            -> Kayıtlı yolcu bilgileri

│   ├── biletler.txt            -> Satılan biletler (iptal edilenler dahil)

│   ├── ozet.txt                -> Toplam iade tutarı özeti

│   └── islem_gecmisi.txt       -> Tüm sefer, satış ve iade işlemlerinin günlüğü

└── src/

    ├── app/

    │   └── OtobusBiletUygulamasi.java  -> Ana giriş noktası (main) ve konsol menüleri

    ├── arayuz/

    │   ├── Bildirilebilir.java         -> SMS/bildirim sözleşmesi (interface)

    │   ├── IadeEdilebilir.java         -> Bilet iade kuralları sözleşmesi (interface)

    │   └── Ucretlendirilebilir.java    -> Fiyat ve indirim hesabı sözleşmesi (interface)

    ├── exception/

    │   ├── BiletBulunamadiException.java

    │   ├── GecersizDegerException.java

    │   ├── IadeEdilemezException.java

    │   ├── KoltukDoluException.java

    │   ├── SeferBulunamadiException.java

    │   ├── SeferKalkmisException.java

    │   └── YetersizOdemeException.java

    ├── gui/

    │   └── AnaPencere.java             -> Java Swing pencere arayüzü

    ├── model/

    │   ├── Bilet.java                  -> Soyut temel bilet sınıfı

    │   ├── BiletTuru.java              -> Bilet türleri ve indirim oranları (enum)

    │   ├── KoltukDurumu.java           -> BOŞ, REZERVE, DOLU durumları (enum)

    │   ├── LuksOtobus.java             -> Lüks otobüs sınıfı (Otobus alt sınıfı)

    │   ├── OgrenciBilet.java           -> Öğrenci bileti (StandartBilet alt sınıfı)

    │   ├── Otobus.java                 -> Standart otobüs sınıfı (Tasit alt sınıfı)

    │   ├── PromosyonBilet.java         -> İade edilemeyen kampanyalı bilet sınıfı (+65 Yaş insanlar için)

    │   ├── Sefer.java                  -> Sefer, koltuk dizisi ve sıralama kuralları

    │   ├── StandartBilet.java          -> İndirimsiz standart bilet sınıfı

    │   ├── Tasit.java                  -> Soyut temel taşıt sınıfı

    │   └── Yolcu.java                  -> Yolcu bilgileri ve TC maskeleme (KVKK)

    ├── service/

    │   ├── BiletSistemi.java           -> Singleton merkezi iş mantığı yöneticisi

    │   ├── GiseThread.java             -> Gişe satış kanalı (Thread)

    │   └── OnlineSatisGorevi.java      -> Web/Mobil satış kanalı (Runnable)

    └── util/

        ├── Depo.java                   -> Generic veri deposu (<T extends Comparable<T>>)

        ├── DosyaIslemleri.java         -> Dosya okuma, yazma ve satır sayma işlemleri

        ├── GirdiOkuyucu.java           -> Hata toleranslı konsol girdi okuyucu

        └── Hesaplayici.java            -> Mesafe matrisi ve generic hesaplamalar


4. DERLEME VE ÇALIŞTIRMA
--------------------------------------------------------------------------------
ÖNEMLİ: Program verilerini "veri/" klasörüne yazar ve oradan okur. Bu yüzden
programı her zaman proje ana klasöründen (OtobusBiletSistemi/) çalıştırın.
"veri/" klasörü yoksa program kendisi oluşturur ve örnek otobüs ve seferleri
bugünün tarihine göre hazırlar.
IntelliJ IDEA ile
  1) File > Open ile proje ana klasörünü açın.
  2) src klasörüne sağ tıklayıp Mark Directory as > Sources Root seçin.
  3) File > Project Structure > Project bölümünde SDK olarak JDK 17 veya üzerini seçin.
  4) src/app/OtobusBiletUygulamasi.java dosyasını açıp main metodunun yanındaki yeşil Run düğmesine basın.


5. KULLANIM
--------------------------------------------------------------------------------
5.1 Arayüz seçimi

Program açılınca "1) Konsol" ya da "2) Pencere (arayüz)" seçilir.

5.2 Giriş

Yolcu girişi    : 11 haneli TC kimlik numarası girilir. Kayıtlı değilse ad, soyad, yaş ve isteğe bağlı telefon sorulur.

Yönetici girişi : Kullanıcı adı admin, şifre admin123.

3 hatalı denemede program kapanır.

5.3 Yolcu menüsü
  1) Seferleri listele
  2) Sefer ara (nereden, nereye, isteğe bağlı tarih; örnek: 25.12.2026)
  3) Seferleri sırala (fiyata, süreye ya da kalkış saatine göre)
  4) Koltuk planını göster
  5) Bilet al
  6) Bilet iptal / iade
  7) Biletlerimi göster
  0) Çıkış

5.4 Yönetici menüsü
  1) Sefer ekle (tarih örneği: 25.12.2026 14:30)
  2) Seferleri listele
  3) Koltuk planını göster
  4) Gelir raporu
  5) Eş zamanlı satış simülasyonu (2 gişe ve 2 online kanal aynı anda satar)
  6) Şehirler arası mesafe tablosu
  7) Veri dosyası kayıt sayıları
  0) Çıkış

5.5 Bilet alma
  1) Sefer numarası girilir. Kalkmış seferlere bilet satılmaz.
  2) Koltuk numarası girilir. Dolu koltuk seçilirse başka koltuk istenir.
  Koltuk 10 dakika ayrılır; bu sürede ödeme yapılmazsa boşa çıkar.
  3) Bilet türü seçilir:

Standart           indirimsiz

Öğrenci            %20 indirimli (okul adı istenir)

Promosyon / Yaşlı  %35 indirimli, iade edilemez


  4) Ödenen tutar girilir. Eksik ödemede tutar yeniden istenir, fazla ödemede para üstü gösterilir.
   0 girilirse satıştan vazgeçilir.


5.6 Bilet iadesi

Bilet numarası girilir ve onay verilir. İade tutarı kalkışa kalan süreye göre hesaplanır:
Standart bilet : 24 saatten fazla kala %90, 6-24 saat kala %50,6 saatten az kala iade edilemez.
Öğrenci bileti : ayrıca 3-6 saat kala %30, 3 saatten az kala iade edilemez.
Promosyon : iade edilemez.
5.7 Pencere (arayüz)

Giriş bilgileri küçük pencerelerle sorulur. Girişten sonra solda menü
butonları çıkar; her buton gerekli bilgiyi sorar ve sonucu sağdaki alana yazar.
 "0) Çıkış" butonu ya da pencereyi kapatmak verileri kaydeder.


NOT
--------------------------------------------------------------------------------
Program açılırken "veri/" klasöründeki dosyaları okur, çıkışta güncel verileri
aynı dosyalara yazar. Teslim paketinde derlenmiş .class dosyaları (bin/
klasörü) yoktur; program yukarıdaki adımlarla derlenir.
