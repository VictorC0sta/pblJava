package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes para a classe {@link Temporada}.
 * <p>
 * Contém testes unitários para verificar o comportamento da classe Temporada,
 * incluindo criação de temporadas e sistema de avaliação.
 * </p>
 */
class TemporadaTest {

    /**
     * Testa o construtor da Temporada com valores normais.
     * Verifica se os valores são inicializados corretamente e se o estado
     * inicial de avaliação está conforme esperado.
     */
    @Test
    void testConstrutorValoresNormais() {
        Temporada temporada = new Temporada(1, 10, 2020);

        assertEquals(1, temporada.getNumero(), "Número da temporada deveria ser 1");
        assertEquals(10, temporada.getQuantidadeEpisodios(), "Quantidade de episódios deveria ser 10");
        assertEquals(2020, temporada.getAno(), "Ano da temporada deveria ser 2020");
        assertEquals(0, temporada.getAvaliacao(), "Avaliação inicial deveria ser 0");
        assertNull(temporada.getReview(), "Review inicial deveria ser null");
        assertFalse(temporada.isAvaliada(), "Temporada não deveria estar avaliada inicialmente");
    }

    /**
     * Testa o método avaliar() com valores válidos.
     * Verifica se a avaliação e review são armazenados corretamente.
     */
    @Test
    void testAvaliarComValoresValidos() {
        Temporada temporada = new Temporada(1, 10, 2020);
        String review = "Excelente temporada!";

        temporada.avaliar(5, review);

        assertEquals(5, temporada.getAvaliacao(), "Avaliação deveria ser 5");
        assertEquals(review, temporada.getReview(), "Review deveria ser armazenado corretamente");
        assertTrue(temporada.isAvaliada(), "Temporada deveria estar marcada como avaliada");
    }

    /**
     * Testa o método avaliar() com a nota mínima permitida (1).
     */
    @Test
    void testAvaliarNotaMinima() {
        Temporada temporada = new Temporada(1, 10, 2020);

        temporada.avaliar(1, "Ruim");

        assertEquals(1, temporada.getAvaliacao(), "Avaliação deveria ser 1 (mínima)");
        assertTrue(temporada.isAvaliada(), "Temporada deveria estar marcada como avaliada");
    }

    /**
     * Testa o método avaliar() com a nota máxima permitida (5).
     */
    @Test
    void testAvaliarNotaMaxima() {
        Temporada temporada = new Temporada(1, 10, 2020);

        temporada.avaliar(5, "Ótima");

        assertEquals(5, temporada.getAvaliacao(), "Avaliação deveria ser 5 (máxima)");
        assertTrue(temporada.isAvaliada(), "Temporada deveria estar marcada como avaliada");
    }

    /**
     * Testa o método avaliar() com nota abaixo do mínimo permitido.
     * Verifica se lança IllegalArgumentException e mantém o estado não avaliado.
     */
    @Test
    void testAvaliarNotaAbaixoDoMinimo() {
        Temporada temporada = new Temporada(1, 10, 2020);

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class, () -> {
            temporada.avaliar(0, "Péssima");
        }, "Deveria lançar IllegalArgumentException para nota 0");
        assertEquals("Nota deve ser entre 1 e 5 estrelas", erro.getMessage());

        assertEquals(0, temporada.getAvaliacao(), "Avaliação deveria permanecer 0");
        assertFalse(temporada.isAvaliada(), "Temporada não deveria estar marcada como avaliada");
    }

    /**
     * Testa o método avaliar() com nota acima do máximo permitido.
     * Verifica se lança IllegalArgumentException e mantém o estado não avaliado.
     */
    @Test
    void testAvaliarNotaAcimaDoMaximo() {
        Temporada temporada = new Temporada(1, 10, 2020);

        assertThrows(IllegalArgumentException.class, () -> {
            temporada.avaliar(6, "Excelente+");
        }, "Deveria lançar IllegalArgumentException para nota 6");

        assertEquals(0, temporada.getAvaliacao(), "Avaliação deveria permanecer 0");
        assertFalse(temporada.isAvaliada(), "Temporada não deveria estar marcada como avaliada");
    }

    /**
     * Testa o método avaliar() com review nulo.
     * Verifica se aceita review nulo e marca como avaliada.
     */
    @Test
    void testAvaliarReviewNulo() {
        Temporada temporada = new Temporada(1, 10, 2020);

        temporada.avaliar(3, null);

        assertEquals(3, temporada.getAvaliacao(), "Avaliação deveria ser 3");
        assertNull(temporada.getReview(), "Review deveria permanecer null");
        assertTrue(temporada.isAvaliada(), "Temporada deveria estar marcada como avaliada");
    }

    /**
     * Testa o método avaliar() com review vazio.
     * Verifica se aceita review vazio e marca como avaliada.
     */
    @Test
    void testAvaliarReviewVazio() {
        Temporada temporada = new Temporada(1, 10, 2020);

        temporada.avaliar(4, "");

        assertEquals(4, temporada.getAvaliacao(), "Avaliação deveria ser 4");
        assertEquals("", temporada.getReview(), "Review deveria ser string vazia");
        assertTrue(temporada.isAvaliada(), "Temporada deveria estar marcada como avaliada");
    }

    /**
     * Testa o método isAvaliada() em diferentes estados.
     * Verifica a transição de não avaliado para avaliado.
     */
    @Test
    void testIsAvaliada() {
        Temporada temporada = new Temporada(1, 10, 2020);

        assertFalse(temporada.isAvaliada(), "Temporada não deveria estar avaliada inicialmente");

        temporada.avaliar(2, "Regular");

        assertTrue(temporada.isAvaliada(), "Temporada deveria estar avaliada após avaliação");
    }
}