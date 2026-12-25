package service;
import arayuz.IadeEdilebilir;
import arayuz.Ucretlendirilebilir;
import exception.*;
import model.*;
import util.DosyaIslemleri;
import util.Depo;
import util.Hesaplayici;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
/**
 * Tüm seferleri, biletleri ve yolcuları yöneten merkez sınıf.
 * Programda tek bir tane olması gerektiği için Singleton olarak tasarlandı.
 */
public class BiletSistemi {
    // Singleton: tek nesne burada tutulur
    private static BiletSistemi ornek;
    // Ayrılan koltuk bu kadar dakika içinde ödenmezse boşa çıkar
    public static final int REZERVASYON_SURESI_DAKIKA = 1;
    private static final String TASIT_DOSYASI = "tasitlar.txt";
    private static final String SEFER_DOSYASI = "seferler.txt";
    private static final String YOLCU_DOSYASI = "yolcular.txt";
    private static final String BILET_DOSYASI = "biletler.txt";
    private static final String OZET_DOSYASI = "ozet.txt";
    // Farklı otobüs türleri tek listede (çok biçimlilik)
    private final List<Tasit> tasitlar = new ArrayList<>();
    // Generic Depo sınıfımız
    private final Depo<Sefer> seferler = new Depo<>();
    private final List<Bilet> biletler = new LinkedList<>();
    // TC numarasına göre yolcular
    private final Map<String, Yolcu> yolcular = new HashMap<>();
    // İç içe koleksiyon: her yolcunun bilet listesi
    private final Map<String, List<Bilet>> yolcuBiletleri = new HashMap<>();
    // Ödemesi beklenen koltuklar ve ayrıldıkları zaman ("seferNo-koltukNo")
    private final Map<String, LocalDateTime> rezervasyonlar = new HashMap<>();
    private double toplamIade = 0;
    // Simülasyon sayaçları
    private int simSatilan;
    private int simReddedilen;
    private int[] simKoltukSatislari;
    /**
     * Dışarıdan nesne oluşturulamasın diye private (Singleton).
     */
    private BiletSistemi() {
        verileriYukle();
    }
    /**
     * Sistemin tek nesnesini verir, yoksa oluşturur.
     * @return BiletSistemi nesnesi
     */
    public static synchronized BiletSistemi getInstance() {
        if (ornek == null) {
            ornek = new BiletSistemi();
        }
        return ornek;
    }
    // ===================== TAŞIT VE SEFER =====================

