package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import it.unisa.pic.model.Aula;
import it.unisa.pic.model.Docente;
import it.unisa.pic.model.Prenotazione;
import it.unisa.pic.model.TipoAttivita;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
 * @brief Scheda JavaFX per la consultazione, il filtraggio e la gestione delle prenotazioni.
 */

// Il pannello stesso è un contenitore verticale (VBox) che impila i suoi elementi dall'alto verso il basso.
public class PrenotazioniPanel extends VBox {

    private final MainController controller;
    private final MainFrame mainFrame;

    // ComboBox<T> è il classico menu a tendina di JavaFX: funziona come una TableView in miniatura,
    // mostra una lista chiusa di oggetti (mostrandone il toString()) così l'utente sceglie solo valori validi senza digitare.
    private final ComboBox<Aula> cmbFiltroAula; // Menu a tendina per filtrare per aula
    private final ComboBox<Docente> cmbFiltroDocente; // Menu a tendina per filtrare per docente

    private final TableView<Prenotazione> tableView;
    private final ObservableList<Prenotazione> prenotazioniObservable;
    // Formattatore flessibile: accetta sia orari a 1 cifra (es. "9:00") sia a 2 cifre (es. "09:00")
    private static final DateTimeFormatter ORA_PARSER = DateTimeFormatter.ofPattern("H:mm");

    /**
     * @brief Costruisce il pannello di gestione delle prenotazioni.
     * @param controller Controller MVC.
     * @param mainFrame Riferimento alla finestra principale.
     */
    public PrenotazioniPanel(MainController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        this.cmbFiltroAula = new ComboBox<>();
        this.cmbFiltroDocente = new ComboBox<>();
        this.tableView = new TableView<>();
        this.prenotazioniObservable = FXCollections.observableArrayList();

        setSpacing(12); // Aggiunta spazio verticale tra i blocchi
        setPadding(new Insets(14)); // Aggiunge un margine interno di 14 pixel sui quattro lati

        // Inserimento dei tre blocchi nel pannello verticale
        getChildren().addAll(creaBarraFiltri(), creaTabella(), creaBarraAzioni());

        // Espande la tabella per occupare tutto lo spazio verticale disponibile quando si ridimensiona la finestra
        VBox.setVgrow(tableView, Priority.ALWAYS);
    }

