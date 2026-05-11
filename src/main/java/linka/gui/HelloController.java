package linka.gui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import linka.Logger;
import linka.tovarna.*;
import linka.tovarna.vyrobci.VyrobceKomponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class HelloController implements ISkladObserver {
    @FXML
    private Label materialyLabel;
    @FXML
    private Label komponentyLabel;
    @FXML
    private Label droniLabel;
    @FXML
    private Button pauseButton;

    private final Logger userLogger = new Logger("USER", null, null);
    private final Logger systemLogger = new Logger("SYSTEM", null, null);

    private final Sklad sklad = new Sklad(Map.of(
            Material.HLINIK, 10000,
            Material.PLAST, 10000,
            Material.CIPY, 1000,
            Komponenta.RAM, 0,
            Komponenta.SADA_VRTULI, 0,
            Komponenta.RIDICI_DESKA, 0
    ));

    private final List<VyrobceKomponent> vyrobci = new ArrayList<>();

    private boolean tovarnaBezi = false;

    @Override
    public void onSkladUpdate(Map<IObjektSkladu, Integer> obsahSkladu) {
        Platform.runLater(() -> {
            aktualizujLabely(obsahSkladu);
        });
    }

    private void aktualizujLabely(Map<IObjektSkladu, Integer> obsahSkladu) {
        StringBuilder materialy = new StringBuilder("-- Materiály na Skladu --\n");
        StringBuilder komponenty = new StringBuilder("-- Komponenty na Skladu --\n");
        for (IObjektSkladu objektSkladu : obsahSkladu.keySet()) {
            if (objektSkladu instanceof Material material) {
                materialy.append(material.getNazev()).append(": ").append(obsahSkladu.get(objektSkladu)).append("\n");
            } else if (objektSkladu instanceof Komponenta komponenta) {
                if (komponenta == Komponenta.DRONI_KIT) continue; // Drony zde nezobrazuju
                komponenty.append(komponenta.getNazev()).append(": ").append(obsahSkladu.get(objektSkladu)).append("\n");
            }
        }
        materialyLabel.setText(materialy.toString());
        komponentyLabel.setText(komponenty.toString());
        droniLabel.setText("Počet vyrobených dronů: " + obsahSkladu.getOrDefault(Komponenta.DRONI_KIT, 0));
    }

    @FXML
    protected void initialize() {
        tovarnaBezi = false;
        sklad.subscribe(this);
        aktualizujLabely(sklad.getObsahSkladu());

        // Pokud počítadlo není určeno, vyrobce si vytvoří vlastní
        vyrobci.add(new VyrobceKomponent("VYROBCE-RAM", sklad, Komponenta.RAM, new Logger("VYROBCE-RAM", "vyrobil KOMPONENTU: RAM (celkem=%d)", "čeká na materiál pro: RAM")));
        vyrobci.add(new VyrobceKomponent("VYROBCE-VRTULE", sklad, Komponenta.SADA_VRTULI, new Logger("VYROBCE-VRTULE", "vyrobil KOMPONENTU: VRTULE (celkem=%d)", "čeká na materiál pro: VRTULE")));
        vyrobci.add(new VyrobceKomponent("VYROBCE-DESKA", sklad, Komponenta.RIDICI_DESKA, new Logger("VYROBCE-DESKA", "vyrobil KOMPONENTU: DESKA (celkem=%d)", "čeká na materiál pro: DESKA")));

        // Tady určeno bude, takže oba použijou to stejné
        AtomicInteger celkovyPocetDronu = new AtomicInteger();
        String vyrobil = "sestavil kit #%d";
        String ceka = "čeká na komponenty";
        vyrobci.add(new VyrobceKomponent("SESTAVITEL-1", sklad, Komponenta.DRONI_KIT, celkovyPocetDronu, new Logger("SESTAVITEL-1", vyrobil, ceka)));
        vyrobci.add(new VyrobceKomponent("SESTAVITEL-2", sklad, Komponenta.DRONI_KIT, celkovyPocetDronu, new Logger("SESTAVITEL-2", vyrobil, ceka)));
    }

    @FXML
    protected void onStartButtonClicked() {
        userLogger.log("START");
        start();
    }

    @FXML
    protected void onStopButtonClicked() {
        userLogger.log("STOP");
        stop();
    }

    private void stop() {
        if (!tovarnaBezi) return;
        tovarnaBezi = false;
        pauseButton.setText("Resume");
        for (VyrobceKomponent vyrobceKomponent : vyrobci) {
            vyrobceKomponent.stop();
        }
        systemLogger.log("STOP");
    }

    private void start() {
        if (tovarnaBezi) return;
        tovarnaBezi = true;
        pauseButton.setText("Pause");
        systemLogger.log("START");
        for (VyrobceKomponent vyrobceKomponent : vyrobci) {
            vyrobceKomponent.start();
        }
    }

    @FXML
    protected void onPauseButtonClicked() {
        if (tovarnaBezi) {
            userLogger.log("PAUSE");
            stop();
        } else {
            userLogger.log("RESUME");
            start();
        }
    }
}