    /**
     * @return sistemdeki tüm otobüsler
     */
    public List<Tasit> getTasitlar() {
        return tasitlar;
    }
    /**
     * Yeni sefer ekler. Geçmiş bir tarihe sefer eklenemez.
     * @param sefer eklenecek sefer
     */
    public void seferEkle(Sefer sefer) {
        if (sefer.kalktiMi()) {
            throw new GecersizDegerException("Geçmiş bir tarihe sefer eklenemez. Lütfen ileri bir tarih girin.");
        }
        if (seferler.iceriyorMu(sefer)) {
            throw new GecersizDegerException("Bu sefer zaten ekli.");
        }
        seferler.ekle(sefer);
        seferler.sirala();   // seferler kalkış saatine göre sıralı kalsın
        DosyaIslemleri.islemKaydet(simdi() + " | SEFER EKLENDİ | Sefer " + sefer.getSeferNo());
    }
    /**
     * @return tüm seferler
     */
    public List<Sefer> getSeferler() {
        return seferler.tumu();
    }
    /**
     * Numarası verilen seferi bulur.
     * @param seferNo sefer numarası
     * @return bulunan sefer
     * @throws SeferBulunamadiException böyle bir sefer yoksa
     */
    public Sefer seferBul(int seferNo) throws SeferBulunamadiException {
        for (Sefer s : seferler.tumu()) {
            if (s.getSeferNo() == seferNo) {
                return s;
            }
        }
        throw new SeferBulunamadiException(seferNo + " numaralı bir sefer bulunamadı. Lütfen sefer listesinden geçerli bir numara seçin.");
    }
    /**
     * Tarih belirtmeden sadece kalkış ve varış şehrine göre sefer arar (metot overloading).
     * @param kalkis kalkış şehri (bir kısmı da yazılabilir)
     * @param varis varış şehri
     * @return bulunan seferler, kalkış saatine göre sıralı
     * @throws SeferBulunamadiException hiç sefer yoksa
     */
    public List<Sefer> seferAra(String kalkis, String varis) throws SeferBulunamadiException {
        return seferAra(kalkis, varis, null);
    }
    /**
     * Kalkış, varış ve isteğe bağlı tarihe göre henüz kalkmamış seferleri arar.
     * @param kalkis kalkış şehri (bir kısmı da yazılabilir)
     * @param varis varış şehri
     * @param tarih tarih, null ise tüm tarihler
     * @return bulunan seferler, kalkış saatine göre sıralı
     * @throws SeferBulunamadiException hiç sefer yoksa
     */
    public List<Sefer> seferAra(String kalkis, String varis, LocalDate tarih) throws SeferBulunamadiException {
        List<Sefer> sonuc = new ArrayList<>();
        for (Sefer s : seferler.tumu()) {
            if (s.kalktiMi()) {
                continue; // kalkmış seferleri gösterme
            }
            boolean kalkisUygun = s.getKalkisSehri().toLowerCase().contains(kalkis.toLowerCase());
            boolean varisUygun = s.getVarisSehri().toLowerCase().contains(varis.toLowerCase());
            boolean tarihUygun = (tarih == null) || s.getKalkisZamani().toLocalDate().equals(tarih);
            if (kalkisUygun && varisUygun && tarihUygun) {
                sonuc.add(s);
            }
        }
        if (sonuc.isEmpty()) {
            throw new SeferBulunamadiException(kalkis + " -> " + varis + " için uygun sefer bulunamadı. Farklı bir tarih ya da şehir deneyin.");
        }
        Collections.sort(sonuc);
        return sonuc;
    }
    /**
     * Seferleri seçilen ölçüte göre sıralar.
     * @param olcut 1: fiyat (en ucuz), 2: süre (en kısa), 3: kalkış saati (en erken)
     * @return sıralanmış liste
     */
    public List<Sefer> seferleriSirala(int olcut) {
        List<Sefer> liste = new ArrayList<>(seferler.tumu());
        switch (olcut) {
            case 1:
                liste.sort(new Sefer.FiyatKarsilastirici());
                break;
            case 2:
                liste.sort(Sefer.SUREYE_GORE);
                break;
            case 3:
                Collections.sort(liste); // doğal sıralama (compareTo)
                break;
            default:
                throw new GecersizDegerException("Sıralama için 1, 2 ya da 3 seçmelisiniz.");
        }
        return liste;
    }
    /**
     * Seferin koltuk planını hazırlar. Normal otobüs 2+2, lüks otobüs 2+1 dizilir.
     * @param sefer sefer
     * @return koltuk planı
     */
    public String koltukPlani(Sefer sefer) {
        suresiDolanRezervasyonlariBosalt();
        int siradakiKoltuk = (sefer.getTasit() instanceof LuksOtobus) ? 3 : 4;
        StringBuilder plan = new StringBuilder();
        plan.append("Sefer ").append(sefer.getSeferNo()).append(" koltuk planı  (B: boş, R: ödeme bekliyor, D: dolu)\n");
        for (int no = 1; no <= sefer.koltukSayisi(); no++) {
            plan.append(String.format("%2d[%c] ", no, sefer.koltukDurumu(no).getSimge()));
            if (no % siradakiKoltuk == 2) {
                plan.append("   "); // koridor
            }
            if (no % siradakiKoltuk == 0) {
                plan.append("\n");
            }
        }
        return plan.toString();
    }

    // ===================== YOLCU =====================
    /**
     * @param tcNo TC kimlik numarası
     * @return kayıtlı yolcu, yoksa null
     */
    public Yolcu yolcuBul(String tcNo) {
        return yolcular.get(tcNo);
    }

