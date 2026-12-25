package util;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/**
 * Her türlü karşılaştırılabilir nesneyi tutabilen generic depo.
 * Seferleri, biletleri vb. saklamak için kullanılır.
 * @param <T> depoda tutulacak tür (Comparable olmak zorunda)
 */
public class Depo<T extends Comparable<T>> {
    // List arayüzünü referans tipi olarak kullanıyoruz
    private final List<T> elemanlar = new ArrayList<>();
    /**
     * Depoya eleman ekler.
     * @param eleman eklenecek eleman
     */
    public void ekle(T eleman) {
        elemanlar.add(eleman);
    }
    /**
     * Depodan eleman siler.
     * @param eleman silinecek eleman
     * @return silindiyse true
     */
    public boolean sil(T eleman) {
        return elemanlar.remove(eleman);
    }
    /**
     * Var olan bir elemanı yenisiyle değiştirir.
     * @param eski değişecek eleman
     * @param yeni yerine konacak eleman
     * @return bulunup değiştirildiyse true
     */
    public boolean guncelle(T eski, T yeni) {
        int sira = elemanlar.indexOf(eski);
        if (sira == -1) {
            return false;
        }
        elemanlar.set(sira, yeni);
        return true;
    }
    /**
     * @param eleman aranacak eleman
     * @return depoda varsa true
     */
    public boolean iceriyorMu(T eleman) {
        return elemanlar.contains(eleman);
    }
    /**
     * Elemanları doğal sıralamaya göre sıralar.
     */
    public void sirala() {
        Collections.sort(elemanlar);
    }
    /**
     * @return elemanların değiştirilemeyen bir kopyası
     */
    public List<T> tumu() {
        return Collections.unmodifiableList(elemanlar);
    }
    /**
     * @return depodaki eleman sayısı döner
     */
    public int boyut() {
        return elemanlar.size();
    }
}