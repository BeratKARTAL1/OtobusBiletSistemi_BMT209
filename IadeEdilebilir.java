package arayuz;
import exception.IadeEdilemezException;
//import kullanımı
/**
 * İade edilebilen biletlerin uygulaması gereken metotları tanımlar.
 */
public interface IadeEdilebilir {
    /**
     * Biletin şuan iade edilip edilemeyeceğini kontrol eder.
     * @return iade edilebiliyorsa true
     */
    boolean iadeEdilebilirMi();
    /**
     * Yolcuya geri ödenecek tutarı hesaplar.
     * @return iade tutarı (TL olacak şekilde)
     */
    double iadeTutariHesapla();
    /**
     * Bileti iade eder.
     * @throws IadeEdilemezException bilet iade edilemiyorsa kullanılır.
     */
    void iadeEt() throws IadeEdilemezException;
}