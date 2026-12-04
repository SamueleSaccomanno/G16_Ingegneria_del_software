package it.unisa.pic.controller;

import it.unisa.pic.model.Archivio;
import it.unisa.pic.model.Aula;
import it.unisa.pic.model.Docente;
import it.unisa.pic.model.Prenotazione;
import it.unisa.pic.model.TipoAttivita;
import it.unisa.pic.persistence.ArchivioPersistence;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @brief Controller principale dell'architettura MVC.
 * 
 * Coordina le operazioni tra la GUI (view), il modello (Archivio) e la persistenza su file,
 * assicurando il salvataggio automatico dopo ogni modifica (UC16).
 */
public class MainController {

    private Archivio archivio;
    private final ArchivioPersistence persistence;
    private Path percorsoFile;

    /**
     * @brief Inizializza il controller con modello, gestore persistenza e percorso predefinito.
     * @param archivio Modello dati iniziale.
     * @param persistence Strategia di persistenza.
     * @param percorsoDefault Percorso predefinito del file di archivio.
     */
    public MainController(Archivio archivio, ArchivioPersistence persistence, Path percorsoDefault) {
        this.archivio = archivio;
        this.persistence = persistence;
        this.percorsoFile = percorsoDefault;
    }

    /** @brief Carica l'archivio dal file specificato (UC17). @param percorso Percorso file. @throws IOException Errore I/O. */
    public void caricaArchivio(Path percorso) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Salva l'archivio corrente sul percorso attivo (UC16). @throws IOException Errore I/O. */
    public void salvaArchivio() throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Salva l'archivio in un nuovo percorso scelto dall'utente (IS3). @param percorso Nuovo percorso. @throws IOException Errore I/O. */
    public void salvaArchivioConNome(Path percorso) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

        /**
     * @brief Inserisce una nuova aula e salva l'archivio (UC1).
     * @param codice Codice identificativo univoco dell'aula.
     * @param nome Nome dell'aula.
     * @param edificio Edificio in cui si trova l'aula.
     * @param piano Piano dell'edificio.
     * @param capienza Numero massimo di posti disponibili.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public void inserisciAula(String codice, String nome, String edificio, String piano, int capienza) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Modifica un'aula esistente e salva l'archivio (UC2).
     * @param codice Codice identificativo univoco dell'aula da modificare.
     * @param nome Nuovo nome dell'aula.
     * @param edificio Nuovo edificio dell'aula.
     * @param piano Nuovo piano dell'edificio.
     * @param capienza Nuova capienza massima dell'aula.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Cancella un'aula e le prenotazioni associate, poi salva (UC3).
     * @param codice Codice identificativo univoco dell'aula da eliminare.
     * @return Numero di prenotazioni associate eliminate.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public int cancellaAula(String codice) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce le aule filtrate (UC4).
     * @param query Testo di ricerca per nome o codice dell'aula.
     * @param capienzaMin Capienza minima richiesta (null se non filtrata).
     * @return Lista delle aule che soddisfano i criteri di ricerca.
     */
    public List<Aula> cercaAule(String query, Integer capienzaMin) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Inserisce un nuovo docente e salva l'archivio (UC5).
     * @param email E-mail istituzionale univoca del docente.
     * @param nome Nome del docente.
     * @param cognome Cognome del docente.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public void inserisciDocente(String email, String nome, String cognome) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Modifica un docente esistente e salva l'archivio (UC6).
     * @param email E-mail istituzionale univoca del docente da modificare.
     * @param nome Nuovo nome del docente.
     * @param cognome Nuovo cognome del docente.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public void modificaDocente(String email, String nome, String cognome) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Cancella un docente e le prenotazioni associate, poi salva (UC7).
     * @param email E-mail istituzionale univoca del docente da eliminare.
     * @return Numero di prenotazioni associate eliminate.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public int cancellaDocente(String email) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce i docenti ordinati e filtrati (UC8).
     * @param query Testo di ricerca per cognome o e-mail identificativa.
     * @return Lista ordinata dei docenti corrispondenti al filtro.
     */
    public List<Docente> cercaDocenti(String query) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Cerca le aule disponibili nello slot indicato (UC9).
     * @param data Data per cui verificare la disponibilità.
     * @param inizio Ora di inizio della fascia oraria.
     * @param fine Ora di fine della fascia oraria.
     * @return Lista delle aule libere nell'intervallo richiesto.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Inserisce una prenotazione singola e salva l'archivio (UC10).
     * @param aula Aula da prenotare.
     * @param docente Docente responsabile dell'attività.
     * @param tipo Tipologia di attività (lezione, esame, seminario, ecc.).
     * @param denominazione Nome del corso o titolo dell'attività.
     * @param data Data della prenotazione.
     * @param inizio Ora di inizio della prenotazione.
     * @param fine Ora di fine della prenotazione.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public void inserisciPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo,
                                             String denominazione, LocalDate data,
                                             LocalTime inizio, LocalTime fine) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Inserisce una prenotazione ricorrente settimanale e salva (UC11).
     * @param aula Aula da prenotare.
     * @param docente Docente responsabile dell'attività.
     * @param tipo Tipologia di attività (lezione, esame, seminario, ecc.).
     * @param denominazione Nome del corso o titolo dell'attività.
     * @param dataInizio Data della prima occorrenza.
     * @param dataFine Data di termine della ricorrenza settimanale.
     * @param inizio Ora di inizio di ciascuna occorrenza.
     * @param fine Ora di fine di ciascuna occorrenza.
     * @return Numero di occorrenze create.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public int inserisciPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo,
                                               String denominazione, LocalDate dataInizio,
                                               LocalDate dataFine, LocalTime inizio, LocalTime fine) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce le prenotazioni ordinate e filtrate per aula/docente (UC13).
     * @param codiceAula Codice dell'aula su cui filtrare (null se non filtrato).
     * @param emailDocente E-mail del docente su cui filtrare (null se non filtrato).
     * @return Lista delle prenotazioni ordinate per data e ora.
     */
    public List<Prenotazione> getPrenotazioniFiltrate(String codiceAula, String emailDocente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Cancella una singola prenotazione e salva l'archivio (UC14).
     * @param id Identificativo univoco della prenotazione da rimuovere.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public void cancellaPrenotazioneSingola(String id) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Cancella tutte le occorrenze future di una serie ricorrente e salva (UC15).
     * @param serieId Identificativo univoco della serie ricorrente.
     * @param daData Data a partire dalla quale rimuovere le occorrenze.
     * @return Numero di occorrenze rimosse.
     * @throws IOException Errore I/O durante il salvataggio dell'archivio.
     */
    public int cancellaSerieFutura(String serieId, LocalDate daData) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}