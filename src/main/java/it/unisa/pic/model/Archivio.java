package it.unisa.pic.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * @brief Contenitore centrale e coerente di aule, docenti e prenotazioni.
 * 
 * Implementa tutta la logica di dominio: gestione anagrafiche, ricerca disponibilità,
 * controllo vincolante di non sovrapposizione (aula e docente) e gestione ricorrenze.
 */
public class Archivio {

    private Map<String, Aula> aule;
    private Map<String, Docente> docenti;
    private List<Prenotazione> prenotazioni;

    /** @brief Inizializza un archivio vuoto. */
    public Archivio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    // --- Gestione Aule (BF1) ---

    /**
     * @brief Inserisce una nuova aula verificando l'univocità del codice (case-insensitive).
     * @param aula Aula da aggiungere.
     * @throws IllegalArgumentException Se il codice è già presente.
     */
    public void aggiungiAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Modifica i dati di un'aula esistente mantenendo invariato il codice.
     * @param codice Codice identificativo dell'aula.
     * @param nome Nuovo nome.
     * @param edificio Nuovo edificio.
     * @param piano Nuovo piano.
     * @param capienza Nuova capienza (> 0).
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Rimuove un'aula e tutte le prenotazioni ad essa associate.
     * @param codice Codice identificativo dell'aula da eliminare.
     * @return Numero di prenotazioni eliminate in cascata.
     */
    public int rimuoviAula(String codice) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce l'elenco completo delle aule registrate. @return Lista di aule. */
    public List<Aula> getTutteAule() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Ricerca le aule per testo (nome o codice) e/o capienza minima.
     * @param query Testo da cercare in nome o codice (può essere null/vuoto).
     * @param capienzaMin Capienza minima richiesta (può essere null).
     * @return Lista delle aule corrispondenti.
     */
    public List<Aula> cercaAule(String query, Integer capienzaMin) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Conta le prenotazioni associate a una specifica aula. @param codice Codice aula. @return Conteggio. */
    public int contaPrenotazioniPerAula(String codice) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    // --- Gestione Docenti (BF2) ---

    /**
     * @brief Inserisce un nuovo docente verificando l'univocità dell'e-mail (case-insensitive).
     * @param docente Docente da aggiungere.
     * @throws IllegalArgumentException Se l'e-mail è già registrata.
     */
    public void aggiungiDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Modifica nome e cognome di un docente esistente mantenendo invariata l'e-mail.
     * @param email E-mail istituzionale del docente.
     * @param nome Nuovo nome.
     * @param cognome Nuovo cognome.
     */
    public void modificaDocente(String email, String nome, String cognome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Rimuove un docente e tutte le prenotazioni di cui è responsabile.
     * @param email E-mail del docente da eliminare.
     * @return Numero di prenotazioni eliminate in cascata.
     */
    public int rimuoviDocente(String email) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce tutti i docenti ordinati per cognome e nome. @return Lista ordinata di docenti. */
    public List<Docente> getTuttiDocenti() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Cerca docenti per cognome o e-mail (case-insensitive), mantenendo l'ordinamento.
     * @param query Criterio di ricerca.
     * @return Lista filtrata e ordinata di docenti.
     */
    public List<Docente> cercaDocenti(String query) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Conta le prenotazioni associate a un docente. @param email E-mail docente. @return Conteggio. */
    public int contaPrenotazioniPerDocente(String email) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    // --- Disponibilità e Prenotazioni (BF3, BF4) ---

    /**
     * @brief Restituisce le aule libere nella data e fascia oraria specificate.
     * @param data Data richiesta.
     * @param inizio Ora di inizio.
     * @param fine Ora di fine (strettamente maggiore di inizio).
     * @return Lista delle aule disponibili.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Verifica l'assenza di sovrapposizioni per aula e docente in una data e fascia oraria.
     * @param aula Aula richiesta.
     * @param docente Docente responsabile.
     * @param data Data richiesta.
     * @param inizio Ora di inizio.
     * @param fine Ora di fine.
     * @throws IllegalStateException Se l'aula è occupata o il docente è già impegnato.
     */
    public void verificaSovrapposizioni(Aula aula, Docente docente, LocalDate data,
                                        LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Inserisce una prenotazione singola previa verifica di sovrapposizioni.
     * @param prenotazione Prenotazione singola da registrare.
     */
    public void aggiungiPrenotazioneSingola(Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Inserisce atomicamente una serie ricorrente settimanale fino a dataFine inclusa.
     * @param aula Aula da prenotare.
     * @param docente Docente responsabile.
     * @param tipo Tipologia attività.
     * @param denominazione Denominazione attività.
     * @param dataInizio Prima data della serie.
     * @param dataFine Data di termine della ricorrenza (>= dataInizio).
     * @param inizio Ora di inizio.
     * @param fine Ora di fine.
     * @return Lista delle occorrenze generate e registrate.
     * @throws IllegalStateException Se anche una sola occorrenza genera un conflitto.
     */
    public List<Prenotazione> aggiungiPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo,
                                                             String denominazione, LocalDate dataInizio,
                                                             LocalDate dataFine, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce le prenotazioni ordinate cronologicamente, filtrabili per aula e/o docente.
     * @param codiceAula Codice aula per filtrare (null per ignorare).
     * @param emailDocente E-mail docente per filtrare (null per ignorare).
     * @return Lista cronologica delle prenotazioni filtrate.
     */
    public List<Prenotazione> getPrenotazioniFiltrate(String codiceAula, String emailDocente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Elimina una singola prenotazione (o una singola occorrenza di serie).
     * @param id Identificativo della prenotazione.
     * @return true se rimossa con successo.
     */
    public boolean rimuoviPrenotazioneSingola(String id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Elimina tutte le occorrenze di una serie ricorrente a partire da daData inclusa.
     * @param serieId Identificativo della serie ricorrente.
     * @param daData Data di inizio cancellazione.
     * @return Numero di occorrenze rimosse.
     */
    public int rimuoviSerieFutura(String serieId, LocalDate daData) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}