package linka.tovarna.vyrobci;

import linka.Logger;
import linka.tovarna.Komponenta;
import linka.tovarna.Sklad;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

public class VyrobceKomponent {
    private final String jmeno;
    private final Logger logger;
    private Thread thread;
    private final Sklad sklad;
    private final Komponenta coVyrabim;
    private final AtomicInteger pocetSestavenychKomponent;

    public VyrobceKomponent(String jmeno, Sklad sklad, Komponenta coVyrabim, Logger logger) {
        this.jmeno = jmeno;
        this.sklad = sklad;
        this.coVyrabim = coVyrabim;
        this.pocetSestavenychKomponent = new AtomicInteger();
        this.logger = logger;
    }

    public VyrobceKomponent(String jmeno, Sklad sklad, Komponenta coVyrabim, AtomicInteger atomicInteger, Logger logger) {
        this.jmeno = jmeno;
        this.sklad = sklad;
        this.coVyrabim = coVyrabim;
        this.pocetSestavenychKomponent = atomicInteger;
        this.logger = logger;
    }

    public void start() {
        if (thread != null) {
            throw new IllegalStateException("Výrobce již běží!");
        }
        thread = new Thread(this::run);
        thread.setName(jmeno);
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        if (thread != null) {
            thread.interrupt();
            try {
                thread.join();
            } catch (InterruptedException e) {
                throw new RuntimeException("Vlákno aktuálně čekající na ukončení výrobce obdrželo interrupt");
            }
            thread = null; // Povolí start metodě opět vytvořit nové vlákno
            // Jednou zastavené vlákno nelze znovu spustit, proto je ničíme
            // Takhle to děláme i v pause/resume, protože zničit a znovu vytvořit vlákno se zdá jednodušší, než implementovat složitou start/stop logiku s čekáním a notify.
            // Pokud v budoucnu bude nutné předat vláknu notify, můžeme na této třídě implementovat vlastní notify, který jednoduše zavolá notify na vnitřním vláknu (this.thread)
        } else {
            throw new IllegalStateException("Výrobce neběží!");
        }
    }

    public void run() {
        while (!thread.isInterrupted()) {
            if (sklad.zkusZabratMaterialy(coVyrabim)) {
                // Na skladě bylo dost materiálů
                sklad.ulozDoSkladu(coVyrabim, 1);
                pocetSestavenychKomponent.incrementAndGet();
                logger.logSestaveno(pocetSestavenychKomponent.get());
            } else {
                // Na skladě nebylo dost materiálů
                logger.logCekani();
            }

            // Sleep po úspěšném sestavení i neúspěšném sestavení
            // Pokud bude třeba měnit podle výsledku, musím nastavit zapomocí proměné z IFu
            try {
                Thread.sleep(Duration.ofMillis(1000));
            } catch (InterruptedException e) {
                thread.interrupt();
                return;
            }
        }
    }
}
