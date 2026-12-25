package exception;
/**
 * Aranan kalkış, varış ya da tarihte sefer bulunamazsa fırlatılır.
 */
public class SeferBulunamadiException extends Exception {
    /**
     * @param mesaj hangi seferin bulunamadığını anlatan mesaj
     */
    public SeferBulunamadiException(String mesaj) {
        super(mesaj);
    }
}
