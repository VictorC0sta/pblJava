package model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de teste para a classe abstrata {@link Media}.
 *
 * <p>Utiliza uma implementação mock concreta para testar os métodos e comportamentos
 * da classe base Midia.</p>
 *
 * <p>Cobre os seguintes aspectos:</p>
 * <ul>
 *   <li>Validação do construtor</li>
 *   <li>Métodos de avaliação</li>
 *   <li>Getters e setters</li>
 *   <li>Comportamento do método exibirDetalhes()</li>
 * </ul>
 */
class MediaTest {

    /**
     * Implementação concreta de Midia para fins de teste.
     *
     * <p>Fornece uma implementação vazia do método abstrato exibirDetalhes()
     * permitindo testar os outros métodos da classe base.</p>
     */
    private static class MidiaMock extends Media {
        /**
         * Construtor que repassa os parâmetros para a classe base.
         */
        public MidiaMock(String titulo, String genero, int ano) {
            super(titulo, genero, ano);
        }

        /**
         * Implementação vazia do método abstrato.
         */
        @Override
        public void exibirDetalhes() {
            // Implementação intencionalmente vazia para teste
        }
    }

    /**
     * Testa o construtor com valores normais.
     *
     * <p>Verifica se os valores são corretamente armazenados e se os campos
     * opcionais são inicializados com valores padrão.</p>
     */
    @Test
    void testConstrutorValoresNormais() {
        Media midia = new MidiaMock("Interestelar", "Ficção Científica", 2014);

        // Verifica valores obrigatórios
        assertEquals("Interestelar", midia.getTitulo());
        assertEquals("Ficção Científica", midia.getGenero());
        assertEquals(2014, midia.getAno());

        // Verifica valores padrão
        assertFalse(midia.isConsumido());
        assertEquals(0, midia.getAvaliacao());
        assertNull(midia.getReview());
        assertNull(midia.getDataConsumido());
    }

    /**
     * Testa o construtor com título inválido (vazio).
     *
     * <p>Verifica se lança IllegalArgumentException quando o título é vazio.</p>
     */
    @Test
    void testConstrutorTituloInvalido() {
        assertThrows(IllegalArgumentException.class, () -> {
            new MidiaMock("", "Gênero", 2020);
        });
    }

    /**
     * Testa o construtor com ano inválido (futuro distante).
     *
     * <p>Verifica se lança IllegalArgumentException quando o ano é inválido.</p>
     */
    @Test
    void testConstrutorAnoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> {
            new MidiaMock("Título", "Gênero", 21000);
        });
    }

    /**
     * Testa o método avaliar() com valores válidos.
     *
     * <p>Verifica se os campos são atualizados corretamente e se a data
     * de consumo é definida como a data atual.</p>
     */
    @Test
    void testAvaliar() {
        Media midia = new MidiaMock("Título", "Gênero", 2020);
        midia.avaliar(4, "Muito bom");

        // Verifica atualização dos campos
        assertTrue(midia.isConsumido());
        assertEquals(4, midia.getAvaliacao());
        assertEquals("Muito bom", midia.getReview());
        assertEquals(LocalDate.now(), midia.getDataConsumido());
    }

    /**
     * Testa o método avaliar() com notas inválidas.
     *
     * <p>Verifica se lança IllegalArgumentException para valores fora
     * do intervalo permitido (1-5).</p>
     */
    @Test
    void testAvaliarNotaInvalida() {
        Media midia = new MidiaMock("Título", "Gênero", 2020);

        // Testa nota acima do máximo
        IllegalArgumentException acimaDoMaximo = assertThrows(IllegalArgumentException.class, () -> {
            midia.avaliar(6, "Excelente");
        });
        assertEquals("Nota deve ser entre 1 e 5", acimaDoMaximo.getMessage());

        // Testa nota abaixo do mínimo
        assertThrows(IllegalArgumentException.class, () -> {
            midia.avaliar(0, "Ruim");
        });
    }

    /**
     * Testa os métodos setters da classe.
     *
     * <p>Verifica se cada setter atualiza corretamente o valor do campo correspondente.</p>
     */
    @Test
    void testSetters() {
        Media midia = new MidiaMock("Título", "Gênero", 2020);

        // Testa cada setter individualmente
        midia.setConsumido(true);
        assertTrue(midia.isConsumido());

        midia.setAvaliacao(3);
        assertEquals(3, midia.getAvaliacao());

        midia.setReview("Review teste");
        assertEquals("Review teste", midia.getReview());

        LocalDate data = LocalDate.of(2023, 1, 1);
        midia.setDataConsumido(data);
        assertEquals(data, midia.getDataConsumido());
    }

    /**
     * Testa o método exibirDetalhes() da implementação mock.
     *
     * <p>Verifica apenas que o método não lança exceções, já que a implementação
     * concreta é responsabilidade das classes filhas.</p>
     */
    @Test
    void testExibirDetalhesNaoLancaExcecao() {
        Media midia = new MidiaMock("Título", "Gênero", 2020);
        assertDoesNotThrow(() -> midia.exibirDetalhes());
    }
}
