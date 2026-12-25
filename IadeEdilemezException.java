package exception;
/**
 * İade edilemeyen bir bilet (örneğin promosyon bileti ya da kalkış saati geçmiş bilet)
 * iade edilmeye çalışıldığında fırlatılır.
 */
//İade kurallarında (BiletSistemi) detaylı işlendi
public class IadeEdilemezException extends Exception {
    /** Hata mesajıyla nesne oluşturur. */
    public IadeEdilemezException(String mesaj) {
        super(mesaj);
    }
}