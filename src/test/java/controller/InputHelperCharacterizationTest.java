package controller;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputHelperCharacterizationTest {

    @Test
    void inputHelper_validatesTextNumbersListsAndBoolean() {
        InputHelper textHelper = new InputHelper(new Scanner(" texto \n"));
        assertEquals("texto", textHelper.validarCampoVazio(textHelper.lerLinha(), "Título"));
        assertThrows(IllegalArgumentException.class,
                () -> textHelper.validarCampoVazio(" ", "Título"));

        InputHelper numberHelper = new InputHelper(new Scanner("abc\n-1\n7\n"));
        assertEquals(7, numberHelper.lerInteiroPositivo("Ano"));

        InputHelper booleanHelper = new InputHelper(new Scanner("talvez\nS\nN\n"));
        assertTrue(booleanHelper.lerSimNao());
        assertFalse(booleanHelper.lerSimNao());

        InputHelper listHelper = new InputHelper(new Scanner("A, B, \n"));
        assertEquals(List.of("A", "B"), listHelper.lerLista("Elenco"));

        InputHelper emptyListHelper = new InputHelper(new Scanner("\n"));
        assertEquals(List.of(), emptyListHelper.lerLista("Elenco"));

        InputHelper assessmentHelper = new InputHelper(new Scanner("0\n6\n4\n"));
        assertEquals(4, assessmentHelper.lerAvaliacao());
    }
}
