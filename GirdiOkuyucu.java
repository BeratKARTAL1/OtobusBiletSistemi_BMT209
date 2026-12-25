package util;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.Scanner;
/**
 * Klavyeden veri okuyan yardımcı sınıf.
 * Kullanıcı hatalı bir şey girerse uyarı verip aynı soruyu tekrar sorar, program kapanmaz.
 */
public class GirdiOkuyucu {

    private final Scanner scanner;
    /**
     * Klavyeden okuyan bir GirdiOkuyucu oluşturur.
     */
    public GirdiOkuyucu() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Belirli bir aralıkta tam sayı okur.
     * @param soru kullanıcıya gösterilecek soru
     * @param min en küçük kabul edilen değer
     * @param max en büyük kabul edilen değer
     * @return kullanıcının girdiği sayı
     */
    public int sayiOku(String soru, int min, int max) {
        while (true) {
            System.out.print(soru);
            try {
                int sayi = scanner.nextInt();
                scanner.nextLine(); // satır sonunu temizliyoruz
                if (sayi >= min && sayi <= max) {
                    return sayi;
                }
                System.out.println("Lütfen " + min + " ile " + max + " arasında bir sayı girin.");
            } catch (InputMismatchException e) {
                // Sayı yerine harf girilirse buraya düşer
                scanner.nextLine(); // hatalı girişi temizliyoruz, yoksa sonsuz döngüye girer
                System.out.println("Lütfen sadece rakam girin.");
            }
        }
    }
    /**
     * Ondalıklı sayı okur (ör: fiyat, ödeme tutarı).
     * @param soru kullanıcıya gösterilecek soru
     * @return girilen sayı
     */
    public double ondalikliOku(String soru) {
        while (true) {
            System.out.print(soru);
            String girdi = scanner.nextLine().trim().replace(",", ".");
            try {
                // Wrapper sınıf kullanımı: Double
                return Double.parseDouble(girdi);
            } catch (NumberFormatException e) {
                System.out.println("Lütfen geçerli bir tutar girin. Örnek: 450 ya da 450.50");
            }
        }
    }
    /**
     * Boş olmayan bir metin okur.
     * @param soru kullanıcıya gösterilecek soru
     * @return girilen metin
     */
    public String metinOku(String soru) {
        String girdi;
        // do-while: en az bir kez sormamız gerektiği için
        do {
            System.out.print(soru);
            girdi = scanner.nextLine().trim();
            if (girdi.isEmpty()) {
                System.out.println("Bu alan boş bırakılamaz.");
            }
        } while (girdi.isEmpty());
        return girdi;
    }
    /**
     * Boş bırakılabilen bir metin okur (telefon mesela).
     * @param soru kullanıcıya gösterilecek soru
     * @return girilen metin, boşsa boş metin
     */
    public String istegeBagliMetinOku(String soru) {
        System.out.print(soru);
        return scanner.nextLine().trim();
    }
    /**
     * Evet/hayır sorusu sorar.
     * @param soru kullanıcıya gösterilecek soru
     * @return evet ise true
     */
    public boolean evetHayirOku(String soru) {
        while (true) {
            String cevap = metinOku(soru + " (E/H): ").toUpperCase();
            char ilkHarf = cevap.charAt(0);
            if (ilkHarf == 'E') {
                return true;
            } else if (ilkHarf == 'H') {
                return false;
            }
            System.out.println("Lütfen E (evet) ya da H (hayır) girin.");
        }
    }
    /**
     * Tarih ve saat okur.
     * @param soru kullanıcıya gösterilecek soru
     * @param bicim beklenen tarih biçimi
     * @return girilen tarih ve saat , dönecek
     */
    public LocalDateTime tarihSaatOku(String soru, DateTimeFormatter bicim) {
        while (true) {
            String girdi = metinOku(soru);
            try {
                return LocalDateTime.parse(girdi, bicim);
            } catch (DateTimeParseException e) {
                System.out.println("Tarih anlaşılamadı. Lütfen bu biçimde girin: 25.12.2026 14:30");
            }
        }
    }
}