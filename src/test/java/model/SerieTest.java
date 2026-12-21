package model;

import controller.MidiaController;
import org.junit.jupiter.api.Test;
import persistence.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes para a classe {@link Serie}.
 * Verifica o comportamento dos métodos e construtores da classe Serie.
 */
class SerieTest {

    /**
     * Testa o construtor da classe Serie com valores normais.
     * Verifica se todos os campos são inicializados corretamente.
     */
    @Test
    void testConstrutorValoresNormais() {
        List<String> elenco = Arrays.asList("Ator 1", "Ator 2");
        Serie serie = new Serie("Breaking Bad", "Drama", 2008, 2013,
                elenco, "Breaking Bad", "Netflix");

        assertEquals("Breaking Bad", serie.getTitulo());
        assertEquals("Drama", serie.getGenero());
        assertEquals(2008, serie.getAno());
        assertEquals(2013, serie.getAnoEncerramento());
        assertEquals(elenco, serie.getElenco());
        assertEquals("Breaking Bad", serie.getTituloOriginal());
        assertEquals("Netflix", serie.getOndeAssistir());
        assertTrue(serie.getTemporadas().isEmpty());
    }

    /**
     * Testa a adição de uma temporada válida à série.
     * Verifica se a temporada é adicionada corretamente à lista de temporadas.
     */
    @Test
    void testAdicionarTemporada() {
        Serie serie = criarSerieBasica();
        Temporada temporada = new Temporada(1, 10, 2008);

        serie.adicionarTemporada(temporada);

        assertEquals(1, serie.getTemporadas().size());
        assertEquals(temporada, serie.getTemporadas().get(0));
    }

    /**
     * Testa a tentativa de adicionar uma temporada nula.
     * Verifica se uma exceção IllegalArgumentException é lançada.
     */
    @Test
    void testAdicionarTemporadaNula() {
        Serie serie = criarSerieBasica();

        assertThrows(IllegalArgumentException.class, () -> {
            serie.adicionarTemporada(null);
        });
    }

    /**
     * Testa o cálculo da média de avaliações quando não há temporadas.
     * Verifica se retorna 0.0 quando não existem temporadas avaliadas.
     */
    @Test
    void testCalcularAvaliacaoMediaSemTemporadas() {
        Serie serie = criarSerieBasica();

        assertEquals(0.0, serie.calcularAvaliacaoMedia());
    }

    /**
     * Testa o cálculo da média de avaliações com múltiplas temporadas.
     * Verifica se a média é calculada corretamente considerando apenas temporadas avaliadas.
     */
    @Test
    void testCalcularAvaliacaoMediaComTemporadas() {
        Serie serie = criarSerieBasica();

        Temporada t1 = new Temporada(1, 10, 2008);
        t1.avaliar(5, "Excelente");

        Temporada t2 = new Temporada(2, 10, 2009);
        t2.avaliar(4, "Muito bom");

        Temporada t3 = new Temporada(3, 10, 2010);
        // Não avaliada

        serie.adicionarTemporada(t1);
        serie.adicionarTemporada(t2);
        serie.adicionarTemporada(t3);

        assertEquals(4.5, serie.calcularAvaliacaoMedia());
    }

    /**
     * Testa o cálculo da média quando apenas uma temporada foi avaliada.
     * Verifica se retorna a avaliação da única temporada avaliada.
     */
    @Test
    void testCalcularAvaliacaoMediaApenasUmaTemporadaAvaliada() {
        Serie serie = criarSerieBasica();

        Temporada t1 = new Temporada(1, 10, 2008);
        t1.avaliar(5, "Excelente");

        Temporada t2 = new Temporada(2, 10, 2009);
        // Não avaliada

        serie.adicionarTemporada(t1);
        serie.adicionarTemporada(t2);

        assertEquals(5.0, serie.calcularAvaliacaoMedia());
    }