    /**
     * @param yolcu kaydedilecek yolcu
     */
    public void yolcuKaydet(Yolcu yolcu) {
        if (yolcular.containsKey(yolcu.getTcNo())) {
            yolcular.replace(yolcu.getTcNo(), yolcu);// kayıtlı yolcu güncellenir
        } else {
            yolcular.put(yolcu.getTcNo(), yolcu);// yeni yolcu eklenir
        }
    }

    // ===================== SATIŞ =====================
    /**
     * Standart bilet için ödenecek tutarı hesaplar (metot overloading).
     * @param sefer sefer
     * @return standart bilet fiyatı
     */
    public double biletFiyati(Sefer sefer) {
        return biletFiyati(sefer, BiletTuru.STANDART);
    }
    /**
     * Bilet türüne göre ödenecek tutarı hesaplar.
     * @param sefer sefer
     * @param tur bilet türü
     * @return ödenecek tutar
     */
    public double biletFiyati(Sefer sefer, BiletTuru tur) {
        return sefer.seferFiyati() * (1 - tur.getIndirimOrani());
    }
    /**
     * Ödeme alınırken koltuğu geçici olarak ayırır.
     * @param sefer sefer
     * @param koltukNo koltuk numarası
     * @throws SeferKalkmisException sefer kalkmışsa
     * @throws KoltukDoluException koltuk boş değilse
     */
    public void koltukAyir(Sefer sefer, int koltukNo) throws SeferKalkmisException, KoltukDoluException {
        suresiDolanRezervasyonlariBosalt();
        // Formdaki sorun: kalkmış sefere bilet satılmasın
        if (sefer.kalktiMi()) {
            throw new SeferKalkmisException("Sefer " + sefer.getSeferNo() + " " + sefer.getKalkisZamani().format(Sefer.TARIH_BICIMI)
                    + " tarihinde kalktı. Kalkmış bir sefere bilet satılamaz.");
        }
        sefer.koltukRezerveEt(koltukNo);
        rezervasyonlar.put(rezervasyonAnahtari(sefer, koltukNo), LocalDateTime.now());
    }
    /**
     * Ayrılan koltuğu serbest bırakır (ör: yolcu vazgeçerse).
     * @param sefer sefer
     * @param koltukNo koltuk numarası
     */
    public void ayirmaIptal(Sefer sefer, int koltukNo) {
        sefer.koltukBosalt(koltukNo);
        rezervasyonlar.remove(rezervasyonAnahtari(sefer, koltukNo));
    }
    /**
     * Ödemeyi alır ve bileti keser. Önce koltukAyir çağrılmış olmalı.
     * @param sefer sefer
     * @param yolcu yolcu
     * @param koltukNo koltuk numarası
     * @param tur bilet türü
     * @param ekBilgi öğrenci için okul adı, promosyon için kampanya adı
     * @param odenen yolcunun ödediği tutar
     * @return kesilen bilet
     * @throws YetersizOdemeException ödeme eksikse
     * @throws KoltukDoluException süre dolduysa ya da koltuk bu arada satılmışsa
     */
    public Bilet biletSat(Sefer sefer, Yolcu yolcu, int koltukNo, BiletTuru tur, String ekBilgi, double odenen)
            throws YetersizOdemeException, KoltukDoluException {
        // Ödeme anında rezervasyon süresinin dolup dolmadığını kontrol et
        LocalDateTime ayrilmaZamani = rezervasyonlar.get(rezervasyonAnahtari(sefer, koltukNo));
        if (ayrilmaZamani != null && ayrilmaZamani.plusMinutes(REZERVASYON_SURESI_DAKIKA).isBefore(LocalDateTime.now())) {
            ayirmaIptal(sefer, koltukNo);
            throw new KoltukDoluException(REZERVASYON_SURESI_DAKIKA + " dakikalık ödeme süresi dolduğu için rezervasyonunuz iptal edildi.");
        }

        double fiyat = biletFiyati(sefer, tur);
        // Formdaki sorun: ödemesi tamamlanmayan koltuk bloke kalmasın, hemen boşa çıksın
        if (odenen < fiyat) {
            ayirmaIptal(sefer, koltukNo);
            throw new YetersizOdemeException(fiyat - odenen);
        }
        Bilet bilet = biletOlustur(tur, sefer, yolcu, koltukNo, ekBilgi);
        sefer.koltukSat(koltukNo);
        rezervasyonlar.remove(rezervasyonAnahtari(sefer, koltukNo));
        // Interface türünden referans
        Ucretlendirilebilir ucretli = bilet;
        bilet.setOdenenTutar(ucretli.fiyatHesapla());
        biletiKaydet(bilet);
        bilet.bildirimGonder(bilet.bildirimMetniOlustur());
        DosyaIslemleri.islemKaydet(simdi() + " | SATIŞ | Bilet " + bilet.getBiletNo() + " | " + yolcu.adSoyad()
                + " | " + String.format("%.2f TL", bilet.getOdenenTutar()));
        return bilet;
    }
    /**
     * Bilet türüne göre doğru bilet nesnesini oluşturur.
     */
    private Bilet biletOlustur(BiletTuru tur, Sefer sefer, Yolcu yolcu, int koltukNo, String ekBilgi) {
        switch (tur) {
            case OGRENCI:
                return new OgrenciBilet(sefer, yolcu, koltukNo, ekBilgi);
            case PROMOSYON:
                return new PromosyonBilet(sefer, yolcu, koltukNo, ekBilgi);
            default:
                return new StandartBilet(sefer, yolcu, koltukNo);
        }
    }
    /**
     * Bileti listelere ekler.
     */
    private void biletiKaydet(Bilet bilet) {
        biletler.add(bilet);
        String tc = bilet.getYolcu().getTcNo();
        if (!yolcuBiletleri.containsKey(tc)) {
            yolcuBiletleri.put(tc, new ArrayList<>());
        }
        yolcuBiletleri.get(tc).add(bilet);
        yolcular.put(tc, bilet.getYolcu());
    }

