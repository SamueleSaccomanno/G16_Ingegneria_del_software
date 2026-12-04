package it.unisa.pic.persistence;

import it.unisa.pic.model.Archivio;
import java.io.IOException;
import java.nio.file.Path;

/**
 * @brief Interfaccia per la persistenza dell'archivio su supporto locale.
 * 
 * Disaccoppia il controller dal meccanismo concreto di salvataggio su file,
 * facilitando i test unitari (interruzione delle dipendenze indirette).
 */
public interface ArchivioPersistence {

    /**
     * @brief Salva integralmente l'archivio nel percorso specificato.
     * @param archivio Archivio da salvare.
     * @param percorso Percorso del file di destinazione.
     * @throws IOException In caso di errore di scrittura.
     */
    void salva(Archivio archivio, Path percorso) throws IOException;

    /**
     * @brief Carica l'archivio dal percorso specificato.
     * @param percorso Percorso del file sorgente.
     * @return Archivio caricato (o vuoto se il file non esiste ancora).
     * @throws IOException In caso di file corrotto o errore di lettura.
     */
    Archivio carica(Path percorso) throws IOException;
}