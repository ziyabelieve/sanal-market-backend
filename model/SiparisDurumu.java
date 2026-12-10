package model;

public enum SiparisDurumu {
    ONAYLANDI("Siparis alindi, onaylandi"),
    HAZIRLANIYOR("Depoda hazirlaniyor"),
    KURYEDE("Dagitimda, kuryede"),
    TESLIM_EDILDI("Musteriye teslim edildi"),
    IPTAL_EDILDI("Siparis iptal edildi");

    private final String aciklama;

    SiparisDurumu(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getAciklama() {
        return aciklama;
    }
}