    // ===================== İADE =====================
    /**
     * @param biletNo bilet numarası
     * @return bulunan bilet
     * @throws BiletBulunamadiException bilet yoksa
     */
    public Bilet biletBul(long biletNo) throws BiletBulunamadiException {
        for (Bilet b : biletler) {
            if (b.getBiletNo() == biletNo) {
                return b;
            }
        }
        throw new BiletBulunamadiException(biletNo + " numaralı bir bilet bulunamadı. Lütfen bilet numaranızı kontrol edin.");
    }
    /**
     * Bileti iade eder. Promosyon biletleri iade edilemez.
     * @param biletNo bilet numarası
     * @param tcNo bileti iade etmek isteyen yolcunun TC'si
     * @return geri ödenen tutar
     * @throws BiletBulunamadiException bilet yoksa ya da bu yolcuya ait değilse
     * @throws IadeEdilemezException bilet iade edilemiyorsa
     */
    public double biletIadeEt(long biletNo, String tcNo) throws BiletBulunamadiException, IadeEdilemezException {
        Bilet bilet = biletBul(biletNo);
        if (!bilet.getYolcu().getTcNo().equals(tcNo)) {
            throw new BiletBulunamadiException("Bu TC numarasına ait " + biletNo + " numaralı bir bilet yok.");
        }
        // instanceof ile kontrol edip güvenli şekilde downcasting yapıyoruz
        if (bilet instanceof IadeEdilebilir) {
            IadeEdilebilir iadeli = (IadeEdilebilir) bilet;
            double tutar = iadeli.iadeTutariHesapla();
            iadeli.iadeEt();
            toplamIade += tutar;
            bilet.bildirimGonder(biletNo + " numaralı biletiniz iptal edildi. İade tutarı: " + String.format("%.2f TL", tutar));
            DosyaIslemleri.islemKaydet(simdi() + " | İADE | Bilet " + biletNo + " | " + String.format("%.2f TL", tutar));
            return tutar;
        } else {
            throw new IadeEdilemezException("Promosyonlu biletler (yaşlı biletleri dahil) iade edilemez.");
        }
    }

