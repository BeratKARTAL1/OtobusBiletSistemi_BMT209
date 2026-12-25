package model;
import exception.GecersizDegerException;
/**
 * Standart otobüs. Tasit sınıfından türer. Koltuk sayısı 10-50 arası olabilir.
 */
public class Otobus extends Tasit {

    private boolean wifiVar;
    private byte katSayisi;
    /**
     * Otobüsü tüm bilgileriyle oluşturur.
     * @param plaka plaka
     * @param marka marka
     * @param koltukSayisi koltuk sayısı
     * @param modelYili model yılı
     * @param wifiVar wifi var mı
     * @param katSayisi 1 (tek katlı) ya da 2 (çift katlı)
     */
    public Otobus(String plaka, String marka, int koltukSayisi, short modelYili, boolean wifiVar, byte katSayisi) {
        // Üst sınıfın yapıcısını super ile çağırıyoruz
        super(plaka, marka, koltukSayisi, modelYili);
        this.wifiVar = wifiVar;
        setKatSayisi(katSayisi);
    }

    /**
     * Wi-Fi'li, tek katlı otobüs oluşturur (constructor overloading).
     * @param plaka plaka
     * @param marka marka
     * @param koltukSayisi koltuk sayısı
     * @param modelYili model yılı
     */




    public Otobus(String plaka, String marka, int koltukSayisi, short modelYili) {
        // Diğer yapıcıyı this ile çağırıyoruz, tekrar kod yazmamış oluyoruz
        this(plaka, marka, koltukSayisi, modelYili, true, (byte) 1);
    }

    /** Bu otobüs türünün fiyat çarpanını döndürür. */
    @Override
    public double fiyatCarpani() {
        return 1.0;
    }
    /** Taşıtın türünü yazı olarak döndürür. */
    @Override
    public String tasitTipi() {
        return "Otobüs";
    }
    /** @return Wi-Fi varsa true */
    public boolean isWifiVar() {
        return wifiVar;
    }
    /** @param wifiVar Wi-Fi var mı */
    public void setWifiVar(boolean wifiVar) {
        this.wifiVar = wifiVar;
    }
    /** @return kat sayısı */
    public byte getKatSayisi() {
        return katSayisi;
    }
    /**
     * @param katSayisi 1 (tek katlı) ya da 2 (çift katlı) olmalı
     */
    public void setKatSayisi(byte katSayisi) {
        if (katSayisi < 1 || katSayisi > 2) {
            throw new GecersizDegerException("Otobüs tek katlı ya da çift katlı olabilir. Lütfen tek katlı için 1, çift katlı için 2 girin.");
        }
        this.katSayisi = katSayisi;
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        // Üst sınıfın toString'ini kullanıp sonuna ekleme yapıyoruz
        return super.toString()
                + " | " + (katSayisi == 2 ? "Çift katlı" : "Tek katlı")
                + " | Wi-Fi: " + (wifiVar ? "Var" : "Yok");
    }
}