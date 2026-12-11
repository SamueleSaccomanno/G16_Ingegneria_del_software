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
import java.util.UUID;

/**
 * @brief Coordinatore MVC dell'applicazione PiC.
 *
 * Riceve le richieste dalla vista JavaFX, delega la logica di dominio ad Archivio
 * e attiva il salvataggio automatico tramite ArchivioPersistence dopo ogni modifica.
 */
public class MainController {

    private Archivio archivio;
    private final ArchivioPersistence persistence;
    private Path percorsoFile;

    /**
     * @brief Inizializza il controller con archivio, gestore di persistenza e percorso file.
     * @param archivio Istanza iniziale di Archivio (non nulla).
     * @param persistence Implementazione di ArchivioPersistence (non nulla).
     * @param percorsoFile Percorso predefinito del file di archivio (non nullo).
     * @throws IllegalArgumentException se uno dei parametri è nullo.
     */
    public MainController(Archivio archivio, ArchivioPersistence persistence, Path percorsoFile) {
        if (archivio == null || persistence == null || percorsoFile == null) {
            throw new IllegalArgumentException("Archivio, persistence e percorsoFile sono obbligatori.");
        }
        this.archivio = archivio;
        this.persistence = persistence;
        this.percorsoFile = percorsoFile;
    }

    /** @return Il percorso attuale del file di archivio. */
    public Path getPercorsoFile() {
        return percorsoFile;
    }

    /**
     * @brief Carica l'archivio dal percorso specificato e aggiorna il percorso corrente.
     * @param percorso Percorso del file da caricare.
     * @throws IOException in caso di errore di lettura.
     * @throws ClassNotFoundException in caso di file corrotto o incompatibile.
     */
    public void caricaArchivio(Path percorso) throws IOException, ClassNotFoundException {
        Archivio caricato = persistence.carica(percorso);
        this.archivio = caricato;
        this.percorsoFile = percorso;
    }

    /**
     * @brief Salva l'archivio corrente nel percorso configurato.
     * @throws IOException in caso di errore di scrittura.
     */
    public void salvaArchivio() throws IOException {
        persistence.salva(archivio, percorsoFile);
    }

    /**
     * @brief Salva l'archivio corrente in un nuovo percorso e lo imposta come percorso attivo.
     * @param percorso Nuovo percorso di salvataggio.
     * @throws IOException in caso di errore di scrittura.
     */
    public void salvaArchivioConNome(Path percorso) throws IOException {
        persistence.salva(archivio, percorso);
        this.percorsoFile = percorso;
    }

    /* ========================== AULE ========================== */

    /**
     * @brief Inserisce una nuova aula e salva automaticamente l'archivio.
     */
    public void inserisciAula(String codice, String nome, String edificio, String piano, int capienza)
            throws IOException {
        Aula nuova = new Aula(codice, nome, edificio, piano, capienza);
        archivio.aggiungiAula(nuova);
        salvaArchivio();
    }

    /**
     * @brief Modifica un'aula esistente e salva automaticamente l'archivio.
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza)
            throws IOException {
        archivio.modificaAula(codice, nome, edificio, piano, capienza);
        salvaArchivio();
    }

    /**
     * @brief Elimina un'aula (e le relative prenotazioni in cascata) e salva automaticamente.
     * @return Numero di prenotazioni eliminate in cascata.
     */
    public int cancellaAula(String codice) throws IOException {
        int eliminate = archivio.rimuoviAula(codice);
        salvaArchivio();
        return eliminate;
    }

    /** @return Numero di prenotazioni associate all'aula indicata. */
    public int contaPrenotazioniPerAula(String codice) {
        return archivio.contaPrenotazioniPerAula(codice);
    }
    //Usiamo List perché i metodi restituiscono insiemi di elementi già filtrati o ordinati,ad esempio in ordine cronologico o alfabetico,
    //pronti per essere mostrati in ordine nelle tabelle e nei controlli dell'interfaccia JavaFX.
    //(implementata in Archivio.java)
    /** @return Lista completa delle aule registrate. */
    public List<Aula> getTutteAule() {
        return archivio.getTutteAule();
    }

