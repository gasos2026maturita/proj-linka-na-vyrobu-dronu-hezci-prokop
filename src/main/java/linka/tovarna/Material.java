package linka.tovarna;

public enum Material implements IObjektSkladu {
    HLINIK("Hliník"),
    PLAST("Plast"),
    CIPY("Čipy");

    private final String nazev;

    Material(String nazev) {
        this.nazev = nazev;
    }

    public String getNazev() {
        return nazev;
    }
}
