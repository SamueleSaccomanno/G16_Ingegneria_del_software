package it.unisa.pic.model;

import java.io.Serializable;
import java.util.Objects;   
import java.util.regex.Pattern;

/**
 * @brief Modella un docente del dipartimento universitario.
 *
 * Identificato univocamente dall'indirizzo e-mail istituzionale (immutabile,
 * confronto case-insensitive). Implementa Comparable per l'ordinamento naturale
 * per cognome, nome ed e-mail.
 */
public class Docente implements Comparable<Docente>, Serializable {

    private static final long serialVersionUID = 1L;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");  //espressione regolare (regex) in Java per verificare che una stringa abbia la forma di un indirizzo e-mail standard (nome@dominio.estensione).

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruisce un nuovo docente validando e-mail, nome e cognome.
     * @param email Indirizzo e-mail istituzionale valido (chiave univoca).
     * @param nome Nome del docente (non nullo e non vuoto).
     * @param cognome Cognome del docente (non nullo e non vuoto).
     * @throws IllegalArgumentException se l'e-mail non è valida o nome/cognome sono vuoti.
     */
    public Docente(String email, String nome, String cognome) {     //il controllo della validità viene fatto alla creazione dell'oggetto 
        this.email = validaEmail(email);
        this.nome = validaTestoObbligatorio(nome, "Nome docente");
        this.cognome = validaTestoObbligatorio(cognome, "Cognome docente");
    }

    private static String validaEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'indirizzo e-mail istituzionale non può essere vuoto.");
        }
        String pulita = email.trim();
        if (!EMAIL_PATTERN.matcher(pulita).matches()) {
            throw new IllegalArgumentException("Formato e-mail non valido: " + pulita);
        }
        return pulita;
    }

    private static String validaTestoObbligatorio(String valore, String nomeCampo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " non può essere vuoto.");
        }
        return valore.trim();
    }

    /** @return L'indirizzo e-mail istituzionale univoco del docente. */
    public String getEmail() {
        return email;
    }

    /** @return Il nome del docente. */
    public String getNome() {       //il get ci permette di visualizzare i nome nelle liste in quanto sono di tipo private 
        return nome;
    }

    /**
     * @brief Aggiorna il nome del docente.
     * @param nome Nuovo nome (non nullo e non vuoto).
     * @throws IllegalArgumentException se il nome è nullo o vuoto.
     */
    public void setNome(String nome) {      //il set permette l'aggiunta o la modifica facendo nuovamente un controllo sulla validità della stringa
        this.nome = validaTestoObbligatorio(nome, "Nome docente");
    }

    /** @return Il cognome del docente. */
    public String getCognome() {        //il get ci permette di visualizzare i nome nelle liste in quanto sono di tipo private 
        return cognome;
    }

    /**
     * @brief Aggiorna il cognome del docente.
     * @param cognome Nuovo cognome (non nullo e non vuoto).
     * @throws IllegalArgumentException se il cognome è nullo o vuoto.
     */
    public void setCognome(String cognome) {         //il set permette l'aggiunta o la modifica facendo nuovamente un controllo sulla validità della stringa
        this.cognome = validaTestoObbligatorio(cognome, "Cognome docente");
    }

        
    
       //compariamo i cognomi: in caso di uguaglianza passiamo ai nomi,se è uguale anche il nome,i docenti saranno comparati a seconda della mail.
    @Override
    public int compareTo(Docente other) {   //confronta l'oggetto this corrente, con un oggetto dello stesso tipo
        if (other == null) {                //se l'oggetto è vuoto non si possono fare comparazioni
            throw new NullPointerException("Impossibile confrontare con un docente nullo.");
        }
        int cmpCognome = this.cognome.compareToIgnoreCase(other.cognome);   
        if (cmpCognome != 0) {               
            return cmpCognome;
        }
        int cmpNome = this.nome.compareToIgnoreCase(other.nome);
        if (cmpNome != 0) {
            return cmpNome;
        }
        return this.email.compareToIgnoreCase(other.email);             
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {    //controlliamo se il this attuale è uguale all'oggetto
            return true;
        }
        if (!(o instanceof Docente)) {  //dopo il primo controllo verifichiamo se i due oggetti sono dello stesso tipo(in questo caso 2 docenti)
            return false;
        }
        Docente other = (Docente) o;
        return email.toLowerCase().equals(other.email.toLowerCase());
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + (email != null ? email.toLowerCase().hashCode() : 0); //decisa la condizione (email non nulla), se la condizione è vera sommiam l'hash code della mail e lo sommiamo, se email è null somma 0
        return hash;
    }

    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
}