    /** @return Lista delle aule filtrate per nome/codice e/o capienza minima. */
    public List<Aula> cercaAule(String query, Integer capienzaMin) {
        return archivio.cercaAule(query, capienzaMin);
    }

    /* ========================== DOCENTI ========================== */

    /**
     * @brief Inserisce un nuovo docente e salva automaticamente l'archivio.
     */
    public void inserisciDocente(String email, String nome, String cognome) throws IOException {
        Docente nuovo = new Docente(email, nome, cognome);
        archivio.aggiungiDocente(nuovo);
        salvaArchivio();
    }

    /**
     * @brief Modifica nome e cognome di un docente e salva automaticamente l'archivio.
     */
    public void modificaDocente(String email, String nome, String cognome) throws IOException {
        archivio.modificaDocente(email, nome, cognome);
        salvaArchivio();
    }

    /**
     * @brief Elimina un docente (e le relative prenotazioni in cascata) e salva automaticamente.
     * @return Numero di prenotazioni eliminate in cascata.
     */
    public int cancellaDocente(String email) throws IOException {
        int eliminate = archivio.rimuoviDocente(email);
        salvaArchivio();
        return eliminate;
    }

    /** @return Numero di prenotazioni associate al docente indicato. */
    public int contaPrenotazioniPerDocente(String email) {
        return archivio.contaPrenotazioniPerDocente(email);
    }

    /** @return Lista completa dei docenti ordinati alfabeticamente per cognome e nome. */
    public List<Docente> getTuttiDocenti() {
        return archivio.getTuttiDocenti();
    }

    /** @return Lista dei docenti filtrati per cognome o e-mail. */
    public List<Docente> cercaDocenti(String query) {
        return archivio.cercaDocenti(query);
    }

    /* ========================== DISPONIBILITÀ E PRENOTAZIONI ========================== */

    /** @return Lista delle aule libere nella data e fascia oraria richieste. */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine) {
        return archivio.cercaAuleDisponibili(data, inizio, fine);
    }

    /**
     * @brief Inserisce una prenotazione singola e salva automaticamente l'archivio.
     */
    public void inserisciPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo,
                                             String denom, LocalDate data,
                                             LocalTime inizio, LocalTime fine) throws IOException {
        Prenotazione p = new Prenotazione(
                UUID.randomUUID().toString(), aula, docente, tipo, denom, data, inizio, fine, null
        );
        archivio.aggiungiPrenotazioneSingola(p);
        salvaArchivio();
    }

    /**
     * @brief Inserisce atomicamente una prenotazione ricorrente settimanale e salva automaticamente.
     * @return Numero di occorrenze create e salvate.
     */
    public int inserisciPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo,
                                               String denom, LocalDate dataInizio, LocalDate dataFine,
                                               LocalTime inizio, LocalTime fine) throws IOException {
        List<Prenotazione> create = archivio.aggiungiPrenotazioneRicorrente(
                aula, docente, tipo, denom, dataInizio, dataFine, inizio, fine
        );
        salvaArchivio();
        return create.size();
    }

    /** @return Lista cronologica delle prenotazioni filtrate opzionalmente per aula e/o docente. */
    public List<Prenotazione> getPrenotazioniFiltrate(String codiceAula, String emailDocente) {
        return archivio.getPrenotazioniFiltrate(codiceAula, emailDocente);
    }

    /**
     * @brief Elimina una singola prenotazione e salva automaticamente se rimossa.
     * @return true se la prenotazione è stata rimossa.
     */
    public boolean cancellaPrenotazioneSingola(String id) throws IOException {
        boolean rimossa = archivio.rimuoviPrenotazioneSingola(id);
        if (rimossa) {
            salvaArchivio();
        }
        return rimossa;
    }

    /**
     * @brief Elimina tutte le occorrenze future di una serie ricorrente e salva automaticamente.
     * @return Numero di occorrenze eliminate.
     */
    public int cancellaSerieFutura(String serieId, LocalDate daData) throws IOException {
        int eliminate = archivio.rimuoviSerieFutura(serieId, daData);
        if (eliminate > 0) {
            salvaArchivio();
        }
        return eliminate;
    }
}
