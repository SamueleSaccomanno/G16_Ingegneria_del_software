package it.unisa.pic.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit test per la classe Aula (validazione capienza, piano numerico, campi obbligatori, equals/hashCode).
 */
class AulaTest {

    @Test
    void testCostruttoreValido() {
        Aula aula = new Aula(" F2-01 ", " Aula Magna ", " Edificio F2 ", " 0 ", 250);
        assertEquals("F2-01", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F2", aula.getEdificio());
        assertEquals("0", aula.getPiano());
        assertEquals(250, aula.getCapienza());
    }

    @Test
    void testValoriLimiteCapienza() {
        // Estremi validi: 1 e 300
        Aula piccola = new Aula("A1", "Box Studio", "F", "1", 1);
        Aula grande = new Aula("A2", "Aula Grande", "F", "0", 300);
        assertEquals(1, piccola.getCapienza());
        assertEquals(300, grande.getCapienza());

        // Fuori limite: 0, negativo e 301
        assertThrows(IllegalArgumentException.class, () -> new Aula("A3", "Test", "F", "0", 0));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A4", "Test", "F", "0", -5));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A5", "Test", "F", "0", 301));
    }

    @Test
    void testValidazionePianoNumerico() {
        // Piano facoltativo (vuoto o null) e numeri interi (inclusi negativi come -1) sono validi
        Aula senzaPiano = new Aula("B1", "Lab 1", "E", "", 40);
        Aula pianoNull = new Aula("B2", "Lab 2", "E", null, 40);
        Aula interrato = new Aula("B3", "Lab 3", "E", "-1", 40);
        assertEquals("", senzaPiano.getPiano());
        assertEquals("", pianoNull.getPiano());
        assertEquals("-1", interrato.getPiano());

        // Piano con lettere o caratteri non numerici deve lanciare eccezione
        assertThrows(IllegalArgumentException.class, () -> new Aula("B4", "Lab 4", "E", "Terra", 40));
        assertThrows(IllegalArgumentException.class, () -> new Aula("B5", "Lab 5", "E", "1A", 40));
    }

    @Test
    void testCampiObbligatoriVuoti() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("", "Nome", "Edificio", "1", 50));
        assertThrows(IllegalArgumentException.class, () -> new Aula("C1", "   ", "Edificio", "1", 50));
        assertThrows(IllegalArgumentException.class, () -> new Aula("C1", "Nome", null, "1", 50));
    }

    @Test
    void testModificaSetter() {
        Aula aula = new Aula("D1", "Vecchio Nome", "E1", "1", 80);
        aula.setNome("Nuovo Nome");
        aula.setEdificio("E2");
        aula.setPiano("2");
        aula.setCapienza(120);

        assertEquals("Nuovo Nome", aula.getNome());
        assertEquals("E2", aula.getEdificio());
        assertEquals("2", aula.getPiano());
        assertEquals(120, aula.getCapienza());

        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(301));
        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(0));
        assertThrows(IllegalArgumentException.class, () -> aula.setPiano("Secondo"));
    }

    @Test
    void testEqualsEHashCodeCaseInsensitive() {
        Aula a1 = new Aula("f2-01", "Aula 1", "F2", "0", 100);
        Aula a2 = new Aula("F2-01", "Altro Nome", "F3", "1", 50);
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }
}