package model;
import exception.GecersizDegerException;
/**
 * Lüks otobüs. Otobus sınıfından türer (Tasit → Otobus → LuksOtobus).
 * 2+1 koltuk düzeni olduğu için en fazla 36 koltuk olabilir.
 */
public class LuksOtobus extends Otobus {

    private boolean ikramVar;
    private float koltukGenisligi;

    /**
     * Lüks otobüs oluşturur.
     * @param plaka plaka
     * @param marka marka
     * @param koltukSayisi koltuk sayısı (10-36)
     * @param modelYili model yılı
     * @param ikramVar ikram servisi var mı
     * @param koltukGenisligi koltuk genişliği (cm)
     */
    public LuksOtobus(String plaka, String marka, int koltukSayisi, short modelYili, boolean ikramVar, float koltukGenisligi) {
        super(plaka, marka, koltukSayisi, modelYili);
        this.ikramVar = ikramVar;
        setKoltukGenisligi(koltukGenisligi);
    }
    /** Bu otobüs türünün fiyat çarpanını döndürür. */
    @Override
    public double fiyatCarpani() {
        // Otobüsün çarpanını alıp yüzde 50 fazlasını ekliyoruz (super.metot kullanımı)
        return super.fiyatCarpani() * 1.5;
    }
    /** Taşıtın türünü yazı olarak döndürür. */
    @Override
    public String tasitTipi() {
        return "Lüks Otobüs";
    }

    /**
     * Lüks otobüste koltuk sınırı daha düşük olduğu için üst sınıfın metodunu ezdik.
     * @param koltukSayisi 10 ile 36 arasında olmalı
     */
    @Override
    public void setKoltukSayisi(int koltukSayisi) {
        if (koltukSayisi < 10 || koltukSayisi > 36) {
            throw new GecersizDegerException("Lüks otobüste en az 10, en fazla 36 koltuk olabilir. Girdiğiniz değer: " + koltukSayisi);
        }
        // Alt sınır kontrolünü üst sınıftaki metot yapıyor
        super.setKoltukSayisi(koltukSayisi);
    }
    /** @return ikram varsa true */
    public boolean isIkramVar() {
        return ikramVar;
    }
    /** @param ikramVar ikram var mı */
    public void setIkramVar(boolean ikramVar) {
        this.ikramVar = ikramVar;

    }
    /** @return koltuk genişliği (cm) */
    public float getKoltukGenisligi() {
        return koltukGenisligi;
    }
    /**
     * @param koltukGenisligi 40 ile 70 cm arasında olmalı
     */
    public void setKoltukGenisligi(float koltukGenisligi) {
        if (koltukGenisligi < 40 || koltukGenisligi > 70) {
            throw new GecersizDegerException("Lüks otobüs koltuk genişliği 40 ile 70 cm arasında olmalı. Girdiğiniz değer: " + koltukGenisligi + " cm");
        }
        this.koltukGenisligi = koltukGenisligi;
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        return super.toString()
                + "  İkram: " + (ikramVar ? "Var" : "Yok")
                + "  Koltuk genişliği: " + koltukGenisligi + " cm";
    }
}