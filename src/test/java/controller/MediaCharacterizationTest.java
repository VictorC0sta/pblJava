package controller;

import model.Movie;
import model.Book;
import model.Media;
import model.Series;
import org.junit.jupiter.api.Test;
import persistence.FakeRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class MediaCharacterizationTest {

    @Test
    void registrationService_collectsAndRegistersAllMediaTypes() {
        FakeRepository repository = new FakeRepository();
        MediaController controller = new MediaController(repository);

        controller.setScanner(new Scanner(
                "Livro Caracterização\n" +
                "Autora\nEditora\nISBN-1\n2020\nDrama\nN\nS\n4\nResenha\n"));
        Book livro = controller.coletarDadosLivro();

        controller.setScanner(new Scanner(
                "Filme Caracterização\nDrama\n2021\n100\nDireção\nRoteiro\nA, B\nOriginal\nPlataforma\nS\n5\nResenha filme\n"));
        Movie filme = controller.coletarDadosFilme();

        controller.setScanner(new Scanner(
                "Série Caracterização\nDrama\n2022\n0\nA, B\nOriginal\nPlataforma\n1\n8\n2022\n3\nResenha temporada\n"));
        Series serie = controller.coletarDadosSerie();

        assertNotNull(livro);
        assertNotNull(filme);
        assertNotNull(serie);

        controller.cadastrarLivro(livro);
        controller.cadastrarFilme(filme);
        controller.cadastrarSerie(serie);

        assertEquals(3, controller.listarTodasAsMidias().size());
        assertEquals(3, repository.getUltimaListaSalva().size());
    }

    @Test
    void catalogSearchGenreAndSortingPreserveLegacyBehavior() {
        FakeRepository repository = new FakeRepository();
        Book livro = new Book("Alpha Java", "Autora", "Editora", "ISBN-1", 2020, "Drama", true);
        livro.avaliar(5, "Ótimo");
        Movie filme = new Movie("Beta Filme", "Ação", 2021, 100, "Direção", "Roteiro",
                List.of("Ator X"), "Original", "Plataforma");
        filme.avaliar(2, "Regular");
        Series serie = new Series("Gamma Série", "Drama", 2022, 0, List.of("Atriz"),
                "Original", "Plataforma");

        repository.preCarregarMidias(List.of(livro, filme, serie));
        MediaController controller = new MediaController(repository);

        assertEquals(List.of(livro), controller.buscarLivros("java", "titulo"));
        assertEquals(List.of(filme), controller.buscarFilmes("ator x", "ator"));
        assertEquals(List.of(serie), controller.buscarSeries("2022", "ano"));

        List<Media> drama = controller.filtrarPorGenero("DRAMA");
        assertEquals(List.of(livro, serie), drama);

        List<Media> melhores = controller.listarPorAvaliacao(true);
        assertEquals(livro, melhores.get(0));
        assertEquals(2, melhores.size());
    }

    @Test
    void terminalRatingPromptsAndSeriesAverageCallTheValueNota() {
        FakeRepository repository = new FakeRepository();
        MediaController controller = new MediaController(repository);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            controller.setScanner(new Scanner(
                    "Livro\nAutora\nEditora\nISBN\n2020\nDrama\nN\nS\n4\n\n"));
            controller.coletarDadosLivro();
            controller.setScanner(new Scanner(
                    "Filme\nDrama\n2020\n100\nDireção\nRoteiro\nAtor\nOriginal\nPlataforma\nS\n4\n\n"));
            controller.coletarDadosFilme();
            controller.setScanner(new Scanner(
                    "Série\nDrama\n2020\n0\nAtriz\nOriginal\nPlataforma\n1\n8\n2020\n4\n\n"));
            Series serie = controller.coletarDadosSerie();
            controller.cadastrarSerie(serie);
            serie.exibirDetalhes();
        } finally {
            System.setOut(originalOut);
        }

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Nota do livro (1-5 estrelas):"));
        assertTrue(text.contains("Nota do filme (1-5 estrelas):"));
        assertTrue(text.contains("Nota da temporada (1-5 estrelas):"));
        assertTrue(text.contains("Nota média da série 'Série':"));
        assertTrue(text.contains("Nota Média: 4.0 estrelas"));
        assertFalse(text.contains("Avaliação"));
    }
}
