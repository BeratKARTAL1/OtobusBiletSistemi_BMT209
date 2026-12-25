package gui;
import app.OtobusBiletUygulamasi;
import model.*;
import service.BiletSistemi;
import util.DosyaIslemleri;
import util.Hesaplayici;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
// Konsol yanında ikinci bir çıktı alanı (AnaPencere)
/**
 * Basit Swing penceresi -> Solda konsoldaki menü maddeleri kadar buton, sağda sonuç alanı vardır.
 * Tüm iş mantığı BiletSistemi sınıfında
 * bu sınıf sadece soru sorar ve sonucu yazar.
 */
public class AnaPencere extends JFrame {

    private final BiletSistemi sistem = BiletSistemi.getInstance();
    private final JTextArea alan = new JTextArea();
    private final JPanel butonlar = new JPanel(new GridLayout(0, 1, 4, 4));
    private Yolcu aktifYolcu;   // yönetici girişinde boş kalır

    /** Pencereyi kurar, giriş ister , giriş olmazsa program kapanır. */
    public AnaPencere() {
        super("Şehirlerarası Otobüs Bilet Sistemi");
        if (!girisYap()) {
            System.exit(0);
        }
        // Pencere kapanırken verileri kaydet (anonim iç sınıf)
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sistem.verileriKaydet();
                System.exit(0);
            }
        });

        if (aktifYolcu != null) {
            buton("1) Seferleri listele", () -> yaz(liste(sistem.getSeferler())));
            buton("2) Sefer ara", this::seferAra);
            buton("3) Seferleri sırala", this::seferleriSirala);
            buton("4) Koltuk planını göster", this::koltukPlaniGoster);
            buton("5) Bilet al", this::biletAl);
            buton("6) Bilet iptal / iade", this::biletIade);
            buton("7) Biletlerimi göster", () -> yaz(liste(sistem.yolcununBiletleri(aktifYolcu.getTcNo()))));
        } else {
            buton("1) Sefer ekle", this::seferEkle);
            buton("2) Seferleri listele", () -> yaz(liste(sistem.getSeferler())));
            buton("3) Koltuk planını göster", this::koltukPlaniGoster);
            buton("4) Gelir raporu", () -> yaz(sistem.gelirRaporu()));
            buton("5) Eş zamanlı satış simülasyonu", this::simulasyon);
            buton("6) Şehirler arası mesafe tablosu", () -> yaz(Hesaplayici.mesafeTablosuMetni()));
            buton("7) Veri dosyası kayıt sayıları", this::dosyaKayitlari);
        }
        buton("0) Çıkış", () -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));

        alan.setEditable(false);
        alan.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        yaz(aktifYolcu != null ? "Hoş geldiniz " + aktifYolcu.adSoyad() + "! Soldan bir işlem seçin." : "Hoş geldiniz, yönetici. Soldan bir işlem seçin.");
        add(butonlar, BorderLayout.WEST);
        add(new JScrollPane(alan), BorderLayout.CENTER);
        setSize(950, 550);
        setLocationRelativeTo(null);
    }
    // ===================== GİRİŞ =====================
    /** @return yolcu ya da yönetici girişi başarılıysa true, vazgeçilirse false döndürür */
    private boolean girisYap() {
        String[] secenekler = {"Yolcu girişi", "Yönetici girişi"};
        int secim = JOptionPane.showOptionDialog(null, "Giriş türünü seçin", "Giriş", 0, JOptionPane.QUESTION_MESSAGE, null, secenekler, secenekler[0]);
        if (secim == 0) {
            //Konsoldaki gibi hatalı TC'de tekrar sorulur, boş bırakılırsa vazgeçilir
            //Konsol ve anapencere aynı özelliklere sahiptir
            while (true) {
                String tc = sor("TC kimlik no (vazgeçmek için boş bırakın):").trim();
                if (tc.isEmpty()) {
                    return false;
                }
                if (!tc.matches("[0-9]{11}")) {
                    hata("TC kimlik numarası 11 haneli olmalıdır ve sadece rakamlardan oluşmalıdır.");
                    continue;
                }
                aktifYolcu = sistem.yolcuBul(tc);
                if (aktifYolcu == null) {
                    aktifYolcu = yolcuKaydet(tc);
                }
                return aktifYolcu != null;
            }
        }
        if (secim == 1) {
            // Konsoldaki gibi 3 deneme hakkı
            for (int hak = 3; hak > 0; hak--) {
                if (OtobusBiletUygulamasi.yoneticiBilgileriDogruMu(sor("Kullanıcı adı:"), sor("Şifre:"))) {
                    return true;
                }
                hata("Kullanıcı adı ya da şifre hatalı. Kalan hak: " + (hak - 1));
            }
        }
        return false;
    }

    /** Kaydı olmayan yolcuyu kaydeder; hatalı bilgide tekrar sorar. @return yeni yolcu, vazgeçilirse null */
    private Yolcu yolcuKaydet(String tc) {
        while (true) {
            String ad = sor("Sistemde kaydınız yok.\nAd (vazgeçmek için boş bırakın):").trim();
            if (ad.isEmpty()) {
                return null;
            }
            try {
                Yolcu yeni =new Yolcu(tc, ad, sor("Soyad:"), sayi("Yaş:"), sor("Telefon (boş bırakabilirsiniz):"));
                sistem.yolcuKaydet(yeni);
                return yeni;
            } catch (Exception e) {   // boş soyad, harfli yaş, hatalı telefon gibi girdiler
                hata("Kayıt yapılamadı. " + mesaj(e));
            }
        }
    }

    // ===================== MENÜ İŞLEMLERİ =====================
    // Her metot try-catch ile çalışır: hatalı girişte ya da İptal'de mesaj gösterilir, program kapanmaz. Ayrı bir düzenektir
    /** Yönetici için yeni sefer ekler; otobüs listeden seçilir. */
    private void seferEkle() {
        Object otobus = JOptionPane.showInputDialog(this, "Otobüs seçin:", "Sefer ekle", JOptionPane.QUESTION_MESSAGE, null, sistem.getTasitlar().toArray(), null);
        if (otobus == null) {
            return;
        }
        try {
            Sefer yeni = new Sefer(sor("Kalkış şehri:"), sor("Varış şehri:"),
                    LocalDateTime.parse(sor("Kalkış (ör: 25.12.2026 14:30):").trim(), Sefer.TARIH_BICIMI),
                    sayi("Yolculuk süresi (dakika):"), Double.parseDouble(sor("Bilet fiyatı (TL):").replace(',', '.')),
                    (Tasit) otobus);
            sistem.seferEkle(yeni);
            yaz("Sefer eklendi:\n" + yeni);
        } catch (Exception e) {
            hata("Sefer eklenemedi. " + mesaj(e));
        }
    }
    /** Kalkış, varış ve isteğe bağlı tarih sorup uygun seferleri gösterir. */
    private void seferAra() {
        try {
            String kalkis = sor("Nereden:");
            String varis = sor("Nereye:");
            String t = sor("Tarih (ör: 25.12.2026, boş = tüm tarihler):").trim();
            LocalDate tarih = t.isEmpty() ? null : LocalDate.parse(t, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            yaz(liste(sistem.seferAra(kalkis, varis, tarih)));
        } catch (Exception e) {
            hata(mesaj(e));
        }
    }
    /** Seçilen ölçüte göre seferleri sıralayıp gösterir. */
    private void seferleriSirala() {
        String[] olcutler = {"Fiyata göre", "Süreye göre", "Kalkış saatine göre"};
        int secim = JOptionPane.showOptionDialog(this, "Sıralama ölçütü", "Sırala", 0, JOptionPane.QUESTION_MESSAGE, null, olcutler, olcutler[0]);
        if (secim >= 0) {
            yaz(liste(sistem.seferleriSirala(secim + 1)));
        }
    }
    /** Seçilen seferin koltuk planını gösterir. */
    private void koltukPlaniGoster() {
        try {
            yaz(sistem.koltukPlani(sistem.seferBul(sayi("Sefer numarası:"))));
        } catch (Exception e) {
            hata(mesaj(e));
        }
    }

    /** Konsoldaki adımlar: sefer, koltuk ayır, tür(standar-öğrenci-promosyon), ödeme onayı. Yarıda kalırsa finally koltuğu boşaltır. */
    private void biletAl() {
        Sefer sefer;
        int koltukNo;
        try {
            sefer = sistem.seferBul(sayi("Sefer numarası:"));
            yaz(sistem.koltukPlani(sefer));
            koltukNo = sayi("Koltuk numarası:");
            sistem.koltukAyir(sefer, koltukNo); // kalkmış sefer ya da dolu koltukta hata fırlatır
            yaz(sistem.koltukPlani(sefer)); // ayrılan koltuk planda R olarak görünür
        } catch (Exception e) {
            hata(mesaj(e));
            return;
        }
        try {
            String[] turler = {"Standart", "Öğrenci (%20)", "Promosyon / Yaşlı (%35)"};
            int secim = JOptionPane.showOptionDialog(this, "Bilet türü", "Bilet al", 0, JOptionPane.QUESTION_MESSAGE, null, turler, turler[0]);
            BiletTuru tur = (secim == 1) ? BiletTuru.OGRENCI : (secim == 2) ? BiletTuru.PROMOSYON : BiletTuru.STANDART;
            String ekBilgi =(tur == BiletTuru.STANDART) ? "" : sor(tur == BiletTuru.OGRENCI ? "Okul adı:" : "Kampanya:");
            double fiyat = sistem.biletFiyati(sefer, tur);
            int onay = JOptionPane.showConfirmDialog(
                    this,
                    String.format("Ödenecek tutar: %.2f TL%nÖdemeyi onaylıyor musunuz?", fiyat),
                    "Ödeme Onayı",
                    JOptionPane.YES_NO_OPTION
            );
            if (onay != JOptionPane.YES_OPTION) {
                yaz("Satıştan vazgeçildi, koltuk boşa çıkarıldı.");
                return;
            }
            Bilet bilet = sistem.biletSat(sefer, aktifYolcu, koltukNo, tur, ekBilgi, fiyat);
            yaz("Biletiniz oluşturuldu!\n\n" + bilet);
        } catch (Exception e) {
            hata("Satış yapılamadı. " + mesaj(e));
        } finally {
            // Satış yarıda kaldıysa REZERVE durumundaki koltuğu tekrar BOŞ yapmalıyız
            if (sefer.koltukDurumu(koltukNo) == KoltukDurumu.REZERVE) {
                sistem.ayirmaIptal(sefer, koltukNo);
            }
        }
    }
    /** Yolcunun bilet numarasını girdiği bileti, kuralı gösterip onay alarak iade eder. */
    private void biletIade() {
        try {
            long biletNo = sayi("İade edilecek bilet numarası:");
            Bilet bilet = sistem.biletBul(biletNo);
            int cevap = JOptionPane.showConfirmDialog(this, "İade kuralı: " + bilet.iadeKurali() +"\nBileti iptal etmek istediğinize emin misiniz?", "İade", JOptionPane.YES_NO_OPTION);
            if (cevap == JOptionPane.YES_OPTION) {
                double tutar = sistem.biletIadeEt(biletNo, aktifYolcu.getTcNo());
                yaz(String.format("Biletiniz iptal edildi. İade tutarı: %.2f TL", tutar));
            }
        } catch (Exception e) {
            hata(mesaj(e));
        }
    }
    /** Simülasyon join() ile beklediği için ayrı thread'de çalışır yoksa pencere donar. */
    private void simulasyon() {
        yaz("Simülasyon çalışıyor... (satış ayrıntıları konsolda)");
        new Thread(() -> {
            String sonuc = sistem.simulasyonBaslat();
            SwingUtilities.invokeLater(() -> yaz(sonuc)); // Swing bileşeni kendi thread'inden güncellenir
        }).start();
    }

    /** Veri dosyalarındaki satır sayılarını gösterir. */
    private void dosyaKayitlari() {
        String[] dosyalar = {"tasitlar.txt", "seferler.txt", "yolcular.txt", "biletler.txt", "islem_gecmisi.txt"};
        StringBuilder sb = new StringBuilder("--- Kayıtlı Dosya İstatistikleri ---\n");
        for (String dosya : dosyalar) {
            sb.append(dosya).append(": ").append(DosyaIslemleri.satirSay(dosya)).append(" satır\n");
        }
        yaz(sb.toString());
    }
    // ===================== YARDIMCILAR =====================
    /** Sefer ya da bilet listesini alt alta yazar (List<?>: her türden liste kabul eder). */
    private String liste(List<?> elemanlar) {
        StringBuilder sb = new StringBuilder();
        for (Object o : elemanlar) {
            boolean kalkti = (o instanceof Sefer) && ((Sefer) o).kalktiMi();
            sb.append(o).append(kalkti ? "\n  (Bu sefer kalktı)" : "").append("\n\n");
        }
        return sb.length() == 0 ? "Gösterilecek kayıt yok." : sb.toString();
    }
    /** Sol panele, tıklanınca verilen işi yapan bir buton ekler. */
    private void buton(String yazi, Runnable is) {
        JButton b = new JButton(yazi);
        b.addActionListener(e -> is.run());
        butonlar.add(b);
    }

    /** Girdi kutusu açar. İptal'e basılırsa null yerine boş metin döner; böylece ayrıca null kontrolü gerekmez. */
    private String sor(String soru) {
        // Pencere henüz görünmüyorsa (girişte) kutu ekranın ortasında açılır
        String cevap = JOptionPane.showInputDialog(isVisible() ? this : null, soru);
        return (cevap == null) ? "" : cevap;
    }
    /** Sayı olmayan girişte NumberFormatException fırlatır; çağıran metot yakalar. */
    private int sayi(String soru) {
        return Integer.parseInt(sor(soru).trim());
    }
    /** İptal ya da harf girişinde Java'nın teknik mesajı yerine anlaşılır bir mesaj verir. */
    private String mesaj(Exception e) {
        return (e instanceof NumberFormatException) ? "Lütfen geçerli bir sayı girin (ya da işlemden vazgeçildi)."
                : (e instanceof java.time.format.DateTimeParseException) ? "Tarih anlaşılamadı. Örnek: 25.12.2026"
                : e.getMessage();
    }
    /** Verilen yazıyı sağdaki sonuç alanında gösterir. */
    private void yaz(String metin) {
        alan.setText(metin);
    }
    /** Hata mesajını uyarı penceresinde gösterir. */
    private void hata(String mesaj) {
        JOptionPane.showMessageDialog(isVisible() ? this : null, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }
}