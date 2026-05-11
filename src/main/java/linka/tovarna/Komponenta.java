package linka.tovarna;

import java.util.Map;

public enum Komponenta implements IObjektSkladu {
    RAM("Rám", Map.of(Material.HLINIK, 60)),
    SADA_VRTULI("Sada Vrtulí", Map.of(Material.PLAST, 30)),
    RIDICI_DESKA("Řídící Deska", Map.of(Material.CIPY, 2, Material.HLINIK, 10)),
    DRONI_KIT("Droní Kit", Map.of(RAM, 1, SADA_VRTULI, 1, RIDICI_DESKA, 1))
    ;

    private final String nazev;
    private final Map<IObjektSkladu, Integer> recept;

    Komponenta(String nazev, Map<IObjektSkladu, Integer> recept) {
        this.nazev = nazev;
        this.recept = recept;
    }

    public String getNazev() {
        return nazev;
    }

    public Map<IObjektSkladu, Integer> getRecept() {
        return recept;
    }
}
