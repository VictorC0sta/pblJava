package view;

import controller.MidiaController;
import model.Filme;
import model.Livro;
import model.Midia;
import model.Serie;
import java.util.List;
import java.util.Scanner;

/**
 * Classe responsável por exibir os menus secundários do sistema.
 * <p>
 * Gerencia a interação do usuário para operações de cadastro e busca de mídias.
 * </p>
 */
public class MenuSecundario {
    private final MidiaController controller;  // Controlador para operações com mídias
    private final Scanner scanner;            // Scanner para entrada de dados do usuário

    /**
     * Construtor que inicializa o menu secundário com o controlador.
     *
     * @param controller Controlador de mídias para realizar as operações
     */
    public MenuSecundario(MidiaController controller) {
        this(controller, controller.getScanner());
    }

    public MenuSecundario(MidiaController controller, Scanner scanner) {
        this.controller = controller;
        this.scanner = scanner;
    }

    /**
     * Exibe o menu de cadastro de mídias e processa a seleção do usuário.
     * <p>
     * Permite cadastrar livros, filmes ou séries de acordo com a opção selecionada.
     * </p>
     */
    public void exibirMenuCadastro() {
        System.out.println("\n=== CADASTRAR ===");
        System.out.println("1. Livro");
        System.out.println("2. Filme");
        System.out.println("3. Série");
        System.out.print("Escolha: ");

        int tipo = MenuPrincipal.lerInteiro(scanner);

        switch (tipo) {
            case 1 -> {  // Cadastro de Livro
                Livro livro = controller.coletarDadosLivro();
                if (livro != null) {
                    controller.cadastrarLivro(livro);
                }
            }
            case 2 -> {  // Cadastro de Filme
                Filme filme = controller.coletarDadosFilme();
                if (filme != null) {
                    controller.cadastrarFilme(filme);
                }
            }
            case 3 -> {  // Cadastro de Série
                Serie serie = controller.coletarDadosSerie();
                if (serie != null) {
                    controller.cadastrarSerie(serie);
                }
            }
            default -> System.out.println("Opção inválida!");
        }
    }

    /**
     * Exibe o menu de busca de mídias e processa a seleção do usuário.
     * <p>
     * Permite buscar por livros, filmes ou séries usando diferentes critérios.
     * </p>
     */
    public void exibirMenuBusca() {
        System.out.println("\n=== BUSCAR ===");
        System.out.println("1. Livros");
        System.out.println("2. Filmes");
        System.out.println("3. Séries");
        System.out.print("Escolha: ");

        int opcao = MenuPrincipal.lerInteiro(scanner);

        // Obtém os critérios de busca disponíveis para o tipo selecionado
        String[] criterios = controller.getCriteriosBusca(opcao);
        System.out.println("\nCritérios disponíveis: " + String.join(", ", criterios));
        System.out.print("Digite o critério de busca: ");
        String criterio = scanner.nextLine();

        System.out.print("Digite o termo de busca: ");
        String termo = scanner.nextLine();

        // Realiza a busca de acordo com o tipo selecionado
        List<? extends Midia> resultados = switch (opcao) {
            case 1 -> controller.buscarLivros(termo, criterio);  // Busca por livros
            case 2 -> controller.buscarFilmes(termo, criterio);  // Busca por filmes
            case 3 -> controller.buscarSeries(termo, criterio);  // Busca por séries
            default -> {
                System.out.println("Tipo inválido!");
                yield null;
            }
        };

        // Exibe os resultados se houver
        if (resultados != null) {
            controller.exibirResultadosBusca(resultados);
        }
    }
}