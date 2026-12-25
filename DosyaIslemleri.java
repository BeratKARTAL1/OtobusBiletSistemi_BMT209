package util;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
/**
 * Verileri dosyaya yazan ve dosyadan okuyan yardımcı sınıf.
 * Dosyalar proje klasöründeki "veri" klasöründe tutulur.
 */
public class DosyaIslemleri {

    // Göreli yol; File.separator Windows'ta \ , Mac/Linux'ta / olur
    //Dosya yolları windows kullandığımızdan \ olarak verildi
    public static final String VERI_KLASORU = "veri";
    /**
     * Dosyanın tam göreli yolunu verir (veri/seferler.txt) şeklinde.
     * @param dosyaAdi dosyanın adı
     * @return göreli yol
     */
    private static String yol(String dosyaAdi) {
        return VERI_KLASORU + File.separator + dosyaAdi;
    }
    /**
     * Satırları dosyaya yazar, eski içeriği siler (FileWriter + BufferedWriter).
     * @param dosyaAdi yazılacak dosya
     * @param satirlar yazılacak satırlar
     */
    public static void satirlariYaz(String dosyaAdi, List<String> satirlar) {
        // veri klasörü yoksa oluşturuyoruz
        new File(VERI_KLASORU).mkdirs();
        // try-with-resources: dosya iş bitince otomatik kapanır
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(yol(dosyaAdi)))) {
            for (String satir : satirlar) {
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            System.out.println("Veriler kaydedilemedi (" + dosyaAdi + "): " + e.getMessage());
        }
    }

    /**
     * Dosyadaki satırları okur (BufferedReader + FileReader).
     * Boş satırları ve # ile başlayan açıklama satırlarını atlar.
     * @param dosyaAdi okunacak dosya
     * @return okunan satırlar, dosya yoksa boş liste dönecek (null)
     */
    public static List<String> satirlariOku(String dosyaAdi) {
        List<String> satirlar = new ArrayList<>();
        File dosya = new File(yol(dosyaAdi));
        if (!dosya.exists()) {
            return satirlar; // ilk çalıştırmada dosya yok, bu bir hata değil dosya sonradan açılacak
        }

        BufferedReader okuyucu =null;
        try {
            okuyucu = new BufferedReader(new FileReader(dosya));
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.isBlank() || satir.startsWith("#")) {
                    continue; // boş ve açıklama satırlarını atla
                }
                satirlar.add(satir);
            }
        } catch (IOException e) {
            System.out.println("Veriler okunamadı (" + dosyaAdi + "): " + e.getMessage());
        } finally {
            // finally: hata olsa da olmasa da dosyayı kapatıyoruz
            try {
                if (okuyucu != null) {
                    okuyucu.close();
                }
            } catch (IOException e) {
                System.out.println("Dosya kapatılamadı: " + e.getMessage());
            }
        }
        return satirlar;
    }
    /**
     * Dosyayı Scanner ile okuyup içindeki satır sayısını bulur.
     * hasNextLine ile kontrol ettiğimiz için NoSuchElementException oluşmaz.
     * @param dosyaAdi okunacak dosya
     * @return satır sayısı, dosya yoksa 0
     */
    public static int satirSay(String dosyaAdi) {
        int sayac = 0;
        try (Scanner dosyaOkuyucu = new Scanner(new File(yol(dosyaAdi)))) {
            while (dosyaOkuyucu.hasNextLine()) {
                dosyaOkuyucu.nextLine();
                sayac++;
            }
        } catch (FileNotFoundException e) {
            return 0;
        }
        return sayac;
    }
    /**
     * İşlem geçmişine bir satır ekler, eski kayıtları silmez (append modu).
     * @param kayit eklenecek kayıt
     */
    public static void islemKaydet(String kayit) {
        new File(VERI_KLASORU).mkdirs();
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(yol("islem_gecmisi.txt"), true))) {
            yazici.write(kayit);
            yazici.newLine();
        } catch (IOException e) {
            System.out.println("İşlem geçmişine yazılamadı: " + e.getMessage());
        }
    }
}