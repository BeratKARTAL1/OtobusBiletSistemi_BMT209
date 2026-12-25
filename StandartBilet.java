package model;
import arayuz.IadeEdilebilir;
import exception.IadeEdilemezException;
/**
 * İndirimsiz standart bilet. Kalkışa kalan süreye göre iade edilebilir.
 */
public class StandartBilet extends Bilet implements IadeEdilebilir {
    // İade oranları ve süre sınırları sabit olduğu için static final kullanılfı
    public static final int TAM_IADE_SAATI = 24;
    public static final int KISMI_IADE_SAATI = 6;
    private boolean seyahatSigortasi;
    /**
     * Standart bileti oluşturur.
     * @param sefer sefer
     * @param yolcu yolcu
     * @param koltukNo koltuk numarası
     * @param seyahatSigortasi sigorta istendi mi
     */
    public StandartBilet(Sefer sefer, Yolcu yolcu, int koltukNo, boolean seyahatSigortasi) {
        super(sefer, yolcu, koltukNo);
        this.seyahatSigortasi = seyahatSigortasi;
    }
    /**
     * Sigortasız standart bilet (constructor overloading).
     * @param sefer sefer
     * @param yolcu yolcu
     * @param koltukNo koltuk numarası
     */
    public StandartBilet(Sefer sefer, Yolcu yolcu, int koltukNo) {
        this(sefer, yolcu, koltukNo, false);
    }
    /** Bu biletin türünü döndürür. */
    @Override
    public BiletTuru biletTuru() {
        return BiletTuru.STANDART;
    }

    /** Bu bilet türünün iade kuralını açıklar. */
    @Override
    public String iadeKurali() {
        return "Kalkıştan 24 saat önceye kadar iptal: ücretin %90'ı iade edilir. "
                + "Kalkışa 6-24 saat kala iptal: %50 iade edilir. "
                + "Kalkışa 6 saatten az kaldıysa bilet iptal edilemez.";
    }

    // ----- IadeEdilebilir interface metotları -----
    /**
     * Alt sınıfların kendi minimum iptal saatini belirlemesi için protected metot.
     * @return iade için gereken en az saat
     */
    protected int enAzIadeSaati() {
        return KISMI_IADE_SAATI;
    }
    /** Bilet iptal edilmemişse ve süre uygunsa true döndürür. */
    @Override
    public boolean iadeEdilebilirMi() {
        return !isIptalEdildi() && kalkisaKalanSaat() >= enAzIadeSaati();
    }
    /** Kalkışa kalan süreye göre iade edilecek tutarı hesaplar. */
    @Override
    public double iadeTutariHesapla() {
        long kalan = kalkisaKalanSaat();
        // if-else zinciri ile kalan süreye göre iade oranını buluyoruz
        if (kalan >= TAM_IADE_SAATI) {
            return getOdenenTutar() * 0.90;
        } else if (kalan >= KISMI_IADE_SAATI) {
            return getOdenenTutar() * 0.50;
        } else {
            return 0;
        }
    }
    /** Bileti iade eder, kurallar uygun değilse hata fırlatır. */
    @Override
    public void iadeEt() throws IadeEdilemezException {
        if (isIptalEdildi()) {
            throw new IadeEdilemezException(getBiletNo() + " numaralı bilet zaten iptal edilmiş.");
        }
        if (!iadeEdilebilirMi()) {
            throw new IadeEdilemezException("Seferin kalkışına " + enAzIadeSaati() + " saatten az kaldığı için bu bilet iade edilemez.");
        }
        iptalIsaretle();
    }

    /** @return seyahat sigortası varsa true */
    public boolean isSeyahatSigortasi() {
        return seyahatSigortasi;
    }
    /** @param seyahatSigortasi seyahat sigortası var mı */
    public void setSeyahatSigortasi(boolean seyahatSigortasi) {
        this.seyahatSigortasi = seyahatSigortasi;
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        return super.toString() + "\n  Seyahat sigortası: " + (seyahatSigortasi ? "Var" : "Yok");
    }
}