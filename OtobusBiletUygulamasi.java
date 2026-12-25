package app;
import exception.*;
import gui.AnaPencere;
import model.*;
import service.BiletSistemi;
import util.DosyaIslemleri;
import util.GirdiOkuyucu;
import util.Hesaplayici;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.SwingUtilities;
/**
 * Programın ana sınıfı. Giriş ekranını ve menüleri gösterir.
 * Asıl işleri BiletSistemi'ne yaptırır.
 * Hatalı girişlerde kullanıcı menüye atılmaz, aynı adım tekrar sorulur.
 */
public class OtobusBiletUygulamasi {

    // Yönetici giriş bilgileri sabit olduğu için static final
    private static final String ADMIN_KULLANICI = "admin";
    private static final String ADMIN_SIFRE = "admin123";
    private static final int GIRIS_HAKKI = 3;
    private static final BiletSistemi sistem = BiletSistemi.getInstance();
    private static final GirdiOkuyucu girdi = new GirdiOkuyucu();
    // Giriş yapan yolcu (yönetici girişinde boş kalır)
    private static Yolcu aktifYolcu;
    /**
     * Programın başladığı yer. Önce konsol mu pencere mi kullanılacağını sorar.
     * @param args kullanılmıyor
     */
    public static void main(String[] args) {
        System.out.println("===== ŞEHİRLERARASI OTOBÜS BİLET SİSTEMİ =====");
        System.out.println("1) Konsol");
        System.out.println("2) Pencere (arayüz)");
        int arayuz = girdi.sayiOku("Seçiminiz: ", 1, 2);
        if (arayuz == 2) {
            // Pencere Swing'in kendi iş parçacığında açılır; kapanırken verileri kaydeder
            SwingUtilities.invokeLater(() -> new AnaPencere().setVisible(true));
            return;
        }
        System.out.println("1) Yolcu girişi");
        System.out.println("2) Yönetici girişi");
        int girisTuru = girdi.sayiOku("Seçiminiz: ", 1, 2);

        if (girisTuru == 1) {
            aktifYolcu = yolcuGirisi();
            yolcuMenusu();
        } else {
            if (!yoneticiGirisi()) {
                System.out.println(GIRIS_HAKKI + " kez hatalı giriş yapıldı. Program kapatılıyor.");
                return;
            }
            adminMenusu();
        }
        sistem.verileriKaydet();
        System.out.println("Veriler kaydedildi. İyi yolculuklar!");
    }

    /**
     * Yönetici kullanıcı adı ve şifresini kontrol eder (pencere de bunu kullanır).
     * @param kullanici girilen kullanıcı adı
     * @param sifre girilen şifre
     * @return ikisi de doğruysa true
     */
    public static boolean yoneticiBilgileriDogruMu(String kullanici, String sifre) {
        return ADMIN_KULLANICI.equals(kullanici) && ADMIN_SIFRE.equals(sifre);
    }

    // ===================== GİRİŞ =====================
    /**
     * Yolcunun TC'sini sorar. Kayıtlıysa bilgilerini getirir, değilse yeni kayıt oluşturur.
     * @return giriş yapan yolcu
     */
    private static Yolcu yolcuGirisi() {
        while (true) {
            String tc = girdi.metinOku("TC kimlik no: ");
            if (!tc.matches("[0-9]{11}")) {
                System.out.println("TC kimlik numarası 11 haneli olmalı ve sadece rakamlardan oluşmalı.");
                continue; // TC'yi tekrar sor
            }
            Yolcu kayitli = sistem.yolcuBul(tc);
            if (kayitli != null) {
                System.out.println("Hoş geldiniz " + kayitli.adSoyad() + "!");
                return kayitli;
            }
            System.out.println("Sistemde kaydınız yok, lütfen bilgilerinizi girin.");
            try {
                String ad = girdi.metinOku("Ad: ");
                String soyad = girdi.metinOku("Soyad: ");
                int yas = girdi.sayiOku("Yaş: ", 0, 120);
                String telefon = girdi.istegeBagliMetinOku("Telefon (SMS için, boş bırakabilirsiniz): ");
                Yolcu yeni = new Yolcu(tc, ad, soyad, yas, telefon);
                sistem.yolcuKaydet(yeni);
                System.out.println("Kaydınız oluşturuldu. Hoş geldiniz " + yeni.adSoyad() + "!");
                return yeni;
            } catch (GecersizDegerException e) {
                System.out.println(e.getMessage() + " Lütfen bilgileri tekrar girin.");
            }
        }
    }

