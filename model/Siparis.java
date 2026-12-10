package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Siparis {
    private final String siparisNo;
    private final LocalDateTime olusturulmaZamani;
    private final List<SepetKalemi> kalemler;
    private final BigDecimal toplamTutar;
    private SiparisDurumu durum;

    public Siparis(Sepet sepet) {
        Objects.requireNonNull(sepet, "Sepet null olamaz.");
        if (sepet.bosMu()) {
            throw new IllegalStateException("Bos sepetten siparis olusturulamaz.");
        }

        // Stok kontrolu
        for (SepetKalemi kalem : sepet.getKalemler()) {
            if (!kalem.getUrun().stokYeterliMi(kalem.getAdet())) {
                throw new IllegalStateException("Stok yetersiz: " + kalem.getUrun().getUrunAdi());
            }
        }

        // Stok dus ve siparis kalemlerini dondur
        List<SepetKalemi> kopyaKalemler = new ArrayList<>();
        for (SepetKalemi kalem : sepet.getKalemler()) {
            kalem.getUrun().stokDus(kalem.getAdet());
            kopyaKalemler.add(new SepetKalemi(kalem.getUrun(), kalem.getAdet()));
        }

        this.siparisNo = "SP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.olusturulmaZamani = LocalDateTime.now();
        this.kalemler = Collections.unmodifiableList(kopyaKalemler);
        this.toplamTutar = sepet.toplamTutarHesapla();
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

    public SiparisDurumu getDurum() {
        return durum;
    }

    @Override
    public String toString() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy HH.mm");
        return String.format("Siparis [%s] | Tarih: %s | Tutar: %s TL | Durum: %s (%s)",
                siparisNo,
                olusturulmaZamani.format(format),
                toplamTutar,
                durum.name(),
                durum.getAciklama());
    }

}
