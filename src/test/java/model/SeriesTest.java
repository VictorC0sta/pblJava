package model;

import controller.MediaController;
import org.junit.jupiter.api.Test;
import persistence.Repository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes para a classe {@link Series}.
 * Verifica o comportamento dos métodos e construtores da classe Serie.
 */
class SeriesTest {

    /**
     * Testa o construtor da classe Serie com valores normais.
     * Verifica se todos os campos são inicializados corretamente.
     */
    @Test
    void testConstrutorValoresNormais() {
        List<String> elenco = Arrays.asList("Ator 1", "Ator 2");
        Series serie = new Series("Breaking Bad", "Drama", 2008, 2013,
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
        Series serie = criarSerieBasica();
        Season temporada = new Season(1, 10, 2008);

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
        Series serie = criarSerieBasica();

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
        Series serie = criarSerieBasica();

        assertEquals(0.0, serie.calcularAvaliacaoMedia());
    }

    /**
     * Testa o cálculo da média de avaliações com múltiplas temporadas.
     * Verifica se a média é calculada corretamente considerando apenas temporadas avaliadas.
     */
    @Test
    void testCalcularAvaliacaoMediaComTemporadas() {
        Series serie = criarSerieBasica();

        Season t1 = new Season(1, 10, 2008);
        t1.avaliar(5, "Excelente");

        Season t2 = new Season(2, 10, 2009);
        t2.avaliar(4, "Muito bom");

        Season t3 = new Season(3, 10, 2010);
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
        Series serie = criarSerieBasica();

        Season t1 = new Season(1, 10, 2008);
        t1.avaliar(5, "Excelente");

        Season t2 = new Season(2, 10, 2009);
        // Não avaliada

        serie.adicionarTemporada(t1);
        serie.adicionarTemporada(t2);

        assertEquals(5.0, serie.calcularAvaliacaoMedia());
    }

    @Test
    void testListarPorAvaliacaoIncluiSeriesComMediaDasTemporadas() {
        Series seriesWithAverageThree = criarSerieBasica();
        Season highRatedSeason = new Season(1, 10, 2020);
        highRatedSeason.avaliar(5, "Ótima");
        Season lowRatedSeason = new Season(2, 10, 2021);
        lowRatedSeason.avaliar(1, "Fraca");
        seriesWithAverageThree.adicionarTemporada(highRatedSeason);
        seriesWithAverageThree.adicionarTemporada(lowRatedSeason);

        Series unratedSeries = new Series("Sem avaliação", "Drama", 2022, 0,
                Arrays.asList("Ator"), "Sem avaliação", "Plataforma");
        Series seriesWithRatingFour = new Series("Avaliação quatro", "Drama", 2022, 0,
                Arrays.asList("Ator"), "Avaliação quatro", "Plataforma");
        Season fourRatedSeason = new Season(1, 8, 2022);
        fourRatedSeason.avaliar(4, "Boa");
        seriesWithRatingFour.adicionarTemporada(fourRatedSeason);

        MediaController controller = createController(Arrays.asList(
                seriesWithAverageThree, unratedSeries, seriesWithRatingFour), new Scanner(""));

        assertEquals(Arrays.asList(seriesWithRatingFour, seriesWithAverageThree),
                controller.listarPorAvaliacao(true),
                "A lista deve incluir séries avaliadas, ordenadas pela média das temporadas.");
    }

    @Test
    void testColetarDadosSeriePermiteZeroTemporadasAssistidas() {
        String input = "Série sem temporadas\nDrama\n2022\n0\nElenco\nOriginal\nPlataforma\n0\n";
        MediaController controller = createController(new ArrayList<>(), new Scanner(input));

        Series series = controller.coletarDadosSerie();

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
        Series serie = criarSerieBasica();

        Season t1 = new Season(1, 10, 2008);
        t1.avaliar(5, "Excelente");

        serie.adicionarTemporada(t1);

        assertDoesNotThrow(() -> serie.exibirDetalhes());
    }

    @Test
    void testExibirDetalhesComElencoNulo() {
        Series serie = new Series("Série Teste", "Gênero", 2020, 2023,
                null, "Título Original", "Plataforma");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        // caracterização: comportamento anterior lançava NullPointerException.
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            assertDoesNotThrow(serie::exibirDetalhes);
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(output.toString(StandardCharsets.UTF_8).lines()
                .anyMatch(line -> line.equals("Elenco: indisponível")));
    }

    @Test
    void testExibirDetalhesComElencoVazio() {
        Series serie = new Series("Série Teste", "Gênero", 2020, 2023,
                List.of(), "Título Original", "Plataforma");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            serie.exibirDetalhes();
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(output.toString(StandardCharsets.UTF_8).lines()
                .anyMatch(line -> line.equals("Elenco: ")));
    }

    /**
     * Testa os métodos setters da classe Serie.
     * Verifica se os valores são atribuídos corretamente.
     */
    @Test
    void testSetters() {
        Series serie = criarSerieBasica();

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
    private Series criarSerieBasica() {
        List<String> elenco = Arrays.asList("Ator 1", "Ator 2");
        return new Series("Série Teste", "Gênero", 2020, 2023,
                elenco, "Título Original", "Plataforma");
    }

    private MediaController createController(List<? extends Media> mediaList, Scanner scanner) {
        Repository repository = new Repository() {
            @Override
            public void salvar(List<Media> mediaToSave) {
            }

            @Override
            public List<Media> carregar() {
                return new ArrayList<>(mediaList);
            }
        };
        return new MediaController(repository, scanner);
    }
}