    /**
     * Yönetici için kullanıcı adı ve şifre sorar, 3 hak verir.
     * @return giriş başarılıysa true
     */
    private static boolean yoneticiGirisi() {
        int kalanHak = GIRIS_HAKKI;
        do {
            String kullanici = girdi.metinOku("Kullanıcı adı: ");
            String sifre = girdi.metinOku("Şifre: ");

            // String karşılaştırmasında == değil equals kullanıyoruz
            if (kullanici.equals(ADMIN_KULLANICI) && sifre.equals(ADMIN_SIFRE)) {
                System.out.println("Giriş başarılı. Hoş geldiniz, yönetici.");
                return true;
            }

            kalanHak--;
            if (kalanHak > 0) {
                System.out.println("Kullanıcı adı ya da şifre hatalı. Kalan deneme hakkınız: " + kalanHak);
            }
        } while (kalanHak > 0);
        return false;
    }

    // ===================== MENÜLER =====================
    /**
     * Yolcu menüsünü gösterir, 0 seçilene kadar döner.
     */
    private static void yolcuMenusu() {
        int secim;
        do {
            System.out.println("\n========== ANA MENÜ ==========");
            System.out.println("1) Seferleri listele");
            System.out.println("2) Sefer ara");
            System.out.println("3) Seferleri sırala");
            System.out.println("4) Koltuk planını göster");
            System.out.println("5) Bilet al");
            System.out.println("6) Bilet iptal / iade");
            System.out.println("7) Biletlerimi göster");
            System.out.println("0) Çıkış");
            secim = girdi.sayiOku("Seçiminiz: ", 0, 7);

            switch (secim) {
                case 1:
                    seferleriListele();
                    break;
                case 2:
                    seferAra();
                    break;
                case 3:
                    seferleriSirala();
                    break;
                case 4:
                    koltukPlaniGoster();
                    break;
                case 5:
                    biletAl();
                    break;
                case 6:
                    biletIade();
                    break;
                case 7:
                    biletlerimiGoster();
                    break;
                case 0:
                    System.out.println("Çıkış yapılıyor...");
                    break;
                default:
                    System.out.println("Geçersiz seçim, lütfen menüdeki numaralardan birini girin.");
            }
        } while (secim != 0);
    }
    /**
     * Yönetici menüsünü gösterir, 0 seçilene kadar döner (8 maddeli).
     */
    private static void adminMenusu() {
        int secim;
        do {
            System.out.println("\n========== YÖNETİCİ MENÜSÜ ==========");
            System.out.println("1) Sefer ekle");
            System.out.println("2) Seferleri listele");
            System.out.println("3) Koltuk planını göster");
            System.out.println("4) Gelir raporu");
            System.out.println("5) Eş zamanlı satış simülasyonu");
            System.out.println("6) Şehirler arası mesafe tablosu");
            System.out.println("7) Veri dosyası kayıt sayıları");
            System.out.println("0) Çıkış");
            secim = girdi.sayiOku("Seçiminiz: ", 0, 7);

            switch (secim) {
                case 1:
                    seferEkle();
                    break;
                case 2:
                    seferleriListele();
                    break;
                case 3:
                    koltukPlaniGoster();
                    break;
                case 4:
                    System.out.println(sistem.gelirRaporu());
                    break;
                case 5:
                    System.out.println(sistem.simulasyonBaslat());
                    break;
                case 6:
                    Hesaplayici.mesafeTablosuYazdir();
                    break;
                case 7:
                    dosyaKayitlariniGoster();
                    break;
                case 0:
                    System.out.println("Çıkış yapılıyor...");
                    break;
                default:
                    System.out.println("Geçersiz seçim, lütfen menüdeki numaralardan birini girin.");
            }
        } while (secim != 0);
    }

