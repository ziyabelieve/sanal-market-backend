package model;

import java.math.BigDecimal;

public interface IndirimStratejisi {
    BigDecimal indirimUygula(BigDecimal toplamTutar);
    String getKampanyaAdi();
}
