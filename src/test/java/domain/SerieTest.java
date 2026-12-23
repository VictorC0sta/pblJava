package domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SerieTest {

    @Test
    void calculatesSingleSeasonAverage() {
        assertEquals(Optional.of(new BigDecimal("4.5")),
                serie("4.5").calcularNotaMedia());
    }

    @Test
    void calculatesAverageOfThreeSeasonNotes() {
        assertEquals(Optional.of(new BigDecimal("4.5")),
                serie("4.0", "4.5", "5.0").calcularNotaMedia());
    }

    @Test
    void roundsRepeatingAverageToOneDecimal() {
        assertEquals(Optional.of(new BigDecimal("4.2")),
                serie("4.5", "4.0", "4.0").calcularNotaMedia());
    }

    @Test
    void roundsHalfUpAtFiveToFourPointEight() {
        assertEquals(Optional.of(new BigDecimal("4.8")),
                serie("5.0", "4.5").calcularNotaMedia());
    }

    @Test
    void hasNoAverageWithoutSeasonNotes() {
        Serie serie = new Serie(List.of(
                new AvaliacaoTemporada(1, null),
                new AvaliacaoTemporada(2, null)));

        assertEquals(Optional.empty(), serie.calcularNotaMedia());
    }

    @Test
    void ignoresUnratedSeasonWhenCalculatingAverage() {
        Serie serie = new Serie(List.of(
                new AvaliacaoTemporada(1, new BigDecimal("4.5")),
                new AvaliacaoTemporada(2, null),
                new AvaliacaoTemporada(3, new BigDecimal("4.0"))));

        assertEquals(Optional.of(new BigDecimal("4.3")), serie.calcularNotaMedia());
    }

    @Test
    void rejectsSeasonNotesOutsideRangeWithPortugueseMessage() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> new AvaliacaoTemporada(1, new BigDecimal("5.5")));

        assertEquals("A nota deve estar entre 0,5 e 5.", erro.getMessage());
    }

    @Test
    void rejectsSeasonNotesOutsideHalfPointStepWithPortugueseMessage() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> new AvaliacaoTemporada(1, new BigDecimal("1.25")));

        assertEquals("A nota deve avançar em passos de 0,5.", erro.getMessage());
    }

    @Test
    void eachSeasonAssessmentGetsItsOwnUuid() {
        AvaliacaoTemporada primeiro = new AvaliacaoTemporada(1, new BigDecimal("4.0"));
        AvaliacaoTemporada segundo = new AvaliacaoTemporada(2, new BigDecimal("4.5"));

        assertNotNull(primeiro.id());
        assertNotEquals(primeiro.id(), segundo.id());
    }

    private Serie serie(String... notas) {
        Serie serie = new Serie();
        for (int i = 0; i < notas.length; i++) {
            serie.adicionarTemporada(new AvaliacaoTemporada(i + 1, new BigDecimal(notas[i])));
        }
        return serie;
    }
}