    /**
     * @param tcNo yolcunun TC'si
     * @return yolcunun tüm biletleri, hiç yoksa boş liste
     */
    public List<Bilet> yolcununBiletleri(String tcNo) {
        List<Bilet> liste = yolcuBiletleri.get(tcNo);
        return (liste == null) ? new ArrayList<>() : liste;
    }

    // ===================== REZERVASYON TEMİZLEME =====================

    /** Rezervasyon tablosu için "seferNo-koltukNo" anahtarını üretir. */
    private String rezervasyonAnahtari(Sefer sefer, int koltukNo) {
        return sefer.getSeferNo() + "-" + koltukNo;
    }

    /**
     * Süresi içinde ödenmeyen ayrılmış koltukları boşaltır.
     * Formdaki "ödemesi tamamlanmayan koltuklar sonsuza kadar bloke kalıyor" sorununun çözümü.
     */
    private void suresiDolanRezervasyonlariBosalt() {
        var it = rezervasyonlar.entrySet().iterator();
        while (it.hasNext()) {
            var kayit = it.next();
            if (kayit.getValue().plusMinutes(REZERVASYON_SURESI_DAKIKA).isBefore(LocalDateTime.now())) {
                String[] parcalar = kayit.getKey().split("-");
                int seferNo = Integer.parseInt(parcalar[0]);
                int koltukNo = Integer.parseInt(parcalar[1]);
                try {
                    seferBul(seferNo).koltukBosalt(koltukNo);
                } catch (SeferBulunamadiException e) {
                    // sefer yoksa boşaltılacak koltuk da yok
                }
                it.remove();
            }
        }
    }

    // ===================== RAPOR =====================
    /**
     * Satış, iade ve sefer bazında gelir raporu hazırlar.
     * @return rapor metni
     */
    public String gelirRaporu() {
        List<Double> tumOdemeler = new ArrayList<>();
        Map<Integer, Double> seferGelirleri = new TreeMap<>();      // sefer numarasına göre sıralı
        Map<BiletTuru, Integer> turSayilari = new HashMap<>();
        Set<Yolcu> farkliYolcular = new HashSet<>();                 // aynı yolcu bir kez sayılır
        int aktifBilet = 0;

        for (Bilet b : biletler) {
            tumOdemeler.add(b.getOdenenTutar());
            if (b.isIptalEdildi()) {
                continue;
            }
            aktifBilet++;
            int no = b.getSefer().getSeferNo();
            seferGelirleri.put(no, seferGelirleri.getOrDefault(no, 0.0) + b.getOdenenTutar());
            turSayilari.put(b.biletTuru(), turSayilari.getOrDefault(b.biletTuru(), 0) + 1);
            farkliYolcular.add(b.getYolcu());
        }
        double toplamSatis = Hesaplayici.toplam(tumOdemeler);

        StringBuilder rapor = new StringBuilder();
        rapor.append("========== GELİR RAPORU ==========\n");
        rapor.append("Geçerli bilet sayısı : ").append(aktifBilet).append("\n");
        rapor.append("Farklı yolcu sayısı  : ").append(farkliYolcular.size()).append("\n");
        rapor.append(String.format("Toplam satış         : %.2f TL%n", toplamSatis));
        rapor.append(String.format("Yapılan iade         : %.2f TL%n", toplamIade));
        rapor.append(String.format("Net gelir            : %.2f TL%n", toplamSatis - toplamIade));

        rapor.append("\nBilet türlerine göre:\n");
        for (BiletTuru tur : turSayilari.keySet()) {
            rapor.append("  ").append(tur.getGorunenAd()).append(": ").append(turSayilari.get(tur)).append(" bilet\n");
        }
        rapor.append("\nSeferlere göre gelir:\n");
        for (Map.Entry<Integer, Double> kayit : seferGelirleri.entrySet()) {
            rapor.append(String.format("  Sefer %d: %.2f TL%n", kayit.getKey(), kayit.getValue()));
        }
        return rapor.toString();
    }

