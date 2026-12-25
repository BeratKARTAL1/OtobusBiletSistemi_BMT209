package model;
import arayuz.Bildirilebilir;
import arayuz.Ucretlendirilebilir;
import exception.GecersizDegerException;
import java.time.Duration;
import java.time.LocalDateTime;
/**
 * Tüm bilet türlerinin ortak özelliklerini tutan soyut sınıf.
 * Fiyatı hesaplanabildiği ve yolcuya bildirim gönderebildiği için iki interface'i uygular.
 */
public abstract class Bilet implements Ucretlendirilebilir, Bildirilebilir {

    // Bilet numaralarını otomatik vermek için static sayaç kullandık
    private static long sonBiletNo = 1000L;
    // Bilet numarası, sefer, yolcu ve satış zamanı bilet kesildikten sonra değişmez; bu yüzden final ve setter yok (kullanılmaz)
    private final long biletNo;
    private final Sefer sefer;
    private final Yolcu yolcu;
    private final LocalDateTime satisZamani;
    private int koltukNo;
    private double odenenTutar;
    private boolean iptalEdildi;
    /**
     * Bileti oluşturur.
     * @param sefer biletin ait olduğu sefer
     * @param yolcu bileti alan yolcu
     * @param koltukNo koltuk numarası
     */
    public Bilet(Sefer sefer, Yolcu yolcu, int koltukNo) {
        if (sefer == null) {
            throw new GecersizDegerException("Bilet için bir sefer seçmelisiniz.");
        }
        if (yolcu == null) {
            throw new GecersizDegerException("Bilet için yolcu bilgisi girilmelidir.");
        }
        this.biletNo = ++sonBiletNo;
        this.sefer = sefer;
        this.yolcu = yolcu;
        this.satisZamani = LocalDateTime.now();
        setKoltukNo(koltukNo);
        this.odenenTutar = 0;
        this.iptalEdildi = false;
    }
    /**
     * @return biletin türü (Standart, Öğrenci, Promosyon)
     */
    public abstract BiletTuru biletTuru();
    /**
     * @return bu bilet türünün iade kuralının kısa açıklaması
     */
    public abstract String iadeKurali();
    /**
     * Kalkışa kaç saat kaldığını hesaplar.
     * Alt sınıflar iade hesabında kullanacağı için protected.
     * @return kalkışa kalan saat (kalktıysa eksi çıkar)
     */
    protected long kalkisaKalanSaat() {
        return Duration.between(LocalDateTime.now(), sefer.getKalkisZamani()).toHours();
    }

    /**
     * Bileti iptal edilmiş olarak işaretler ve koltuğu boşaltır.
     * Sadece alt sınıflar iade sırasında çağırsın diye protected.
     */
    protected void iptalIsaretle() {
        this.iptalEdildi = true;
        sefer.koltukBosalt(koltukNo);
    }
    // ----- Ucretlendirilebilir interface metotları -----
    /** Sefer fiyatından bilet türünün indirimini düşerek bilet fiyatını hesaplar. */
    @Override
    public double fiyatHesapla() {
        // Sefer fiyatından bilet türünün indirimini düşüyoruz
        return sefer.seferFiyati() * (1 - indirimOrani());
    }
    /** Bilet türünün indirim oranını döndürür. */
    @Override
    public double indirimOrani() {
        return biletTuru().getIndirimOrani();
    }
    /** Fiyatı ve varsa indirim yüzdesini yazı olarak döndürür. */
    @Override
    public String fiyatBilgisi() {
        // double'ı int'e çevirerek yüzdeyi tam sayı gösteriyoruz (explicit tip dönüşümü)
        int yuzde = (int) (indirimOrani() * 100);
        return String.format("%.2f TL", fiyatHesapla()) + (yuzde > 0 ? " (%" + yuzde + " indirimli)" : "");
    }
    // ---- Bildirilebilir interface metotları -----
    /** Yolcunun telefonu kayıtlıysa SMS bildirimi gönderir (ekrana yazar). */
    @Override
    public void bildirimGonder(String mesaj) {
        if (bildirimIzniVarMi()) {
            System.out.println("[SMS → " + yolcu.getTelefon() + "] " + mesaj);
        }
    }
    /** Bilet bilgilerini içeren SMS metnini hazırlar. */
    @Override
    public String bildirimMetniOlustur() {
        return "Sayın " + yolcu.adSoyad() + ", " + biletNo + " numaralı biletiniz: "
                + sefer.getKalkisSehri() + " -> " + sefer.getVarisSehri()
                + ", " + sefer.getKalkisZamani().format(Sefer.TARIH_BICIMI)
                + ", koltuk " + koltukNo + ". İyi yolculuklar!";
    }
    /** Yolcunun telefonu kayıtlıysa bildirim gönderilebilir. */
    @Override
    public boolean bildirimIzniVarMi() {
        // Telefonunu vermeyen yolcuya SMS gönderemeyiz
        return !yolcu.getTelefon().equals("Belirtilmedi");
    }
    // ----- Getter ve setter'lar -----

