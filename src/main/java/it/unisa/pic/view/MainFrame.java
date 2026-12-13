package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import it.unisa.pic.model.Aula;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * @brief Finestra principale JavaFX dell'applicazione PiC.
 *
 * Organizza l'interfaccia tramite BorderPane: nella parte superiore ospita la barra
 * di gestione file (FileChooser e stato salvataggio), al centro un TabPane con le
 * quattro schede operative non chiudibili.
 */
public class MainFrame {

    private static final double SCENE_WIDTH = 1080; // Larghezza iniziale della finestra in pixel
    private static final double SCENE_HEIGHT = 680; // Altezza iniziale della finestra in pixel
    private static final String APP_TITLE = "PiC — Gestione Prenotazione Aule (Gruppo 16)";

    private final Stage stage; // La finestra principale fornita da JavaFX all'avvio
    private final MainController controller;
    private final Label statoArchivioLabel; // Etichetta in alto a destra che mostra il file attivo e lo stato
    private final TabPane tabPane; // Contenitore a schede (linguette) al centro della finestra

    // I quattro pannelli operativi dell'applicazione
    private final AulePanel aulePanel;
    private final DocentiPanel docentiPanel;
    private final PrenotazioniPanel prenotazioniPanel;
    private final DisponibilitaPanel disponibilitaPanel;

    /**
     * @brief Costruisce e configura la finestra principale dell'applicazione.
     * @param stage Stage primario fornito da JavaFX Application.
     * @param controller Controller MVC dell'applicazione.
     */
    public MainFrame(Stage stage, MainController controller) {
        this.stage = stage;
        this.controller = controller;
        this.statoArchivioLabel = new Label();
        this.tabPane = new TabPane();

        // Istanzia i 4 pannelli passando a ciascuno il controller e il riferimento a questa finestra (this)
        this.aulePanel = new AulePanel(controller, this);
        this.docentiPanel = new DocentiPanel(controller, this);
        this.prenotazioniPanel = new PrenotazioniPanel(controller, this);
        this.disponibilitaPanel = new DisponibilitaPanel(controller, this);

        // BorderPane radice: barra superiore per i file (Top) e pannello a schede al centro (Center)
        BorderPane root = new BorderPane();
        root.setTop(creaBarraArchivio());
        root.setCenter(creaTabPane());

        // Crea la Scene con le dimensioni scelte e applica il foglio di stile CSS a tutta l'interfaccia
        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        stage.setTitle(APP_TITLE); // Imposta il titolo della finestra
        stage.setScene(scene); // Collega la Scene allo Stage

        aggiornaStatoArchivio("Pronto");
        aggiornaTutteLeViste(); // Carica subito i dati iniziali in tutte e 4 le schede
    }

    /** @brief Mostra la finestra principale. */
    public void mostra() {
        stage.show(); // Rende visibile la finestra sullo schermo
    }

    private BorderPane creaBarraArchivio() {
        Button btnCarica = new Button("Carica Archivio");
        Button btnSalva = new Button("Salva");
        Button btnSalvaConNome = new Button("Salva con nome...");

        btnCarica.setOnAction(e -> gestisciCaricaArchivio());
        btnSalva.setOnAction(e -> gestisciSalvaArchivio());
        btnSalvaConNome.setOnAction(e -> gestisciSalvaConNome());

        statoArchivioLabel.getStyleClass().add("status-label");

        // Raggruppa etichetta e pulsanti di gestione file a sinistra
        HBox pulsantiFile = new HBox(10, new Label("File:"), btnCarica, btnSalva, btnSalvaConNome);
        pulsantiFile.setAlignment(Pos.CENTER_LEFT);

        // Posiziona i pulsanti a sinistra e lo stato dell'archivio a destra tramite BorderPane
        BorderPane barra = new BorderPane();
        barra.setLeft(pulsantiFile);
        barra.setRight(statoArchivioLabel);
        BorderPane.setAlignment(statoArchivioLabel, Pos.CENTER_RIGHT);
        barra.setPadding(new Insets(10, 14, 10, 14));
        barra.getStyleClass().add("top-toolbar");
        return barra;
    }

    private TabPane creaTabPane() {
        // Crea le 4 schede (Tab) associando a ciascuna il relativo pannello grafico
        Tab tabAule = creaTabNonChiudibile("Gestione Aule", aulePanel); // Indice 0
        Tab tabDocenti = creaTabNonChiudibile("Gestione Docenti", docentiPanel); // Indice 1
        Tab tabPrenotazioni = creaTabNonChiudibile("Prenotazioni", prenotazioniPanel); // Indice 2
        Tab tabDisponibilita = creaTabNonChiudibile("Ricerca Disponibilità", disponibilitaPanel); // Indice 3

        // Aggiunge le schede al TabPane una per una
        tabPane.getTabs().add(tabAule);
        tabPane.getTabs().add(tabDocenti);
        tabPane.getTabs().add(tabPrenotazioni);
        tabPane.getTabs().add(tabDisponibilita);
        return tabPane;
    }

