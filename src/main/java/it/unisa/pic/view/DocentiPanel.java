package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import it.unisa.pic.model.Docente;
import java.io.IOException;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * @brief Scheda JavaFX per la gestione anagrafica e la ricerca dei docenti.
 */

// Il pannello stesso è un contenitore verticale (VBox) che impila i suoi elementi dall'alto verso il basso.
public class DocentiPanel extends VBox {

    private final MainController controller;
    private final MainFrame mainFrame;

    private final TextField txtRicerca;
    private final TableView<Docente> tableView;
    private final ObservableList<Docente> docentiObservable;
    private final Label lblInfo;

    /**
     * @brief Costruisce il pannello di gestione dei docenti.
     * @param controller Controller MVC.
     * @param mainFrame Riferimento alla finestra principale.
     */
    public DocentiPanel(MainController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        this.txtRicerca = new TextField();
        this.tableView = new TableView<>();
        this.docentiObservable = FXCollections.observableArrayList();
        this.lblInfo = new Label("Ordinamento alfabetico automatico (Cognome, Nome)");

        setSpacing(12); // Aggiunta spazio verticale tra i blocchi
        setPadding(new Insets(14)); // Aggiunge un margine interno di 14 pixel sui quattro lati

        // Inserimento dei tre blocchi nel pannello verticale
        getChildren().addAll(creaBarraRicerca(), creaTabella(), creaBarraAzioni());

        // Espande la tabella per occupare tutto lo spazio verticale disponibile quando si ridimensiona la finestra
        VBox.setVgrow(tableView, Priority.ALWAYS);
    }

    private HBox creaBarraRicerca() {
        txtRicerca.setPromptText("Cerca per cognome o e-mail istituzionale..."); // Testo segnaposto
        txtRicerca.setPrefWidth(300); // Larghezza preferita della casella di ricerca

        Button btnCerca = new Button("Cerca");
        Button btnMostraTutti = new Button("Mostra Tutti");

        btnMostraTutti.getStyleClass().add("btn-secondary"); // Applica lo stile CSS secondario

        // Al clic su Cerca, filtra i docenti tramite il controller e aggiorna la lista osservabile
        btnCerca.setOnAction(e -> {
            List<Docente> risultati = controller.cercaDocenti(txtRicerca.getText());
            docentiObservable.setAll(risultati);
        });

        // Cosa succede quando viene cliccato il tasto Mostra Tutti: svuota la ricerca e ricarica l'elenco completo
        btnMostraTutti.setOnAction(e -> {
            txtRicerca.clear(); // Cancella il testo scritto nella casella di ricerca
            aggiornaTabella();
        });

        // Contenitore orizzontale per raggruppare etichetta, campo di testo e pulsanti
        HBox barra = new HBox(10, new Label("Cerca docente:"), txtRicerca, btnCerca, btnMostraTutti);
        barra.setAlignment(Pos.CENTER_LEFT); // Centra verticalmente gli elementi
        return barra;
    }

    // docentiObservable è il contenitore dei dati (la lista).
    // tableView è la "cornice grafica" che disegna quei dati sullo schermo sotto forma di righe e colonne.
    // Crea 3 colonne: cognome, nome ed e-mail istituzionale
    private TableView<Docente> creaTabella() {
        // Istruisce la colonna a cercare automaticamente il metodo getCognome() sull'oggetto Docente per popolarne la cella
        TableColumn<Docente, String> colCognome = new TableColumn<>("Cognome");
        colCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        colCognome.setPrefWidth(220);

        // Istruisce la colonna a cercare automaticamente il metodo getNome() sull'oggetto Docente per popolarne la cella
        TableColumn<Docente, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(220);

        // Istruisce la colonna a cercare automaticamente il metodo getEmail() sull'oggetto Docente per popolarne la cella
        TableColumn<Docente, String> colEmail = new TableColumn<>("E-mail Istituzionale (Chiave Univoca)");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(340);

        // Aggiunge tutte le colonne alla tableView una per una
        tableView.getColumns().add(colCognome);
        tableView.getColumns().add(colNome);
        tableView.getColumns().add(colEmail);

        tableView.setItems(docentiObservable); // Collega la lista docentiObservable come sorgente dati della tabella
        tableView.setPlaceholder(new Label("Nessun docente trovato")); // Se la lista è vuota, appare questo messaggio
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // CONSTRAINED_RESIZE_POLICY forza le colonne a dividere equamente lo spazio orizzontale della tabella
        // senza lasciare colonne vuote a destra.
        return tableView;
    }

