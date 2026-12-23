package domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

/**
 * Nota pessoal de uma temporada; nota nula representa uma temporada ainda não avaliada.
 */
public record AvaliacaoTemporada(UUID id, int numeroTemporada, BigDecimal nota) {
    private static final BigDecimal NOTA_MINIMA = new BigDecimal("0.5");
    private static final BigDecimal NOTA_MAXIMA = new BigDecimal("5.0");
    private static final BigDecimal PASSO_NOTA = new BigDecimal("0.5");

    public AvaliacaoTemporada(int numeroTemporada, BigDecimal nota) {
        this(UUID.randomUUID(), numeroTemporada, nota);
    }

    public AvaliacaoTemporada {
        if (id == null) {
            throw new IllegalArgumentException("O identificador UUID da avaliação é obrigatório.");
        }
        if (numeroTemporada < 1) {
            throw new IllegalArgumentException("O número da temporada deve ser positivo.");
        }
        nota = validarNota(nota);
    }

    private static BigDecimal validarNota(BigDecimal valor) {
        if (valor == null) {
            return null;
        }
        final BigDecimal normalizada;
        try {
            normalizada = valor.setScale(1, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("A nota deve avançar em passos de 0,5.", e);
        }
        if (normalizada.compareTo(NOTA_MINIMA) < 0 || normalizada.compareTo(NOTA_MAXIMA) > 0) {
            throw new IllegalArgumentException("A nota deve estar entre 0,5 e 5.");
        }
        if (normalizada.remainder(PASSO_NOTA).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("A nota deve avançar em passos de 0,5.");
        }
        return normalizada;
    }
}
