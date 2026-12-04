package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import javafx.scene.layout.VBox;

/**
 * @brief Scheda per la consultazione, il filtraggio, l'inserimento e la cancellazione delle prenotazioni (BF3, BF4).
 */
public class PrenotazioniPanel extends VBox {

    private final MainController controller;

    /** @brief Costruisce il pannello collegandolo al controller. @param controller Controller applicativo. */
    public PrenotazioniPanel(MainController controller) {
        this.controller = controller;
    }

    /** @brief Ricarica la tabella cronologica delle prenotazioni. */
    public void aggiornaTabella() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}