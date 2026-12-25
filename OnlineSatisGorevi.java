package service;
import model.Sefer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
/**
 * Web sitesi ya da mobil uygulama gibi online satış kanalı. Runnable arayüzünü uygular.
 * Online müşteriler koltukları rastgele seçtiği için koltuklar karışık sırayla denenir.
 */
public class OnlineSatisGorevi implements Runnable {
    private final String kanalAdi;
    private final Sefer sefer;
    private final Random rastgele = new Random();
    /**
     * @param kanalAdi kanalın adı ( Web, Mobil)
     * @param sefer satış yapılacak sefer
     */
    public OnlineSatisGorevi(String kanalAdi, Sefer sefer) {
        this.kanalAdi = kanalAdi;
        this.sefer = sefer;
    }
    /** Thread başlayınca çalışan satış döngüsü. */
    @Override
    public void run() {
        BiletSistemi sistem = BiletSistemi.getInstance();
        List<Integer> koltuklar = new ArrayList<>();
        for (int i = 1; i <= sefer.koltukSayisi(); i++) {
            koltuklar.add(i);
        }
        Collections.shuffle(koltuklar);
        for (int koltuk : koltuklar) {
            sistem.simulasyonSatisiYap(sefer, koltuk, kanalAdi);
            try {
                // Her müşteri farklı hızda olduğu için 5-15 ms arası rastgele bekliyoruz
                Thread.sleep(5 + rastgele.nextInt(11));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}