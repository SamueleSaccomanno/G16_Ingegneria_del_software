package it.unisa.pic.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit test per la classe Archivio (gestione aule/docenti, ricerca, disponibilità,
 * conflitti aula/docente, atomicità ricorrenze e rimozioni).
 */
class ArchivioTest {

    private Archivio archivio;
    private Aula aulaF2;
    private Aula aulaE1;
    private Docente docRitrovato;
    private Docente docCapuano;
    private LocalDate dataBase;

    @BeforeEach
    void setUp() {
        archivio = new Archivio();
        aulaF2 = new Aula("F2-01", "Aula Magna", "Edificio F2", "0", 250);
        aulaE1 = new Aula("E1-02", "Laboratorio Informatica", "Edificio E1", "1", 60);
        docRitrovato = new Docente("pritrovato@unisa.it", "Pierluigi", "Ritrovato");
        docCapuano = new Docente("ncapuano@unisa.it", "Nicola", "Capuano");
        dataBase = LocalDate.of(2026, 12, 15);
    }

    @Test
    void testGestioneAuleUnivocitaModificaECerca() {
        archivio.aggiungiAula(aulaF2);
        archivio.aggiungiAula(aulaE1);

        // Univocità codice case-insensitive
        Aula duplicata = new Aula("f2-01", "Altra Aula", "F3", "2", 100);
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiAula(duplicata));

        // Ordinamento per codice (E1-02 prima di F2-01)
        List<Aula> tutte = archivio.getTutteAule();
        assertEquals(2, tutte.size());
        assertEquals("E1-02", tutte.get(0).getCodice());

        // Modifica valida e ricerca per testo/capienza minima
        archivio.modificaAula("F2-01", "Aula Magna Nuova", "Edificio F2", "0", 280);
        List<Aula> filtrate = archivio.cercaAule("magna", 200);
        assertEquals(1, filtrate.size());
        assertEquals(280, filtrate.get(0).getCapienza());

