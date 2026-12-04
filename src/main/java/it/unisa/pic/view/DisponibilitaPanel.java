package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import javafx.scene.layout.VBox;

/**
 * @brief Scheda per la ricerca delle aule disponibili in una data e fascia oraria (UC9).
 */
public class DisponibilitaPanel extends VBox {

    private final MainController controller;

    /** @brief Costruisce il pannello collegandolo al controller. @param controller Controller applicativo. */
    public DisponibilitaPanel(MainController controller) {
        this.controller = controller;
    }

    /** @brief Aggiorna la tabella dei risultati delle aule disponibili. */
    public void aggiornaTabella() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}