package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import exception.YetersizStokException;

public class Urun {
    private static final int KRITIK_STOK_ESIGI = 5;
    private static final int MAX_URUN_KAPASITESI = 100_000;

    private final String barkod;
    private final String urunAdi;
    private BigDecimal birimFiyati;
    private int stokMiktari;

    public Urun(String barkod, String urunAdi, BigDecimal birimFiyati, int stokMiktari) {
        if (barkod == null || !barkod.trim().matches("\\d{8,13}")) {
            throw new IllegalArgumentException("barkod 8 ile 13 hane arasinda sadece rakamlardan oluşmali.");
        }
        if (urunAdi == null || urunAdi.isBlank()) {
            throw new IllegalArgumentException("urun adi bos olamaz.");

        }
        Objects.requireNonNull(birimFiyati, "birim fiyati null olamaz.");
        if (birimFiyati.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("birim fiyat pozitif olmalidir.");
        }
        if (stokMiktari < 0 || stokMiktari > MAX_URUN_KAPASITESI) {
            throw new IllegalArgumentException("Stok miktari 0 ile " + MAX_URUN_KAPASITESI + " arasinda olmalidir.");

        }

        this.barkod = barkod.trim();
        this.urunAdi = urunAdi.trim();
        this.birimFiyati = birimFiyati.setScale(2, RoundingMode.HALF_UP);
        this.stokMiktari = stokMiktari;
    }

    public void stokEkle(int miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("stok negatif olamaz");

        }
        if (miktar + stokMiktari > MAX_URUN_KAPASITESI) {
            throw new IllegalStateException("stok kapasiteden fazla olamaz.");
        }
        this.stokMiktari += miktar;
    }

    public void stokDus(int miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("miktar pozitif olmalidir.");
        }
        if (miktar > stokMiktari) {
            throw new YetersizStokException("stok miktari yetersiz");
        }
        this.stokMiktari -= miktar;
    }

    public void fiyatGuncelle(BigDecimal yeniFiyat) {
        if (yeniFiyat == null || yeniFiyat.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("yeni fiyat null olamaz ve pozitif olmali");
        }
        this.birimFiyati = yeniFiyat.setScale(2, RoundingMode.HALF_UP);        
    }

    public boolean kritikStokMu() {
        return this.stokMiktari <= KRITIK_STOK_ESIGI;
    }

    public boolean stokYeterliMi(int istenenMiktar) {
        if (istenenMiktar > 0 && this.stokMiktari >= istenenMiktar) {
            return true;
        }
        return false;
    }

    public BigDecimal kdvliFiyatHesapla(BigDecimal kdvOrani) {
        if (kdvOrani == null || kdvOrani.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("kdv ornai pozitif olmalidir.");
        }
        return this.birimFiyati
                .multiply(BigDecimal.ONE.add(kdvOrani))
                .setScale(2, RoundingMode.HALF_UP);

    }

    public String getBarkod() {
        return this.barkod;
    }

    public String getUrunAdi() {
        return this.urunAdi;
    }

    public BigDecimal getBirimFiyati() {
        return this.birimFiyati;
    }

    public int getStokMiktari() {
        return this.stokMiktari;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Urun))
            return false;
        Urun urun = (Urun) o;
        return barkod.equals(urun.barkod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(barkod);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s TL (Stok: %d)", barkod, urunAdi, birimFiyati, stokMiktari);
    }

}