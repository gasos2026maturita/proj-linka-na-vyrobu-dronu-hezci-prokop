package linka.tovarna;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Sklad {
    private final Map<IObjektSkladu, Integer> obsahSkladu;
    private final List<ISkladObserver> observers;

    public Sklad(Map<IObjektSkladu, Integer> pocatecniObsahSkladu) {
        this.obsahSkladu = new HashMap<>(pocatecniObsahSkladu);
        this.observers = new ArrayList<>();
    }

    /**
     * @param komponenta Komponenta, pro jejíž recept se snažíme zabrat potřebné zdroje
     * @return true pokud jsou všechny potřebné zdroje v skladu, jinak false
     */
    public synchronized boolean zkusZabratMaterialy(Komponenta komponenta) {
        Map<IObjektSkladu, Integer> potrebneMnozstvyJednotlivychMaterialu = komponenta.getRecept();
        for (Map.Entry<IObjektSkladu, Integer> materialAPotrebneMnozstvy : potrebneMnozstvyJednotlivychMaterialu.entrySet()) {
            // Key je ten materiál, value je to potřebné množstvý
            if (!obsahSkladu.containsKey(materialAPotrebneMnozstvy.getKey())) {
                // Pokud takový materiál v skladu není vůbec (není k němu přiřazené množstvý), rovnou vrať false.
                return false;
            }
            // Zkontroluj, zda je v skladu alespoň tolik, kolik potřebujeme
            if (obsahSkladu.get(materialAPotrebneMnozstvy.getKey()) < materialAPotrebneMnozstvy.getValue()) {
                // Ukončí kontrolu a vrátí false
                return false;
            }
            // Jinak pokračuje v kontrole
        }
        // Všechny kontroly prošly, to znamená že je v skladu dost materiálů, musíme však snížit jejich množstvý
        for (Map.Entry<IObjektSkladu, Integer> materialAPotrebneMnozstvy : potrebneMnozstvyJednotlivychMaterialu.entrySet()) {
            int naSkladu = obsahSkladu.get(materialAPotrebneMnozstvy.getKey());
            naSkladu -= materialAPotrebneMnozstvy.getValue();
            obsahSkladu.put(materialAPotrebneMnozstvy.getKey(), naSkladu);
        }
        // Vrať true, aby ta třída, která zavolala tuhle metodu věděla, že materiálů bylo dost a může stavět
        oznamVsemObserverumZmenuStavu();
        return true;
    }

    /**
     * Přidá dané množstvý objektu na sklad. Pokud v skladu ještě žádný takový objekt není, nastaví na specifikované množstvý.
     * @param objektSkladu Třeba Material.PLAST nebo Komponenta.RAM
     * @param mnozstvy Kolik tohoto objektu přidat
     */
    public synchronized void ulozDoSkladu(IObjektSkladu objektSkladu, int mnozstvy) {
        int mnozstvyVSkladu = obsahSkladu.getOrDefault(objektSkladu, 0);
        mnozstvyVSkladu += mnozstvy;
        obsahSkladu.put(objektSkladu, mnozstvyVSkladu);
        oznamVsemObserverumZmenuStavu();
    }

    /**
     * Vrátí kopii obsahu skladu v momentě volání tohoto getteru
     * @return Nová mapa s obsahem skladu
     */
    public Map<IObjektSkladu, Integer> getObsahSkladu() {
        return new HashMap<>(obsahSkladu);
    }

    /**
     * Přidá daný observer na seznam objektů, které by měli být informovány při změně v skladu
     * @param observer Objekt se zájmem o změny v skladu
     */
    public void subscribe(ISkladObserver observer) {
        observers.add(observer);
    }

    private void oznamVsemObserverumZmenuStavu() {
        Map<IObjektSkladu, Integer> kopie = getObsahSkladu();
        for (ISkladObserver observer : observers) {
            observer.onSkladUpdate(kopie);
        }
    }
}
