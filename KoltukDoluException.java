package exception;
/**
 * Satılmak istenen koltuk dolu olduğu durumda fırlatılır.
 * Exceptiondan türediği için checkeddir (çağıran yer yakalamak zorundadır).
 */
public class KoltukDoluException extends Exception {
    /** Hata mesajıyla nesne oluşturur. */
    public KoltukDoluException(String mesaj) {
        super(mesaj); // mesajı üst sınıfa (Exception) gönderiyoruz
    }
}