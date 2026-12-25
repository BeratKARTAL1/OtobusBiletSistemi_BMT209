package model;
/**
 * Sistemdeki bilet türlerini ve her türün indirim oranını tutar.
 */
public enum BiletTuru {
    // Her türün yanına indirim oranını ve ekranda görünecek adını yazdık
    STANDART(0.0, "Standart"),
    OGRENCI(0.20, "Öğrenci"),
    PROMOSYON(0.35, "Promosyon");
    // Enum alanları da private olmalı, değişmeyecekleri için final yaptık
    private final double indirimOrani;
    private final String gorunenAd;
    /**
     * Enum yapıcısı sadece yukarıdaki sabitler oluşurken çağrılır.
     * @param indirimOrani bu türe uygulanacak indirim (0.20 = yüzde 20) gibi mesela
     * @param gorunenAd ekranda gösterilecek ad
     */
    BiletTuru(double indirimOrani, String gorunenAd) {
        this.indirimOrani = indirimOrani;
        this.gorunenAd = gorunenAd;
    }
    /**
     * @return bu türün indirim oranı
     */
    public double getIndirimOrani() {
        return indirimOrani;
    }
    /**
     * @return ekranda gösterilecek ad
     */
    public String getGorunenAd() {
        return gorunenAd;
    }
}