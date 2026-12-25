package model;
import exception.GecersizDegerException;
/**
 * Promosyon bileti (yaşlı yolcular da bu bileti kullanır).
 * %35 indirimlidir ama iade edilemez; bu yüzden IadeEdilebilir interface'ini uygulamaz.
 */
public class PromosyonBilet extends Bilet {
    private String kampanyaAdi;
    /**
     * Promosyon bileti oluşturur.
     * @param sefer sefer
     * @param yolcu yolcu
     * @param koltukNo koltuk numarası
     * @param kampanyaAdi kampanyanın adı (65 Yaş Üstü)
     */
    public PromosyonBilet(Sefer sefer, Yolcu yolcu, int koltukNo, String kampanyaAdi) {
        super(sefer, yolcu, koltukNo);
        setKampanyaAdi(kampanyaAdi);
    }
    /** Bu biletin türünü döndürür. */
    @Override
    public BiletTuru biletTuru() {
        return BiletTuru.PROMOSYON;
    }
    /** Bu bilet türünün iade kuralını açıklar. */
    @Override
    public String iadeKurali() {
        return "Promosyonlu biletler hiçbir durumda iade edilemez.";
    }
    /** @return kampanya adı */
    public String getKampanyaAdi() {
        return kampanyaAdi;
    }
    /**
     * @param kampanyaAdi boş olamaz
     */
    public void setKampanyaAdi(String kampanyaAdi) {
        if (kampanyaAdi == null || kampanyaAdi.isBlank()) {
            throw new GecersizDegerException("Promosyon bileti için kampanya adı girilmelidir. Örnek: 65 Yaş Üstü");
        }
        this.kampanyaAdi = kampanyaAdi.trim();
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        return super.toString() + "\n  Kampanya: " + kampanyaAdi;
    }
}