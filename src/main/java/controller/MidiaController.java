package controller;

import model.Filme;
import model.Livro;
import model.Midia;
import model.Serie;
import persistence.MidiaRepositoryGson;
import persistence.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Fachada das operações de cadastro, busca e listagem de mídias.
 */
public class MidiaController {
    private static final String NOME_ARQUIVO_DADOS = "midias_app_data.json";
    private static final Scanner SYSTEM_SCANNER = new Scanner(System.in);

    private final MidiaRegistrationService registrationService;
    private final MidiaCatalogService catalogService;

    public MidiaController() {
        this(new MidiaRepositoryGson(NOME_ARQUIVO_DADOS), SYSTEM_SCANNER);
    }

    public MidiaController(Repository repository) {
        this(repository, SYSTEM_SCANNER);
    }

    public static MidiaController criarComScanner(Scanner scanner) {
        return new MidiaController(new MidiaRepositoryGson(NOME_ARQUIVO_DADOS), scanner);
    }

    public MidiaController(Repository repository, Scanner scanner) {
        Objects.requireNonNull(repository, "Repositório não pode ser nulo.");
        List<Midia> midias = repository.carregar();
        if (midias == null) {
            midias = new ArrayList<>();
            System.err.println("MidiaController: Repositório retornou lista nula ao carregar. Iniciando com lista vazia.");
        }
        this.registrationService = new MidiaRegistrationService(midias, repository, scanner);
        this.catalogService = new MidiaCatalogService(midias);
    }

    public void setScanner(Scanner scanner) {
        registrationService.setScanner(scanner);
    }

    public Scanner getScanner() {
        return registrationService.getScanner();
    }

    public void cadastrarLivro(Livro livro) {
        registrationService.cadastrarLivro(livro);
    }

    public void cadastrarFilme(Filme filme) {
        registrationService.cadastrarFilme(filme);
    }

    public void cadastrarSerie(Serie serie) {
        registrationService.cadastrarSerie(serie);
    }

    public Livro coletarDadosLivro() {
        return registrationService.coletarDadosLivro();
    }

    public Filme coletarDadosFilme() {
        return registrationService.coletarDadosFilme();
    }

    public Serie coletarDadosSerie() {
        return registrationService.coletarDadosSerie();
    }

    public String[] getCriteriosBusca(int tipoMidia) {
        return catalogService.getCriteriosBusca(tipoMidia);
    }

    public List<Livro> buscarLivros(String termo, String tipoBusca) {
        return catalogService.buscarLivros(termo, tipoBusca);
    }

    public List<Filme> buscarFilmes(String termo, String tipoBusca) {
        return catalogService.buscarFilmes(termo, tipoBusca);
    }

    public List<Serie> buscarSeries(String termo, String tipoBusca) {
        return catalogService.buscarSeries(termo, tipoBusca);
    }

    public void exibirResultadosBusca(List<? extends Midia> resultados) {
        catalogService.exibirResultadosBusca(resultados);
    }

    public List<Midia> listarPorAvaliacao(boolean melhorAvaliados) {
        return catalogService.listarPorAvaliacao(melhorAvaliados);
    }

    public List<Midia> filtrarPorGenero(String genero) {
        return catalogService.filtrarPorGenero(genero);
    }

    public List<Midia> listarTodasAsMidias() {
        return catalogService.listarTodasAsMidias();
    }
}
