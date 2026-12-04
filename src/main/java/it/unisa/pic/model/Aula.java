package it.unisa.pic.model;

/**
 * @brief Rappresenta un'aula universitaria del dipartimento.
 * 
 * Il codice identificativo è univoco e immutabile dopo la creazione.
 */
public class Aula {

    private final String codice;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;

    /**
     * @brief Costruisce una nuova aula verificando la validità dei dati.
     * @param codice Codice identificativo univoco (non vuoto).
     * @param nome Nome dell'aula (non vuoto).
     * @param edificio Edificio di appartenenza (non vuoto).
     * @param piano Piano o livello dell'aula.
     * @param capienza Capienza massima (intero strettamente positivo).
     * @throws IllegalArgumentException Se uno dei vincoli sui campi non è rispettato.
     */
    public Aula(String codice, String nome, String edificio, String piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /** @brief Restituisce il codice identificativo univoco dell'aula. @return Codice aula. */
    public String getCodice() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce il nome dell'aula. @return Nome aula. */
    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Aggiorna il nome dell'aula. @param nome Nuovo nome (non vuoto). */
    public void setNome(String nome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce l'edificio dell'aula. @return Edificio. */
    public String getEdificio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Aggiorna l'edificio dell'aula. @param edificio Nuovo edificio (non vuoto). */
    public void setEdificio(String edificio) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce il piano dell'aula. @return Piano. */
    public String getPiano() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Aggiorna il piano dell'aula. @param piano Nuovo piano. */
    public void setPiano(String piano) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce la capienza dell'aula. @return Numero di posti. */
    public int getCapienza() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Aggiorna la capienza dell'aula. @param capienza Nuova capienza (> 0). */
    public void setCapienza(int capienza) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

       /**
     * @brief Confronta due aule in base al codice identificativo univoco.
     * @param o Oggetto da confrontare.
     * @return true se gli oggetti rappresentano la stessa aula, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il codice hash dell'aula basato sul codice identificativo.
     * @return Valore hash dell'aula.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}