package controller;

import model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.FakeRepository;
import persistence.Repository;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de teste para {@link MidiaController}.
 *
 * <p>Esta classe testa os principais métodos do controlador de mídia, incluindo:</p>
 * <ul>
 *   <li>Cadastro de diferentes tipos de mídia (Livro, Filme, Série)</li>
 *   <li>Métodos de busca e filtragem</li>
 *   <li>Interação com o repositório de dados</li>
 *   <li>Tratamento de entrada do usuário</li>
 * </ul>
 *
 * <p>Utiliza um {@link FakeRepository} para simular o acesso a dados sem depender
 * de um sistema de arquivos real ou banco de dados.</p>
 */
class MidiaControllerTest {

    private FakeRepository fakeRepository;
    private MidiaController midiaController;
    private Scanner testScanner;
    private final InputStream originalSystemIn = System.in;

    /**
     * Configura o ambiente de teste antes de cada método de teste.
     *
     * <p>Inicializa um novo {@link FakeRepository} e um {@link MidiaController}
     * com esse repositório. Também configura um Scanner padrão para entrada de dados.</p>
     */
    @BeforeEach
    void setUp() {
        fakeRepository = new FakeRepository();
        midiaController = new MidiaController(fakeRepository);
        midiaController.setScanner(new Scanner(System.in));
    }

    /**
     * Limpa o ambiente de teste após cada método de teste.
     *
     * <p>Restaura o System.in original e fecha o Scanner de teste se foi utilizado.</p>
     */
    @AfterEach
    void tearDown() {
        System.setIn(originalSystemIn);
        if (testScanner != null) {
            testScanner.close();
        }
    }

    /**
     * Simula entrada do usuário para testes que envolvem leitura de dados.
     *
     * @param data String contendo a entrada simulada, com campos separados por quebras de linha
     */
    private void provideInput(String data) {
        System.setIn(new ByteArrayInputStream(data.getBytes()));
        testScanner = new Scanner(System.in);
        if (this.midiaController != null) {
            this.midiaController.setScanner(testScanner);
        }
    }

    /**
     * Testa o comportamento do construtor quando o repositório retorna null.
     *
     * <p>Verifica se o controller inicializa corretamente com uma lista vazia
     * quando não há dados para carregar.</p>
     */
    @Test
    void constructor_whenRepositoryCarregarReturnsNull_initializesEmptyMidiasList() {
        fakeRepository.preCarregarMidias(null);
        MidiaController newController = new MidiaController(fakeRepository);
        assertNotNull(newController.listarTodasAsMidias(),
                "A lista de mídias não deveria ser nula.");
        assertTrue(newController.listarTodasAsMidias().isEmpty(),
                "A lista de mídias deveria estar vazia.");
    }

    /**
     * Testa o comportamento do construtor quando o repositório retorna uma lista pré-carregada.
     *
     * <p>Verifica se o controller utiliza corretamente os dados carregados do repositório.</p>
     */
    @Test
    void constructor_whenRepositoryCarregarReturnsList_usesLoadedList() {
        List<Midia> preloadedMidias = new ArrayList<>(Arrays.asList(
                new Livro("T1", "A1", "E1", "I1", 2000, "G1", true)));
        fakeRepository.preCarregarMidias(preloadedMidias);
        MidiaController newController = new MidiaController(fakeRepository);

        assertEquals(1, newController.listarTodasAsMidias().size());
        assertEquals("T1", newController.listarTodasAsMidias().get(0).getTitulo());
    }

