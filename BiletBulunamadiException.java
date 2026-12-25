package exception;
//Exception yapısı genel konu problemleri için proje başlangıcında kullanıldı.
/**
 * İptal ya da sorgulama için girilen bilet numarası sistemde yoksa fırlatılır.
 */
public class BiletBulunamadiException extends Exception {
    /**
     * @param mesaj hangi biletin bulunamadığını anlatan mesaj
     */
    public BiletBulunamadiException(String mesaj) {
        super(mesaj);
    }
}
