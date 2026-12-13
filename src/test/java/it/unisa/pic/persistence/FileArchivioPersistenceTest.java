package it.unisa.pic.persistence;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.pic.model.Archivio;
import it.unisa.pic.model.Aula;
import it.unisa.pic.model.Docente;
import it.unisa.pic.model.Prenotazione;
import it.unisa.pic.model.TipoAttivita;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit test per FileArchivioPersistence (salvataggio sicuro, caricamento, primo avvio, file corrotto).
 */
class FileArchivioPersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void testPrimoAvvioFileInesistenteRestituisceArchivioVuoto() throws Exception {
        FileArchivioPersistence persistence = new FileArchivioPersistence();
        Path file = tempDir.resolve("non_esiste.dat");

        Archivio caricato = persistence.carica(file);
        assertNotNull(caricato);
        assertTrue(caricato.getTutteAule().isEmpty());
        assertTrue(caricato.getTuttiDocenti().isEmpty());
    }

    @Test
    void testSalvaECaricaRoundTripCompleto() throws Exception {
        FileArchivioPersistence persistence = new FileArchivioPersistence();
        Path file = tempDir.resolve("archivio_test.dat");

        Archivio originale = new Archivio();
        Aula aula = new Aula("F3-101", "Aula Magna", "F3", "0", 180);
        Docente doc = new Docente("pritrovato@unisa.it", "Pierluigi", "Ritrovato");
        originale.aggiungiAula(aula);
        originale.aggiungiDocente(doc);
        originale.aggiungiPrenotazioneSingola(new Prenotazione(
                "p-1", aula, doc, TipoAttivita.LEZIONE, "SWE",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), null));

        persistence.salva(originale, file);
        assertTrue(Files.exists(file));

        Archivio caricato = persistence.carica(file);
        assertEquals(1, caricato.getTutteAule().size());
        assertEquals(1, caricato.getTuttiDocenti().size());
        assertEquals(1, caricato.getPrenotazioniFiltrate(null, null).size());
        assertEquals("SWE", caricato.getPrenotazioniFiltrate(null, null).get(0).getDenominazione());
    }

    @Test
    void testCaricamentoFileCorrottoLanciaIOException() throws Exception {
        FileArchivioPersistence persistence = new FileArchivioPersistence();
        Path corrotto = tempDir.resolve("corrotto.dat");
        Files.write(corrotto, "contenuto non serializzato valido".getBytes(StandardCharsets.UTF_8));

        assertThrows(IOException.class, () -> persistence.carica(corrotto));
    }
}
