package arayuz;
/**
 * Fiyatı hesaplanabilen sınıfların uygulaması gereken metotları tanımlar.
 */
public interface Ucretlendirilebilir {
    /**
     * İndirim uygulanmış son fiyatı hesaplar.
     * @return son fiyat (TL cinsinden)
     */
    double fiyatHesapla();
    /**
     * Uygulanan indirim oranını verir.
     * @return indirim oranı ( 0.20 = yüzde 20)
     */
    double indirimOrani();
    /**
     * Fiyat bilgisini yazı olarak hazırlar.
     * @return fiyat bilgisi
     */
    String fiyatBilgisi();
}