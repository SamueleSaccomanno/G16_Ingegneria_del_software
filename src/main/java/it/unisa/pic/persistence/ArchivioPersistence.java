package it.unisa.pic.persistence;

import it.unisa.pic.model.Archivio;
import java.io.IOException;
import java.nio.file.Path;

//Ho definito ArchivioPersistence come interfaccia per stabilire il
//contratto di salvataggio e caricamento, mentre l'implementazione 
//concreta su file risiede nella classe dedicata.


/**
 * @brief Contratto astratto per la persistenza dell'archivio su supporto di memorizzazione.
 *
 * Disaccoppia il controller dall'implementazione concreta su file system e consente
 * l'iniezione di mock o stub in memoria durante i test unitari JUnit.
 */
public interface ArchivioPersistence {

    /**
     * @brief Salva integralmente lo stato dell'archivio nel percorso specificato.
     * @param archivio Archivio da salvare (non nullo).
     * @param percorso Percorso del file di destinazione (non nullo).
     * @throws IOException in caso di errore di scrittura su disco.
     */
    void salva(Archivio archivio, Path percorso) throws IOException;

    /**
     * @brief Carica l'archivio dal percorso specificato.
     * @param percorso Percorso del file sorgente (non nullo).
     * @return L'istanza di Archivio caricata (oppure un archivio vuoto se il file non esiste ancora).
     * @throws IOException in caso di errore di lettura o file non accessibile.
     * @throws ClassNotFoundException in caso di formato incompatibile o corrotto.
     */
    Archivio carica(Path percorso) throws IOException, ClassNotFoundException;
}