    private BorderPane creaBarraFiltri() {
        cmbFiltroAula.setPromptText("Tutte le aule"); // Testo segnaposto quando nessuna aula è selezionata
        cmbFiltroAula.setPrefWidth(210);

        cmbFiltroDocente.setPromptText("Tutti i docenti"); // Testo segnaposto quando nessun docente è selezionato
        cmbFiltroDocente.setPrefWidth(230);

        Button btnApplica = new Button("Applica Filtri");
        Button btnReset = new Button("Reset");
        Button btnNuova = new Button("+ Nuova Prenotazione");

        // Assegna le classi CSS definite nel foglio di stile
        btnReset.getStyleClass().add("btn-secondary");
        btnNuova.getStyleClass().add("btn-add");

        btnApplica.setOnAction(e -> aggiornaTabella()); // Applica i filtri selezionati ricaricando la tabella

        // Al clic su Reset, azzera entrambi i menu a tendina (.setValue(null) toglie la voce selezionata) e mostra tutto
        btnReset.setOnAction(e -> {
            cmbFiltroAula.setValue(null);
            cmbFiltroDocente.setValue(null);
            aggiornaTabella();
        });

        // Apre il dialogo di creazione con valori predefiniti (oggi, dalle 09:00 alle 11:00)
        btnNuova.setOnAction(e -> apriDialogNuovaPrenotazione(null, LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // Raggruppa i controlli di filtro a sinistra
        HBox filtri = new HBox(10,
                new Label("Aula:"), cmbFiltroAula,
                new Label("Docente:"), cmbFiltroDocente,
                btnApplica, btnReset);
        filtri.setAlignment(Pos.CENTER_LEFT);

        // Posiziona i filtri a sinistra e il pulsante "+ Nuova Prenotazione" a destra tramite BorderPane
        BorderPane barra = new BorderPane();
        barra.setLeft(filtri);
        barra.setRight(btnNuova);
        BorderPane.setAlignment(btnNuova, Pos.CENTER_RIGHT);
        return barra;
    }

    // prenotazioniObservable è il contenitore dei dati (la lista).
    // tableView è la "cornice grafica" che disegna quei dati sullo schermo sotto forma di righe e colonne.
    // Crea 7 colonne: data, orario, aula, docente, tipo attività, denominazione e indicatore ricorrenza
    private TableView<Prenotazione> creaTabella() {
        // Ogni PropertyValueFactory richiama automaticamente il rispettivo metodo getter su Prenotazione
        TableColumn<Prenotazione, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataFormattata")); // chiama getDataFormattata()
        colData.setPrefWidth(100);

        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("Orario");
        colOrario.setCellValueFactory(new PropertyValueFactory<>("orarioFormattato")); // chiama getOrarioFormattato()
        colOrario.setPrefWidth(110);

        TableColumn<Prenotazione, String> colAula = new TableColumn<>("Aula");
        colAula.setCellValueFactory(new PropertyValueFactory<>("codiceAula")); // chiama getCodiceAula()
        colAula.setPrefWidth(95);

        TableColumn<Prenotazione, String> colDocente = new TableColumn<>("Docente");
        colDocente.setCellValueFactory(new PropertyValueFactory<>("nomeDocente")); // chiama getNomeDocente()
        colDocente.setPrefWidth(180);

        TableColumn<Prenotazione, TipoAttivita> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo")); // chiama getTipo()
        colTipo.setPrefWidth(115);

        TableColumn<Prenotazione, String> colDenom = new TableColumn<>("Denominazione");
        colDenom.setCellValueFactory(new PropertyValueFactory<>("denominazione")); // chiama getDenominazione()
        colDenom.setPrefWidth(240);

        TableColumn<Prenotazione, String> colRic = new TableColumn<>("Ric.");
        colRic.setCellValueFactory(new PropertyValueFactory<>("ricorrenteTesto")); // chiama getRicorrenteTesto()
        colRic.setPrefWidth(60);

        // Aggiunge tutte le colonne alla tableView una per una
        tableView.getColumns().add(colData);
        tableView.getColumns().add(colOrario);
        tableView.getColumns().add(colAula);
        tableView.getColumns().add(colDocente);
        tableView.getColumns().add(colTipo);
        tableView.getColumns().add(colDenom);
        tableView.getColumns().add(colRic);

        tableView.setItems(prenotazioniObservable); // Collega la lista prenotazioniObservable come sorgente dati
        tableView.setPlaceholder(new Label("Nessuna prenotazione presente")); // Messaggio se la tabella è vuota
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // CONSTRAINED_RESIZE_POLICY forza le colonne a dividere equamente lo spazio orizzontale della tabella
        return tableView;
    }

    private BorderPane creaBarraAzioni() {
        Button btnEliminaSingola = new Button("Elimina Occorrenza Singola");
        Button btnEliminaSerie = new Button("Elimina Serie Futura (da data)");

        btnEliminaSingola.getStyleClass().add("btn-danger");
        btnEliminaSerie.getStyleClass().add("btn-danger");

        // Property Binding: Elimina Singola è attivo su qualsiasi riga selezionata
        btnEliminaSingola.disableProperty().bind(
                Bindings.isNull(tableView.getSelectionModel().selectedItemProperty()));

        // Binding personalizzato: Elimina Serie è disabilitato se non c'è selezione OPPURE se la prenotazione non è ricorrente
        btnEliminaSerie.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Prenotazione sel = tableView.getSelectionModel().getSelectedItem();
            return sel == null || !sel.isRicorrente();
        }, tableView.getSelectionModel().selectedItemProperty()));

        btnEliminaSingola.setOnAction(e -> gestisciEliminaSingola());
        btnEliminaSerie.setOnAction(e -> gestisciEliminaSerie());

        // Raggruppa i pulsanti a sinistra e l'etichetta informativa a destra tramite BorderPane
        HBox pulsanti = new HBox(10, btnEliminaSingola, btnEliminaSerie);
        pulsanti.setAlignment(Pos.CENTER_LEFT);

        Label lblOrdine = new Label("Ordine cronologico (Data, Ora Inizio, Aula)");

