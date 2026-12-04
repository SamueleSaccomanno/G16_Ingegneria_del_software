package it.unisa.pic.model;

/**
 * @brief Rappresenta un docente registrato nell'anagrafica del dipartimento.
 * 
 * L'e-mail istituzionale funge da chiave primaria univoca e immutabile.
 * L'ordinamento naturale è per cognome, nome ed e-mail (case-insensitive).
 */
public class Docente implements Comparable<Docente> {

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruisce un nuovo docente verificando la validità dei dati.
     * @param email Indirizzo e-mail istituzionale univoco e valido.
     * @param nome Nome del docente (non vuoto).
     * @param cognome Cognome del docente (non vuoto).
     * @throws IllegalArgumentException Se l'e-mail non è valida o nome/cognome sono vuoti.
     */
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /** @brief Restituisce l'e-mail istituzionale univoca. @return E-mail del docente. */
    public String getEmail() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce il nome del docente. @return Nome. */
    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Aggiorna il nome del docente. @param nome Nuovo nome (non vuoto). */
    public void setNome(String nome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Restituisce il cognome del docente. @return Cognome. */
    public String getCognome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** @brief Aggiorna il cognome del docente. @param cognome Nuovo cognome (non vuoto). */
    public void setCognome(String cognome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Confronta due docenti per cognome, nome ed e-mail (case-insensitive).
     * @param altro Docente da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordine alfabetico.
     */
    @Override
    public int compareTo(Docente altro) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

        /**
     * @brief Confronta due docenti in base all'e-mail istituzionale univoca (case-insensitive).
     * @param o Oggetto da confrontare.
     * @return true se gli oggetti rappresentano lo stesso docente, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il codice hash del docente basato sull'e-mail istituzionale.
     * @return Valore hash del docente.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}