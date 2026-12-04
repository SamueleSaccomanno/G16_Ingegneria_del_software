package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import javafx.scene.layout.VBox;

/**
 * @brief Scheda per la gestione anagrafica e ricerca dei docenti (BF2).
 */
public class DocentiPanel extends VBox {

    private final MainController controller;

    /** @brief Costruisce il pannello collegandolo al controller. @param controller Controller applicativo. */
    public DocentiPanel(MainController controller) {
        this.controller = controller;
    }

    /** @brief Ricarica la tabella dei docenti ordinata per cognome e nome. */
    public void aggiornaTabella() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}