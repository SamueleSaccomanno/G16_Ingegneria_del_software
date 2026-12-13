package it.unisa.pic.controller;

import static org.junit.jupiter.api.Assertions.*;
import it.unisa.pic.model.Archivio;
import it.unisa.pic.model.Aula;
import it.unisa.pic.model.Docente;
import it.unisa.pic.model.TipoAttivita;
import it.unisa.pic.persistence.ArchivioPersistence;
import it.unisa.pic.persistence.FileArchivioPersistence;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit test (con stub in memoria) e Integration test (con FileArchivioPersistence) per MainController.
 */
class MainControllerTest {

    /** Stub in memoria per testare MainController in isolamento dal file system. */
    private static class InMemoryPersistenceStub implements ArchivioPersistence {
        int salvataggi = 0;
        Archivio ultimoSalvato;

        @Override
        public void salva(Archivio archivio, Path percorso) {
            salvataggi++;
            ultimoSalvato = archivio;
        }

        @Override
        public Archivio carica(Path percorso) {
            return ultimoSalvato != null ? ultimoSalvato : new Archivio();
        }
    }

    @Test
    void testUnitarioConStubSalvataggioAutomatico() throws Exception {
        InMemoryPersistenceStub stub = new InMemoryPersistenceStub();
        MainController controller = new MainController(new Archivio(), stub, Paths.get("dummy.dat"));

        controller.inserisciAula("A1", "Aula 1", "F2", "0", 100);
        controller.inserisciDocente("mrossi@unisa.it", "Mario", "Rossi");
        assertEquals(2, stub.salvataggi);

        Aula a = controller.getTutteAule().get(0);
        Docente d = controller.getTuttiDocenti().get(0);

        int occorrenze = controller.inserisciPrenotazioneRicorrente(
                a, d, TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 21),
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertEquals(3, occorrenze);
        assertEquals(3, stub.salvataggi);

        // Un conflitto non deve incrementare i salvataggi
        assertThrows(IllegalStateException.class, () -> controller.inserisciPrenotazioneSingola(
                a, d, TipoAttivita.ESAME, "Conflitto",
                LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertEquals(3, stub.salvataggi);
    }

    @Test
    void testIntegrazioneCompletoConFileReale(@TempDir Path tempDir) throws IOException, ClassNotFoundException {
        Path file = tempDir.resolve("integrazione_pic.dat");
        FileArchivioPersistence persistence = new FileArchivioPersistence();
        MainController controller1 = new MainController(new Archivio(), persistence, file);

        controller1.inserisciAula("F3-204", "Laboratorio Informatica", "F3", "2", 90);
        controller1.inserisciDocente("ncapuano@unisa.it", "Nicola", "Capuano");
        controller1.inserisciPrenotazioneSingola(
                controller1.getTutteAule().get(0),
                controller1.getTuttiDocenti().get(0),
                TipoAttivita.LEZIONE, "Laboratorio SWE",
                LocalDate.of(2026, 12, 12), LocalTime.of(11, 30), LocalTime.of(13, 30));

        // Nuovo controller che carica lo stesso file da disco
        MainController controller2 = new MainController(new Archivio(), persistence, file);
        controller2.caricaArchivio(file);

        assertEquals(1, controller2.getTutteAule().size());
        assertEquals(1, controller2.getTuttiDocenti().size());
        assertEquals(1, controller2.getPrenotazioniFiltrate("F3-204", "ncapuano@unisa.it").size());
    }
}
