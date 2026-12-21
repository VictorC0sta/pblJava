package model;

/**
 * Representa um livro como um tipo específico de mídia que estende a classe base {@link Midia}.
 *
 * <p>Esta classe adiciona atributos específicos de livros como autor, editora, ISBN e disponibilidade física,
 * enquanto herda propriedades comuns de mídia da classe pai.</p>
 *
 * <p>Inclui métodos para exibir detalhes do livro e gerenciar informações específicas.</p>
 */
public class Livro extends Midia {
    private String autor;         // Autor do livro
    private String editora;       // Editora/publicadora do livro
    private String isbn;          // Número ISBN (identificador único)
    private boolean possuiExemplar; // Indica se existe um exemplar físico disponível

    /**
     * Construtor vazio necessário para desserialização do Gson.
     *
     * <p>Observação: Este construtor não deve ser usado diretamente no código da aplicação.
     * Existe principalmente para suportar a desserialização JSON.</p>
     */
    /**
     * Construtor principal para criar uma nova instância de Livro.
     *
     * @param titulo           Título do livro (não pode ser vazio ou nulo)
     * @param autor            Autor do livro
     * @param editora          Editora do livro
     * @param isbn             Número ISBN (International Standard Book Number)
     * @param anoPublicacao    Ano de publicação (deve ser válido)
     * @param genero           Gênero do livro
     * @param possuiExemplar   Indica se existe um exemplar físico disponível
     *
     * @throws IllegalArgumentException se o título for nulo/vazio ou o ano de publicação for inválido
     */
    public Livro(String titulo, String autor, String editora, String isbn,
                 int anoPublicacao, String genero, boolean possuiExemplar) {
        super(titulo, genero, anoPublicacao);
        this.autor = autor;
        this.editora = editora;
        this.isbn = isbn;
        this.possuiExemplar = possuiExemplar;
    }

    // --- Getters e Setters ---

    /**
     * Obtém o autor do livro.
     *
     * @return Nome do autor como String
     */
    public String getAutor() {
        return autor;
    }

    /**
     * Define o autor do livro.
     *
     * @param autor Nome do autor (pode ser nulo)
     */
    public void setAutor(String autor) {
        this.autor = autor;
    }

    /**
     * Obtém a editora do livro.
     *
     * @return Nome da editora como String
     */
    public String getEditora() {
        return editora;
    }

    /**
     * Define a editora do livro.
     *
     * @param editora Nome da editora (pode ser nulo)
     */
    public void setEditora(String editora) {
        this.editora = editora;
    }

    /**
     * Obtém o ISBN (International Standard Book Number) do livro.
     *
     * @return ISBN como String
     */
    public String getIsbn() {
        return isbn;
    }

    /**
     * Define o ISBN (International Standard Book Number) do livro.
     *
     * @param isbn Identificador ISBN único (pode ser nulo)
     */
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    /**
     * Verifica se existe um exemplar físico do livro disponível.
     *
     * @return true se existir um exemplar físico, false caso contrário
     */
    public boolean isPossuiExemplar() {
        return possuiExemplar;
    }

    /**
     * Define a disponibilidade do exemplar físico do livro.
     *
     * @param possuiExemplar true se existir um exemplar físico, false caso contrário
     */
    public void setPossuiExemplar(boolean possuiExemplar) {
        this.possuiExemplar = possuiExemplar;
    }

    // --- Métodos Sobrescritos ---

    /**
     * Exibe detalhes completos sobre o livro de forma formatada.
     *
     * <p>Mostra tanto propriedades herdadas de mídia quanto informações específicas do livro,
     * incluindo status de leitura e avaliação se o livro foi consumido.</p>
     *
     * <p>O formato de saída inclui:
     * <ul>
     *   <li>Informações básicas (título, autor, editora)</li>
     *   <li>Detalhes de publicação (ISBN, ano, gênero)</li>
     *   <li>Disponibilidade de exemplar físico</li>
     *   <li>Status de leitura e avaliação (se consumido)</li>
     * </ul>
     * </p>
     */
    @Override
    public void exibirDetalhes() {
        // Cabeçalho do livro
        System.out.println("=== Detalhes do Livro ===");

        // Informações básicas
        System.out.println("Título: " + getTitulo());
        System.out.println("Autor: " + autor);
        System.out.println("Editora: " + editora);
        System.out.println("ISBN: " + isbn);
        System.out.println("Ano de Publicação: " + getAno());
        System.out.println("Gênero: " + getGenero());

        // Disponibilidade física
        System.out.println("Possui Exemplar: " + (possuiExemplar ? "Sim" : "Não"));

        // Status de leitura
        System.out.println("Lido: " + (isConsumido() ? "Sim" : "Não"));

        // Detalhes de avaliação se consumido
        if (isConsumido()) {
            System.out.println("Avaliação: " + getAvaliacao() + " estrelas");
            System.out.println("Review: " + getReview());
            System.out.println("Data de Leitura: " + getDataConsumido());
        }

        // Rodapé separador
        System.out.println("-----------------------------");
    }
}
