package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Collections;

import model.IndirimStratejisi;
import model.Sepet;
import model.Siparis;
import model.Urun;
import exception.UrunBulunamadiException;

public class MarketServisi {
    private final Map<String, Urun> urunKatalogu = new HashMap<>();
    private final List<Siparis> siparisGecmisi = new ArrayList<>();

    public void urunKaydet(Urun urun) {
        Objects.requireNonNull(urun, "urun null olamaz");
        urunKatalogu.put(urun.getBarkod(), urun);
    }

    public Urun urunBul(String barkod) {
        if (barkod == null || barkod.isBlank()) {
            throw new IllegalArgumentException("barkod bos olamaz");
        }
        Urun bulunanUrun = urunKatalogu.get(barkod);
        if (bulunanUrun == null) {
            throw new UrunBulunamadiException("urun bulunamadi");
        }
        return bulunanUrun;
    }

    public Siparis siparisVer(Sepet sepet, IndirimStratejisi strateji) {
        Siparis yeniSiparis = new Siparis(sepet, strateji);
        siparisGecmisi.add(yeniSiparis);
        return yeniSiparis;
    }

    public List<Siparis> getSiparisGecmisi() {
        return Collections.unmodifiableList(siparisGecmisi);
    }
}
