package controller;

import model.Movie;
import model.Book;
import model.Media;
import model.Series;
import persistence.MediaRepositoryGson;
import persistence.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Fachada das operações de cadastro, busca e listagem de mídias.
 */
public class MediaController {
    private static final String NOME_ARQUIVO_DADOS = "midias_app_data.json";

    private final MediaRegistrationService registrationService;
    private final MediaCatalogService catalogService;

    public MediaController(Scanner scanner) {
        this(new MediaRepositoryGson(NOME_ARQUIVO_DADOS), scanner);
    }

    public MediaController(Repository repository) {
        this(repository, new Scanner(System.in));
    }

    public static MediaController criarComScanner(Scanner scanner) {
        return new MediaController(scanner);
    }

    public MediaController(Repository repository, Scanner scanner) {
        Objects.requireNonNull(repository, "Repositório não pode ser nulo.");
        List<Media> midias = repository.carregar();
        if (midias == null) {
            midias = new ArrayList<>();
            System.err.println("MediaController: Repositório retornou lista nula ao carregar. Iniciando com lista vazia.");
        }
        this.registrationService = new MediaRegistrationService(midias, repository, scanner);
        this.catalogService = new MediaCatalogService(midias);
    }

    public void setScanner(Scanner scanner) {
        registrationService.setScanner(scanner);
    }

    public Scanner getScanner() {
        return registrationService.getScanner();
    }

    public void cadastrarLivro(Book livro) {
        registrationService.cadastrarLivro(livro);
    }

    public void cadastrarFilme(Movie filme) {
        registrationService.cadastrarFilme(filme);
    }

    public void cadastrarSerie(Series serie) {
        registrationService.cadastrarSerie(serie);
    }

    public Book coletarDadosLivro() {
        return registrationService.coletarDadosLivro();
    }

    public Movie coletarDadosFilme() {
        return registrationService.coletarDadosFilme();
    }

    public Series coletarDadosSerie() {
        return registrationService.coletarDadosSerie();
    }

    public String[] getCriteriosBusca(int tipoMidia) {
        return catalogService.getCriteriosBusca(tipoMidia);
    }

    public List<Book> buscarLivros(String termo, String tipoBusca) {
        return catalogService.buscarLivros(termo, tipoBusca);
    }

    public List<Movie> buscarFilmes(String termo, String tipoBusca) {
        return catalogService.buscarFilmes(termo, tipoBusca);
    }

    public List<Series> buscarSeries(String termo, String tipoBusca) {
        return catalogService.buscarSeries(termo, tipoBusca);
    }

    public void exibirResultadosBusca(List<? extends Media> resultados) {
        catalogService.exibirResultadosBusca(resultados);
    }

    public List<Media> listarPorAvaliacao(boolean melhorAvaliados) {
        return catalogService.listarPorAvaliacao(melhorAvaliados);
    }

    public List<Media> filtrarPorGenero(String genero) {
        return catalogService.filtrarPorGenero(genero);
    }

    public List<Media> listarTodasAsMidias() {
        return catalogService.listarTodasAsMidias();
    }
}