    /** @return bilet numarası */
    public long getBiletNo() {
        return biletNo;
    }
    /** @return biletin seferi */
    public Sefer getSefer() {
        return sefer;
    }
    /** @return bileti alan yolcu */
    public Yolcu getYolcu() {
        return yolcu;
    }
    /** @return biletin satış zamanı */
    public LocalDateTime getSatisZamani() {
        return satisZamani;
    }
    /** @return koltuk numarası */
    public int getKoltukNo() {
        return koltukNo;
    }
    /**
     * @param koltukNo 1 ile otobüsteki koltuk sayısı arasında olmalı
     */
    public void setKoltukNo(int koltukNo) {
        if (koltukNo < 1 || koltukNo > sefer.koltukSayisi()) {
            throw new GecersizDegerException("Bu otobüste 1 ile " + sefer.koltukSayisi() + " arasında koltuk var. Girdiğiniz koltuk numarası: " + koltukNo);
        }
        this.koltukNo = koltukNo;
    }

    /** @return ödenen tutar */
    public double getOdenenTutar() {
        return odenenTutar;
    }

    /**
     * @param odenenTutar eksi olamaz
     */
    public void setOdenenTutar(double odenenTutar) {
        if (odenenTutar < 0) {
            throw new GecersizDegerException("Ödenen tutar eksi olamaz. Girdiğiniz değer: " + odenenTutar + " TL");
        }
        this.odenenTutar = odenenTutar;
    }

    /** @return bilet iptal edildiyse true */
    public boolean isIptalEdildi() {
        return iptalEdildi;
    }
    /**
     * Dosyadan iptal edilmiş bilet yüklenirken kullanılır (koltuğa dokunmaz).
     * @param iptalEdildi biletin iptal durumu
     */
    public void setIptalEdildi(boolean iptalEdildi) {
        this.iptalEdildi = iptalEdildi;
    }
    /**
     * Dosyadan yüklenen bilet aynı numarayı alsın diye sayacı ayarlar.
     * Sonraki oluşturulan bilet (sonNo + 1) numarasını alır.
     * @param sonNo verilmiş son bilet numarası
     */
    public static void sayaciAyarla(long sonNo) {
        sonBiletNo = sonNo;
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        return "Bilet " + biletNo + " | " + biletTuru().getGorunenAd() + (iptalEdildi ? " | İPTAL EDİLDİ" : "") + "\n"
                + "  Yolcu: " + yolcu.adSoyad() + "\n"
                + "  Sefer: " + sefer.getKalkisSehri() + " -> " + sefer.getVarisSehri()
                + " | " + sefer.getKalkisZamani().format(Sefer.TARIH_BICIMI) + "\n"
                + "  Koltuk: " + koltukNo + "\n"
                + "  Fiyat: " + fiyatBilgisi() + "\n"
                + "  İade kuralı: " + iadeKurali();
    }
}
