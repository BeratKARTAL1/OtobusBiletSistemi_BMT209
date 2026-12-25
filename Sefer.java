package model;
import exception.GecersizDegerException;
import exception.KoltukDoluException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
/**
 * Bir otobüs seferini ve koltuklarının durumunu tutar.
 * Doğal sıralaması kalkış zamanına göredir (Comparable).
 */
public class Sefer implements Comparable<Sefer> {
    // Sefer numaralarını otomatik vermek için static sayaç ekledik buraya
    private static int sonSeferNo = 100;

    // Tarihi ekranda düzgün göstermek için ortak biçim (ör: 25.12.2026 14:30) standart bir gösterim olmasını istedik
    public static final DateTimeFormatter TARIH_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final int seferNo;
    private String kalkisSehri;
    private String varisSehri;
    private LocalDateTime kalkisZamani;
    private int sureDakika;
    private double tabanFiyat;
    private Tasit tasit;
    // Her koltuğun durumunu tutan tek boyutlu dizi
    private KoltukDurumu[] koltuklar;
    /**
     * Seferi oluşturur, tüm koltukları boş olarak başlatır.
     * @param kalkisSehri nereden
     * @param varisSehri nereye
     * @param kalkisZamani kalkış tarihi ve saati
     * @param sureDakika yolculuk süresi (dakika)
     * @param tabanFiyat indirimsiz bilet fiyatı
     * @param tasit seferi yapacak otobüs
     */
    public Sefer(String kalkisSehri, String varisSehri, LocalDateTime kalkisZamani,
                 int sureDakika, double tabanFiyat, Tasit tasit) {
        this.seferNo = ++sonSeferNo;
        setKalkisSehri(kalkisSehri);
        setVarisSehri(varisSehri);
        setKalkisZamani(kalkisZamani);
        setSureDakika(sureDakika);
        setTabanFiyat(tabanFiyat);
        setTasit(tasit);
    }
    /**
     * Koltuğu satılmış (DOLU) olarak işaretler.
     * synchronized: aynı anda iki gişe aynı koltuğu satamasın diye.
     * @param koltukNo 1'den başlayan koltuk numarası
     * @throws KoltukDoluException koltuk daha önce satılmışsa
     */
    public synchronized void koltukSat(int koltukNo) throws KoltukDoluException {
        int i = indeksBul(koltukNo);
        if (koltuklar[i] == KoltukDurumu.DOLU) {
            throw new KoltukDoluException(koltukNo + " numaralı koltuk başka bir yolcuya satılmış. Lütfen boş bir koltuk seçin.");
        }
        koltuklar[i] = KoltukDurumu.DOLU;
    }
    /**
     * Ödeme beklenirken koltuğu geçici olarak ayırır.
     * @param koltukNo koltuk numarası
     * @throws KoltukDoluException koltuk boş değilse
     */
    public synchronized void koltukRezerveEt(int koltukNo) throws KoltukDoluException {
        int i = indeksBul(koltukNo);
        if (koltuklar[i] != KoltukDurumu.BOS) {
            throw new KoltukDoluException(koltukNo + " numaralı koltuk şu an müsait değil. Lütfen boş bir koltuk seçin.");
        }
        koltuklar[i] = KoltukDurumu.REZERVE;
    }