    // ===================== SİMÜLASYON =====================
    /**
     * Gişeler ve online kanallar aynı anda aynı seferin koltuklarını satmaya çalışır.
     * Formdaki "aynı koltuk farklı gişe/kanaldan iki kişiye satılıyor" sorununun gösterimi.
     * @return simülasyon sonucu
     */
    public String simulasyonBaslat() {
        Otobus simOtobus = new Otobus("34 SIM 001", "Simülasyon", 12, (short) 2024);
        Sefer simSefer = new Sefer("İstanbul", "Ankara", LocalDateTime.now().plusDays(1), 330, 500, simOtobus);
        simSatilan = 0;
        simReddedilen = 0;
        simKoltukSatislari = new int[simSefer.koltukSayisi()];

        System.out.println("12 koltuklu bir sefer için 2 gişe ve 2 online kanal aynı anda satış yapıyor...\n");

        // Thread sınıfından türeyenler
        GiseThread gise1 = new GiseThread("Gişe-1", simSefer);
        GiseThread gise2 = new GiseThread("Gişe-2", simSefer);
        // Runnable uygulayanlar
        Thread web = new Thread(new OnlineSatisGorevi("Web", simSefer));
        Thread mobil = new Thread(new OnlineSatisGorevi("Mobil", simSefer));

        gise1.start();
        gise2.start();
        web.start();
        mobil.start();

        try {
            // Hepsinin bitmesini bekliyoruz
            gise1.join();
            gise2.join();
            web.join();
            mobil.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Simülasyon yarıda kesildi.";
        }

        int cifteSatis = 0;
        for (int sayi : simKoltukSatislari) {
            if (sayi > 1) {
                cifteSatis++;
            }
        }return "\nSimülasyon bitti.\n"
                + "Satılan koltuk     : " + simSatilan + " / " + simSefer.koltukSayisi() + "\n"
                + "Reddedilen deneme  : " + simReddedilen + "\n"
                + "İki kez satılan    : " + cifteSatis + (cifteSatis == 0 ? "  (hiçbir koltuk iki kişiye satılmadı)" : "");

    }

    /**
     * Simülasyonda bir kanalın bir koltuğu satmayı denemesi.
     * Erişim belirleyicisi yok (paket içi): sadece aynı paketteki GiseThread ve OnlineSatisGorevi kullanır.
     * @param sefer sefer
     * @param koltukNo koltuk numarası
     * @param kanal satış kanalının adı
     */
    void simulasyonSatisiYap(Sefer sefer, int koltukNo, String kanal) {
        try {
            sefer.koltukSat(koltukNo);
            simSonucKaydet(true, koltukNo);
            System.out.println("[" + kanal + "] " + koltukNo + " numaralı koltuk satıldı.");
        } catch (KoltukDoluException e) {
            simSonucKaydet(false, koltukNo);
            System.out.println("[" + kanal + "] " + koltukNo + " numaralı koltuk dolu, satış reddedildi.");
        }
    }

    /**
     * Sayaçları aynı anda iki thread artırmasın diye synchronized.
     */
    private synchronized void simSonucKaydet(boolean basarili, int koltukNo) {
        if (basarili) {
            simSatilan++;
            simKoltukSatislari[koltukNo - 1]++;
        } else {
            simReddedilen++;
        }
    }
    // ===================== DOSYA =====================
    /**
     * Tüm verileri veri klasöründeki dosyalara yazar. Çıkışta çağrılır.
     * İptal edilen biletler kaydedilmez, iade toplamı ozet dosyasında tutulur.
     */
    public void verileriKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (Tasit t : tasitlar) {
            // LuksOtobus aynı zamanda Otobus olduğu için önce onu kontrol ediyoruz
            if (t instanceof LuksOtobus) {
                LuksOtobus l = (LuksOtobus) t;
                satirlar.add("LUKS;" + l.getPlaka() + ";" + l.getMarka() + ";" + l.getKoltukSayisi() + ";"
                        + l.getModelYili() + ";" + l.isIkramVar() + ";" + l.getKoltukGenisligi());
            } else if (t instanceof Otobus) {
                Otobus o = (Otobus) t;
                satirlar.add("OTOBUS;" + o.getPlaka() + ";" + o.getMarka() + ";" + o.getKoltukSayisi() + ";"
                        + o.getModelYili() + ";" + o.isWifiVar() + ";" + o.getKatSayisi());
            }
        }
        DosyaIslemleri.satirlariYaz(TASIT_DOSYASI, satirlar);

