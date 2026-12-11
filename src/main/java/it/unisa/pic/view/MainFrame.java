package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * @brief Finestra principale della GUI desktop di PiC (IU1.1).
 *
 * Contiene le quattro schede funzionali e la barra dei comandi per il salvataggio/caricamento.
 */
public class MainFrame extends BorderPane {

    private final Stage stage;
    private final MainController controller;
    private AulePanel aulePanel;
    private DocentiPanel docentiPanel;
    private PrenotazioniPanel prenotazionePanel;
    private DisponibilitaPanel disponibilitaPanel;

    /** @brief Costruisce la finestra principale collegandola allo Stage e al controller. */
    public MainFrame(Stage stage, MainController controller) {
        this.stage = stage;
        this.controller = controller;
    }

    /** @brief Costruisce la finestra principale collegandola al controller. @param controller Controller applicativo. */
    public MainFrame(MainController controller) {
        this(null, controller);
    }

    /** @brief Mostra la finestra principale sullo Stage JavaFX. */
    public void mostra() {
        if (stage != null) {
            if (stage.getScene() == null) {
                stage.setScene(new Scene(this, 1024, 720));
            } else {
                stage.getScene().setRoot(this);
            }
            stage.setTitle("PiC - Prenotazione in Corso");
            stage.show();
        }
    }

    /** @brief Aggiorna i dati visualizzati in tutte le schede dell'interfaccia (IU1.2). */
    public void aggiornaTutteLeViste() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Mostra una finestra di dialogo di errore all'utente (IU1.3). @param messaggio Dettaglio errore. */
    public void mostraErrore(String messaggio) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra di conferma per operazioni distruttive (IU1.4).
     * @param messaggio Testo conferma.
     * @return true se confermato, false altrimenti.
     */
    public boolean mostraConferma(String messaggio) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}