    private Tab creaTabNonChiudibile(String titolo, Node contenuto) {
        Tab tab = new Tab(titolo, contenuto);
        tab.setClosable(false); // Nasconde la 'X' sulla linguetta: l'utente non può chiudere le schede principali
        return tab;
    }

    // FileChooser è la finestra nativa del sistema operativo per selezionare file da aprire o salvare
    private FileChooser creaFileChooser(String titolo) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titolo);
        // Aggiunge filtri per mostrare i file di archivio (.dat) oppure tutti i file
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivio PiC (.dat)", ".dat"));
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Tutti i file", "."));
        return fc;
    }

    private void gestisciCaricaArchivio() {
        FileChooser fc = creaFileChooser("Apri file di archivio PiC");
        File file = fc.showOpenDialog(stage); // Apre la finestra di selezione file; restituisce null se l'utente annulla
        if (file != null) {
            try {
                controller.caricaArchivio(file.toPath()); // Carica i dati dal file selezionato
                aggiornaTutteLeViste(); // Ricarica tutte le tabelle con i nuovi dati
                aggiornaStatoArchivio("Caricato");
            } catch (IOException | ClassNotFoundException ex) {
                mostraErrore("Impossibile caricare l'archivio: " + ex.getMessage());
            }
        }
    }

    private void gestisciSalvaArchivio() {
        try {
            controller.salvaArchivio(); // Salva sul file corrente già in uso
            aggiornaStatoArchivio("Salvato");
        } catch (IOException ex) {
            mostraErrore("Errore durante il salvataggio: " + ex.getMessage());
        }
    }

    private void gestisciSalvaConNome() {
        FileChooser fc = creaFileChooser("Salva archivio PiC con nome");
        fc.setInitialFileName("pic_data.dat"); // Propone un nome file predefinito
        File file = fc.showSaveDialog(stage); // Apre la finestra di salvataggio; restituisce null se l'utente annulla
        if (file != null) {
            try {
                controller.salvaArchivioConNome(file.toPath()); // Salva sul nuovo percorso scelto
                aggiornaStatoArchivio("Salvato");
            } catch (IOException ex) {
                mostraErrore("Errore durante il salvataggio: " + ex.getMessage());
            }
        }
    }

    /**
     * @brief Aggiorna l'indicatore testuale del file di archivio nella barra superiore.
     * @param stato Descrizione breve dello stato (es. "Salvato", "Caricato").
     */
    public void aggiornaStatoArchivio(String stato) {
        String nomeFile = controller.getPercorsoFile().getFileName().toString();
        statoArchivioLabel.setText("Archivio: " + nomeFile + " (" + stato + ")");
    }

    /**
     * @brief Riallinea tutte le tabelle e i filtri delle quattro schede operative.
     */
    public void aggiornaTutteLeViste() {
        aulePanel.aggiornaTabella();
        docentiPanel.aggiornaTabella();
        prenotazioniPanel.aggiornaFiltri(); // Aggiorna i menu a tendina con eventuali nuove aule o docenti
        prenotazioniPanel.aggiornaTabella();
        disponibilitaPanel.aggiornaTabella();
    }

    /**
     * @brief Passa alla scheda Prenotazioni e apre il dialog precompilato dalla ricerca disponibilità.
     */
    public void apriPrenotazionePrecompilata(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        tabPane.getSelectionModel().select(2); // Seleziona la terza scheda (indice 2 = "Prenotazioni")
        prenotazioniPanel.apriDialogNuovaPrenotazione(aula, data, inizio, fine);
    }

    // Alert è una finestra modale predefinita di JavaFX per mostrare errori, avvisi o richieste di conferma

    /**
     * @brief Mostra una finestra modale di errore (AlertType.ERROR).
     * @param messaggio Messaggio descrittivo dell'errore.
     */
    public void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(stage); // Blocca la finestra principale finché l'utente non chiude l'errore
        alert.setTitle("Errore");
        alert.setHeaderText("Operazione non completata");
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra modale informativa (AlertType.INFORMATION).
     * @param messaggio Messaggio informativo.
     */
    public void mostraInfo(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.setTitle("Informazione");
        alert.setHeaderText(null); // Nasconde l'intestazione secondaria per un popup più compatto
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra modale di conferma (AlertType.CONFIRMATION).
     * @param messaggio Testo della richiesta di conferma.
     * @return true se l'utente clicca OK, false altrimenti.
     */
    public boolean mostraConferma(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(stage);
        alert.setTitle("Conferma operazione");
        alert.setHeaderText("Attenzione");
        alert.setContentText(messaggio);
        // showAndWait() restituisce un Optional<ButtonType> contenente il pulsante cliccato dall'utente
        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == ButtonType.OK; // True solo se l'utente ha premuto OK
    }

    /** @return Lo Stage principale (utile come owner per i Dialog). */
    public Stage getStage() {
        return stage;
    }
}
