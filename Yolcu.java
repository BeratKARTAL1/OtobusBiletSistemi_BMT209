package model;
import exception.GecersizDegerException;
/**
 * Bilet alan yolcunun bilgilerini tutar.
 * Yolcular TC numarasına göre karşılaştırıldığı için HashSet içinde tutulabilir.
 */
public class Yolcu {
    // TC numarası değişmeyeceği için final, bu yüzden setter yok setter kullanılmaz
    private final String tcNo;
    private String ad;
    private String soyad;
    private int yas;
    private String telefon;

    /**
     * Yolcuyu tüm bilgileriyle oluşturur.
     * @param tcNo 11 haneli TC kimlik numarası
     * @param ad yolcunun adı
     * @param soyad yolcunun soyadı
     * @param yas yolcunun yaşı
     * @param telefon telefon numarası
     */
    public Yolcu(String tcNo, String ad, String soyad, int yas, String telefon) {
        // TC 11 haneli olmalı ve sadece rakamlardan oluşmalı
        if (tcNo == null || tcNo.trim().length() != 11 || !tcNo.trim().matches("[0-9]+")) {
            throw new GecersizDegerException("TC kimlik numarası 11 haneli olmalı ve sadece rakamlardan oluşmalı. Girdiğiniz değer: " + tcNo);
        }
        this.tcNo = tcNo.trim();
        setAd(ad);
        setSoyad(soyad);
        setYas(yas);
        setTelefon(telefon);
    }
    /**
     * Telefonunu vermeyen yolcu için kısa yapıcı (constructor overloading).
     * @param tcNo TC kimlik numarası
     * @param ad ad
     * @param soyad soyad
     * @param yas yaş
     */
    public Yolcu(String tcNo, String ad, String soyad, int yas) {
        this(tcNo, ad, soyad, yas, "Belirtilmedi");
    }
    /**
     * @return yolcunun adı ve soyadı birlikte (Beste KAYA)
     */
    public String adSoyad() {
        return ad + " " + soyad.toUpperCase();
    }
    /** @return TC kimlik numarası */
    public String getTcNo() {
        return tcNo;
    }
    /** @return ad */
    public String getAd() {
        return ad;
    }
    /**
     * @param ad boş olamaz
     */
    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizDegerException("Yolcu adı boş bırakılamaz.");
        }
        this.ad = ad.trim();
    }
    /** @return soyad */
    public String getSoyad() {
        return soyad;
    }
    /**
     * @param soyad boş olamaz
     */
    public void setSoyad(String soyad) {
        if (soyad == null || soyad.trim().isEmpty()) {
            throw new GecersizDegerException("Yolcu soyadı boş bırakılamaz.");
        }
        this.soyad = soyad.trim();
    }
    /** @return yaş */
    public int getYas() {
        return yas;
    }
    /**
     * @param yas 0 ile 120 arasında olmalı
     */
    public void setYas(int yas) {
        if (yas < 0 || yas > 120) {
            throw new GecersizDegerException("Lütfen geçerli bir yaş girin (0-120). Girdiğiniz değer: " + yas);
        }
        this.yas = yas;
    }
    /** @return telefon numarası */
    public String getTelefon() {
        return telefon;
    }

    /**
     * @param telefon boşsa "Belirtilmedi" yazılır
     */
    public void setTelefon(String telefon) {
        this.telefon = (telefon == null || telefon.isBlank()) ? "Belirtilmedi" : telefon.trim();
    }

    /**İki yolcu, TC numaraları aynıysa aynı kişi sayılır.*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Yolcu)) return false;
        Yolcu diger = (Yolcu) o;
        return tcNo.equals(diger.tcNo);
    }

    /**equalsı override ettiğimiz için hashCode'u da TC'ye göre yazdık.*/
    @Override
    public int hashCode() {
        return tcNo.hashCode();
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        // String.substring kullanımı ile TC kimlik numarasını maskeliyoruz
        String maskeliTc = tcNo.substring(0, 3) + "******" + tcNo.substring(9);

        return adSoyad() + "  TC: " + maskeliTc + " Yaş: " + yas + " Tel: " + telefon;
    }
}