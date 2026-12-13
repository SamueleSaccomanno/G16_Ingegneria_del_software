package it.unisa.pic.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * @brief Modella un'aula del dipartimento universitario.
 *
 * Identificata univocamente dal codice (immutabile, confronto case-insensitive).
 * Espone attributi modificabili (nome, edificio, piano e capienza) con validazione.
 */
public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;   
    private static final int CAPIENZA_MINIMA = 1;
    private static final int CAPIENZA_MASSIMA = 300;

    private final String codice;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;

    /**
     * @brief Costruisce una nuova aula validando tutti i parametri obbligatori.
     * @param codice Codice identificativo univoco (non nullo e non vuoto).
     * @param nome Nome dell'aula (non nullo e non vuoto).
     * @param edificio Edificio in cui si trova l'aula (non nullo e non vuoto).
     * @param piano Piano dell'aula (può essere stringa identificativa, non nullo).
     * @param capienza Capienza massima dell'aula (intero strettamente positivo).
     * @throws IllegalArgumentException se un campo obbligatorio non è valido.
     */
    public Aula(String codice, String nome, String edificio, String piano, int capienza) {
        this.codice = validaTestoObbligatorio(codice, "Codice aula"); //evitare di scrivere codice duplicato per rispettare NF6
        this.nome = validaTestoObbligatorio(nome, "Nome aula");
        this.edificio = validaTestoObbligatorio(edificio, "Edificio");
        setPiano(piano);  //il requisito FI1.4 impone il controllo di stringa non vuota solo su codice,nome ed edificio
        setCapienza(capienza);
    }

    private static String validaTestoObbligatorio(String valore, String nomeCampo) {
        if (valore == null || valore.trim().isEmpty()) { //trim è un metodo delle stringhe che elimina tutti gli spazi vuoti alla fine e all'inizio di un testo
            throw new IllegalArgumentException(nomeCampo + " non può essere vuoto.");
        }
        return valore.trim(); 
    }

    /** @return Il codice identificativo univoco dell'aula. */
    public String getCodice() {
        return codice;
    }

    /** @return Il nome dell'aula. */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @param nome Nuovo nome (non nullo e non vuoto).
     * @throws IllegalArgumentException se il nome è nullo o vuoto.
     */
    public void setNome(String nome) {
        this.nome = validaTestoObbligatorio(nome, "Nome aula");
    }

    /** @return L'edificio dell'aula. */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Aggiorna l'edificio dell'aula.
     * @param edificio Nuovo edificio (non nullo e non vuoto).
     * @throws IllegalArgumentException se l'edificio è nullo o vuoto.
     */
    public void setEdificio(String edificio) {
        this.edificio = validaTestoObbligatorio(edificio, "Edificio");
    }

    /** @return Il piano dell'aula. */
    public String getPiano() {
        return piano;
    }

    /**
     * @brief Aggiorna il piano dell'aula.
     * @param piano Nuovo piano.
     */
    public void setPiano(String piano) {
        if (piano == null || piano.trim().isEmpty()) {
            this.piano = "";
            return;
        }
        String pulito = piano.trim();
        try {
            Integer.parseInt(pulito);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Il piano deve essere un numero intero (es. 0, 1, -1).");
        }
        this.piano = pulito;
    }

    /** @return La capienza dell'aula. */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna la capienza dell'aula.
     * @param capienza Nuova capienza (deve essere > 0).
     * @throws IllegalArgumentException se la capienza è minore o uguale a 0.
     */
    public void setCapienza(int capienza) {
    if (capienza < CAPIENZA_MINIMA || capienza > CAPIENZA_MASSIMA) {
        throw new IllegalArgumentException(
                "La capienza dell'aula deve essere compresa tra "
                + CAPIENZA_MINIMA + " e " + CAPIENZA_MASSIMA + " posti.");
    }
    this.capienza = capienza;
}

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Aula)) {
            return false;
        }
        Aula altra = (Aula) o;
        return codice.toLowerCase().equals(altra.codice.toLowerCase());
    }

    @Override
    public int hashCode() {
       int hash = 7;
       hash = 31 * hash + (codice != null ? codice.toLowerCase().hashCode() : 0);
       return hash;
    }

    @Override
    public String toString() {
        return codice + " - " + nome + " (" + edificio + ")";
    }
}