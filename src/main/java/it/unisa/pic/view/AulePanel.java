package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import javafx.scene.layout.VBox;

/** @brief Scheda per la gestione anagrafica e ricerca delle aule (BF1). */
public class AulePanel extends VBox {
    private final MainController controller;

   /**
 * @brief Costruisce il pannello collegandolo al controller.
 * @param controller Controller applicativo.
 */
public AulePanel(MainController controller) {
    this.controller = controller;
}

    /** @brief Ricarica la tabella delle aule. */
    public void aggiornaTabella() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}