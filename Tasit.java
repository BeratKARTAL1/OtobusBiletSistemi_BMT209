package model;
import exception.GecersizDegerException;
/**
 * Tüm taşıtların ortak özelliklerini tutan soyut sınıf.
 * Kendisinden nesne oluşturulamaz, sadece alt sınıflar için şablondur.
 */
public abstract class Tasit {

    // Kaç taşıt oluşturulduğunu sayan static sayaç
    private static int tasitSayisi = 0;
    // Plaka bir kez verilip değişmeyeceği için final, bu yüzden setter yok
    private final String plaka;
    private String marka;
    private int koltukSayisi;
    private short modelYili;

    /**
     * Taşıtı tüm bilgileriyle oluşturur.
     * @param plaka taşıtın plakası (ör: 34 ABC 123)
     * @param marka taşıtın markası
     * @param koltukSayisi koltuk sayısı
     * @param modelYili üretim yılı
     */
    public Tasit(String plaka, String marka, int koltukSayisi, short modelYili) {
        // Plaka final olduğu için kontrolü burada yapıyoruz
        if (!plakaGecerliMi(plaka)) {
            throw new GecersizDegerException("\"" + plaka + "\" geçerli bir plaka değil. Örnek: 34 ABC 123");
        }
        // Baştaki ve sondaki boşlukları silip büyük harfe çeviriyoruz
        this.plaka = plaka.trim().toUpperCase();
        setMarka(marka);
        setKoltukSayisi(koltukSayisi);
        setModelYili(modelYili);
        tasitSayisi++;
    }

    /**
     * Taşıt tipine göre bilet fiyatına uygulanacak çarpanı verir.
     * @return fiyat çarpanı
     */
    public abstract double fiyatCarpani();

    /**
     * @return taşıtın tipi (Otobüs, Lüks Otobüs)
     */
    public abstract String tasitTipi();

    /**
     * Plakanın boşluklar çıkarıldıktan sonra 7 ya da 8 karakter olduğunu kontrol eder.
     * Sadece alt sınıflar da kullanabilsin diye protected yaptık.
     * @param plaka kontrol edilecek plaka
     * @return geçerliyse true
     */
    protected boolean plakaGecerliMi(String plaka) {
        if (plaka == null) {
            return false;
        }
        // Aradaki boşlukları silip sadece harf ve rakamları sayıyoruz
        int uzunluk = plaka.replace(" ", "").length();
        return uzunluk >= 7 && uzunluk <= 8;
    }

    /**
     * Taşıtın kısa bilgisini döndürür (somut metot).
     * @return kısa bilgi
     */
    public String kisaBilgi() {
        return tasitTipi() + " - " + plaka;
    }

    /**
     * @return oluşturulan toplam taşıt sayısı
     */
    public static int getTasitSayisi() {
        return tasitSayisi;
    }

    /** @return plaka */
    public String getPlaka() {
        return plaka;
    }

    /** @return marka */
    public String getMarka() {
        return marka;
    }

    /**
     * @param marka boş olamaz
     */
    public void setMarka(String marka) {
        // null ve boşluk kontrolü
        if (marka == null || marka.isBlank()) {
            throw new GecersizDegerException("Otobüs markası boş bırakılamaz. Örnek: Mercedes");
        }
        this.marka = marka.trim();
    }

    /** @return koltuk sayısı */
    public int getKoltukSayisi() {
        return koltukSayisi;
    }

    /**
     * @param koltukSayisi 10 ile 50 arasında olmalı
     */
    public void setKoltukSayisi(int koltukSayisi) {
        // aralık kontrolü
        if (koltukSayisi < 10 || koltukSayisi > 50) {
            throw new GecersizDegerException("Bir otobüste en az 10, en fazla 50 koltuk olabilir. Girdiğiniz değer: " + koltukSayisi);
        }
        this.koltukSayisi = koltukSayisi;
    }

    /** @return model yılı */
    public short getModelYili() {
        return modelYili;
    }

    /**
     * @param modelYili 1990 ile 2026 arasında olmalı
     */
    public void setModelYili(short modelYili) {
        if (modelYili < 1990 || modelYili > 2026) {
            throw new GecersizDegerException("Otobüsün üretim yılı 1990 ile 2026 arasında olmalı. Girdiğiniz değer: " + modelYili);
        }
        this.modelYili = modelYili;
    }

    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        return tasitTipi() + " | Plaka: " + plaka + " | " + marka + " (" + modelYili + ") | " + koltukSayisi + " koltuk";
    }
}