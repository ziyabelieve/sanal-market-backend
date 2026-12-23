package main;

import java.math.BigDecimal;

import exception.UrunBulunamadiException;
import exception.YetersizStokException;
import model.Sepet;
import model.SepetKalemi;
import model.Siparis;
import model.Urun;
import model.IndirimStratejisi;
import model.YuzdeIndirim;
import model.SabitTutarIndirim;
import service.MarketServisi;

public class Main {

    public static void main(String[] args) {
        MarketServisi market = new MarketServisi();

        Urun sut = new Urun("86900001", "Tam Yagli Sut 1L", new BigDecimal("43.50"), 10);
        Urun ekmek = new Urun("86900002", "Tam Bugday Ekmegi", new BigDecimal("25.00"), 12);
        Urun peynir = new Urun("86900003", "Ekici Beyaz Peynir", new BigDecimal("199.99"), 30);

        market.urunKaydet(sut);
        market.urunKaydet(ekmek);
        market.urunKaydet(peynir);

        Sepet sepet = new Sepet();
        sepet.urunEkle(market.urunBul("86900001"), 2);
        sepet.urunEkle(market.urunBul("86900002"), 1);
        sepet.urunEkle(market.urunBul("86900001"), 3);
        sepet.urunEkle(market.urunBul("86900003"), 1);

        System.out.println("=== SANAL MARKET SEPET OZETI ===");
        for (SepetKalemi kalem : sepet.getKalemler()) {
            System.out.println("- " + kalem);
        }
        System.out.println("---------------------------------");
        System.out.println("Cesit Sayisi : " + sepet.kalemSayisi() + " farkli urun");
        System.out.println("Toplam Adet  : " + sepet.toplamUrunAdedi() + " adet");
        System.out.println("Genel Toplam : " + sepet.toplamTutarHesapla() + " TL");
        System.out.println("Sepette Sut Var Mi : " + sepet.urunVarMi("86900001"));

        System.out.println("\n=== STOK KONTROL TESTI ===");
        try {
            sepet.urunEkle(market.urunBul("86900003"), 30);

        } catch (YetersizStokException e) {
            System.out.println("Beklenen guvenlik engeli calisti: " + e.getMessage());
        }

        sepet.urunAdediAzalt("86900001", 2);
        sepet.urunAdediAzalt("86900002", 1);
        System.out.println("\n=== ADET AZALTMA SONRASI SEPET ===");
        System.out.println("Kalan Cesit Sayisi : " + sepet.kalemSayisi());
        System.out.println("Guncel Toplam : " + sepet.toplamTutarHesapla() + " TL");

        IndirimStratejisi yuzdeIndirim = new YuzdeIndirim("Yuzde 15", new BigDecimal("0.15"));

        Siparis siparis = market.siparisVer(sepet, yuzdeIndirim);
        System.out.println("\n=== SIPARIS ONAYLANDI ===");
        System.out.println(siparis);
        System.out.println("Kalan Sut Stogu : " + market.urunBul("86900001").getStokMiktari());
        System.out.println("Sepet Bos Mu : " + sepet.bosMu());

        sepet.urunEkle(market.urunBul("86900003"), 2);
        IndirimStratejisi sabit = new SabitTutarIndirim("300 TL uzeri 50 TL", new BigDecimal("300.00"),
                new BigDecimal("50.00"));
        Siparis ikinciSiparis = market.siparisVer(sepet, sabit);
        System.out.println(ikinciSiparis);

        System.out.println("\n=== SIPARIS GECMISI ===");
        for (Siparis gecmisSiparis : market.getSiparisGecmisi()) {
            System.out.println("- " + gecmisSiparis);
        }
        
        System.out.println("\n=== OLMAYAN URUN TESTI ===");
        try {
            market.urunBul("99999999");
        } catch (UrunBulunamadiException e) {
            System.out.println("Beklenen hata yakalandi: " + e.getMessage());
        }

        System.out.println("\n=== FIYAT GUNCELLEME TEST ===");
        sut.fiyatGuncelle(new BigDecimal("49.999"));
        System.out.println("Guncel fiyat: " + sut.getBirimFiyati() + " TL");
        try {
            sut.fiyatGuncelle(new BigDecimal("-10"));
            System.out.println("HATA: Negatif fiyat engellenemedi");
        } catch (IllegalArgumentException e) {
            System.out.println("Beklenen engel (negatif): " + e.getMessage());
        }
        try {
            sut.fiyatGuncelle(null);
            System.out.println("Hata: null engellenemedi");
        } catch (IllegalArgumentException e) {
            System.out.println("Beklenen engel (null): " + e.getMessage()); 
        }
         


        



    }

}
