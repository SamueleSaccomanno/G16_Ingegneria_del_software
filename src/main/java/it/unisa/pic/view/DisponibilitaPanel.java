package it.unisa.pic.view;

import it.unisa.pic.controller.MainController;
import it.unisa.pic.model.Aula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * @brief Scheda JavaFX per la ricerca delle aule disponibili in una data e fascia oraria.
 */

// Il pannello stesso è un contenitore verticale (VBox) che impila i suoi elementi dall'alto verso il basso.
public class DisponibilitaPanel extends VBox {

    private final MainController controller;
    private final MainFrame mainFrame;

    private final DatePicker dpData; // Calendario a tendina di JavaFX per scegliere la data
    private final TextField txtInizio;
    private final TextField txtFine;
    private final TableView<Aula> tableView;
    private final ObservableList<Aula> disponibiliObservable;
    private final Label lblContatore;

    /**
     * @brief Costruisce il pannello di ricerca disponibilità.
     * @param controller Controller MVC.
     * @param mainFrame Riferimento alla finestra principale.
     */
    public DisponibilitaPanel(MainController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        this.dpData = new DatePicker(LocalDate.now()); // All'apertura propone già la data odierna
        this.txtInizio = new TextField("09:00"); // Orario di inizio predefinito
        this.txtFine = new TextField("11:00"); // Orario di fine predefinito
        this.tableView = new TableView<>();
        this.disponibiliObservable = FXCollections.observableArrayList();
        this.lblContatore = new Label();

        setSpacing(12); // Aggiunta spazio verticale tra i blocchi
        setPadding(new Insets(14)); // Aggiunge un margine interno di 14 pixel sui quattro lati

        // Inserimento dei tre blocchi nel pannello verticale
        getChildren().addAll(creaBarraRicerca(), creaTabella(), creaBarraAzioni());

        // Espande la tabella per occupare tutto lo spazio verticale disponibile quando si ridimensiona la finestra
        VBox.setVgrow(tableView, Priority.ALWAYS);
    }

    private HBox creaBarraRicerca() {
        txtInizio.setPrefWidth(90); // Larghezza preferita della casella ora inizio
        txtFine.setPrefWidth(90); // Larghezza preferita della casella ora fine

        Button btnVerifica = new Button("Verifica Disponibilità");
        btnVerifica.setOnAction(e -> eseguiRicercaDisponibilita()); // Avvia la ricerca al clic del pulsante

        // Contenitore orizzontale per raggruppare etichette, selettore data, campi orario e pulsante
        HBox barra = new HBox(10,
                new Label("Data:"), dpData,
                new Label("Ora Inizio:"), txtInizio,
                new Label("Ora Fine:"), txtFine,
                btnVerifica);
        barra.setAlignment(Pos.CENTER_LEFT); // Centra verticalmente gli elementi
        return barra;
    }

    // disponibiliObservable è il contenitore dei dati (la lista delle aule libere).
    // tableView è la "cornice grafica" che disegna quei dati sullo schermo sotto forma di righe e colonne.
    // Crea 5 colonne: codice, nome aula, edificio, piano e capienza
    private TableView<Aula> creaTabella() {
        // Istruisce la colonna a cercare automaticamente il metodo getCodice() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colCodice = new TableColumn<>("Codice");
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colCodice.setPrefWidth(120);

        // Istruisce la colonna a cercare automaticamente il metodo getNome() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colNome = new TableColumn<>("Nome Aula");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(260);

        // Istruisce la colonna a cercare automaticamente il metodo getEdificio() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colEdificio = new TableColumn<>("Edificio");
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colEdificio.setPrefWidth(180);

        // Istruisce la colonna a cercare automaticamente il metodo getPiano() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, String> colPiano = new TableColumn<>("Piano");
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colPiano.setPrefWidth(140);

        // Istruisce la colonna a cercare automaticamente il metodo getCapienza() sull'oggetto Aula per popolarne la cella
        TableColumn<Aula, Integer> colCapienza = new TableColumn<>("Capienza");
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        colCapienza.setPrefWidth(110);

        // Aggiunge tutte le colonne alla tableView una per una
        tableView.getColumns().add(colCodice);
        tableView.getColumns().add(colNome);
        tableView.getColumns().add(colEdificio);
        tableView.getColumns().add(colPiano);
        tableView.getColumns().add(colCapienza);

        tableView.setItems(disponibiliObservable); // Collega la lista disponibiliObservable come sorgente dati della tabella
        tableView.setPlaceholder(new Label("Nessuna aula disponibile nello slot richiesto")); // Se la lista è vuota, appare questo messaggio
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // CONSTRAINED_RESIZE_POLICY forza le colonne a dividere equamente lo spazio orizzontale della tabella
        // senza lasciare colonne vuote a destra.
        return tableView;
    }