        // Capienza minima fuori range (<= 0 o > 300)
        assertThrows(IllegalArgumentException.class, () -> archivio.cercaAule("", 0));
        assertThrows(IllegalArgumentException.class, () -> archivio.cercaAule("", 301));
    }

    @Test
    void testGestioneDocentiUnivocitaOrdinamentoECerca() {
        archivio.aggiungiDocente(docRitrovato);
        archivio.aggiungiDocente(docCapuano);

        // Univocità e-mail case-insensitive
        Docente duplicato = new Docente("PRITROVATO@unisa.it", "P.", "Ritrovato");
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiDocente(duplicato));

        // Ordinamento per cognome (Capuano prima di Ritrovato)
        List<Docente> tutti = archivio.getTuttiDocenti();
        assertEquals(2, tutti.size());
        assertEquals("Capuano", tutti.get(0).getCognome());

        // Modifica e ricerca
        archivio.modificaDocente("ncapuano@unisa.it", "Nicola", "Capuano");
        assertEquals(1, archivio.cercaDocenti("capu").size());
        assertEquals(1, archivio.cercaDocenti("pritrovato@").size());
    }

    @Test
    void testPrenotazioneSingolaConflittiAulaEDocente() {
        archivio.aggiungiAula(aulaF2);
        archivio.aggiungiAula(aulaE1);
        archivio.aggiungiDocente(docRitrovato);
        archivio.aggiungiDocente(docCapuano);

        Prenotazione p1 = new Prenotazione(
                "P-1", aulaF2, docRitrovato, TipoAttivita.LEZIONE,
                "Ingegneria del Software", dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        );
        archivio.aggiungiPrenotazioneSingola(p1);

        // Conflitto stessa aula (altro docente, orario sovrapposto 10:00-12:00) -> IllegalStateException
        Prenotazione conflittoAula = new Prenotazione(
                "P-2", aulaF2, docCapuano, TipoAttivita.ESAME,
                "Analisi", dataBase, LocalTime.of(10, 0), LocalTime.of(12, 0), null
        );
        assertThrows(IllegalStateException.class, () -> archivio.aggiungiPrenotazioneSingola(conflittoAula));

        // Conflitto stesso docente (altra aula, orario sovrapposto 10:30-12:30) -> IllegalStateException
        Prenotazione conflittoDocente = new Prenotazione(
                "P-3", aulaE1, docRitrovato, TipoAttivita.SEMINARIO,
                "Seminario", dataBase, LocalTime.of(10, 30), LocalTime.of(12, 30), null
        );
        assertThrows(IllegalStateException.class, () -> archivio.aggiungiPrenotazioneSingola(conflittoDocente));

        // Prenotazione adiacente (11:00-13:00) stessa aula e stesso docente -> VALIDA
        Prenotazione adiacente = new Prenotazione(
                "P-4", aulaF2, docRitrovato, TipoAttivita.RICEVIMENTO,
                "Ricevimento Studenti", dataBase, LocalTime.of(11, 0), LocalTime.of(13, 0), null
        );
        assertDoesNotThrow(() -> archivio.aggiungiPrenotazioneSingola(adiacente));
        assertEquals(2, archivio.getPrenotazioniFiltrate("F2-01", null).size());
    }

    @Test
    void testCercaAuleDisponibili() {
        archivio.aggiungiAula(aulaF2);
        archivio.aggiungiAula(aulaE1);
        archivio.aggiungiDocente(docRitrovato);

        archivio.aggiungiPrenotazioneSingola(new Prenotazione(
                "P-1", aulaF2, docRitrovato, TipoAttivita.LEZIONE,
                "Lezione IS", dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));

        // Tra le 09:30 e le 10:30 è libera solo E1-02
        List<Aula> libere = archivio.cercaAuleDisponibili(dataBase, LocalTime.of(9, 30), LocalTime.of(10, 30));
        assertEquals(1, libere.size());
        assertEquals("E1-02", libere.get(0).getCodice());

        // Tra le 11:00 e le 13:00 sono libere entrambe
        List<Aula> tutteLibere = archivio.cercaAuleDisponibili(dataBase, LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertEquals(2, tutteLibere.size());
    }

    @Test
    void testRicorrenzaAtomicitaERimozioneSerieFutura() {
        archivio.aggiungiAula(aulaF2);
        archivio.aggiungiDocente(docRitrovato);
        archivio.aggiungiDocente(docCapuano);

        // Occupo la terza settimana (dataBase + 14 giorni)
        LocalDate terzaSettimana = dataBase.plusDays(14);
        archivio.aggiungiPrenotazioneSingola(new Prenotazione(
                "P-BLOCCO", aulaF2, docCapuano, TipoAttivita.ESAME,
                "Appello Esame", terzaSettimana, LocalTime.of(14, 0), LocalTime.of(16, 0), null
        ));

        // Provo a inserire ricorrenza su 4 settimane: deve fallire atomicamente senza salvare le prime 2!
        assertThrows(IllegalStateException.class, () -> archivio.aggiungiPrenotazioneRicorrente(
                aulaF2, docRitrovato, TipoAttivita.LEZIONE, "Corso Settimanale",
                dataBase, dataBase.plusDays(21), LocalTime.of(14, 0), LocalTime.of(16, 0)
        ));
        assertEquals(1, archivio.getPrenotazioniFiltrate(null, null).size());

        // Rimuovo l'esame di blocco e riprovo: ora deve creare tutte e 4 le occorrenze
        assertTrue(archivio.rimuoviPrenotazioneSingola("P-BLOCCO"));
        List<Prenotazione> create = archivio.aggiungiPrenotazioneRicorrente(
                aulaF2, docRitrovato, TipoAttivita.LEZIONE, "Corso Settimanale",
                dataBase, dataBase.plusDays(21), LocalTime.of(14, 0), LocalTime.of(16, 0)
        );
        assertEquals(4, create.size());

        // Rimuovo la serie futura a partire dalla 3a settimana (elimina 3a e 4a, lascia 1a e 2a)
        String serieId = create.get(0).getSerieId();
        int eliminate = archivio.rimuoviSerieFutura(serieId, terzaSettimana);
        assertEquals(2, eliminate);
        assertEquals(2, archivio.getPrenotazioniFiltrate(null, null).size());
    }

    @Test
    void testRimozioneInCascataAulaEDocente() {
        archivio.aggiungiAula(aulaF2);
        archivio.aggiungiAula(aulaE1);
        archivio.aggiungiDocente(docRitrovato);
        archivio.aggiungiDocente(docCapuano);

        archivio.aggiungiPrenotazioneSingola(new Prenotazione(
                "P-1", aulaF2, docRitrovato, TipoAttivita.LEZIONE,
                "Corso 1", dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
        archivio.aggiungiPrenotazioneSingola(new Prenotazione(
                "P-2", aulaE1, docCapuano, TipoAttivita.LEZIONE,
                "Corso 2", dataBase, LocalTime.of(9, 0), LocalTime.of(11, 0), null
        ));
        assertEquals(1, archivio.contaPrenotazioniPerAula("F2-01"));
        assertEquals(1, archivio.contaPrenotazioniPerDocente("ncapuano@unisa.it"));

        // Eliminando aulaF2 viene rimossa in cascata P-1
        assertEquals(1, archivio.rimuoviAula("F2-01"));
        assertEquals(1, archivio.getTutteAule().size());
        assertEquals(1, archivio.getPrenotazioniFiltrate(null, null).size());

        // Eliminando docCapuano viene rimossa in cascata P-2
        assertEquals(1, archivio.rimuoviDocente("ncapuano@unisa.it"));
        assertEquals(0, archivio.getPrenotazioniFiltrate(null, null).size());
    }
    
        @Test
    void testValidazioneFasceOrarieENull() {
        archivio.aggiungiAula(aulaF2);
        archivio.aggiungiDocente(docRitrovato);

        // Input null o entità inesistenti
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiAula(null));
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiDocente(null));
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiPrenotazioneSingola(null));
        assertThrows(IllegalArgumentException.class, () -> archivio.rimuoviAula("INESISTENTE"));

        // Prima delle 08:30
        assertThrows(IllegalArgumentException.class, () ->
                archivio.cercaAuleDisponibili(dataBase, LocalTime.of(8, 0), LocalTime.of(10, 0)));

        // Dopo le 18:30
        assertThrows(IllegalArgumentException.class, () ->
                archivio.verificaSovrapposizioni(aulaF2, docRitrovato, dataBase,
                        LocalTime.of(17, 0), LocalTime.of(19, 0)));

        // Ora fine <= ora inizio
        assertThrows(IllegalArgumentException.class, () ->
                archivio.cercaAuleDisponibili(dataBase, LocalTime.of(12, 0), LocalTime.of(11, 0)));
    }

}