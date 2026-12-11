package it.unisa.pic.persistence;

import it.unisa.pic.model.Archivio;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * @brief Implementazione della persistenza dell'archivio su file system locale.
 *
 * Garantisce l'integrità dei dati scrivendo prima su un file temporaneo e poi
 * sostituendo il file di destinazione solo a scrittura completata con successo.
 */
public class FileArchivioPersistence implements ArchivioPersistence {

    private static final String TEMP_PREFIX = "pic_archivio_";
    private static final String TEMP_SUFFIX = ".tmp";

    //Con toAbsolutePath() ottengo il percorso completo del file e con getParent() 
    //ricavo la cartella che lo contiene: se quella cartella non esiste ancora, 
    //Files.createDirectories la crea automaticamente prima di scrivere il file.
    
    @Override
    public void salva(Archivio archivio, Path percorso) throws IOException {
        if (archivio == null || percorso == null) {
            throw new IllegalArgumentException("Archivio e percorso non possono essere nulli.");
        }

        Path assoluto = percorso.toAbsolutePath();
        Path parent = assoluto.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        Path tempFile = Files.createTempFile(parent != null ? parent : Paths.get("."), TEMP_PREFIX, TEMP_SUFFIX);
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(tempFile)))) {
                oos.writeObject(archivio);
                oos.flush();
            }

            //Salviamo Archivio serializzandolo prima su un file temporaneo nella stessa 
            //directory e poi spostandolo sul file di destinazione con ATOMIC_MOVE 
            //(e fallback su REPLACE_EXISTING): così, se si verifica un errore durante la scrittura, 
            //il precedente file di salvataggio non viene corrotto e il file temporaneo viene ripulito
            
            try {
                Files.move(tempFile, assoluto,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tempFile, assoluto, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            Files.deleteIfExists(tempFile);
            throw ex;
        }
    }

    //Carica l'archivio dal percorso indicato tramite deserializzazione Java;
    //se il file non esiste ancora, restituisce un nuovo Archivio vuoto.
    
    @Override
    public Archivio carica(Path percorso) throws IOException, ClassNotFoundException {
        if (percorso == null) {
            throw new IllegalArgumentException("Il percorso del file di archivio non può essere nullo.");
        }

        if (!Files.exists(percorso)) {
            // Requisito FI5.3: al primo avvio inizializza un archivio vuoto senza errori bloccanti
            return new Archivio();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(percorso)))) {
            Object obj = ois.readObject();
            if (!(obj instanceof Archivio)) {
                throw new IOException("Il file selezionato non contiene un archivio PiC valido.");
            }
            return (Archivio) obj;
        }
    }
}
