package view;

import controller.MidiaController;
import model.Midia;
import java.util.List;
import java.util.Scanner;

/**
 * Classe responsável por exibir o menu de busca e filtros de mídias.
 *
 * <p>Oferece funcionalidades para:</p>
 * <ul>
 *   <li>Filtrar mídias por gênero</li>
 *   <li>Listar mídias melhor avaliadas</li>
 *   <li>Listar mídias pior avaliadas</li>
 * </ul>
 *
 * <p>Utiliza um {@link MidiaController} para processar as operações e um {@link Scanner}
 * para interação com o usuário via console.</p>
 */
public class MenuBusca {
    private final MidiaController controller; // Controlador para operações de mídia
    private final Scanner scanner;           // Scanner para entrada do usuário

    /**
     * Construtor que inicializa o menu com o controlador de mídia.
     *
     * @param controller Instância do controlador de mídia (não pode ser nulo)
     */
    public MenuBusca(MidiaController controller) {
        this(controller, controller.getScanner());
    }

    public MenuBusca(MidiaController controller, Scanner scanner) {
        this.controller = controller;
        this.scanner = scanner;
    }

    /**
     * Exibe o menu principal de filtros e redireciona para a opção selecionada.
     *
     * <p>Mostra as seguintes opções:</p>
     * <ol>
     *   <li>Filtrar por gênero</li>
     *   <li>Listar melhor avaliados</li>
     *   <li>Listar pior avaliados</li>
     * </ol>
     *
     * <p>Trata entradas inválidas exibindo mensagem de erro.</p>
     */
    public void exibirFiltros() {
        System.out.println("\n=== FILTRAR MÍDIAS ===");
        System.out.println("1. Por Gênero");
        System.out.println("2. Melhor Avaliados");
        System.out.println("3. Pior Avaliados");
        System.out.print("Escolha: ");

        int opcao = MenuPrincipal.lerInteiro(scanner);

        switch (opcao) {
            case 1 -> filtrarPorGenero();
            case 2 -> listarMelhorAvaliados();
            case 3 -> listarPiorAvaliados();
            default -> System.out.println("Opção inválida!");
        }
    }

    /**
     * Filtra mídias por gênero específico.
     *
     * <p>Solicita ao usuário um gênero e exibe todas as mídias que pertencem
     * a esse gênero, ordenadas alfabeticamente pelo título.</p>
     */
    private void filtrarPorGenero() {
        System.out.print("Digite o gênero: ");
        String genero = scanner.nextLine();
        List<Midia> resultados = controller.filtrarPorGenero(genero);
        controller.exibirResultadosBusca(resultados);
    }

    /**
     * Lista as mídias melhor avaliadas em ordem decrescente de avaliação.
     *
     * <p>Exibe primeiro as mídias com avaliação 5 estrelas, depois 4, e assim por diante.</p>
     */
    private void listarMelhorAvaliados() {
        List<Midia> resultados = controller.listarPorAvaliacao(true);
        controller.exibirResultadosBusca(resultados);
    }

    /**
     * Lista as mídias pior avaliadas em ordem crescente de avaliação.
     *
     * <p>Exibe primeiro as mídias com avaliação 1 estrela, depois 2, e assim por diante.</p>
     */
    private void listarPiorAvaliados() {
        List<Midia> resultados = controller.listarPorAvaliacao(false);
        controller.exibirResultadosBusca(resultados);
    }
}