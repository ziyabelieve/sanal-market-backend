package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import exception.YetersizStokException;

public class SepetKalemi {
    private static final int MAX_KALEM_ADEDI = 100;

    private final Urun urun;
    private int adet;

    // Constructor
    public SepetKalemi(Urun urun, int adet) {
        Objects.requireNonNull(urun, "Urun null olamaz.");
        if (adet <= 0 || adet > MAX_KALEM_ADEDI) {
            throw new IllegalArgumentException("Adet 1 ile " + MAX_KALEM_ADEDI + " arasinda olmalidir.");
        }
        if (!urun.stokYeterliMi(adet)) {
            throw new YetersizStokException("Yetersiz stok!");
        }
        this.urun = urun;
        this.adet = adet;
    }

    // Business Logic
    public void adetArtir(int eklenecekAdet) {
        if (eklenecekAdet <= 0) {
            throw new IllegalArgumentException("Eklenecek adet pozitif olmalidir.");
        }
        int yeniAdet = this.adet + eklenecekAdet;
        if (yeniAdet > MAX_KALEM_ADEDI) {
            throw new IllegalArgumentException("Bir kalemde en fazla " + MAX_KALEM_ADEDI + " adet urun olabilir.");
        }
        if (!this.urun.stokYeterliMi(yeniAdet)) {
            throw new YetersizStokException("Stok siniri asildi");
        }
        this.adet = yeniAdet;
    }

    public void adetAzalt(int azaltilacakAdet) {
        if (azaltilacakAdet <= 0) {
            throw new IllegalArgumentException("Azaltilacak adet sayisi pozitif olmalidir.");
        }
        if (azaltilacakAdet >= this.adet) {
            throw new YetersizStokException("Urunu silmek mi istiyorsunuz.");
        }
        this.adet -= azaltilacakAdet;
    }

    public BigDecimal kalemToplamiHesapla() {
        return this.urun.getBirimFiyati()
                .multiply(BigDecimal.valueOf(this.adet))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Getter and Standart Object Metods
    public Urun getUrun() {
        return this.urun;
    }

    public int getAdet() {
        return this.adet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof SepetKalemi))
            return false;
        SepetKalemi that = (SepetKalemi) o;
        return this.urun.equals(that.urun);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.urun);
    }

    @Override
    public String toString() {
        return String.format("%s x %d Adet = %s TL", urun.getUrunAdi(), adet, kalemToplamiHesapla());
    }
}
