package linka;

public class Logger {
    private final String jmeno;
    private final String zpravaUspesneSestaveni;
    private final String zpravaCekaniNaMaterialy;

    public Logger(String jmeno, String zpravaUspesneSestaveni, String zpravaCekaniNaMaterialy) {
        this.jmeno = jmeno;
        this.zpravaUspesneSestaveni = zpravaUspesneSestaveni;
        this.zpravaCekaniNaMaterialy = zpravaCekaniNaMaterialy;
    }

    public synchronized void log(String msg) {
        System.out.printf("[%s] %s\n", jmeno, msg);
    }

    public synchronized void logSestaveno(int pocet) {
        log(String.format(zpravaUspesneSestaveni, pocet));
    }

    public synchronized void logCekani() {
       log(String.format(zpravaCekaniNaMaterialy));
    }
}
