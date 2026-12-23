package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RegistroTest {
    private static final Instant PRIMEIRO_INSTANTE = Instant.parse("2025-01-02T03:04:05Z");

    @Test
    void createsConcludedRecordWithInjectedClockDates() {
        Clock clock = Clock.fixed(PRIMEIRO_INSTANTE, ZoneOffset.UTC);

        Registro registro = registro(StatusRegistro.CONCLUIDO, null, null, clock);

        assertEquals(LocalDateTime.of(2025, 1, 2, 3, 4, 5), registro.getDataCriacao());
        assertEquals(registro.getDataCriacao(), registro.getDataAtualizacao());
        assertEquals(LocalDate.of(2025, 1, 2), registro.getDataConclusao());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000003"), registro.getUsuarioId());
    }

    @Test
    void enteringAndLeavingConcludedSetsAndClearsCompletionDate() {
        MutableClock clock = new MutableClock(PRIMEIRO_INSTANTE);
        Registro registro = registro(StatusRegistro.QUERO_CONSUMIR, null, null, clock);
        assertNull(registro.getDataConclusao());

        clock.setInstant(Instant.parse("2025-02-03T04:05:06Z"));
        registro.alterarStatus(StatusRegistro.CONCLUIDO);
        assertEquals(LocalDate.of(2025, 2, 3), registro.getDataConclusao());
        assertEquals(LocalDateTime.of(2025, 2, 3, 4, 5, 6), registro.getDataAtualizacao());

        clock.setInstant(Instant.parse("2025-02-04T04:05:06Z"));
        registro.alterarStatus(StatusRegistro.EM_ANDAMENTO);
        assertNull(registro.getDataConclusao());
        assertEquals(LocalDateTime.of(2025, 2, 4, 4, 5, 6), registro.getDataAtualizacao());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.3", "5.5", "-1", "1.25"})
    void rejectsInvalidNotesWithoutMutatingRecord(String notaInvalida) {
        MutableClock clock = new MutableClock(PRIMEIRO_INSTANTE);
        Registro registro = registro(StatusRegistro.EM_ANDAMENTO, new BigDecimal("2.5"), "Resenha", clock);
        LocalDateTime dataAnterior = registro.getDataAtualizacao();
        clock.setInstant(Instant.parse("2025-03-04T05:06:07Z"));

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> registro.definirNota(new BigDecimal(notaInvalida)));

        assertFalse(erro.getMessage().isBlank());
        assertEquals(new BigDecimal("2.5"), registro.getNota());
        assertEquals("Resenha", registro.getResenha());
        assertEquals(StatusRegistro.EM_ANDAMENTO, registro.getStatus());
        assertEquals(dataAnterior, registro.getDataAtualizacao());
    }

    @Test
    void notesAndReviewsAreIndependentAndBlankReviewBecomesNull() {
        MutableClock clock = new MutableClock(PRIMEIRO_INSTANTE);
        Registro registro = registro(StatusRegistro.QUERO_CONSUMIR, null, null, clock);

        clock.setInstant(Instant.parse("2025-04-05T06:07:08Z"));
        registro.definirNota(new BigDecimal("0.50"));
        assertEquals(new BigDecimal("0.5"), registro.getNota());
        assertEquals(StatusRegistro.QUERO_CONSUMIR, registro.getStatus());

        clock.setInstant(Instant.parse("2025-04-06T06:07:08Z"));
        registro.definirResenha("Minha resenha");
        assertEquals("Minha resenha", registro.getResenha());
        assertEquals(StatusRegistro.QUERO_CONSUMIR, registro.getStatus());

        clock.setInstant(Instant.parse("2025-04-07T06:07:08Z"));
        registro.definirNota(null);
        assertNull(registro.getNota());
        assertEquals("Minha resenha", registro.getResenha());

        clock.setInstant(Instant.parse("2025-04-08T06:07:08Z"));
        registro.definirResenha(" \t ");
        assertNull(registro.getResenha());
        assertEquals(StatusRegistro.QUERO_CONSUMIR, registro.getStatus());
        assertEquals(LocalDateTime.of(2025, 4, 8, 6, 7, 8), registro.getDataAtualizacao());
    }

    @Test
    void acceptsRecordWithoutNoteOrReviewAndRejectsNullStatusWithoutMutation() {
        MutableClock clock = new MutableClock(PRIMEIRO_INSTANTE);
        Registro registro = registro(StatusRegistro.ABANDONADO, null, null, clock);
        LocalDateTime dataAnterior = registro.getDataAtualizacao();
        clock.setInstant(Instant.parse("2025-05-06T07:08:09Z"));

        assertNull(registro.getNota());
        assertNull(registro.getResenha());
        assertNull(registro.getDataConclusao());
        assertThrows(IllegalArgumentException.class, () -> registro.alterarStatus(null));
        assertEquals(StatusRegistro.ABANDONADO, registro.getStatus());
        assertEquals(dataAnterior, registro.getDataAtualizacao());
    }

    @Test
    void invalidConstructorNoteDoesNotCreatePartiallyInitializedRecord() {
        assertThrows(IllegalArgumentException.class,
                () -> registro(StatusRegistro.EM_ANDAMENTO, new BigDecimal("5.5"), null,
                        Clock.fixed(PRIMEIRO_INSTANTE, ZoneOffset.UTC)));
    }

    @Test
    void requiresAnOwnerForNewDomainRecords() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> new Registro(UUID.randomUUID(), UUID.randomUUID(), null,
                        StatusRegistro.QUERO_CONSUMIR, null, null,
                        Clock.fixed(PRIMEIRO_INSTANTE, ZoneOffset.UTC)));

        assertEquals("O identificador do usuário é obrigatório.", erro.getMessage());
    }

    @Test
    void legacyFactoryCreatesRecordWithoutOwnerAndUsesProvidedCompletionDate() {
        LocalDate dataConclusao = LocalDate.of(2024, 2, 29);
        Registro registro = Registro.legadoSemDono(
                UUID.randomUUID(), UUID.randomUUID(), StatusRegistro.CONCLUIDO,
                new BigDecimal("4.0"), null, dataConclusao,
                Clock.fixed(PRIMEIRO_INSTANTE, ZoneOffset.UTC));

        assertNull(registro.getUsuarioId());
        assertEquals(dataConclusao, registro.getDataConclusao());
        assertEquals(new BigDecimal("4.0"), registro.getNota());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.0", "5.5", "1.25"})
    void legacyFactoryUsesExistingNoteValidation(String notaInvalida) {
        assertThrows(IllegalArgumentException.class,
                () -> Registro.legadoSemDono(UUID.randomUUID(), UUID.randomUUID(),
                        StatusRegistro.QUERO_CONSUMIR, new BigDecimal(notaInvalida), null, null,
                        Clock.fixed(PRIMEIRO_INSTANTE, ZoneOffset.UTC)));
    }

    @Test
    void requiresUuidForRecordAndWorkIdentifiers() {
        Clock clock = Clock.fixed(PRIMEIRO_INSTANTE, ZoneOffset.UTC);

        assertThrows(IllegalArgumentException.class,
                () -> new Registro(null, UUID.randomUUID(), UUID.randomUUID(),
                        StatusRegistro.QUERO_CONSUMIR, null, null, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new Registro(UUID.randomUUID(), null, UUID.randomUUID(),
                        StatusRegistro.QUERO_CONSUMIR, null, null, clock));
    }

    private Registro registro(StatusRegistro status, BigDecimal nota, String resenha, Clock clock) {
        return new Registro(
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                UUID.fromString("00000000-0000-0000-0000-000000000002"),
                UUID.fromString("00000000-0000-0000-0000-000000000003"),
                status, nota, resenha, clock);
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        private void setInstant(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