        satirlar = new ArrayList<>();
        for (Sefer s : seferler.tumu()) {
            satirlar.add(s.getSeferNo() + ";" + s.getKalkisSehri() + ";" + s.getVarisSehri() + ";"
                    + s.getKalkisZamani().format(Sefer.TARIH_BICIMI) + ";" + s.getSureDakika() + ";"
                    + s.getTabanFiyat() + ";" + s.getTasit().getPlaka());
        }
        DosyaIslemleri.satirlariYaz(SEFER_DOSYASI, satirlar);

        satirlar = new ArrayList<>();
        for (Yolcu y : yolcular.values()) {
            satirlar.add(y.getTcNo() + ";" + y.getAd() + ";" + y.getSoyad() + ";" + y.getYas() + ";" + y.getTelefon());
        }
        DosyaIslemleri.satirlariYaz(YOLCU_DOSYASI, satirlar);

        satirlar = new ArrayList<>();
        // İptal edilen biletler de yazılır; yoksa açılışta toplam satış eksik çıkar
        for (Bilet b : biletler) {
            String ekBilgi = "-";
            if (b instanceof OgrenciBilet) {
                ekBilgi = ((OgrenciBilet) b).getOkulAdi();
            } else if (b instanceof PromosyonBilet) {
                ekBilgi = ((PromosyonBilet) b).getKampanyaAdi();
            }
            // Satır: biletNo;tür;seferNo;tc;koltuk;tutar;ekBilgi;iptal
            satirlar.add(b.getBiletNo() + ";" + b.biletTuru().name() + ";" + b.getSefer().getSeferNo() + ";"
                    + b.getYolcu().getTcNo() + ";" + b.getKoltukNo() + ";" + b.getOdenenTutar() + ";" + ekBilgi
                    + ";" + b.isIptalEdildi());
        }
        DosyaIslemleri.satirlariYaz(BILET_DOSYASI, satirlar);

