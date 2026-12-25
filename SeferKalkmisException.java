package exception;
/**
 * Kalkış saati geçmiş bir sefere bilet satılmak istenirse fırlatılır.
 */
public class SeferKalkmisException extends Exception {
    /**
     * @param mesaj hangi seferin kalktığını anlatan mesaj
     */
    public SeferKalkmisException(String mesaj) {
        super(mesaj);
    }
}