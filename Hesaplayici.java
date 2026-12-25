package util;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * Hesaplama işlerini yapan yardımcı sınıf.
 * Kimse bu sınıftan türetme yapmasın diye kendisi final, nesne oluşturulmasın diye yapıcısı private.
 */
public final class Hesaplayici {
    // Şehirler arası yaklaşık mesafeler (km), 2 boyutlu dizi kullanım örneğimiz
    private static final String[] SEHIRLER = {"İstanbul", "Ankara", "İzmir", "Bursa", "Antalya","Adana"};
    private static final int[][] MESAFELER;
    // Şehir adından dizideki sırasını hızlı bulmak için var olan bir metot
    private static final Map<String, Integer> SEHIR_SIRASI = new HashMap<>();

    // static blok, sınıf ilk kullanıldığında bir kez çalışır, tabloyu hazırlar
    static {
        MESAFELER = new int[][]{
                //İst Ank İzm Bur Ant Ada
                {0,450,480,155,700,800}, // İstanbul
                {450,0,590,385,480,500}, // Ankara
                {480,590,0,330,460,320}, // İzmir
                {155,385,330,0,540,180}, // Bursa
                {700,480,460,540,0,290}, // Antalya
                {800,500,320,180,290,0} //Adana
        };
        for (int i = 0; i < SEHIRLER.length; i++) {
            SEHIR_SIRASI.put(SEHIRLER[i].toLowerCase(), i);
        }
    }
    // Nesne oluşturulmasın diye private yapıcı kullandık
    private Hesaplayici() {
    }
    /**
     * İki şehir arasındaki mesafeyi verir.
     * @param sehir1 kalkış şehri
     * @param sehir2 varış şehri
     * @return mesafe (km) cinsinden, tabloda yoksa -1
     */
    public static int mesafe(String sehir1, String sehir2) {
        Integer i = SEHIR_SIRASI.get(sehir1.toLowerCase());
        Integer j = SEHIR_SIRASI.get(sehir2.toLowerCase());
        return (i == null || j == null) ? -1 : MESAFELER[i][j];
    }
    /**
     * Mesafe tablosunu metin olarak hazırlar (hem konsol hem GUI kullanabilsin diye).
     * @return biçimlendirilmiş mesafe tablosu
     */
    public static String mesafeTablosuMetni() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-10s", ""));
        for (String sehir : SEHIRLER) {
            sb.append(String.format("%-10s", sehir));
        }
        sb.append("\n");
        for (int i = 0; i < MESAFELER.length; i++) {
            sb.append(String.format("%-10s", SEHIRLER[i]));
            for (int j = 0; j < MESAFELER[i].length; j++) {
                sb.append(String.format("%-10d", MESAFELER[i][j]));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
    /**
     * Mesafe tablosunu ekrana yazdırır (2 boyutlu diziyi iç içe döngüyle geziyoruz).
     */
    public static void mesafeTablosuYazdir() {
        System.out.print(mesafeTablosuMetni());
    }
    /**
     * Dakikayı "3 sa 30 dk" biçimine çevirir.
     * @param dakika toplam dakika
     * @return Biçimlendirilmiş süre metnini döndürür
     */
    public static String sureYaz(int dakika) {
        return dakika / 60 + " sa " + dakika % 60 + " dk";
    }
    /**
     * Bir listedeki en küçük elemanı bulur (generic metot, sınırlı tür).
     * @param liste aranacak liste
     * @param <T> karşılaştırılabilir herhangi bir tür
     * @return en küçük eleman, liste boşsa null döner
     */
    //iki comparable kullanıldı ikiside sıralama için kullanıldı
    public static <T extends Comparable<T>> T enKucuk(List<T> liste) {
        if (liste.isEmpty()) {return null;}
        T enKucuk = liste.get(0);
        for (T eleman : liste) {
            if (eleman.compareTo(enKucuk) < 0) {
                enKucuk = eleman;
            }
        }
        return enKucuk;
    }
    /** Bir listedeki en büyük elemanı bulur (generic metot, sınırlı tür).*/
    public static <T extends Comparable<T>> T enBuyuk(List<T> liste) {
        if (liste.isEmpty()) {
            return null;
        }
        T enBuyuk = liste.get(0);
        for (T eleman : liste) {
            if (eleman.compareTo(enBuyuk) > 0) {
                enBuyuk = eleman;
            }
        }
        return enBuyuk;
    }
    /**
     * Sayı listesinin toplamını hesaplar (wildcard kullanımı).
     * Integer, Double gibi her türlü sayı listesini kabul eder.
     * @param sayilar toplanacak sayılar
     * @return toplam
     */
    //wildcard gereksinimini burada kullandık
    public static double toplam(List<? extends Number> sayilar) {
        double toplam = 0;
        for (Number sayi : sayilar) {
            toplam += sayi.doubleValue();
        }
        return toplam;
    }
}