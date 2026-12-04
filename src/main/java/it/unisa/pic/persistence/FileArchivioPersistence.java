package it.unisa.pic.persistence;

import it.unisa.pic.model.Archivio;
import java.io.IOException;
import java.nio.file.Path;

/**
 * @brief Implementazione su file system locale di ArchivioPersistence.
 * 
 * Garantisce l'integrità dei dati scrivendo su file temporaneo prima della sostituzione (FI5.4).
 */
public class FileArchivioPersistence implements ArchivioPersistence {

    /**
     * @brief Salva integralmente l'archivio su file locale tramite scrittura atomica.
     * @param archivio Archivio da salvare.
     * @param percorso Percorso del file di destinazione.
     * @throws IOException In caso di errore di scrittura su disco.
     */
    @Override
    public void salva(Archivio archivio, Path percorso) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Carica l'archivio dal file locale specificato.
     * @param percorso Percorso del file sorgente.
     * @return Archivio caricato (o vuoto se il file non esiste ancora).
     * @throws IOException In caso di file corrotto o errore di lettura.
     */
    @Override
    public Archivio carica(Path percorso) throws IOException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}