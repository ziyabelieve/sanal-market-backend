package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class SabitTutarIndirim implements IndirimStratejisi {
    private final String kampanyaAdi;
    private final BigDecimal altLimit;
    private final BigDecimal indirimTutari;

    public SabitTutarIndirim(String kampanyaAdi, BigDecimal altLimit, BigDecimal indirimTutari) {
        if (kampanyaAdi == null || kampanyaAdi.isBlank()) {
            throw new IllegalArgumentException("Kampanya adi null olamaz");
        }
        Objects.requireNonNull(altLimit, "Alt limit null olamaz");
        Objects.requireNonNull(indirimTutari, "Indirim tutari null olamaz");
        if (altLimit.compareTo(BigDecimal.ZERO) <= 0 || indirimTutari.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Limit ve indirim tutari pozitif olmalidir");
        }
        if (indirimTutari.compareTo(altLimit) >= 0) {
            throw new IllegalArgumentException("Indirim tutari alt limitten buyuk veya esit olamaz");
        }
        this.kampanyaAdi = kampanyaAdi.trim();
        this.altLimit = altLimit;
        this.indirimTutari = indirimTutari;
    }

    @Override
    public BigDecimal indirimUygula(BigDecimal toplamTutar) {
        Objects.requireNonNull(toplamTutar, "Toplam tutar null olamaz");
        if (toplamTutar.compareTo(altLimit) >= 0) {
            return toplamTutar.subtract(indirimTutari).setScale(2, RoundingMode.HALF_UP);
        }
        return toplamTutar.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getKampanyaAdi() {
        return kampanyaAdi;
    }
}