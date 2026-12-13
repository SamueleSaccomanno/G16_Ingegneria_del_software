package it.unisa.pic.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * @brief Modella una singola occorrenza giornaliera di prenotazione di un'aula.
 *
 * Tutti gli attributi sono immutabili. Se la prenotazione appartiene a una serie
 * ricorrente settimanale, serieId contiene l'identificativo condiviso della serie;
 * altrimenti è null.
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter ORA_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final LocalTime ORA_APERTURA = LocalTime.of(8, 30);
    private static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 30);
    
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
     * @brief Costruisce una nuova prenotazione validando tutti i campi obbligatori e la fascia oraria.
     * @param id Identificativo univoco dell'occorrenza.
     * @param aula Aula prenotata (non nulla).
     * @param docente Docente responsabile (non nullo).
     * @param tipo Tipologia di attività (non nulla).
     * @param denominazione Denominazione dell'attività (non nulla e non vuota).
     * @param data Data della prenotazione (non nulla).
     * @param oraInizio Ora di inizio (non nulla).
     * @param oraFine Ora di fine (non nulla, strettamente successiva a oraInizio).
     * @param serieId Identificativo della serie ricorrente, oppure null se prenotazione singola.
     * @throws IllegalArgumentException se un parametro è non valido o oraInizio >= oraFine.
     */
    public Prenotazione(String id, Aula aula, Docente docente, TipoAttivita tipo,
                        String denominazione, LocalDate data, LocalTime oraInizio,
                        LocalTime oraFine, String serieId) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identificativo della prenotazione non può essere vuoto.");
        }
        if (aula == null) {
            throw new IllegalArgumentException("L'aula della prenotazione è obbligatoria.");
        }
        if (docente == null) {
            throw new IllegalArgumentException("Il docente responsabile è obbligatorio.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Il tipo di attività è obbligatorio.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new IllegalArgumentException("La denominazione dell'attività non può essere vuota.");
        }
        if (data == null || oraInizio == null || oraFine == null) {
            throw new IllegalArgumentException("Data, ora di inizio e ora di fine sono obbligatorie.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException("L'ora di fine deve essere strettamente successiva all'ora di inizio.");
        }
        if (oraInizio.isBefore(ORA_APERTURA) || oraFine.isAfter(ORA_CHIUSURA)) {
            throw new IllegalArgumentException(
                    "Orario non consentito: le prenotazioni sono ammesse solo tra le "
                    + ORA_APERTURA + " e le " + ORA_CHIUSURA + ".");
        }

        this.id = id.trim();
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazione.trim();
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.serieId = (serieId == null || serieId.trim().isEmpty()) ? null : serieId.trim();
    }
    
    // A differenza di Docente, Prenotazione ha campi final e solo getter perché è immutabile:
    // nel sistema le prenotazioni vengono visualizzate o eliminate, non modificate direttamente.

    /** @return Identificativo univoco della singola occorrenza. */
    public String getId() {
        return id;
    }

    /** @return L'aula associata alla prenotazione. */
    public Aula getAula() {
        return aula;
    }

    /** @return Il docente responsabile della prenotazione. */
    public Docente getDocente() {
        return docente;
    }

    /** @return La tipologia dell'attività. */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /** @return La denominazione dell'attività. */
    public String getDenominazione() {
        return denominazione;
    }

    /** @return La data della prenotazione. */
    public LocalDate getData() {
        return data;
    }

    /** @return L'ora di inizio della prenotazione. */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /** @return L'ora di fine della prenotazione. */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /** @return L'identificativo della serie ricorrente, oppure null se singola. */
    public String getSerieId() {
        return serieId;
    }

    /** @return true se la prenotazione appartiene a una serie ricorrente, false altrimenti. */
    public boolean isRicorrente() {
        return serieId != null;
    }

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente con una data e fascia oraria.
     * Due fasce [I1, F1] e [I2, F2] nella stessa data si sovrappongono se e solo se
     * I1 < F2 e I2 < F1.
     *
     * @param altraData Data da confrontare.
     * @param inizio Ora di inizio da confrontare.
     * @param fine Ora di fine da confrontare.
     * @return true se esiste sovrapposizione temporale, false altrimenti.
     */

    //I1=inizio1 F1=fine1
    //I2=inizio2 F2=fine2

    public boolean siSovrappone(LocalDate altraData, LocalTime inizio, LocalTime fine) {
        if (altraData == null || inizio == null || fine == null) {
            return false;
        }
        return this.data.equals(altraData)
                && this.oraInizio.isBefore(fine)
                && inizio.isBefore(this.oraFine);
    }

    /* Metodi accessori di formattazione per PropertyValueFactory nella TableView JavaFX */

    /** @return Data formattata in formato dd/MM/yyyy. */
    public String getDataFormattata() {
        return data.format(DATA_FMT);
    }

    /** @return Fascia oraria formattata in formato HH:mm-HH:mm. */
    public String getOrarioFormattato() {
        return oraInizio.format(ORA_FMT) + "-" + oraFine.format(ORA_FMT);
    }

    /** @return Codice dell'aula prenotata. */
    public String getCodiceAula() {
        return aula.getCodice();
    }

    /** @return Cognome e nome del docente responsabile. */
    public String getNomeDocente() {
        return docente.getCognome() + " " + docente.getNome();
    }

    /** @return "Sì" se ricorrente, "No" se singola. */
    public String getRicorrenteTesto() {
        return isRicorrente() ? "Sì" : "No";
    }

    @Override
    public int compareTo(Prenotazione altra) {
        if (altra == null) {
            throw new NullPointerException("Impossibile confrontare con una prenotazione nulla.");
        }
        int cmpData = this.data.compareTo(altra.data);
        if (cmpData != 0) {
            return cmpData;
        }
        int cmpOra = this.oraInizio.compareTo(altra.oraInizio);
        if (cmpOra != 0) {
            return cmpOra;
        }
        int cmpAula = this.aula.getCodice().compareToIgnoreCase(altra.aula.getCodice());
        if (cmpAula != 0) {
            return cmpAula;
        }
        return this.id.compareTo(altra.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prenotazione)) {
            return false;
        }
        Prenotazione altra = (Prenotazione) o;
        return id.equals(altra.id);
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public String toString() {
        return getDataFormattata() + " " + getOrarioFormattato() + " | "
                + aula.getCodice() + " | " + docente.getCognome() + " | " + denominazione;
    }
}
