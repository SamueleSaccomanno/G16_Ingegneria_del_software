package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import it.unisa.pic.model.Aula;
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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/**
 * @brief Scheda JavaFX per la gestione anagrafica e la ricerca delle aule.
 */

//Il pannello stesso è un contenitore verticale (VBox) che impila i suoi elementi dall'alto verso il basso.
public class AulePanel extends VBox {

    private final MainController controller;
    private final MainFrame mainFrame;

    private final TextField txtRicerca;
    private final TextField txtCapienzaMin;
    private final TableView<Aula> tableView;
    private final ObservableList<Aula> auleObservable;
    private final Label lblContatore;

    /**
     * @brief Costruisce il pannello di gestione delle aule.
     * @param controller Controller MVC.
     * @param mainFrame Riferimento alla finestra principale.
     */

    public AulePanel(MainController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        this.txtRicerca = new TextField();
        this.txtCapienzaMin = new TextField();
        this.tableView = new TableView<>();
        this.auleObservable = FXCollections.observableArrayList();
        this.lblContatore = new Label();

        setSpacing(12);//aggiunta spazio verticale tra i blocchi
        setPadding(new Insets(14)); //aggiunge un margine interno di 14 pixel sui quattro lati.

	//inserimento nel pannello verticale 
        getChildren().addAll(creaBarraRicerca(), creaTabella(), creaBarraAzioni()); 
        
	//espande la tabella per occupare tutto lo spazio verticale disponibile quando si ridimensiona la finestra.
	VBox.setVgrow(tableView, Priority.ALWAYS);
    }

