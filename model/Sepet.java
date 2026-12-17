package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import exception.YetersizStokException;

public class Sepet {
    // LinkedHashMap: Hem O(1) hizinda erisim saglar hem de urunlerin eklenme
    // sirasini korur
    private final Map<String, SepetKalemi> kalemler = new LinkedHashMap<>();

    public void urunEkle(Urun urun, int adet) {
        Objects.requireNonNull(urun, "Sepete eklenecek urun null olamaz.");
        String barkod = urun.getBarkod();

        if (kalemler.containsKey(barkod)) {
            kalemler.get(barkod).adetArtir(adet);
        } else {
            kalemler.put(barkod, new SepetKalemi(urun, adet));
        }
    }

    public void urunCikar(String barkod) {
        Objects.requireNonNull(barkod, "Barkod null olamaz.");
        if (kalemler.remove(barkod) == null) {
            throw new IllegalArgumentException("Sepette bu barkoda sahip urun bulunamadi: " + barkod);
        }

    }

    public void sepetiTemizle() {
        kalemler.clear();
    }

    public BigDecimal toplamTutarHesapla() {
        BigDecimal toplam = BigDecimal.ZERO;
        for (SepetKalemi kalem : kalemler.values()) {
            toplam = toplam.add(kalem.kalemToplamiHesapla());
        }
        return toplam.setScale(2, RoundingMode.HALF_UP);
    }

    public int kalemSayisi() {
        return kalemler.size();
    }

    public int toplamUrunAdedi() {
        int toplamAdet = 0;
        for (SepetKalemi kalem : kalemler.values()) {
            toplamAdet += kalem.getAdet();
        }
        return toplamAdet;
    }

    public boolean urunVarMi(String barkod) {
        Objects.requireNonNull(barkod, "Barkod null olamaz");
        return kalemler.containsKey(barkod);
    }

    public void urunAdediAzalt(String barkod, int azaltilacakAdet) {
        Objects.requireNonNull(barkod, "Barkod null olamaz");
        if (azaltilacakAdet <= 0) {
            throw new IllegalArgumentException("Azaltilacak adet pozitif olmalidir");
        }

        SepetKalemi kalem = kalemler.get(barkod);
        if (kalem == null) {
            throw new IllegalArgumentException("Sepette bu barkoda sahip urun bulunamadi");
        }

        if (azaltilacakAdet > kalem.getAdet()) {
            throw new YetersizStokException("Sepetteki adetten fazla dusulemez");
        }

        if (azaltilacakAdet == kalem.getAdet()) {
            urunCikar(barkod);
        } else {
            kalem.adetAzalt(azaltilacakAdet);
        }
    }

    // Encapsulation İhlalini Engeller
    public Collection<SepetKalemi> getKalemler() {
        return Collections.unmodifiableCollection(kalemler.values());
    }

    public boolean bosMu() {
        return kalemler.isEmpty();
    }

}
