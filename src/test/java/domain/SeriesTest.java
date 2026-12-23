package domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SeriesTest {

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
        Series serie = new Series(List.of(
                new SeasonRating(1, null),
                new SeasonRating(2, null)));

        assertEquals(Optional.empty(), serie.calcularNotaMedia());
    }

    @Test
    void ignoresUnratedSeasonWhenCalculatingAverage() {
        Series serie = new Series(List.of(
                new SeasonRating(1, new BigDecimal("4.5")),
                new SeasonRating(2, null),
                new SeasonRating(3, new BigDecimal("4.0"))));

        assertEquals(Optional.of(new BigDecimal("4.3")), serie.calcularNotaMedia());
    }

    @Test
    void rejectsSeasonNotesOutsideRangeWithPortugueseMessage() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> new SeasonRating(1, new BigDecimal("5.5")));

        assertEquals("A nota deve estar entre 0,5 e 5.", erro.getMessage());
    }

    @Test
    void rejectsSeasonNotesOutsideHalfPointStepWithPortugueseMessage() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> new SeasonRating(1, new BigDecimal("1.25")));

        assertEquals("A nota deve avançar em passos de 0,5.", erro.getMessage());
    }

    @Test
    void eachSeasonAssessmentGetsItsOwnUuid() {
        SeasonRating primeiro = new SeasonRating(1, new BigDecimal("4.0"));
        SeasonRating segundo = new SeasonRating(2, new BigDecimal("4.5"));

        assertNotNull(primeiro.id());
        assertNotEquals(primeiro.id(), segundo.id());
    }

    private Series serie(String... notas) {
        Series serie = new Series();
        for (int i = 0; i < notas.length; i++) {
            serie.adicionarTemporada(new SeasonRating(i + 1, new BigDecimal(notas[i])));
        }
        return serie;
    }
}
