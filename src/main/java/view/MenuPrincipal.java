package view;

import controller.MidiaController;
import java.util.Scanner;

/**
 * Classe que representa o menu principal da aplicação.
 * Gerencia a navegação entre as diferentes funcionalidades do sistema.
 */
public class MenuPrincipal {
    private final MenuSecundario menuSecundario;
    private final MenuBusca menuBusca;
    private final Scanner scanner;

    /**
     * Construtor da classe MenuPrincipal.
     * Inicializa os menus secundários e o scanner para entrada de dados.
     */
    public MenuPrincipal() {
        MidiaController midiaController = new MidiaController();
        this.scanner = midiaController.getScanner();
        this.menuSecundario = new MenuSecundario(midiaController, scanner);
        this.menuBusca = new MenuBusca(midiaController, scanner);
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
