package model;

/**
 * Representa uma temporada de uma série, contendo informações sobre seus episódios e avaliações.
 *
 * <p>Esta classe armazena os dados essenciais de uma temporada, incluindo:</p>
 * <ul>
 *   <li>Número da temporada</li>
 *   <li>Quantidade de episódios</li>
 *   <li>Ano de lançamento</li>
 *   <li>Avaliação e review (opcional)</li>
 * </ul>
 */
public class Temporada {
    private int numero;               // Número sequencial da temporada (1ª, 2ª, etc.)
    private int quantidadeEpisodios;  // Total de episódios na temporada
    private int ano;                  // Ano de lançamento da temporada
    private int avaliacao;            // Nota de avaliação (0 a 5)
    private String review;            // Comentário/avaliação textual (opcional)

    /**
     * Construtor vazio necessário para desserialização do Gson.
     *
     * <p>Este construtor é usado automaticamente pelo Gson quando cria objetos a partir de JSON.
     * Não deve ser usado diretamente no código da aplicação.</p>
     */
    public Temporada() {
        // Construtor vazio intencional para desserialização
    }

    /**
     * Construtor principal para criar uma nova temporada.
     *
     * @param numero Número da temporada (deve ser positivo)
     * @param quantidadeEpisodios Quantidade de episódios (deve ser positiva)
     * @param ano Ano de lançamento (deve ser válido)
     */
    public Temporada(int numero, int quantidadeEpisodios, int ano) {
        this.numero = numero;
        this.quantidadeEpisodios = quantidadeEpisodios;
        this.ano = ano;
        this.avaliacao = 0; // Temporada inicia não avaliada
    }

    // --- Getters e Setters ---

    /**
     * Obtém o número da temporada.
     *
     * @return Número sequencial da temporada (1 para 1ª temporada, etc.)
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Define o número da temporada.
     *
     * @param numero Número sequencial (deve ser positivo)
     */
    public void setNumero(int numero) {
        this.numero = numero;
    }

    /**
     * Obtém a quantidade de episódios da temporada.
     *
     * @return Número total de episódios
     */
    public int getQuantidadeEpisodios() {
        return quantidadeEpisodios;
    }

    /**
     * Define a quantidade de episódios da temporada.
     *
     * @param quantidadeEpisodios Total de episódios (deve ser positivo)
     */
    public void setQuantidadeEpisodios(int quantidadeEpisodios) {
        this.quantidadeEpisodios = quantidadeEpisodios;
    }

    /**
     * Obtém o ano de lançamento da temporada.
     *
     * @return Ano de lançamento
     */
    public int getAno() {
        return ano;
    }

    /**
     * Define o ano de lançamento da temporada.
     *
     * @param ano Ano de lançamento (deve ser válido)
     */
    public void setAno(int ano) {
        this.ano = ano;
    }

    /**
     * Obtém a avaliação da temporada.
     *
     * @return Nota de avaliação (0 a 5), onde 0 significa não avaliada
     */
    public int getAvaliacao() {
        return avaliacao;
    }

    /**
     * Define a avaliação da temporada.
     *
     * @param avaliacao Nota de avaliação (0 a 5)
     */
    public void setAvaliacao(int avaliacao) {
        this.avaliacao = avaliacao;
    }

    /**
     * Obtém o review/avaliação textual da temporada.
     *
     * @return Comentário sobre a temporada (pode ser null se não existir)
     */
    public String getReview() {
        return review;
    }

    /**
     * Define o review/avaliação textual da temporada.
     *
     * @param review Comentário sobre a temporada (pode ser null)
     */
    public void setReview(String review) {
        this.review = review;
    }

    // --- Métodos de Comportamento ---

    /**
     * Verifica se a temporada foi avaliada.
     *
     * @return true se a temporada possui avaliação (nota > 0), false caso contrário
     */
    public boolean isAvaliada() {
        return avaliacao > 0;
    }

    /**
     * Avalia a temporada com uma nota e comentário.
     *
     * @param avaliacao Nota de 1 a 5 estrelas
     * @param review Comentário/avaliação textual (opcional, pode ser null)
     * @throws IllegalArgumentException Se a avaliação estiver fora do intervalo válido (1-5)
     */
    public void avaliar(int avaliacao, String review) {
        if (avaliacao < 1 || avaliacao > 5) {
            throw new IllegalArgumentException("Avaliação deve ser entre 1 e 5 estrelas");
        }
        this.avaliacao = avaliacao;
        this.review = review;
    }
}