        DosyaIslemleri.satirlariYaz(OZET_DOSYASI, List.of(String.valueOf(toplamIade)));
    }
    /**
     * Program açılırken kayıtlı verileri dosyalardan okur. Hiç veri yoksa örnek veri oluşturur.
     */
    private void verileriYukle() {
        Map<String, Tasit> plakayaGoreTasit = new HashMap<>();
        for (String satir : DosyaIslemleri.satirlariOku(TASIT_DOSYASI)) {
            String[] p = satir.split(";");
            try {
                Tasit t;
                if (p[0].equals("LUKS")) {
                    t = new LuksOtobus(p[1], p[2], Integer.parseInt(p[3]), Short.parseShort(p[4]),
                            Boolean.parseBoolean(p[5]), Float.parseFloat(p[6]));
                } else {
                    t = new Otobus(p[1], p[2], Integer.parseInt(p[3]), Short.parseShort(p[4]),
                            Boolean.parseBoolean(p[5]), Byte.parseByte(p[6]));
                }
                tasitlar.add(t);
                plakayaGoreTasit.put(t.getPlaka(), t);
            } catch (NumberFormatException e) {
                System.out.println("Otobüs kaydında hatalı sayı var, satır atlandı: " + satir);
            } catch (Exception e) {
                System.out.println("Otobüs kaydı okunamadı, satır atlandı: " + satir);
            }
        }
        // Dosyadaki eski sefer numarasından yeni sefer nesnesine
        Map<Integer, Sefer> eskiNoyaGoreSefer = new HashMap<>();
        for (String satir : DosyaIslemleri.satirlariOku(SEFER_DOSYASI)) {
            String[] p = satir.split(";");
            try {
                Sefer s = new Sefer(p[1], p[2], LocalDateTime.parse(p[3], Sefer.TARIH_BICIMI),
                        Integer.parseInt(p[4]), Double.parseDouble(p[5]), plakayaGoreTasit.get(p[6]));
                seferler.ekle(s);
                eskiNoyaGoreSefer.put(Integer.parseInt(p[0]), s);
            } catch (NumberFormatException e) {
                System.out.println("Sefer kaydında hatalı sayı var, satır atlandı: " + satir);
            } catch (Exception e) {
                System.out.println("Sefer kaydı okunamadı, satır atlandı: " + satir);
            }
        }
        for (String satir : DosyaIslemleri.satirlariOku(YOLCU_DOSYASI)) {
            String[] p = satir.split(";");
            try {
                yolcuKaydet(new Yolcu(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4]));
            } catch (Exception e) {
                System.out.println("Yolcu kaydı okunamadı, satır atlandı: " + satir);
            }
        }

        for (String satir : DosyaIslemleri.satirlariOku(BILET_DOSYASI)) {
            String[] p = satir.split(";");
            try {
                // Yeni satırda başta bilet no, sonda iptal bilgisi var (8 alan).
                // Eski dosyalar (6 alan) de okunabilsin diye k kadar kaydırıyoruz.
                int k = (p.length >= 8) ? 1 : 0;
                Sefer s = eskiNoyaGoreSefer.get(Integer.parseInt(p[k + 1]));
                Yolcu y = yolcular.get(p[k + 2]);
                if (s == null || y == null) {
                    continue;
                }
                int koltuk = Integer.parseInt(p[k + 3]);
                if (k == 1) {
                    Bilet.sayaciAyarla(Long.parseLong(p[0]) - 1);   // bilet eski numarasını alsın
                }
                Bilet b = biletOlustur(BiletTuru.valueOf(p[k]), s, y, koltuk, p[k + 5]);
                boolean iptal = (k == 1) && Boolean.parseBoolean(p[7]);
                if (iptal) {
                    b.setIptalEdildi(true);   // iptal edilmiş bilet koltuğu doldurmaz
                } else {
                    s.koltukSat(koltuk);
                }
                b.setOdenenTutar(Double.parseDouble(p[k + 4]));
                biletiKaydet(b);
            } catch (KoltukDoluException e) {
                System.out.println("Aynı koltuğa iki bilet kaydı bulundu, biri atlandı: " + satir);
            } catch (Exception e) {
                System.out.println("Bilet kaydı okunamadı, satır atlandı: " + satir);
            }
        }

        List<String> ozet = DosyaIslemleri.satirlariOku(OZET_DOSYASI);
        if (!ozet.isEmpty()) {
            toplamIade = Double.parseDouble(ozet.get(0));
        }

        if (tasitlar.isEmpty()) {
            ornekVerileriOlustur();
        }
    }
    /**
     * Program ilk kez açıldığında denenebilsin diye birkaç otobüs ve sefer ekler.
     */
    private void ornekVerileriOlustur() {
        Otobus otobus1 = new Otobus("34 ABC 123", "Mercedes", 46, (short) 2020, true, (byte) 1);
        Otobus otobus2 = new Otobus("06 DEF 456", "MAN", 40, (short) 2018);
        LuksOtobus luks = new LuksOtobus("35 LKS 789", "Mercedes", 30, (short) 2023, true, 55.5f);
        tasitlar.add(otobus1);
        tasitlar.add(otobus2);
        tasitlar.add(luks);
        LocalDate bugun = LocalDate.now();
        seferler.ekle(new Sefer("İstanbul", "Ankara", bugun.plusDays(1).atTime(9, 0), 330, 500, otobus1));
        seferler.ekle(new Sefer("İstanbul", "İzmir", bugun.plusDays(1).atTime(14, 0), 480, 600, luks));
        seferler.ekle(new Sefer("Ankara", "Antalya", bugun.plusDays(2).atTime(22, 30), 540, 550, otobus2));
        seferler.ekle(new Sefer("Bursa", "İstanbul", bugun.plusDays(3).atTime(7, 15), 150, 250, otobus1));
    }
    /**
     * @return şu anki tarih ve saat, kayıtlarda kullanmak için
     */
    private String simdi() {
        return LocalDateTime.now().format(Sefer.TARIH_BICIMI);
    }
}