        BorderPane barra = new BorderPane();
        barra.setLeft(pulsanti);
        barra.setRight(lblOrdine);
        BorderPane.setAlignment(lblOrdine, Pos.CENTER_RIGHT);
        return barra;
    }

    /**
     * @brief Apre il dialog modale per inserire una prenotazione singola o ricorrente settimanale.
     */
    public void apriDialogNuovaPrenotazione(Aula aulaPreselezionata, LocalDate dataPrecompilata,
                                            LocalTime inizioPrecompilato, LocalTime finePrecompilata) {
        List<Aula> aule = controller.getTutteAule();
        List<Docente> docenti = controller.getTuttiDocenti();

        // non si può prenotare se non esiste almeno un'aula e un docente registrati
        if (aule.isEmpty() || docenti.isEmpty()) {
            mainFrame.mostraErrore("Prima di prenotare è necessario registrare almeno un'aula e un docente.");
            return;
        }

        // Crea una finestra modale (Dialog): blocca la finestra principale finché l'utente non conferma o annulla
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.initOwner(mainFrame.getStage());
        dialog.setTitle("Nuova Prenotazione (Singola / Ricorrente)");

        // Carica esplicitamente il foglio di stile CSS anche nella finestra modale
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        ButtonType btnConfermaType = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConfermaType, ButtonType.CANCEL);

        // Popola i menu a tendina (ComboBox) con la lista delle opzioni disponibili e imposta la voce selezionata con .setValue(...)
        ComboBox<Aula> cmbAula = new ComboBox<>(FXCollections.observableArrayList(aule));
        cmbAula.setValue(aulaPreselezionata != null ? aulaPreselezionata : aule.get(0));

        ComboBox<Docente> cmbDocente = new ComboBox<>(FXCollections.observableArrayList(docenti));
        cmbDocente.setValue(docenti.get(0));

        ComboBox<TipoAttivita> cmbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoAttivita.values()));
        cmbTipo.setValue(TipoAttivita.LEZIONE);

        TextField tfDenom = new TextField();
        tfDenom.setPromptText("Es. Ingegneria del Software");

        DatePicker dpData = new DatePicker(dataPrecompilata != null ? dataPrecompilata : LocalDate.now());
        TextField tfInizio = new TextField(inizioPrecompilato != null ? inizioPrecompilato.toString() : "09:00");
        TextField tfFine = new TextField(finePrecompilata != null ? finePrecompilata.toString() : "11:00");

        CheckBox chkRicorrente = new CheckBox("Ricorrenza settimanale");
        DatePicker dpDataFine = new DatePicker(dpData.getValue().plusWeeks(4)); // Di default propone 4 settimane dopo
        // Binding: il selettore "Data termine ricorrenza" è abilitato solo quando la CheckBox è spuntata
        dpDataFine.disableProperty().bind(chkRicorrente.selectedProperty().not());

        // Dispone etichette e campi in modo ordinato tramite GridPane
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Aula*:"), cmbAula);
        grid.addRow(1, new Label("Docente*:"), cmbDocente);
        grid.addRow(2, new Label("Tipo attività*:"), cmbTipo);
        grid.addRow(3, new Label("Denominazione*:"), tfDenom);
        grid.addRow(4, new Label("Data*:"), dpData);
        grid.addRow(5, new Label("Ora inizio (HH:mm)*:"), tfInizio);
        grid.addRow(6, new Label("Ora fine (HH:mm)*:"), tfFine);
        grid.add(chkRicorrente, 1, 7);
        grid.addRow(8, new Label("Data termine ricorrenza:"), dpDataFine);

        // Aggiunge in fondo alla griglia (riga 9, colonna 0, estesa su 2 colonne) la legenda per i campi obbligatori
        Label lblObbligatori = new Label("* Campi obbligatori");
        lblObbligatori.getStyleClass().add("legend-label");
        grid.add(lblObbligatori, 0, 9, 2, 1);

        dialog.getDialogPane().setContent(grid);

        Button btnConferma = (Button) dialog.getDialogPane().lookupButton(btnConfermaType);
        // Usa un EventFilter sul pulsante Conferma: valida i dati prima di chiudere il dialog.
        // In caso di errore chiama event.consume() per impedire la chiusura della finestra.
        btnConferma.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                LocalTime oraInizio = LocalTime.parse(tfInizio.getText().trim(), ORA_PARSER);
                LocalTime oraFine = LocalTime.parse(tfFine.getText().trim(), ORA_PARSER);

                // Controlla che l'ora di fine sia successiva all'ora di inizio
                if (!oraInizio.isBefore(oraFine)) {
                    mainFrame.mostraErrore("Orario non valido: l'ora di fine (" + oraFine
                            + ") deve essere strettamente successiva all'ora di inizio (" + oraInizio + ").");
                    event.consume();
                    return;
                }

                // Distingue tra inserimento di una serie settimanale e di una prenotazione singola
                // (legge l'elemento scelto in ogni ComboBox tramite .getValue())
                if (chkRicorrente.isSelected()) {
                    int numCreate = controller.inserisciPrenotazioneRicorrente(
                            cmbAula.getValue(), cmbDocente.getValue(), cmbTipo.getValue(),
                            tfDenom.getText(), dpData.getValue(), dpDataFine.getValue(),
                            oraInizio, oraFine);
                    mainFrame.aggiornaStatoArchivio("Salvato");
                    mainFrame.aggiornaTutteLeViste();
                    mainFrame.mostraInfo("Serie ricorrente registrata con successo (" + numCreate + " occorrenze).");
                } else {
                    controller.inserisciPrenotazioneSingola(
                            cmbAula.getValue(), cmbDocente.getValue(), cmbTipo.getValue(),
                            tfDenom.getText(), dpData.getValue(), oraInizio, oraFine);
                    mainFrame.aggiornaStatoArchivio("Salvato");
                    mainFrame.aggiornaTutteLeViste();
                }
            } catch (DateTimeParseException ex) {
                mainFrame.mostraErrore("Formato orario non valido. Usa il formato HH:mm (es. 09:00).");
                event.consume();
            } catch (IllegalArgumentException | IllegalStateException | IOException ex) {
                mainFrame.mostraErrore(ex.getMessage());
                event.consume();
            }
        });

        // Mostra la finestra modale e mette in pausa l'esecuzione finché l'utente non la chiude
        dialog.showAndWait();
    }

    private void gestisciEliminaSingola() {
        // Recupera la prenotazione selezionata nella tabella
        Prenotazione sel = tableView.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        String msg = "Confermi l'eliminazione della singola prenotazione '" + sel.getDenominazione()
                + "' del " + sel.getDataFormattata() + " (" + sel.getOrarioFormattato() + ")?";
        if (mainFrame.mostraConferma(msg)) {
            try {
                controller.cancellaPrenotazioneSingola(sel.getId()); // Elimina solo questa singola occorrenza
                mainFrame.aggiornaStatoArchivio("Salvato");
                mainFrame.aggiornaTutteLeViste();
            } catch (IOException ex) {
                mainFrame.mostraErrore(ex.getMessage());
            }
        }
    }

    private void gestisciEliminaSerie() {
        // Controlla che ci sia una selezione e che appartenga a una serie ricorrente
        Prenotazione sel = tableView.getSelectionModel().getSelectedItem();
        if (sel == null || !sel.isRicorrente()) {
            return;
        }
        String msg = "Confermi l'eliminazione di questa prenotazione e di tutte le occorrenze future della serie "
                + "a partire dal " + sel.getDataFormattata() + "?";
        if (mainFrame.mostraConferma(msg)) {
            try {
                // Elimina tutte le occorrenze della stessa serie (serieId) dalla data selezionata in poi
                int eliminate = controller.cancellaSerieFutura(sel.getSerieId(), sel.getData());
                mainFrame.aggiornaStatoArchivio("Salvato");
                mainFrame.aggiornaTutteLeViste();
                mainFrame.mostraInfo("Eliminate " + eliminate + " occorrenze della serie ricorrente.");
            } catch (IOException ex) {
                mainFrame.mostraErrore(ex.getMessage());
            }
        }
    }

    /** @brief Ricarica i menu a discesa dei filtri con aule e docenti aggiornati. */
    public void aggiornaFiltri() {
        // Salva le selezioni correnti prima di aggiornare gli elenchi
        Aula aulaSel = cmbFiltroAula.getValue();
        Docente docSel = cmbFiltroDocente.getValue();

        // Aggiorna la lista di opzioni di ciascuna ComboBox tramite .setItems(...)
        cmbFiltroAula.setItems(FXCollections.observableArrayList(controller.getTutteAule()));
        cmbFiltroDocente.setItems(FXCollections.observableArrayList(controller.getTuttiDocenti()));

        // Ripristina le selezioni precedenti se esistono ancora (es. non sono state eliminate)
        if (aulaSel != null && cmbFiltroAula.getItems().contains(aulaSel)) {
            cmbFiltroAula.setValue(aulaSel);
        }
        if (docSel != null && cmbFiltroDocente.getItems().contains(docSel)) {
            cmbFiltroDocente.setValue(docSel);
        }
    }

    /** @brief Aggiorna la tabella applicando gli eventuali filtri selezionati. */
    public void aggiornaTabella() {
        // Estrae codice aula ed email docente se selezionati (.getValue() != null), altrimenti passa null (nessun filtro)
        String codAula = cmbFiltroAula.getValue() != null ? cmbFiltroAula.getValue().getCodice() : null;
        String emailDoc = cmbFiltroDocente.getValue() != null ? cmbFiltroDocente.getValue().getEmail() : null;
        prenotazioniObservable.setAll(controller.getPrenotazioniFiltrate(codAula, emailDoc));
    }
}