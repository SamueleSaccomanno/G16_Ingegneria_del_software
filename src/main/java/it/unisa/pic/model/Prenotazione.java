package it.unisa.pic.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Rappresenta una singola occorrenza giornaliera di prenotazione di un'aula.
 * 
 * Se appartiene a una serie ricorrente settimanale, condivide con le altre occorrenze
 * lo stesso identificativo di serie (serieId); per prenotazioni singole serieId è null.
 */
public class Prenotazione implements Comparable<Prenotazione> {

    private final String id;
    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipo;
    private final String denominazione;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final String serieId;

    /**
     * @brief Costruisce una nuova occorrenza di prenotazione.
     * @param id Identificativo univoco dell'occorrenza.
     * @param aula Aula prenotata.
     * @param docente Docente responsabile.
     * @param tipo Tipologia dell'attività.
     * @param denominazione Denominazione dell'attività (non vuota).
     * @param data Data della prenotazione.
     * @param oraInizio Ora di inizio (strettamente precedente a oraFine).
     * @param oraFine Ora di fine.
     * @param serieId Identificativo della serie ricorrente, oppure null se singola.
     * @throws IllegalArgumentException Se i dati obbligatori mancano o oraFine <= oraInizio.
     */
    public Prenotazione(String id, Aula aula, Docente docente, TipoAttivita tipo,
                        String denominazione, LocalDate data, LocalTime oraInizio,
                        LocalTime oraFine, String serieId) {
        this.id = id;
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.serieId = serieId;
    }

    /** @brief Restituisce l'ID univoco dell'occorrenza. @return ID prenotazione. */
    public String getId() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce l'aula prenotata. @return Aula associata. */
    public Aula getAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce il docente responsabile. @return Docente associato. */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce il tipo di attività. @return TipoAttivita. */
    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce la denominazione dell'attività. @return Denominazione. */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce la data della prenotazione. @return Data. */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce l'ora di inizio. @return Ora di inizio. */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce l'ora di fine. @return Ora di fine. */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce l'ID di serie ricorrente (null se singola). @return ID serie o null. */
    public String getSerieId() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Indica se la prenotazione appartiene a una serie ricorrente. @return true se ricorrente. */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Verifica se la prenotazione si sovrappone temporalmente allo slot indicato.
     * @param data Data da verificare.
     * @param inizio Ora di inizio dello slot.
     * @param fine Ora di fine dello slot.
     * @return true se stessa data e intersezione oraria positiva (oraInizio < fine && inizio < oraFine).
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Ordina cronologicamente per data, ora di inizio e codice aula.
     * @param altra Prenotazione da confrontare.
     * @return Risultato del confronto cronologico.
     */
    @Override
    public int compareTo(Prenotazione altra) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}