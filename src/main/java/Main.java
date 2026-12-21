import view.MenuPrincipal;

/**
 * Classe principal que inicia a aplicação.
 * <p>
 * Esta classe contém o método main que é o ponto de entrada do programa.
 * </p>
 */
public class Main {

    /**
     * Construtor padrão da classe Main.Main
     * <p>
     * Nota: Como esta classe serve apenas como ponto de entrada,
     * o construtor não precisa de implementação específica.
     * </p>
     */
    public Main() {
        // Construtor intencionalmente vazio
    }

    /**
     * Método principal que inicia a aplicação.
     * <p>
     * Cria uma instância do MenuPrincipal e inicia a exibição do menu.
     * </p>
     *
     * @param args Argumentos de linha de comando (não utilizados nesta aplicação)
     */
    public static void main(String[] args) {
        // Cria e exibe o menu principal da aplicação
        (new MenuPrincipal()).exibir();
    }
}