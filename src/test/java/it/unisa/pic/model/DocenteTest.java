package it.unisa.pic.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit test per la classe Docente (validazione email, ordinamento naturale, equals/hashCode).
 */
class DocenteTest {

    @Test
    void testCostruttoreValido() {
        Docente d = new Docente(" pritrovato@unisa.it ", " Pierluigi ", " Ritrovato ");
        assertEquals("pritrovato@unisa.it", d.getEmail());
        assertEquals("Pierluigi", d.getNome());
        assertEquals("Ritrovato", d.getCognome());
    }

    @Test
    void testValidazioneEmailECampiObbligatori() {
        assertThrows(IllegalArgumentException.class, () -> new Docente("email_senza_chiocciola", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("mario@", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("mrossi@unisa.it", "", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("mrossi@unisa.it", "Mario", "  "));
    }

    @Test
    void testOrdinamentoCognomeNomeEmail() {
        Docente d1 = new Docente("a@unisa.it", "Mario", "Bianchi");
        Docente d2 = new Docente("b@unisa.it", "Anna", "Rossi");
        Docente d3 = new Docente("c@unisa.it", "Mario", "Rossi");
        Docente d4 = new Docente("z@unisa.it", "Mario", "Rossi");

        assertTrue(d1.compareTo(d2) < 0);
        assertTrue(d2.compareTo(d3) < 0);
        assertTrue(d3.compareTo(d4) < 0);
    }

    @Test
    void testEqualsEHashCodeCaseInsensitive() {
        Docente d1 = new Docente("MRossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("mrossi@unisa.it", "M.", "Rossi");
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
    }
       
    @Test
    void testSetterENull() {
        Docente d = new Docente("mrossi@unisa.it", "Mario", "Rossi");

        // Modifica valida con trimming
        d.setNome("  Marco ");
        d.setCognome(" Bianchi  ");
        assertEquals("Marco", d.getNome());
        assertEquals("Bianchi", d.getCognome());

        // Setter non validi e parametri null
        assertThrows(IllegalArgumentException.class, () -> d.setNome("  "));
        assertThrows(IllegalArgumentException.class, () -> d.setCognome(null));
        assertThrows(IllegalArgumentException.class, () -> new Docente(null, "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("mrossi@unisa.it", null, "Rossi"));
    }
}
