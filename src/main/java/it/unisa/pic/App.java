package it.unisa.pic;

import it.unisa.pic.controller.MainController;
import it.unisa.pic.model.Archivio;
import it.unisa.pic.persistence.ArchivioPersistence;
import it.unisa.pic.persistence.FileArchivioPersistence;
import it.unisa.pic.view.MainFrame;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * @brief Classe principale JavaFX dell'applicazione PiC (Prenotazione in Corso).
 */
public class App extends Application {

    private static final String DEFAULT_ARCHIVE_FILE = "pic_data.dat";

    @Override
    public void start(Stage primaryStage) {
        Path percorsoPredefinito = Paths.get(DEFAULT_ARCHIVE_FILE);
        ArchivioPersistence persistence = new FileArchivioPersistence();
        Archivio archivio;
        String erroreAvvio = null;

        try {
            archivio = persistence.carica(percorsoPredefinito);
        } catch (IOException | ClassNotFoundException ex) {
            archivio = new Archivio();
            erroreAvvio = "Impossibile leggere il file di archivio predefinito (" + ex.getMessage()
                    + "). Avviato con archivio vuoto.";
        }

        MainController controller = new MainController(archivio, persistence, percorsoPredefinito);
        MainFrame mainFrame = new MainFrame(primaryStage, controller);
        mainFrame.mostra();

        if (erroreAvvio != null) {
            mainFrame.mostraErrore(erroreAvvio);
        }
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione JavaFX.
     * @param args Argomenti da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