    /**
     * Veri klasöründeki dosyaların satır sayılarını Scanner kullanarak listeler.
     */
    private static void dosyaKayitlariniGoster() {
        System.out.println("\n--- Kayıtlı Dosya İstatistikleri ---");
        System.out.println("Taşıt kayıt sayısı : " + DosyaIslemleri.satirSay("tasitlar.txt"));
        System.out.println("Sefer kayıt sayısı : " + DosyaIslemleri.satirSay("seferler.txt"));
        System.out.println("Yolcu kayıt sayısı : " + DosyaIslemleri.satirSay("yolcular.txt"));
        System.out.println("Bilet kayıt sayısı : " + DosyaIslemleri.satirSay("biletler.txt"));
        System.out.println("İşlem geçmişi satır: " + DosyaIslemleri.satirSay("islem_gecmisi.txt"));
    }

    // ===================== SEFER İŞLEMLERİ =====================
    /**
     * Tüm seferleri listeler.
     */
    private static void seferleriListele() {
        seferleriListele(sistem.getSeferler());
    }

    /**
     * Verilen seferleri listeler (metot overloading: aynı isim, farklı parametre).
     * @param liste gösterilecek seferler
     */
    private static void seferleriListele(List<Sefer> liste) {
        if (liste.isEmpty()) {
            System.out.println("Gösterilecek sefer yok.");
            return;
        }
        System.out.println();
        for (Sefer s : liste) {
            System.out.println(s);
            if (s.kalktiMi()) {
                System.out.println("  (Bu sefer kalktı, bilet satılmıyor)");
            }
            System.out.println();
        }
    }

