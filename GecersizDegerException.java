package exception;
//Genel bir girdi hatası için oluşturulan GecersizDeger exception'ı.
/**
 * Setterlara kurala aykırı bir değer verildiğinde fırlatılır
 * (örneğin null isim, eksi fiyat girdisi, 1-40 dışında koltuk numarası).
 * RuntimeExceptiondan türediği için uncheckeddir.
 */
public class GecersizDegerException extends RuntimeException {
    /**
     *  Hata mesajıyla nesne oluşturur. */
    public GecersizDegerException(String mesaj) {
        super(mesaj);
    }
}
