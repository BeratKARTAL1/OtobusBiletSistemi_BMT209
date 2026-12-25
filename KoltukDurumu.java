package model;
/**
 * Bir koltuğun boş, rezerve ya da dolu olduğunu gösterir.
 */
public enum KoltukDurumu {
    // Koltuk planında her durum bir harfle gösterilecek
    BOS('B'),
    REZERVE('R'),
    DOLU('D');
    // Koltuk planında yazılacak harf (char tipini burada kullanmış olduk)
    private final char simge;
    /**
     * Enum yapıcısı kullanıldı
     * @param simge koltuk planında gösterilecek harf
     */
    //Enum yapıcı public olmaz
    KoltukDurumu(char simge) {
        //this kullanımı
        this.simge = simge;
    }
    /**
     * @return koltuk planındaki harf
     */
    public char getSimge() {
        return simge;
    }
}