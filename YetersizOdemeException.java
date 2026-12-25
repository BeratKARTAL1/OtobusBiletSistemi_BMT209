package exception;

/**
 * Yolcunun ödediği tutar bilet fiyatından azsa fırlatılır.
 * Ödeme tamamlanmadığı için koltuk rezerve kalmaz, tekrar boşa çıkar.
 */
public class YetersizOdemeException extends Exception {

    // Eksik kalan tutarı kullanıcıya göstermek için tutuyoruz
    private final double eksikTutar;

    /**
     * @param eksikTutar ödenmesi gereken kalan tutar
     */
    public YetersizOdemeException(double eksikTutar) {
        super("Ödeme yetersiz! Eksik tutar: " + eksikTutar + " TL");
        this.eksikTutar = eksikTutar;
    }

    /**
     * @return eksik kalan tutar
     */
    public double getEksikTutar() {
        return eksikTutar;
    }
}