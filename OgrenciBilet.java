package model;
import exception.GecersizDegerException;
import exception.IadeEdilemezException;
/**
 * Öğrenci bileti. StandartBilet'ten türer (Bilet -> StandartBilet -> OgrenciBilet).
 * %20 indirimlidir ve standart bilete göre 3 saat daha geç iptal edilebilir.
 */
public class OgrenciBilet extends StandartBilet {

    private String okulAdi;
    /**
     * Öğrenci bileti oluşturur.
     * @param sefer sefer
     * @param yolcu yolcu
     * @param koltukNo koltuk numarası
     * @param okulAdi öğrencinin okulu
     */
    public OgrenciBilet(Sefer sefer, Yolcu yolcu, int koltukNo, String okulAdi) {
        super(sefer, yolcu, koltukNo);
        setOkulAdi(okulAdi);
    }
    /** Bu biletin türünü döndürür. */
    @Override
    public BiletTuru biletTuru() {
        return BiletTuru.OGRENCI;
    }
    /** Bu bilet türünün iade kuralını açıklar. */
    @Override
    public String iadeKurali() {
        return "Kalkıştan 24 saat önceye kadar iptal: %90 iade. "
                + "6-24 saat kala: %50 iade. "
                + "3-6 saat kala: %30 iade. "
                + "3 saatten az kaldıysa iptal edilemez.";
    }
    /** İade için kalkışa en az kaç saat kalması gerektiğini döndürür. */
    @Override
    protected int enAzIadeSaati() {
        // Öğrenci bileti kalkışa 3 saat kalana kadar iptal edilebilir
        return 3;
    }
    /** Bileti iade eder, kurallar uygun değilse hata fırlatır. */
    @Override
    public void iadeEt() throws IadeEdilemezException {
        // Üst sınıfın (StandartBilet) iade kontrol ve iptal akışını super ile çağırıyoruz
        super.iadeEt();
    }
    /** Kalkışa kalan süreye göre iade edilecek tutarı hesaplar. */
    @Override
    public double iadeTutariHesapla() {
        long kalanSaat = kalkisaKalanSaat();
        double odenen = getOdenenTutar();

        if (kalanSaat >= 24) {
            return odenen * 0.90;
        } else if (kalanSaat >= 6) {
            return odenen * 0.50;
        } else if (kalanSaat >= 3) {
            return odenen * 0.30;
        } else {
            return 0;
        }
    }

    /** @return okul adı */
    public String getOkulAdi() {
        return okulAdi;
    }
    /**
     * @param okulAdi boş olamaz
     */
    public void setOkulAdi(String okulAdi) {
        if (okulAdi == null || okulAdi.isBlank()) {
            throw new GecersizDegerException("Öğrenci bileti için okul adı girilmelidir. Örnek: Bursa Teknik Üniversitesi");
        }
        this.okulAdi = okulAdi.trim();
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        return super.toString() + "\n  Okul: " + okulAdi;
    }
}