    private BorderPane creaBarraAzioni() {
        Button btnNuovo = new Button("+ Nuovo Docente");
        Button btnModifica = new Button("Modifica Docente");
        Button btnElimina = new Button("Elimina Docente");

        // Assegna le classi CSS per colorare i pulsanti in base all'azione
        btnNuovo.getStyleClass().add("btn-add");
        btnModifica.getStyleClass().add("btn-secondary");
        btnElimina.getStyleClass().add("btn-danger");

        // JavaFX Property Binding: collega la proprietà "disabilitato" dei pulsanti Modifica ed Elimina alla selezione della tabella.
        // Se nessuna riga è selezionata (isNull), i pulsanti sono automaticamente disattivati; appena clicchi su una riga, si attivano.
        btnModifica.disableProperty().bind(Bindings.isNull(tableView.getSelectionModel().selectedItemProperty()));
        btnElimina.disableProperty().bind(Bindings.isNull(tableView.getSelectionModel().selectedItemProperty()));

        btnNuovo.setOnAction(e -> apriDialogDocente(null)); // Apre il dialogo per un nuovo docente passando null
        btnModifica.setOnAction(e -> { // Apre il dialogo passando il docente selezionato
            Docente selezionato = tableView.getSelectionModel().getSelectedItem();
            if (selezionato != null) { // Controllo di sicurezza sulla selezione
                apriDialogDocente(selezionato);
            }
        });
        btnElimina.setOnAction(e -> gestisciEliminaDocente()); // Avvia l'eliminazione del docente

        // Raggruppa i pulsanti a sinistra e posiziona l'etichetta informativa lblInfo a destra tramite BorderPane
        HBox pulsanti = new HBox(10, btnNuovo, btnModifica, btnElimina);
        pulsanti.setAlignment(Pos.CENTER_LEFT);

        BorderPane barra = new BorderPane();
        barra.setLeft(pulsanti);
        barra.setRight(lblInfo);
        BorderPane.setAlignment(lblInfo, Pos.CENTER_RIGHT);
        return barra;
    }

    // Gestisce sia la creazione (esistente == null) sia la modifica (esistente != null)
    private void apriDialogDocente(Docente esistente) {
        boolean modifica = (esistente != null);

        // Crea una finestra modale (Dialog): blocca l'interazione con la finestra principale
        // finché l'utente non conferma (Salva) o chiude (Annulla), impedendo modifiche alla tabella sottostante.
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.initOwner(mainFrame.getStage()); // Collega il dialog allo Stage principale per bloccarlo e centrarlo
        dialog.setTitle(modifica ? "Modifica Docente" : "Nuovo Docente");

        // Carica esplicitamente il foglio di stile CSS anche all'interno della finestra modale
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        ButtonType btnSalvaType = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvaType, ButtonType.CANCEL);

        // Crea i 3 campi di input precompilandoli con i dati del docente quando siamo in modalità modifica
        TextField tfEmail = new TextField(modifica ? esistente.getEmail() : "");
        tfEmail.setEditable(!modifica); // Impedisce di modificare la chiave primaria (l'e-mail istituzionale)
        if (modifica) {
            tfEmail.setStyle("-fx-opacity: 0.75;");
        }
        TextField tfNome = new TextField(modifica ? esistente.getNome() : "");
        TextField tfCognome = new TextField(modifica ? esistente.getCognome() : "");

