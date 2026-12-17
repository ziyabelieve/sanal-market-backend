package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import exception.YetersizStokException;

public class Siparis {
    private final String siparisNo;
    private final LocalDateTime olusturulmaZamani;
    private final List<SepetKalemi> kalemler;
    private final BigDecimal toplamTutar;
    private final String uygulananKampanya;
    private SiparisDurumu durum;

    public Siparis(Sepet sepet) {
        this(sepet, null);
    }

    public Siparis(Sepet sepet, IndirimStratejisi strateji) {
        Objects.requireNonNull(sepet, "Sepet null olamaz.");
        if (sepet.bosMu()) {
            throw new IllegalStateException("Bos sepetten siparis olusturulamaz.");
        }

        // Stok kontrolu
        for (SepetKalemi kalem : sepet.getKalemler()) {
            if (!kalem.getUrun().stokYeterliMi(kalem.getAdet())) {
                throw new YetersizStokException("Stok yetersiz: " + kalem.getUrun().getUrunAdi());
            }
        }

        // Stok dus ve siparis kalemlerini dondur
        List<SepetKalemi> kopyaKalemler = new ArrayList<>();
        for (SepetKalemi kalem : sepet.getKalemler()) {
            kalem.getUrun().stokDus(kalem.getAdet());
            kopyaKalemler.add(new SepetKalemi(kalem.getUrun(), kalem.getAdet()));
        }

        // Stratejiye gore tutar hesaplama
        BigDecimal hamTutar = sepet.toplamTutarHesapla();
        if (strateji != null) {
            this.toplamTutar = strateji.indirimUygula(hamTutar);
            this.uygulananKampanya = strateji.getKampanyaAdi();
        } else {
            this.toplamTutar = hamTutar;
            this.uygulananKampanya = "Kampanya yok";
        }

        this.siparisNo = "SP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.olusturulmaZamani = LocalDateTime.now();
        this.kalemler = Collections.unmodifiableList(kopyaKalemler);
        this.durum = SiparisDurumu.ONAYLANDI;

        // Siparis tamamlandıgı icinaktif sepeti temizle
        sepet.sepetiTemizle();
    }

    public void durumGuncelle(SiparisDurumu yeniDurum) {
        Objects.requireNonNull(yeniDurum, "Yeni durum null olamaz");
        if (this.durum == SiparisDurumu.TESLIM_EDILDI || this.durum == SiparisDurumu.IPTAL_EDILDI) {
            throw new IllegalStateException("Tamamlanmis veya iptal edilmis siparis durumu degistirilemez.");
        }
        this.durum = yeniDurum;
    }

    public String getSiparisNo() {
        return siparisNo;
    }

    public List<SepetKalemi> getKalemler() {
        return kalemler;
    }

    public BigDecimal getToplamTutar() {
        return toplamTutar;
    }

    public String getUygulananKampanya() {
        return uygulananKampanya;
    }

    public SiparisDurumu getDurum() {
        return durum;
    }

    @Override
    public String toString() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy HH.mm");
        return String.format("Siparis [%s] | Tarih: %s | Kampanya: %s | Tutar: %s TL | Durum: %s (%s)",
                siparisNo,
                olusturulmaZamani.format(format),
                uygulananKampanya,
                toplamTutar,
                durum.name(),
                durum.getAciklama());
    }

}