    private BorderPane creaBarraAzioni() {
        Button btnPrenota = new Button("Prenota Aula Selezionata ->");

        // JavaFX Property Binding: collega la proprietà "disabilitato" del pulsante alla selezione della tabella.
        // Se nessuna riga è selezionata (isNull), il pulsante è disattivato; appena clicchi su una riga, si attiva.
        btnPrenota.disableProperty().bind(Bindings.isNull(tableView.getSelectionModel().selectedItemProperty()));

        btnPrenota.setOnAction(e -> {
            Aula sel = tableView.getSelectionModel().getSelectedItem(); // Recupera l'aula selezionata
            if (sel != null) { // Controllo di sicurezza sull'aula selezionata
                try {
                    // Converte i testi inseriti dall'utente in oggetti LocalTime (formato HH:mm)
                    LocalTime ini = LocalTime.parse(txtInizio.getText().trim());
                    LocalTime fin = LocalTime.parse(txtFine.getText().trim());
                    // Apre la schermata di prenotazione con aula, data e orari già precompilati
                    mainFrame.apriPrenotazionePrecompilata(sel, dpData.getValue(), ini, fin);
                } catch (DateTimeParseException ex) {
                    // Se il formato dell'orario non è valido (es. "9.00" invece di "09:00"), mostra un errore
                    mainFrame.mostraErrore("Formato orario non valido (usare HH:mm).");
                }
            }
        });

        // Posiziona il pulsante a sinistra e l'etichetta lblContatore a destra tramite BorderPane
        BorderPane barra = new BorderPane();
        barra.setLeft(btnPrenota);
        barra.setRight(lblContatore);
        BorderPane.setAlignment(lblContatore, Pos.CENTER_RIGHT);
        return barra;
    }

    private void eseguiRicercaDisponibilita() {
        try {
            LocalDate data = dpData.getValue(); // Legge la data selezionata dal DatePicker
            LocalTime inizio = LocalTime.parse(txtInizio.getText().trim()); // Converte l'ora di inizio in LocalTime
            LocalTime fine = LocalTime.parse(txtFine.getText().trim()); // Converte l'ora di fine in LocalTime

            // Chiede al controller le aule libere in quella data e fascia oraria
            List<Aula> libere = controller.cercaAuleDisponibili(data, inizio, fine);
            disponibiliObservable.setAll(libere); // Aggiorna la tabella con le aule libere trovate
            int totali = controller.getTutteAule().size();
            lblContatore.setText(libere.size() + " aule disponibili su " + totali + " totali"); // Aggiorna il contatore in basso a destra
        } catch (DateTimeParseException ex) {
            // Scatta se l'utente scrive un orario in un formato non riconosciuto da LocalTime.parse
            mainFrame.mostraErrore("Formato orario non valido. Usa il formato HH:mm (es. 09:00).");
        } catch (IllegalArgumentException ex) {
            // Scatta per errori logici controllati dal controller (es. ora di fine precedente all'ora di inizio)
            mainFrame.mostraErrore(ex.getMessage());
        }
    }

    /** @brief Aggiorna i risultati di disponibilità per lo slot correntemente selezionato. */
    public void aggiornaTabella() {
        try {
            LocalDate data = dpData.getValue();
            LocalTime inizio = LocalTime.parse(txtInizio.getText().trim());
            LocalTime fine = LocalTime.parse(txtFine.getText().trim());
            // Esegue la ricerca solo se la data è valida e l'ora di inizio precede quella di fine
            if (data != null && inizio.isBefore(fine)) {
                List<Aula> libere = controller.cercaAuleDisponibili(data, inizio, fine);
                disponibiliObservable.setAll(libere);
                int totali = controller.getTutteAule().size();
                lblContatore.setText(libere.size() + " aule disponibili su " + totali + " totali");
            }
        } catch (DateTimeParseException | IllegalArgumentException ignored) {
            // se i campi non sono validi, svuota la tabella senza mostrare popup di errore improvvisi all'utente
            disponibiliObservable.clear();
        }
    }
}