    /**
     * Kalkış, varış ve isteğe bağlı tarihe göre sefer arar.
     * Sonuç çıkmazsa tekrar aramak isteyip istemediğini sorar.
     */
    private static void seferAra() {
        boolean tekrarAra;
        do {
            tekrarAra = false;
            String kalkis = girdi.metinOku("Nereden: ");
            String varis = girdi.metinOku("Nereye: ");
            String tarihMetni = girdi.istegeBagliMetinOku("Tarih (ör: 25.12.2026, tüm tarihler için boş bırakın): ");

            LocalDate tarih = null;
            if (!tarihMetni.isEmpty()) {
                try {
                    tarih = LocalDate.parse(tarihMetni, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                } catch (DateTimeParseException e) {
                    System.out.println("Tarih anlaşılamadı, tüm tarihlerdeki seferler gösteriliyor.");
                }
            }

            try {
                seferleriListele(sistem.seferAra(kalkis, varis, tarih));
            } catch (SeferBulunamadiException e) {
                System.out.println(e.getMessage());
                tekrarAra = girdi.evetHayirOku("Tekrar aramak ister misiniz?");
            }
        } while (tekrarAra);
    }
    /**
     * Kullanıcının seçtiği ölçüte göre seferleri sıralar.
     */
    private static void seferleriSirala() {
        System.out.println("1) Fiyata göre (en ucuz önce)");
        System.out.println("2) Süreye göre (en kısa önce)");
        System.out.println("3) Kalkış saatine göre (en erken önce)");
        int olcut = girdi.sayiOku("Seçiminiz: ", 1, 3);
        seferleriListele(sistem.seferleriSirala(olcut));
    }
    /**
     * Sefer numarası sorar; yanlışsa tekrar sorar.
     * @return seçilen sefer, kullanıcı 0 girip vazgeçerse null
     */
    private static Sefer seferSec() {
        while (true) {
            int seferNo = girdi.sayiOku("Sefer numarası (geri dönmek için 0): ", 0, Integer.MAX_VALUE);
            if (seferNo == 0) {
                return null;
            }
            try {
                return sistem.seferBul(seferNo);
            } catch (SeferBulunamadiException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Seçilen seferin koltuk planını gösterir.
     */
    private static void koltukPlaniGoster() {
        Sefer sefer = seferSec();
        if (sefer != null) {
            System.out.println(sistem.koltukPlani(sefer));
        }
    }

    /**
     * Yönetici için yeni sefer ekler. Hatalı bilgi girilirse bilgiler tekrar sorulur.
     */
    private static void seferEkle() {
        List<Tasit> tasitlar = sistem.getTasitlar();
        System.out.println("\nOtobüsler:");
        for (int i = 0; i < tasitlar.size(); i++) {
            Tasit t = tasitlar.get(i);
            // fiyatCarpani her otobüs türünde farklı çalışır (çok biçimlilik)
            System.out.println((i + 1) + ") " + t + " | Fiyat çarpanı: " + t.fiyatCarpani());
        }
        int secim = girdi.sayiOku("Otobüs seçin (geri dönmek için 0): ", 0, tasitlar.size());
        if (secim == 0) {
            return;
        }

        while (true) {
            try {
                String kalkis = girdi.metinOku("Kalkış şehri: ");
                String varis = girdi.metinOku("Varış şehri: ");

                int km = Hesaplayici.mesafe(kalkis, varis);
                if (km > 0) {
                    System.out.println("Bilgi: İki şehir arası yaklaşık " + km + " km.");
                }

                LocalDateTime kalkisZamani = girdi.tarihSaatOku("Kalkış tarihi ve saati (ör: 25.12.2026 14:30): ", Sefer.TARIH_BICIMI);
                int sure = girdi.sayiOku("Yolculuk süresi (dakika, ör: 330): ", 30, 1440);
                double fiyat = girdi.ondalikliOku("Bilet fiyatı (TL): ");

                Sefer yeni = new Sefer(kalkis, varis, kalkisZamani, sure, fiyat, tasitlar.get(secim - 1));
                sistem.seferEkle(yeni);
                System.out.println("\nSefer eklendi:\n" + yeni);
                break; // başarılı, döngüden çık
            } catch (GecersizDegerException e) {
                System.out.println(e.getMessage() + " Lütfen sefer bilgilerini tekrar girin.\n");
            }
        }
    }
    // ===================== BİLET İŞLEMLERİ =====================

    /**
     * Giriş yapan yolcu için bilet satın alma adımlarını yürütür.
     * Her adımda hata olursa o adım tekrar sorulur.
     */
    private static void biletAl() {
        Sefer sefer;
        int koltukNo;

        // 1. ve 2. adım: sefer ve koltuk seçimi
        while (true) {
            sefer = seferSec();
            if (sefer == null) {
                return; // kullanıcı vazgeçti
            }
            if (sefer.kalktiMi()) {
                System.out.println("Bu sefer kalktı, bilet satılamaz. Lütfen başka bir sefer seçin.");
                continue;
            }
            System.out.println(sistem.koltukPlani(sefer));
            koltukNo = koltukSec(sefer);
            if (koltukNo != 0) {
                break; // koltuk ayrıldı, devam
            }
            // 0 girildiyse sefer seçimine geri dönüyoruz
        }

        System.out.println(koltukNo + " numaralı koltuk sizin için ayrıldı. "
                + BiletSistemi.REZERVASYON_SURESI_DAKIKA + " dakika içerisinde ödeme yapmalısınız, aksi halde koltuk başka yolculara açılır.");

        boolean koltukAyrildi = true;
        try {
            // 3. adım: bilet türü
            BiletTuru tur = biletTuruSec();
            String ekBilgi = "";
            if (tur == BiletTuru.OGRENCI) {
                ekBilgi = girdi.metinOku("Okul adı: ");
            } else if (tur == BiletTuru.PROMOSYON) {
                ekBilgi = girdi.metinOku("Kampanya (ör: 65 Yaş Üstü): ");
            }

            // 4. adım: ödeme onayı
            double fiyat = sistem.biletFiyati(sefer, tur);
            System.out.printf("Ödenecek tutar: %.2f TL%n", fiyat);
            if (!girdi.evetHayirOku("Ödemeyi onaylıyor musunuz?")) {
                System.out.println("Satıştan vazgeçildi, koltuk boşa çıkarıldı.");
                return; // finally koltuğu boşaltacak
            }

            Bilet bilet = sistem.biletSat(sefer, aktifYolcu, koltukNo, tur, ekBilgi, fiyat);
            koltukAyrildi = false; // koltuk artık satıldı

            System.out.println("\nBiletiniz oluşturuldu!\n" + bilet);

        } catch (YetersizOdemeException e) {
            koltukAyrildi = false; // biletSat koltuğu zaten boşalttı
            System.out.println(e.getMessage());
        } catch (KoltukDoluException e) {
            koltukAyrildi = false; // koltuk başkasına satıldı, ona dokunmuyoruz
            System.out.println(e.getMessage());
        } catch (GecersizDegerException e) {
            System.out.println("Hatalı bilgi: " + e.getMessage());
        } catch (Exception e) {
            // Beklemediğimiz bir hata olursa program kapanmasın
            System.out.println("Beklenmeyen bir hata oluştu: " + e.getMessage());
        } finally {
            // Satış yarıda kaldıysa ayrılan koltuğu boşaltıyoruz
            if (koltukAyrildi) {
                sistem.ayirmaIptal(sefer, koltukNo);
            }
        }
    }

    /**
     * Koltuk numarası sorar ve koltuğu ayırır. Koltuk doluysa tekrar sorar.
     * @param sefer sefer
     * @return ayrılan koltuk numarası, kullanıcı 0 girip vazgeçerse 0
     */
    private static int koltukSec(Sefer sefer) {
        while (true) {
            int koltukNo = girdi.sayiOku("Koltuk numarası (sefer seçimine dönmek için 0): ", 0, sefer.koltukSayisi());
            if (koltukNo == 0) {
                return 0;
            }
            try {
                sistem.koltukAyir(sefer, koltukNo);
                return koltukNo;
            } catch (KoltukDoluException e) {
                System.out.println(e.getMessage()); // koltuğu tekrar sor
            } catch (SeferKalkmisException e) {
                System.out.println(e.getMessage());
                return 0; // bu sefer artık satılamaz, sefer seçimine dön
            }
        }
    }

    /**
     * Bilet türünü seçtirir.
     * @return seçilen tür
     */
    private static BiletTuru biletTuruSec() {
        System.out.println("\nBilet türü:");
        System.out.println("1) Standart");
        System.out.println("2) Öğrenci (%20 indirimli)");
        System.out.println("3) Promosyon / Yaşlı (%35 indirimli, iade edilemez)");
        int secim = girdi.sayiOku("Seçiminiz: ", 1, 3);
        // Koşullu işleç (?:) ile seçimi türe çeviriyoruz
        return (secim == 2) ? BiletTuru.OGRENCI : (secim == 3) ? BiletTuru.PROMOSYON : BiletTuru.STANDART;
    }

    /**
     * Giriş yapan yolcunun biletini iptal edip iade yapar.
     * Yanlış bilet numarası girilirse tekrar sorar.
     */
    private static void biletIade() {
        List<Bilet> biletler = sistem.yolcununBiletleri(aktifYolcu.getTcNo());
        if (biletler.isEmpty()) {
            System.out.println("Henüz biletiniz yok.");
            return;
        }
        biletleriYazdir(biletler);

        while (true) {
            // int değer long değişkene otomatik dönüşür (implicit tip dönüşümü)
            long biletNo = girdi.sayiOku("İade edilecek bilet numarası (ör: 1001, geri dönmek için 0): ", 0, Integer.MAX_VALUE);
            if (biletNo == 0) {
                return;
            }

            try {
                Bilet bilet = sistem.biletBul(biletNo);
                System.out.println("İade kuralı: " + bilet.iadeKurali());
                if (!girdi.evetHayirOku("Bileti iptal etmek istediğinize emin misiniz?")) {
                    System.out.println("İptal işleminden vazgeçildi.");
                    return;
                }
                double tutar = sistem.biletIadeEt(biletNo, aktifYolcu.getTcNo());
                System.out.printf("Biletiniz iptal edildi. İade tutarı: %.2f TL%n", tutar);
                return;
            } catch (BiletBulunamadiException e) {
                System.out.println(e.getMessage()); // numarayı tekrar sor
            } catch (IadeEdilemezException e) {
                System.out.println(e.getMessage() + " Başka bir bilet seçebilir ya da 0 ile geri dönebilirsiniz.");
            } catch (Exception e) {
                System.out.println("Beklenmeyen bir hata oluştu: " + e.getMessage());
                return;
            }
        }
    }
    /**
     * Giriş yapan yolcunun tüm biletlerini gösterir.
     */
    private static void biletlerimiGoster() {
        List<Bilet> biletler = sistem.yolcununBiletleri(aktifYolcu.getTcNo());
        if (biletler.isEmpty()) {
            System.out.println("Henüz biletiniz yok.");
            return;
        }
        biletleriYazdir(biletler);
    }
    /**
     * Bilet listesini aralarına boş satır koyarak yazdırır.
     * @param biletler yazdırılacak biletler
     */
    private static void biletleriYazdir(List<Bilet> biletler) {
        System.out.println();
        for (Bilet b : biletler) {
            System.out.println(b);
            System.out.println();
        }
    }
}