package arayuz;
/**
 * Yolcuya bildirim gönderebilen sınıfların uygulaması gereken metotları tanımlar.
 */
public interface Bildirilebilir {
    /**
     * Verilen mesajı yolcuya bildirim olarak gönderir.
     * @param mesaj gönderilecek mesaj
     */
    void bildirimGonder(String mesaj);
    /**
     * Gönderilecek bildirimin metnini hazırlar.
     * @return bildirim metni
     */
    String bildirimMetniOlustur();
    /**
     * Yolcunun bildirim almayı kabul edip etmediğini kontrol eder.
     * @return izin varsa true
     */
    boolean bildirimIzniVarMi();
}