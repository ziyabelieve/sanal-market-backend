package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class YuzdeIndirim implements IndirimStratejisi {
    private final String kampanyaAdi;
    private final BigDecimal indirimOrani;

    public YuzdeIndirim(String kampanyaAdi, BigDecimal indirimOrani) {
        if (kampanyaAdi == null || kampanyaAdi.isBlank()) {
            throw new IllegalArgumentException("Kampanya adi bos olamaz.");
        }
        Objects.requireNonNull(indirimOrani, "Indirim orani null olamaz");
        if (indirimOrani.compareTo(BigDecimal.ZERO) <= 0 || indirimOrani.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException("Indirim orani 0 ile 1 arasinda olmali");
        }
        this.kampanyaAdi = kampanyaAdi.trim();
        this.indirimOrani = indirimOrani;
    }

    @Override
    public BigDecimal indirimUygula(BigDecimal toplamTutar) {
        Objects.requireNonNull(toplamTutar, "Toplam tutar null olamaz");
        BigDecimal indirimMiktari = toplamTutar.multiply(indirimOrani);
        return toplamTutar.subtract(indirimMiktari).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getKampanyaAdi() {
        return kampanyaAdi;
    }
}
