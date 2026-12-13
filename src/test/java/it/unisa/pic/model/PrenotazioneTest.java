package it.unisa.pic.model;

import java.time.LocalDate;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit test per la classe Prenotazione (fascia oraria 08:30-18:30, campi obbligatori,
 * sovrapposizioni, ricorrenza, ordinamento naturale e equals/hashCode).
 */
class PrenotazioneTest {

    private Aula aula;
    private Docente docente;
    private LocalDate data;

    @BeforeEach
    void setUp() {
        aula = new Aula("F2-01", "Aula Magna", "Edificio F2", "0", 200);
        docente = new Docente("pritrovato@unisa.it", "Pierluigi", "Ritrovato");
        data = LocalDate.of(2026, 12, 15);
    }

    @Test
    void testCostruttoreValidoEFasciaLimite() {
        // Estremi esatti consentiti: 08:30 e 18:30
        Prenotazione p = new Prenotazione(
                " P-001 ", aula, docente, TipoAttivita.LEZIONE,
                " Ingegneria del Software ", data,
                LocalTime.of(8, 30), LocalTime.of(18, 30), "  "
        );

        assertEquals("P-001", p.getId());
        assertEquals(aula, p.getAula());
        assertEquals(docente, p.getDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipo());
        assertEquals("Ingegneria del Software", p.getDenominazione());
        assertEquals(data, p.getData());
        assertEquals(LocalTime.of(8, 30), p.getOraInizio());
        assertEquals(LocalTime.of(18, 30), p.getOraFine());
        assertNull(p.getSerieId());
        assertFalse(p.isRicorrente());
    }

    @Test
    void testPrenotazioneRicorrente() {
        Prenotazione p = new Prenotazione(
                "P-002", aula, docente, TipoAttivita.RICEVIMENTO,
                "Lab IS", data, LocalTime.of(9, 0), LocalTime.of(11, 0), " SERIE-1 "
        );

        assertEquals("SERIE-1", p.getSerieId());
        assertTrue(p.isRicorrente());
        assertEquals("Sì", p.getRicorrenteTesto());
    }

    @Test
    void testOrariFuoriFasciaUniversitaria() {
        // Prima delle 08:30
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-003", aula, docente, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(8, 29), LocalTime.of(10, 30), null
        ));

        // Dopo le 18:30
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-004", aula, docente, TipoAttivita.SEMINARIO, "Seminario",
                data, LocalTime.of(17, 0), LocalTime.of(18, 31), null
        ));
    }

    @Test
    void testOraInizioNonPrecedenteAOraFine() {
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-005", aula, docente, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(10, 0), LocalTime.of(10, 0), null
        ));

        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-006", aula, docente, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(12, 0), LocalTime.of(11, 0), null
        ));
    }

    @Test
    void testCampiObbligatoriNullOVuoti() {
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "  ", aula, docente, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-007", null, docente, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-007", aula, null, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-007", aula, docente, null, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-007", aula, docente, TipoAttivita.LEZIONE, "",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P-007", aula, docente, TipoAttivita.LEZIONE, "Corso",
                null, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
    }

    @Test
    void testSovrapposizioneTemporaleECasiAdiacenti() {
        Prenotazione base = new Prenotazione(
                "P-010", aula, docente, TipoAttivita.LEZIONE, "Corso Base",
                data, LocalTime.of(10, 0), LocalTime.of(12, 0), null
        );

        // Sovrapposizione parziale (11:00 - 13:00) -> TRUE
        assertTrue(base.siSovrappone(data, LocalTime.of(11, 0), LocalTime.of(13, 0)));

        // Adiacente subito dopo (12:00 - 14:00) -> FALSE
        assertFalse(base.siSovrappone(data, LocalTime.of(12, 0), LocalTime.of(14, 0)));

        // Adiacente subito prima (08:30 - 10:00) -> FALSE
        assertFalse(base.siSovrappone(data, LocalTime.of(8, 30), LocalTime.of(10, 0)));

        // Stessa fascia oraria ma giorno diverso -> FALSE
        assertFalse(base.siSovrappone(data.plusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0)));
    }

    @Test
    void testOrdinamentoEEqualsHashCode() {
        Prenotazione p1 = new Prenotazione(
                "P-1", aula, docente, TipoAttivita.LEZIONE, "Mattina",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        );
        Prenotazione p2 = new Prenotazione(
                "P-2", aula, docente, TipoAttivita.LEZIONE, "Pomeriggio",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0), null
        );
        Prenotazione p1Copia = new Prenotazione(
                "P-1", aula, docente, TipoAttivita.ESAME, "Altro titolo",
                data.plusDays(2), LocalTime.of(10, 0), LocalTime.of(12, 0), null
        );

        assertTrue(p1.compareTo(p2) < 0);
        assertEquals(p1, p1Copia);
        assertEquals(p1.hashCode(), p1Copia.hashCode());
    }
}