        // Dispone etichette e campi in modo ordinato tramite GridPane
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("E-mail istituzionale*:"), tfEmail);
        grid.addRow(1, new Label("Nome*:"), tfNome);
        grid.addRow(2, new Label("Cognome*:"), tfCognome);

        // Aggiunge in fondo alla griglia (riga 3, colonna 0, estesa su 2 colonne) la legenda per i campi obbligatori
        Label lblObbligatori = new Label("* Campi obbligatori");
        lblObbligatori.getStyleClass().add("legend-label");
        grid.add(lblObbligatori, 0, 3, 2, 1);

        dialog.getDialogPane().setContent(grid);

        Button btnSalva = (Button) dialog.getDialogPane().lookupButton(btnSalvaType);
        // Usa un EventFilter sul pulsante Salva: prima che la finestra di dialogo si chiuda,
        // valida i dati e chiama controller.modificaDocente(...) oppure controller.inserisciDocente(...).
        // Se c'è un errore di validazione o I/O, mostra l'errore e chiama event.consume() per non chiudere la finestra.
        btnSalva.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                if (modifica) {
                    controller.modificaDocente(esistente.getEmail(), tfNome.getText(), tfCognome.getText());
                } else {
                    controller.inserisciDocente(tfEmail.getText(), tfNome.getText(), tfCognome.getText());
                }
                mainFrame.aggiornaStatoArchivio("Salvato");
                mainFrame.aggiornaTutteLeViste();
            } catch (IllegalArgumentException | IOException ex) {
                mainFrame.mostraErrore(ex.getMessage());
                event.consume();
            }
        });

        // Mostra la finestra modale e mette in pausa l'esecuzione finché l'utente non la chiude
        dialog.showAndWait();
    }

    private void gestisciEliminaDocente() {
        // Recupera il docente attualmente selezionato dall'utente nella tabella
        Docente selezionato = tableView.getSelectionModel().getSelectedItem();
        if (selezionato == null) { // Controllo di sicurezza: se non c'è nulla selezionato, esce subito
            return;
        }

        // Chiede al controller quante prenotazioni sono collegate a questo docente
        int numPrenotazioni = controller.contaPrenotazioniPerDocente(selezionato.getEmail());
        String msg = "Confermi l'eliminazione del docente " + selezionato.getCognome() + " " + selezionato.getNome() + "?";

        // Se ci sono prenotazioni collegate, avvisa l'utente che verranno eliminate insieme al docente (eliminazione a cascata)
        if (numPrenotazioni > 0) {
            msg += "\nATTENZIONE: verranno eliminate in cascata anche " + numPrenotazioni + " prenotazioni associate.";
        }

        // Mostra una finestra di conferma (Sì/No): procede solo se l'utente clicca su conferma
        if (mainFrame.mostraConferma(msg)) {
            try {
                // Elimina il docente (e le eventuali prenotazioni associate) e restituisce il numero di prenotazioni rimosse
                int eliminate = controller.cancellaDocente(selezionato.getEmail());
                mainFrame.aggiornaStatoArchivio("Salvato"); // Aggiorna lo stato di salvataggio nella finestra principale
                mainFrame.aggiornaTutteLeViste(); // Ricarica i dati in tutte le schede dell'applicazione

                // Se erano presenti prenotazioni collegate, mostra un messaggio riepilogativo all'utente
                if (eliminate > 0) {
                    mainFrame.mostraInfo("Docente eliminato insieme a " + eliminate + " prenotazioni associate.");
                }
            } catch (IllegalArgumentException | IOException ex) {
                mainFrame.mostraErrore(ex.getMessage());
            }
        }
    }

    /** @brief Aggiorna i dati della tabella con l'elenco ordinato dei docenti. */
    public void aggiornaTabella() {
        docentiObservable.setAll(controller.getTuttiDocenti());
    }
}