    private HBox creaBarraRicerca() {

        txtRicerca.setPromptText("Nome o codice aula..."); //testo segnaposto
        txtRicerca.setPrefWidth(240); //larghezza 

        txtCapienzaMin.setPromptText("Capienza min.");
        txtCapienzaMin.setPrefWidth(120);

        Button btnCerca = new Button("Cerca");
        Button btnReset = new Button("Reset");
        
        btnReset.getStyleClass().add("btn-secondary");
        btnCerca.setOnAction(e -> eseguiRicerca());
	//cosa succede quando viene cliccato il tasto reset
        btnReset.setOnAction(e -> {
            txtRicerca.clear(); //cancello il testo che era stato scritto nella prima casella di ricerca
            txtCapienzaMin.clear(); //cancello il testo che era stato scritto nella seconda casella di ricerca
            aggiornaTabella();
        });
	
	//contenitore orizzontale, per raggruppare etichette, campi e pulsanti
        HBox barra = new HBox(10,
                new Label("Cerca:"), txtRicerca,
                new Label("Capienza minima:"), txtCapienzaMin,
                btnCerca, btnReset);
        barra.setAlignment(Pos.CENTER_LEFT); //centrare verticalmente 
        return barra;
    }

  
    //auleObservable è il contenitore dei dati (la lista).
    //tableView è la "cornice grafica" che disegna quei dati sullo schermo sotto forma di righe e colonne.
    //crea 5 colonne: codice, nomeaula, edificio, piano e capienza
    private TableView<Aula> creaTabella() {
	//istruisce la colonna a cercare automaticamente il metodo getCodice() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colCodice = new TableColumn<>("Codice");
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colCodice.setPrefWidth(120);

	//istruisce la colonna a cercare automaticamente il metodo getNome() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colNome = new TableColumn<>("Nome Aula");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(260);

	//istruisce la colonna a cercare automaticamente il metodo getEdificio() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colEdificio = new TableColumn<>("Edificio");
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colEdificio.setPrefWidth(180);

	//istruisce la colonna a cercare automaticamente il metodo getPiano() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colPiano = new TableColumn<>("Piano");
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colPiano.setPrefWidth(140);

	//istruisce la colonna a cercare automaticamente il metodo getCapienza() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, Integer> colCapienza = new TableColumn<>("Capienza");
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        colCapienza.setPrefWidth(110);

	//aggiunge tutte le colonne alla tableView
        tableView.getColumns().add(colCodice);
        tableView.getColumns().add(colNome);
        tableView.getColumns().add(colEdificio);
        tableView.getColumns().add(colPiano);
        tableView.getColumns().add(colCapienza);

	
        tableView.setItems(auleObservable); //collega la lista auleObservable come sorgente dati della tabella.
        tableView.setPlaceholder(new Label("Nessuna aula trovata")); //se la lista è vuota, appare questo messaggio
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); 
	//CONSTRAINED_RESIZE_POLICY forza le colonne a dividere equamente lo spazio orizzontale della tabella
	// senza lasciare colonne vuote a destra.
        return tableView;
    }

    private BorderPane creaBarraAzioni() {
        Button btnNuova = new Button("+ Nuova Aula");
        Button btnModifica = new Button("Modifica Aula");
        Button btnElimina = new Button("Elimina Aula");
        
        // JavaFX Property Binding: abilita Modifica ed Elimina solo quando una riga è selezionata

        // Collega la proprietà "disabilitato" dei pulsanti Modifica ed Elimina alla selezione della tabella
        // se nessuna riga è selezionata (isNull), i pulsanti sono automaticamente disattivati; appena clicchi su una riga, si attivano.
        btnNuova.getStyleClass().add("btn-add");
        btnModifica.getStyleClass().add("btn-secondary");
        btnElimina.getStyleClass().add("btn-danger");
        btnModifica.disableProperty().bind(Bindings.isNull(tableView.getSelectionModel().selectedItemProperty()));
        btnElimina.disableProperty().bind(Bindings.isNull(tableView.getSelectionModel().selectedItemProperty()));

        btnNuova.setOnAction(e -> apriDialogAula(null)); // apre il dialogo e passa null
        btnModifica.setOnAction(e -> { // con modifica apre il dialogo e passa l'aula selezionata
            Aula selezionata = tableView.getSelectionModel().getSelectedItem();
            if (selezionata != null) { // controllo sull'aula
                apriDialogAula(selezionata);
            }
        });
        btnElimina.setOnAction(e -> gestisciEliminaAula()); // eliminazione aula

        // Raggruppa i pulsanti a sinistra e posiziona l'etichetta lblContatore a destra tramite BorderPane
        HBox pulsanti = new HBox(10, btnNuova, btnModifica, btnElimina);
        pulsanti.setAlignment(Pos.CENTER_LEFT);

        BorderPane barra = new BorderPane();
        barra.setLeft(pulsanti);
        barra.setRight(lblContatore);
        BorderPane.setAlignment(lblContatore, Pos.CENTER_RIGHT);
        return barra;
    }

    private void eseguiRicerca() {
        Integer capienzaMin = null;
        String capTesto = txtCapienzaMin.getText().trim();
        if (!capTesto.isEmpty()) {
            try {
                capienzaMin = Integer.parseInt(capTesto); //lo trasforma in intero
                if (capienzaMin <= 0) {
                    throw new NumberFormatException(); //se num. negativo o 0
                }
            } catch (NumberFormatException ex) {
                mainFrame.mostraErrore("La capienza minima deve essere un numero intero positivo (> 0)."); //popup di errore tramite il mainFrame
                return;
            }
        }
        try {
            //chiama controller.cercaAule(...) passando testo e capienza minima,
	    //aggiorna auleObservable con i risultati e aggiorna il contatore.
            List<Aula> risultati = controller.cercaAule(txtRicerca.getText(), capienzaMin);
            auleObservable.setAll(risultati);
            lblContatore.setText("Totale aule trovate: " + risultati.size());
        } catch (IllegalArgumentException ex) {
            mainFrame.mostraErrore(ex.getMessage());
        }
    }
    //gestisce la creazione e la modifica
 
    private void apriDialogAula(Aula esistente) {
	boolean modifica = (esistente != null);
        //crea una finestra modale (Dialog): è una finestra secondaria che blocca l'interazione
        //con la finestra principale finché l'utente non conferma (Salva) o chiude (Annulla).
        //la usiamo per impedire modifiche alla tabella sottostante mentre si inserisce o modifica un'aula.
        
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.initOwner(mainFrame.getStage());
        dialog.setTitle(modifica ? "Modifica Aula" : "Nuova Aula");

        ButtonType btnSalvaType = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvaType, ButtonType.CANCEL);
        
        //crea i 5 campi di input precompilandoli con i dati dell'aula (quando siamo in modifica)
        TextField tfCodice = new TextField(modifica ? esistente.getCodice() : "");
        tfCodice.setEditable(!modifica);   //impedisce di alterare la chiave primaria (il codice univoco).
        if (modifica) {
            tfCodice.setStyle("-fx-opacity: 0.75;");
        }
        TextField tfNome = new TextField(modifica ? esistente.getNome() : "");
        TextField tfEdificio = new TextField(modifica ? esistente.getEdificio() : "");
        TextField tfPiano = new TextField(modifica ? esistente.getPiano() : "");
        TextField tfCapienza = new TextField(modifica ? String.valueOf(esistente.getCapienza()) : "");
	//etichette e campi in modo ordinato tramite GridPane
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Codice univoco*:"), tfCodice);
        grid.addRow(1, new Label("Nome aula*:"), tfNome);
        grid.addRow(2, new Label("Edificio*:"), tfEdificio);
        grid.addRow(3, new Label("Piano:"), tfPiano);
        grid.addRow(4, new Label("Capienza (1-300)*:"), tfCapienza);
        Label lblObbligatori = new Label("* Campi obbligatori");
        lblObbligatori.getStyleClass().add("legend-label");
        grid.add(lblObbligatori, 0, 5, 2, 1);
        dialog.getDialogPane().setContent(grid);

        Button btnSalva = (Button) dialog.getDialogPane().lookupButton(btnSalvaType);
	//Usa un EventFilter sul pulsante Salva: prima che la finestra di dialogo si chiuda,
        //valida i dati e chiama controller.modificaAula(...) oppure controller.inserisciAula(...).
        //Se tutto va a buon fine, aggiorna lo stato ("Salvato") e ricarica le viste dell'applicazione.
        //Se c'è un errore di validazione o I/O (es. capienza non numerica o codice duplicato), mostra l'errore e chiama event.consume(),
        // che impedisce alla finestra di dialogo di chiudersi così l'utente può correggere i dati senza perderli.
        btnSalva.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                int capienza = Integer.parseInt(tfCapienza.getText().trim());
                if (modifica) {
                    controller.modificaAula(esistente.getCodice(), tfNome.getText(),
                            tfEdificio.getText(), tfPiano.getText(), capienza);
                } else {
                    controller.inserisciAula(tfCodice.getText(), tfNome.getText(),
                            tfEdificio.getText(), tfPiano.getText(), capienza);
                }
                mainFrame.aggiornaStatoArchivio("Salvato");
                mainFrame.aggiornaTutteLeViste();
            } catch (NumberFormatException ex) {
                mainFrame.mostraErrore("La capienza deve essere un numero intero valido (> 0).");
                event.consume();
            } catch (IllegalArgumentException | IOException ex) {
                mainFrame.mostraErrore(ex.getMessage());
                event.consume();
            }
        });
	// Mostra la finestra modale e mette in pausa l'esecuzione finché l'utente non la chiude
        dialog.showAndWait();
    }

    private void gestisciEliminaAula() {
        //recupera l'aula attualmente selezionata dall'utente nella tabella
        Aula selezionata = tableView.getSelectionModel().getSelectedItem();
        if (selezionata == null) { //se non c'è nulla selezionato, esce subito
            return;
        }

        // chiede al controller quante prenotazioni sono collegate a questa aula
        int numPrenotazioni = controller.contaPrenotazioniPerAula(selezionata.getCodice());
        String msg = "Confermi l'eliminazione dell'aula " + selezionata.getCodice() + " (" + selezionata.getNome() + ")?";

        //se ci sono prenotazioni collegate, avvisa l'utente che verranno eliminate insieme all'aula (eliminazione a cascata)
        if (numPrenotazioni > 0) {
            msg += "\nATTENZIONE: verranno eliminate in cascata anche " + numPrenotazioni + " prenotazioni associate.";
        }

        //mostra una finestra di conferma (Sì/No): procede solo se l'utente clicca su conferma
        if (mainFrame.mostraConferma(msg)) {
            try {
                // Elimina l'aula (e le eventuali prenotazioni associate) e restituisce il numero di prenotazioni rimosse
                int eliminate = controller.cancellaAula(selezionata.getCodice());
                mainFrame.aggiornaStatoArchivio("Salvato"); //aggiorna lo stato di salvataggio nella finestra principale
                mainFrame.aggiornaTutteLeViste(); //ricarica i dati in tutte le schede dell'applicazione

                // mostra un messaggio riepilogativo all'utente
                if (eliminate > 0) {
                    mainFrame.mostraInfo("Aula eliminata insieme a " + eliminate + " prenotazioni associate.");
                }
            } catch (IllegalArgumentException | IOException ex) {
                mainFrame.mostraErrore(ex.getMessage());
            }
        }
    }
    /** @brief Aggiorna i dati della tabella con l'elenco corrente delle aule. */
    public void aggiornaTabella() {
        List<Aula> tutte = controller.getTutteAule();
        auleObservable.setAll(tutte);
        lblContatore.setText("Totale aule trovate: " + tutte.size());
    }
}