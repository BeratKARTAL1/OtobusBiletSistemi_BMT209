package service;
import model.Sefer;
/**
 * Fiziksel bir bilet gişesi. Thread sınıfından türer.
 * Koltukları baştan sona sırayla satmaya çalışır.
 */
//Proje fikrimizdeki eş zamanlı satış simülasyonu sınıfı
public class GiseThread extends Thread {
    private final Sefer sefer;
    /**
     * @param giseAdi gişenin adı (Gişe-1)
     * @param sefer satış yapılacak sefer
     */
    public GiseThread(String giseAdi, Sefer sefer) {
        super(giseAdi);
        this.sefer = sefer;
    }
    /** Thread başlayınca çalışan satış döngüsü. */
    @Override
    public void run() {
        BiletSistemi sistem = BiletSistemi.getInstance();
        for (int koltuk = 1; koltuk <= sefer.koltukSayisi(); koltuk++) {
            sistem.simulasyonSatisiYap(sefer, koltuk, getName());
            try {
                // Gerçek bir gişe gibi her satış arasında kısa bir süre bekliyoruz
                Thread.sleep(10);
            } catch (InterruptedException e) {
                interrupt();
                break; // durdurulduysa satışı bırak
            }
        }
    }
}