    /**
     * İade ya da ödeme yapılmadığında koltuğu tekrar boşaltır.
     * @param koltukNo koltuk numarası
     */
    public synchronized void koltukBosalt(int koltukNo) {
        koltuklar[indeksBul(koltukNo)] = KoltukDurumu.BOS;
    }
    /**
     * Koltuk numarasını dizi indeksine çevirir, aralık dışıysa hata verir.
     * Sadece bu sınıfta kullanıldığı için private.
     */
    private int indeksBul(int koltukNo) {
        if (koltukNo < 1 || koltukNo > koltuklar.length) {
            throw new GecersizDegerException("Bu otobüste 1 ile " + koltuklar.length + " arasında koltuk var. Girdiğiniz koltuk numarası: " + koltukNo);
        }
        return koltukNo - 1;
    }
    /**
     * @param koltukNo koltuk numarası
     * @return koltuğun şu anki durumu
     */
    public KoltukDurumu koltukDurumu(int koltukNo) {
        return koltuklar[indeksBul(koltukNo)];
    }
    /**
     * @return toplam koltuk sayısı
     */
    public int koltukSayisi() {
        return koltuklar.length;
    }
    /**
     * @return boş koltuk sayısı
     */
    public int bosKoltukSayisi() {
        int sayac = 0;
        // for-each döngüsü ile tüm koltukları geziyoruz
        for (KoltukDurumu durum : koltuklar) {
            if (durum == KoltukDurumu.BOS) {
                sayac++;
            }
        }
        return sayac;
    }
    /**
     * Seferin kalkış saati geçmiş mi diye bakar.
     * @return kalktıysa true
     */
    public boolean kalktiMi() {
        return kalkisZamani.isBefore(LocalDateTime.now());
    }
    /**
     * Kalkış zamanına süreyi ekleyerek varış zamanını hesaplar.
     * @return tahmini varış zamanı
     */
    public LocalDateTime varisZamani() {
        return kalkisZamani.plusMinutes(sureDakika);
    }
    /**
     * Otobüs tipine göre bilet fiyatını hesaplar (lüks otobüs daha pahalı).
     * Burada dinamik bağlama var: hangi taşıtsa onun fiyatCarpani çalışır.
     * @return seferin bilet fiyatı
     */
    public double seferFiyati() {
        return tabanFiyat * tasit.fiyatCarpani();
    }
    /**
     * Doğal sıralama: önce kalkan sefer önce gelir.
     */
    @Override
    public int compareTo(Sefer diger) {
        return this.kalkisZamani.compareTo(diger.kalkisZamani);
    }
    /**
     * Seferleri fiyata göre (ucuzdan pahalıya) sıralayan iç sınıf.
     */
    public static class FiyatKarsilastirici implements Comparator<Sefer> {
        /** İki seferi bu ölçüte göre karşılaştırır. */
        @Override
        public int compare(Sefer s1, Sefer s2) {
            return Double.compare(s1.seferFiyati(), s2.seferFiyati());
        }
    }
    /**
     * Seferleri süreye göre (kısadan uzuna) sıralayan anonim sınıf.
     */
    public static final Comparator<Sefer> SUREYE_GORE = new Comparator<Sefer>() {
        /** İki seferi bu ölçüte göre karşılaştırır. */
        @Override
        public int compare(Sefer s1, Sefer s2) {
            return Integer.compare(s1.sureDakika, s2.sureDakika);
        }
    };
    /** @return sefer numarası */
    public int getSeferNo() {
        return seferNo;
    }
    /** @return kalkış şehri */
    public String getKalkisSehri() {
        return kalkisSehri;
    }
    /**
     * @param kalkisSehri boş olamaz
     */
    public void setKalkisSehri(String kalkisSehri) {
        if (kalkisSehri == null || kalkisSehri.isBlank()) {
            throw new GecersizDegerException("Kalkış şehri boş bırakılamaz. Örnek: İstanbul");
        }
        this.kalkisSehri = kalkisSehri.trim();
    }
    /** @return varış şehri */
    public String getVarisSehri() {
        return varisSehri;
    }
    /**
     * @param varisSehri boş olamaz ve kalkış şehriyle aynı olamaz
     */
    public void setVarisSehri(String varisSehri) {
        if (varisSehri == null || varisSehri.isBlank()) {
            throw new GecersizDegerException("Varış şehri boş bırakılamaz. Örnek: Ankara");
        }
        // String karşılaştırmasında == değil equals kullanıyoruz
        if (varisSehri.trim().equalsIgnoreCase(kalkisSehri)) {
            throw new GecersizDegerException("Kalkış ve varış şehri aynı olamaz. Lütfen farklı bir varış şehri girin.");
        }
        this.varisSehri = varisSehri.trim();
    }
    /** @return kalkış tarihi ve saati */
    public LocalDateTime getKalkisZamani() {
        return kalkisZamani;
    }
    /**
     * @param kalkisZamani boş olamaz
     */
    public void setKalkisZamani(LocalDateTime kalkisZamani) {
        if (kalkisZamani == null) {
            throw new GecersizDegerException("Kalkış tarihi ve saati boş bırakılamaz. Örnek: 25.12.2026 14:30");
        }
        this.kalkisZamani = kalkisZamani;
    }
    /** @return yolculuk süresi (dakika) */
    public int getSureDakika() {
        return sureDakika;
    }

    /**
     * @param sureDakika 30 dakika ile 24 saat arasında olmalı
     */
    public void setSureDakika(int sureDakika) {
        if (sureDakika < 30 || sureDakika > 1440) {
            throw new GecersizDegerException("Yolculuk süresi en az 30 dakika, en fazla 24 saat (1440 dakika) olabilir. Girdiğiniz değer: " + sureDakika + " dakika");
        }
        this.sureDakika = sureDakika;
    }

    /** @return taban fiyat */
    public double getTabanFiyat() {
        return tabanFiyat;
    }

    /**
     * @param tabanFiyat 0'dan büyük, en fazla 10000 TL olmalı
     */
    public void setTabanFiyat(double tabanFiyat) {
        if (tabanFiyat <= 0 || tabanFiyat > 10000) {
            throw new GecersizDegerException("Bilet fiyatı 0 TL'den büyük ve en fazla 10.000 TL olmalı. Girdiğiniz değer: " + tabanFiyat + " TL");
        }
        this.tabanFiyat = tabanFiyat;
    }

    /** @return seferi yapan otobüs */
    public Tasit getTasit() {
        return tasit;
    }

    /**
     * Otobüs değişince koltuklar yeni otobüsün koltuk sayısına göre kurulur.
     * @param tasit boş olamaz
     */
    public void setTasit(Tasit tasit) {
        if (tasit == null) {
            throw new GecersizDegerException("Sefer için bir otobüs seçmelisiniz.");
        }
        this.tasit = tasit;
        this.koltuklar = new KoltukDurumu[tasit.getKoltukSayisi()];
        // Klasik for döngüsü ile tüm koltukları boş yapıyoruz
        for (int i = 0; i < koltuklar.length; i++) {
            koltuklar[i] = KoltukDurumu.BOS;
        }
    }
    /**
     * İki sefer, sefer numaraları aynıysa aynı sayılır.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sefer)) return false;
        return seferNo == ((Sefer) o).seferNo;
    }
    /** equals ile uyumlu hash değeri üretir. */
    @Override
    public int hashCode() {
        return Integer.hashCode(seferNo);
    }
    /** Nesnenin bilgilerini ekranda gösterilecek yazı olarak döndürür. */
    @Override
    public String toString() {
        return "Sefer " + seferNo + " | " + kalkisSehri + " -> " + varisSehri +"\n"
                + "  Kalkış: " + kalkisZamani.format(TARIH_BICIMI) +"\n"
                + "  Süre: " + sureDakika / 60 + " sa " + sureDakika % 60 + " dk" +"\n"
                + "  Fiyat: " + String.format("%.2f", seferFiyati()) + " TL" +"\n"
                + "  Boş koltuk: " + bosKoltukSayisi() + "/" + koltuklar.length +"\n"
                + "  " + tasit.kisaBilgi();
    }
}