    @Test
    void testListarPorAvaliacaoIncluiSeriesComMediaDasTemporadas() {
        Serie seriesWithAverageThree = criarSerieBasica();
        Temporada highRatedSeason = new Temporada(1, 10, 2020);
        highRatedSeason.avaliar(5, "Ótima");
        Temporada lowRatedSeason = new Temporada(2, 10, 2021);
        lowRatedSeason.avaliar(1, "Fraca");
        seriesWithAverageThree.adicionarTemporada(highRatedSeason);
        seriesWithAverageThree.adicionarTemporada(lowRatedSeason);

        Serie unratedSeries = new Serie("Sem avaliação", "Drama", 2022, 0,
                Arrays.asList("Ator"), "Sem avaliação", "Plataforma");
        Serie seriesWithRatingFour = new Serie("Avaliação quatro", "Drama", 2022, 0,
                Arrays.asList("Ator"), "Avaliação quatro", "Plataforma");
        Temporada fourRatedSeason = new Temporada(1, 8, 2022);
        fourRatedSeason.avaliar(4, "Boa");
        seriesWithRatingFour.adicionarTemporada(fourRatedSeason);

        MidiaController controller = createController(Arrays.asList(
                seriesWithAverageThree, unratedSeries, seriesWithRatingFour), new Scanner(""));

        assertEquals(Arrays.asList(seriesWithRatingFour, seriesWithAverageThree),
                controller.listarPorAvaliacao(true),
                "A lista deve incluir séries avaliadas, ordenadas pela média das temporadas.");
    }

    @Test
    void testColetarDadosSeriePermiteZeroTemporadasAssistidas() {
        String input = "Série sem temporadas\nDrama\n2022\n0\nElenco\nOriginal\nPlataforma\n0\n";
        MidiaController controller = createController(new ArrayList<>(), new Scanner(input));

        Serie series = controller.coletarDadosSerie();

        assertNotNull(series, "A série deve ser criada mesmo sem temporadas assistidas.");
        assertTrue(series.getTemporadas().isEmpty(),
                "A lista de temporadas deve ficar vazia para uma série não assistida.");
    }

    /**
     * Testa a exibição de detalhes da série.
     * Verifica se o método exibirDetalhes() executa sem lançar exceções.
     */
    @Test
    void testExibirDetalhes() {
        Serie serie = criarSerieBasica();

        Temporada t1 = new Temporada(1, 10, 2008);
        t1.avaliar(5, "Excelente");

        serie.adicionarTemporada(t1);

        assertDoesNotThrow(() -> serie.exibirDetalhes());
    }

    /**
     * Testa os métodos setters da classe Serie.
     * Verifica se os valores são atribuídos corretamente.
     */
    @Test
    void testSetters() {
        Serie serie = criarSerieBasica();

        serie.setAnoEncerramento(2015);
        assertEquals(2015, serie.getAnoEncerramento());

        List<String> novoElenco = Arrays.asList("Novo Ator");
        serie.setElenco(novoElenco);
        assertEquals(novoElenco, serie.getElenco());

        serie.setTituloOriginal("Novo Título");
        assertEquals("Novo Título", serie.getTituloOriginal());

        serie.setOndeAssistir("HBO");
        assertEquals("HBO", serie.getOndeAssistir());
    }

    /**
     * Método auxiliar para criar uma série básica para testes.
     * @return Uma instância de Serie com valores padrão para testes
     */
    private Serie criarSerieBasica() {
        List<String> elenco = Arrays.asList("Ator 1", "Ator 2");
        return new Serie("Série Teste", "Gênero", 2020, 2023,
                elenco, "Título Original", "Plataforma");
    }

    private MidiaController createController(List<? extends Midia> mediaList, Scanner scanner) {
        Repository repository = new Repository() {
            @Override
            public void salvar(List<Midia> mediaToSave) {
            }

            @Override
            public List<Midia> carregar() {
                return new ArrayList<>(mediaList);
            }
        };
        return new MidiaController(repository, scanner);
    }
}