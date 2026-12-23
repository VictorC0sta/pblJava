package view;

import controller.MediaController;

import java.util.Scanner;

/**
 * Classe que representa o menu principal da aplicação.
 * Gerencia a navegação entre as diferentes funcionalidades do sistema.
 */
public class MainMenu {
    private final SecondaryMenu menuSecundario;
    private final SearchMenu menuBusca;
    private final Scanner scanner;

    /**
     * Construtor da classe MainMenu.
     * Inicializa os menus secundários e o scanner para entrada de dados.
     */
    public MainMenu() {
        this(new Scanner(System.in));
    }

    /**
     * Cria os menus usando o scanner recebido do chamador.
     *
     * @param scanner scanner compartilhado pelos menus e pelo controlador
     */
    public MainMenu(Scanner scanner) {
        this.scanner = java.util.Objects.requireNonNull(scanner, "Scanner não pode ser nulo.");
        MediaController midiaController = new MediaController(scanner);
        this.menuSecundario = new SecondaryMenu(midiaController, scanner);
        this.menuBusca = new SearchMenu(midiaController, scanner);
    }

    /**
     * Exibe o menu principal e gerência a navegação entre as opções.
     * O menu fica em loop até que o usuário escolha a opção de sair.
     */
    public void exibir() {
        while (true) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1. Cadastrar Mídia");
            System.out.println("2. Buscar Mídia");
            System.out.println("3. Filtrar Mídias");
            System.out.println("0. Sair");
            System.out.print("Escolha: ");

            int opcao = lerInteiro(scanner);

            switch (opcao) {
                case 1 -> menuSecundario.exibirMenuCadastro();
                case 2 -> menuSecundario.exibirMenuBusca();
                case 3 -> menuBusca.exibirFiltros();
                case 0 -> {
                    System.out.println("Saindo...");
                    return;
                }
                default -> System.out.println("Opção inválida!");
            }
        }
    }

    static int lerInteiro(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida. Digite um número inteiro: ");
            }
        }
    }
}
