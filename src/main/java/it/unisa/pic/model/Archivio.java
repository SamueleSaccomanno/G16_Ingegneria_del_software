package it.unisa.pic.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter; 
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @brief Contenitore centrale e coerente dello stato del dominio applicativo PiC.
 *
 * Coordina le collezioni di aule, docenti e prenotazioni e applica tutte le regole
 * di business: univocità case-insensitive, rimozione in cascata, prevenzione delle
 * sovrapposizioni temporali su aula e docente e inserimento atomico di serie ricorrenti.
 */
public class Archivio implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int PASSO_RICORRENZA_GIORNI = 7;
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Map<String, Aula> aule; //key = codice 
    private final Map<String, Docente> docenti; //key = email
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Inizializza un archivio vuoto.
     */
    public Archivio() {
        this.aule = new HashMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new ArrayList<>();
    }

    private static String normalizzaChiave(String chiave) {
        return chiave == null ? "" : chiave.trim().toLowerCase(); //senza spazi e in minuscolo
    }  //garantisce di ritornare sempre un oggetto String valido

    /* ========================== GESTIONE AULE ========================== */

    /**
     * @brief Aggiunge una nuova aula verificando l'univocità del codice (case-insensitive).
     * @param aula Aula da inserire (non nulla).
     * @throws IllegalArgumentException se l'aula è nulla o il codice esiste già.
     */
    public void aggiungiAula(Aula aula) {
        if (aula == null) {
            throw new IllegalArgumentException("L'aula da inserire non può essere nulla.");
        }
        String chiave = normalizzaChiave(aula.getCodice());
        if (aule.containsKey(chiave)) {
            throw new IllegalArgumentException("Esiste già un'aula con codice '" + aula.getCodice() + "'.");
        }
        aule.put(chiave, aula);
    }

    /**
     * @brief Modifica i dati di un'aula esistente mantenendo invariato il codice identificativo.
     * @param codice Codice univoco dell'aula da modificare.
     * @param nome Nuovo nome.
     * @param edificio Nuovo edificio.
     * @param piano Nuovo piano.
     * @param capienza Nuova capienza (> 0).
     * @throws IllegalArgumentException se l'aula non esiste o i nuovi dati non sono validi.
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza) {
        Aula aula = aule.get(normalizzaChiave(codice));  
        if (aula == null) {
            throw new IllegalArgumentException("Aula non trovata con codice '" + codice + "'.");
        }
        // validazione preliminare prima di mutare l'oggetto, evitiamo che la nuova aula venga salvata a metà
        Aula validazione = new Aula(aula.getCodice(), nome, edificio, piano, capienza);
        aula.setNome(validazione.getNome());
        aula.setEdificio(validazione.getEdificio());
        aula.setPiano(validazione.getPiano());
        aula.setCapienza(validazione.getCapienza());
    }

    /**
     * @brief Conta quante prenotazioni sono attualmente associate a una specifica aula.
     * @param codice Codice dell'aula.
     * @return Numero di prenotazioni associate all'aula.
     */
    public int contaPrenotazioniPerAula(String codice) {
        String chiave = normalizzaChiave(codice);
        int count = 0;
        for (Prenotazione p : prenotazioni) {
            if (normalizzaChiave(p.getAula().getCodice()).equals(chiave)) {
                count++;
            }
        }
        return count;
    }

    /**
     * @brief Rimuove un'aula e, in cascata, tutte le prenotazioni associate ad essa.
     * @param codice Codice identificativo dell'aula da eliminare.
     * @return Numero di prenotazioni rimosse in cascata.
     * @throws IllegalArgumentException se l'aula non esiste nell'archivio.
     */
    public int rimuoviAula(String codice) {
        String chiave = normalizzaChiave(codice);
        if (!aule.containsKey(chiave)) {
            throw new IllegalArgumentException("Aula non trovata con codice '" + codice + "'.");
        }
        int eliminate = 0;
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while(it.hasNext()){
            Prenotazione p = it.next();
            if(normalizzaChiave(p.getAula().getCodice()).equals(chiave)){
                it.remove();
                eliminate++;
            }
        }
        aule.remove(chiave);
        return eliminate;
    }

    /**
     * @brief Restituisce tutte le aule registrate, ordinate per codice.
     * La HashMap non mantiene alcun ordine (elementi salvati in base al loro hashCode()), 
     * per poterli mettere in ordine alfabetici con sort(..) serve una lista.
     * @return Lista di tutte le aule.
     */
    public List<Aula> getTutteAule() {
        List<Aula> risultato = new ArrayList<>(aule.values()); //inserisce gli oggetti della mappa nella lista 
        //confronta alfabeticamente due codici ignorando maiuscole e minuscole
        //sort = metodo dell'interfaccia list che richiede un Comparator
        risultato.sort((a1, a2) -> a1.getCodice().compareToIgnoreCase(a2.getCodice()));
        return risultato;
    }

    /**
     * @brief Cerca aule filtrando per testo (nome o codice, case-insensitive) e/o capienza minima.
     * @param query Testo da cercare nel nome o nel codice (può essere null o vuoto).
     * @param capienzaMin Capienza minima richiesta (può essere null).
     * @return Lista delle aule corrispondenti ai criteri.
     * @throws IllegalArgumentException se capienzaMin è specificata ma <= 0.
     */
    public List<Aula> cercaAule(String query, Integer capienzaMin) {
        if (capienzaMin != null && (capienzaMin <= 0 || capienzaMin > 300)){
            throw new IllegalArgumentException("La capienza minima deve essere compresa tra 1 e 300 posti");
        }
        String q = (query == null) ? "" : query.trim().toLowerCase();
        List<Aula> risultato = new ArrayList<>();
        for (Aula a : getTutteAule()) {  //esamina le aule ordinate per codice
            boolean matchTesto = q.isEmpty()  //controlla se la query è vuota oppure se è contenuta nel codice o nel nome dell'aula
                    || a.getCodice().toLowerCase().contains(q)
                    || a.getNome().toLowerCase().contains(q);
            boolean matchCapienza = (capienzaMin == null) || (a.getCapienza() >= capienzaMin);
            if (matchTesto && matchCapienza) {
                risultato.add(a);
            }
        }
        return risultato;
    }

    /* ========================== GESTIONE DOCENTI ========================== */

    /**
     * @brief Aggiunge un nuovo docente verificando l'univocità dell'e-mail (case-insensitive).
     * @param docente Docente da inserire (non nullo).
     * @throws IllegalArgumentException se il docente è nullo o l'e-mail esiste già.
     */
    public void aggiungiDocente(Docente docente) {
        if (docente == null) {
            throw new IllegalArgumentException("Il docente da inserire non può essere nullo.");
        }
        String chiave = normalizzaChiave(docente.getEmail());
        if (docenti.containsKey(chiave)) {
            throw new IllegalArgumentException("Esiste già un docente con e-mail '" + docente.getEmail() + "'.");
        }
        docenti.put(chiave, docente);
    }

    /**
     * @brief Modifica nome e cognome di un docente esistente mantenendo invariata l'e-mail.
     * @param email Indirizzo e-mail univoco del docente.
     * @param nome Nuovo nome.
     * @param cognome Nuovo cognome.
     * @throws IllegalArgumentException se il docente non esiste o i nuovi dati non sono validi.
     */
    public void modificaDocente(String email, String nome, String cognome) {
        Docente docente = docenti.get(normalizzaChiave(email));
        if (docente == null) {
            throw new IllegalArgumentException("Docente non trovato con e-mail '" + email + "'.");
        }  // validazione preliminare prima di mutare l'oggetto, evitiamo che il nuovo docente venga salvata a metà
        Docente validazione = new Docente(docente.getEmail(), nome, cognome);
        docente.setNome(validazione.getNome());
        docente.setCognome(validazione.getCognome());
    }

    /**
     * @brief Conta quante prenotazioni sono attualmente associate a uno specifico docente.
     * @param email E-mail del docente.
     * @return Numero di prenotazioni associate al docente.
     */
    public int contaPrenotazioniPerDocente(String email) {
        String chiave = normalizzaChiave(email);
        int count = 0;
        for (Prenotazione p : prenotazioni) {
            if (normalizzaChiave(p.getDocente().getEmail()).equals(chiave)) {
                count++;
            }
        }
        return count;
    }

    /**
     * @brief Rimuove un docente e, in cascata, tutte le prenotazioni di cui è responsabile.
     * @param email E-mail istituzionale del docente da eliminare.
     * @return Numero di prenotazioni rimosse in cascata.
     * @throws IllegalArgumentException se il docente non esiste nell'archivio.
     */
    public int rimuoviDocente(String email) {
        String chiave = normalizzaChiave(email);
        if (!docenti.containsKey(chiave)) {
            throw new IllegalArgumentException("Docente non trovato con e-mail '" + email + "'.");
        }
        int eliminate = 0;
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while(it.hasNext()){
            Prenotazione p = it.next();
            if(normalizzaChiave(p.getDocente().getEmail()).equals(chiave)){
                it.remove();
                eliminate++;
            }
        }
        docenti.remove(chiave);
        return eliminate;
    }

    /**
     * @brief Restituisce tutti i docenti registrati, ordinati per cognome, nome ed e-mail.
     * @return Lista ordinata di tutti i docenti.
     */
    public List<Docente> getTuttiDocenti() {
        List<Docente> risultato = new ArrayList<>(docenti.values());
        Collections.sort(risultato); //Docente ha già un criterio di ordinamento interno 
        return risultato;
    }

    /**
     * @brief Cerca docenti per cognome o e-mail istituzionale (case-insensitive), mantenendo l'ordinamento.
     * @param query Testo di ricerca (può essere null o vuoto per ottenere tutti i docenti).
     * @return Lista ordinata dei docenti corrispondenti.
     */
    public List<Docente> cercaDocenti(String query) {
        String q = (query == null) ? "" : query.trim().toLowerCase();
        if (q.isEmpty()) {
            return getTuttiDocenti();
        }
        List<Docente> risultato = new ArrayList<>();
        for (Docente d : getTuttiDocenti()) {
            if (d.getCognome().toLowerCase().contains(q)
                    || d.getEmail().toLowerCase().contains(q)) {
                risultato.add(d);
            }
        }
        return risultato;
    }

    /* ========================== DISPONIBILITÀ E PRENOTAZIONI ========================== */

    /**
     * @brief Restituisce le aule libere in una specifica data e fascia oraria.
     * @param data Data desiderata (non nulla).
     * @param inizio Ora di inizio (non nulla).
     * @param fine Ora di fine (strettamente successiva a inizio).
     * @return Lista delle aule prive di prenotazioni sovrapposte nella fascia richiesta.
     * @throws IllegalArgumentException se data o orari non sono validi.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine) {
        validaFasciaOraria(data, inizio, fine);
        List<Aula> disponibili = new ArrayList<>();
        for (Aula aula : getTutteAule()) {
            boolean occupata = false;
            for (Prenotazione p : prenotazioni) {
                if (p.getAula().equals(aula) && p.siSovrappone(data, inizio, fine)) {
                    occupata = true;
                    break;
                }
            }
            if (!occupata) {
                disponibili.add(aula);
            }
        }
        return disponibili;
    }

    /**
     * @brief Verifica l'assenza di sovrapposizioni temporali per aula e docente.
     * @param aula Aula da prenotare.
     * @param docente Docente responsabile.
     * @param data Data della prenotazione.
     * @param inizio Ora di inizio.
     * @param fine Ora di fine.
     * @throws IllegalArgumentException se i parametri o la fascia oraria non sono validi.
     * @throws IllegalStateException se l'aula è già occupata o il docente è già impegnato.
     */
    public void verificaSovrapposizioni(Aula aula, Docente docente, LocalDate data,
                                        LocalTime inizio, LocalTime fine) {
        if (aula == null || docente == null) {
            throw new IllegalArgumentException("Aula e docente sono obbligatori per verificare sovrapposizioni.");
        }
        validaFasciaOraria(data, inizio, fine);

        for (Prenotazione esistente : prenotazioni) {
            if (esistente.siSovrappone(data, inizio, fine)) {
                if (esistente.getAula().equals(aula)) {
                    throw new IllegalStateException("Conflitto aula il " + data.format(DATA_FMT)
                            + ": l'aula " + aula.getCodice() + " è già occupata da '"
                            + esistente.getDenominazione() + "' (" + esistente.getOrarioFormattato() + ").");
                }
                if (esistente.getDocente().equals(docente)) {
                    throw new IllegalStateException("Conflitto docente il " + data.format(DATA_FMT)
                            + ": il docente " + docente.getCognome() + " " + docente.getNome()
                            + " è già impegnato nell'aula " + esistente.getAula().getCodice()
                            + " (" + esistente.getOrarioFormattato() + ").");
                }
            }
        }
    }

    /**
     * @brief Inserisce una prenotazione singola verificando esistenza entità e assenza di conflitti.
     * @param prenotazione Prenotazione da registrare.
     * @throws IllegalArgumentException se la prenotazione è nulla o aula/docente non sono in archivio.
     * @throws IllegalStateException se esiste un conflitto temporale su aula o docente.
     */
    public void aggiungiPrenotazioneSingola(Prenotazione prenotazione) {
        if (prenotazione == null) {
            throw new IllegalArgumentException("La prenotazione non può essere nulla.");
        }
        verificaEsistenzaEntita(prenotazione.getAula(), prenotazione.getDocente());
        verificaSovrapposizioni(prenotazione.getAula(), prenotazione.getDocente(), 
                prenotazione.getData(), prenotazione.getOraInizio(), prenotazione.getOraFine());
        prenotazioni.add(prenotazione);
    }

    /**
     * @brief Inserisce atomicamente una serie di prenotazioni con ricorrenza settimanale.
     *
     * Verifica preventivamente tutte le date generate (ogni 7 giorni da dataInizio fino a
     * dataFine inclusa). In caso di conflitto anche in una sola data, non inserisce alcuna
     * occorrenza (atomicità) e solleva IllegalStateException.
     *
     * @param aula Aula da prenotare (presente in archivio).
     * @param docente Docente responsabile (presente in archivio).
     * @param tipo Tipologia di attività.
     * @param denominazione Denominazione dell'attività.
     * @param dataInizio Data della prima occorrenza.
     * @param dataFine Data di termine della ricorrenza (>= dataInizio).
     * @param inizio Ora di inizio.
     * @param fine Ora di fine (> inizio).
     * @return Lista delle occorrenze create e inserite in archivio.
     * @throws IllegalArgumentException se i parametri, le date o la fascia oraria non sono validi.
     * @throws IllegalStateException se almeno una data della serie genera conflitto.
     */
    public List<Prenotazione> aggiungiPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo,
                                                             String denominazione, LocalDate dataInizio,
                                                             LocalDate dataFine, LocalTime inizio,
                                                             LocalTime fine) {
        verificaEsistenzaEntita(aula, docente);
        if (dataInizio == null || dataFine == null) {
            throw new IllegalArgumentException("Data di inizio e data di fine ricorrenza sono obbligatorie.");
        }
        if (dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("La data di termine deve essere successiva o uguale alla data iniziale.");
        }
        validaFasciaOraria(dataInizio, inizio, fine);

        List<LocalDate> dateSerie = new ArrayList<>();
        for (LocalDate corrente = dataInizio; !corrente.isAfter(dataFine); corrente = corrente.plusDays(PASSO_RICORRENZA_GIORNI)) {
            dateSerie.add(corrente);
        }

        // Fase 1: verifica preventiva su tutte le date (atomicità)
        for (LocalDate d : dateSerie) {
            verificaSovrapposizioni(aula, docente, d, inizio, fine);
        }

        /* Fase 2: creazione e inserimento collettivo con lo stesso serieId, serieId viene chiamato una volta
        fuori dal for, in modo tale che tutte le prenotazioni settimanali ricevano lo stesso serieId */
        String serieId = UUID.randomUUID().toString(); //randomUUID restituisce un oggetto UUID che viene convertito in stringa
        List<Prenotazione> create = new ArrayList<>();
        for (LocalDate d : dateSerie) {
            Prenotazione p = new Prenotazione(
                    UUID.randomUUID().toString(), aula, docente, tipo,
                    denominazione, d, inizio, fine, serieId);
            create.add(p); //la singola prenotazione settimanale viene inserita in questa lista temporanea
        }
        prenotazioni.addAll(create); //garantisce che o vengono aggiunte tutte insieme o non ne viene salvata nessuna
        return create;
    }

    /**
     * @brief Restituisce le prenotazioni ordinate cronologicamente, opzionalmente filtrate per aula e/o docente.
     * @param codiceAula Codice aula per filtrare (null o vuoto per non filtrare).
     * @param emailDocente E-mail docente per filtrare (null o vuoto per non filtrare).
     * @return Lista ordinata cronologicamente delle prenotazioni corrispondenti.
     */
    public List<Prenotazione> getPrenotazioniFiltrate(String codiceAula, String emailDocente) {
        String filtroAula = normalizzaChiave(codiceAula);
        String filtroDocente = normalizzaChiave(emailDocente);

        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            boolean matchAula = filtroAula.isEmpty()
                    || normalizzaChiave(p.getAula().getCodice()).equals(filtroAula);
            boolean matchDocente = filtroDocente.isEmpty()
                    || normalizzaChiave(p.getDocente().getEmail()).equals(filtroDocente);
            if (matchAula && matchDocente) {
                risultato.add(p);
            }
        }
        Collections.sort(risultato); //ordina usando il compareTo di Prenotazione ( data, ora inizio, codice aula e id)
        return risultato;
    }

    /**
     * @brief Rimuove una singola occorrenza di prenotazione tramite il suo ID.
     * @param id Identificativo univoco della prenotazione.
     * @return true se la prenotazione è stata trovata e rimossa, false altrimenti.
     */
    public boolean rimuoviPrenotazioneSingola(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false; //non corrisponde a nessuna prenotazione
        }
        String targetId = id.trim();
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
                if (p.getId().equals(targetId)) {
                    it.remove();
                    return true;
                }
        }
        return false;
    }

    /**
     * @brief Rimuove tutte le occorrenze future (>= daData) appartenenti a una serie ricorrente.
     * @param serieId Identificativo della serie ricorrente.
     * @param daData Data a partire dalla quale (inclusa) eliminare le occorrenze.
     * @return Numero di occorrenze eliminate.
     */
    public int rimuoviSerieFutura(String serieId, LocalDate daData) {
        if (serieId == null || serieId.trim().isEmpty() || daData == null) {
            return 0;
        }
        String targetSerie = serieId.trim();
        int eliminate = 0;
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
                if (targetSerie.equals(p.getSerieId()) && !p.getData().isBefore(daData)) {
                    it.remove();
                    eliminate++;
                }
        }
        return eliminate;
    }

    private void verificaEsistenzaEntita(Aula aula, Docente docente) {
        if (aula == null || !aule.containsKey(normalizzaChiave(aula.getCodice()))) {
            throw new IllegalArgumentException("L'aula selezionata non esiste nell'archivio.");
        }
        if (docente == null || !docenti.containsKey(normalizzaChiave(docente.getEmail()))) {
            throw new IllegalArgumentException("Il docente selezionato non esiste nell'archivio.");
        }
    }

    private static void validaFasciaOraria(LocalDate data, LocalTime inizio, LocalTime fine) {
        if (data == null || inizio == null || fine == null) {
            throw new IllegalArgumentException("Data, ora di inizio e ora di fine sono obbligatorie.");
        }
        if (!inizio.isBefore(fine)) {
            throw new IllegalArgumentException("L'ora di fine deve essere strettamente successiva all'ora di inizio.");
        }
        LocalTime apertura = LocalTime.of(8, 30);
        LocalTime chiusura = LocalTime.of(18, 30);
        if (inizio.isBefore(apertura) || fine.isAfter(chiusura)) {
            throw new IllegalArgumentException(
                    "Fascia oraria non valida: l'università è aperta dalle " + apertura + " alle " + chiusura + ".");
        }
    }
}