    /**
     * Testa o cadastro de um livro válido.
     *
     * <p>Verifica se o livro é adicionado à lista interna do controller e se
     * o repositório é chamado para persistir os dados.</p>
     */
    @Test
    void cadastrarLivro_withValidLivro_addsToListAndCallsRepositorySalvar() {
        Livro livro = new Livro("O Pequeno Príncipe", "Antoine de Saint-Exupéry",
                "Editora X", "978-3-16-148410-0", 1943, "Fábula", true);
        fakeRepository.resetFlagsDeTeste();

        midiaController.cadastrarLivro(livro);

        assertTrue(fakeRepository.foiSalvarChamado(),
                "Repository.salvar() deveria ter sido chamado.");
        List<Midia> midiasSalvasNoRepo = fakeRepository.getUltimaListaSalva();
        assertNotNull(midiasSalvasNoRepo);
        assertEquals(1, midiasSalvasNoRepo.size(),
                "O repositório deveria ter uma mídia salva.");
        assertTrue(midiasSalvasNoRepo.contains(livro),
                "O livro cadastrado deveria estar na lista salva pelo repositório.");
    }

    /**
     * Testa o cadastro de um livro nulo.
     *
     * <p>Verifica se o controller não adiciona itens nulos à lista e não chama
     * o repositório para salvar dados inválidos.</p>
     */
    @Test
    void cadastrarLivro_withNullLivro_doesNotAddOrCallSalvar() {
        fakeRepository.resetFlagsDeTeste();
        midiaController.cadastrarLivro(null);

        assertFalse(fakeRepository.foiSalvarChamado(),
                "Repository.salvar() NÃO deveria ter sido chamado.");
        assertTrue(midiaController.listarTodasAsMidias().isEmpty(),
                "A lista de mídias no controller deveria permanecer vazia.");
    }

    /**
     * Testa a coleta de dados para um livro com entrada válida.
     *
     * <p>Simula a entrada do usuário e verifica se os dados são coletados
     * e convertidos corretamente em um objeto Livro.</p>
     */
    @Test
    void buscarLivros_byTitulo_returnsMatchingLivrosFromPreloadedData() {
        Livro l1 = new Livro("Java Como Programar", "Deitel", "Prentice Hall",
                "1", 2020, "Programação", true);
        Livro l2 = new Livro("Clean Code", "Robert Martin", "Alta Books",
                "2", 2008, "Programação", true);
        Livro l3 = new Livro("Outro Livro Java", "Autor X", "Editora Y",
                "3", 2021, "Java", true);
        Filme f1 = new Filme("Filme Java", "Ação", 2022, 120, "D", "R",
                List.of("A"), "OJ", "P");

        fakeRepository.preCarregarMidias(Arrays.asList(l1, l2, l3, f1));
        MidiaController controllerParaBusca = new MidiaController(fakeRepository);

        List<Livro> resultados = controllerParaBusca.buscarLivros("Java", "titulo");
        assertEquals(2, resultados.size(),
                "Deveria encontrar 2 livros com 'Java' no título.");
        assertTrue(resultados.contains(l1));
        assertTrue(resultados.contains(l3));
    }

    /**
     * Testa a filtragem de mídias por gênero.
     *
     * <p>Verifica se o método retorna todas as mídias do gênero especificado,
     * ordenadas alfabeticamente pelo título.</p>
     */
    @Test
    void filtrarPorGenero_returnsMatchingAndSortedMidiasFromPreloadedData() {
        Livro l1 = new Livro("Alpha Livro Drama", "A1", "E1", "I1",
                2000, "Drama", true);
        Filme f1 = new Filme("Beta Filme Drama", "Drama", 2001, 120,
                "D1", "R1", List.of("At1"), "OF1", "P1");
        Serie s1 = new Serie("Gamma Serie Ação", "Ação", 2002, 0,
                List.of("At2"), "OS1", "P2");

        fakeRepository.preCarregarMidias(Arrays.asList(l1, f1, s1));
        MidiaController controllerParaFiltragem = new MidiaController(fakeRepository);

        List<Midia> resultados = controllerParaFiltragem.filtrarPorGenero("Drama");
        assertEquals(2, resultados.size(),
                "Deveria encontrar 2 mídias do gênero Drama.");
        assertEquals("Alpha Livro Drama", resultados.get(0).getTitulo(),
                "Resultados deveriam ser ordenados por título.");
        assertEquals("Beta Filme Drama", resultados.get(1).getTitulo());
    }
}