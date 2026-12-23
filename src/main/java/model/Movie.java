package model;

import java.util.List;

/**
 * Classe que representa um filme, que é um tipo específico de mídia.
 *
 * <p>Extende a classe {@link Media} e adiciona atributos específicos de filmes,
 * como duração, direção, elenco, etc.</p>
 *
 * <p>Implementa o método {@link #exibirDetalhes()} para mostrar informações
 * específicas do filme no console.</p>
 */
public class Movie extends Media {
    private int duracao; // Em minutos
    private String direcao;
    private String roteiro;
    private List<String> elenco; // Lista de nomes do elenco principal
    private String tituloOriginal; // Título no idioma original
    private String ondeAssistir; // Plataforma/streaming onde está disponível

    /**
     * Construtor vazio necessário para a desserialização do Gson.
     *
     * <p>Não deve ser usado diretamente, apenas pelo framework Gson.</p>
     */

    /**
     * Construtor principal para criar um novo filme.
     *
     * @param titulo Título do filme (não pode ser vazio)
     * @param genero Gênero do filme
     * @param ano Ano de lançamento
     * @param duracao Duração em minutos (deve ser positivo)
     * @param direcao Nome do diretor
     * @param roteiro Nome do roteirista
     * @param elenco Lista de atores principais
     * @param tituloOriginal Título original no idioma de origem
     * @param ondeAssistir Plataforma onde o filme está disponível
     */
    public Movie(String titulo, String genero, int ano, int duracao,
                 String direcao, String roteiro, List<String> elenco,
                 String tituloOriginal, String ondeAssistir) {
        super(titulo, genero, ano);
        this.duracao = duracao;
        this.direcao = direcao;
        this.roteiro = roteiro;
        this.elenco = elenco;
        this.tituloOriginal = tituloOriginal;
        this.ondeAssistir = ondeAssistir;
    }

    // --- Getters e Setters ---

    /**
     * @return Duração do filme em minutos
     */
    public int getDuracao() {
        return duracao;
    }

    /**
     * Define a duração do filme.
     * @param duracao Duração em minutos (deve ser positivo)
     */
    public void setDuracao(int duracao) {
        this.duracao = duracao;
    }

    /**
     * @return Nome do diretor do filme
     */
    public String getDirecao() {
        return direcao;
    }

    /**
     * Define o diretor do filme.
     * @param direcao Nome do diretor
     */
    public void setDirecao(String direcao) {
        this.direcao = direcao;
    }

    /**
     * @return Nome do roteirista do filme
     */
    public String getRoteiro() {
        return roteiro;
    }

    /**
     * Define o roteirista do filme.
     * @param roteiro Nome do roteirista
     */
    public void setRoteiro(String roteiro) {
        this.roteiro = roteiro;
    }

    /**
     * @return Lista de nomes do elenco principal
     */
    public List<String> getElenco() {
        return elenco;
    }

    /**
     * Define o elenco principal do filme.
     * @param elenco Lista de nomes dos atores
     */
    public void setElenco(List<String> elenco) {
        this.elenco = elenco;
    }

    /**
     * @return Título original do filme no idioma de origem
     */
    public String getTituloOriginal() {
        return tituloOriginal;
    }

    /**
     * Define o título original do filme.
     * @param tituloOriginal Título no idioma original
     */
    public void setTituloOriginal(String tituloOriginal) {
        this.tituloOriginal = tituloOriginal;
    }

    /**
     * @return Nome da plataforma/streaming onde o filme está disponível
     */
    public String getOndeAssistir() {
        return ondeAssistir;
    }

    /**
     * Define onde o filme pode ser assistido.
     * @param ondeAssistir Nome da plataforma/streaming
     */
    public void setOndeAssistir(String ondeAssistir) {
        this.ondeAssistir = ondeAssistir;
    }

    // --- Métodos sobrescritos ---

    /**
     * Exibe todos os detalhes do filme formatados no console.
     *
     * <p>Inclui informações básicas da mídia e atributos específicos do filme.</p>
     *
     * <p>Se o filme foi assistido (consumido), mostra também avaliação e review.</p>
     */
    @Override
    public void exibirDetalhes() {
        // Cabeçalho com tipo de mídia
        System.out.println("=== Detalhes do Filme ===");

        // Informações básicas herdadas de Media
        System.out.println("Título: " + getTitulo());
        System.out.println("Gênero: " + getGenero());
        System.out.println("Ano: " + getAno());

        // Atributos específicos do filme
        System.out.println("Duração: " + duracao + " minutos");
        System.out.println("Direção: " + direcao);
        System.out.println("Roteiro: " + roteiro);
        System.out.println("Elenco: " + (elenco == null ? "indisponível" : String.join(", ", elenco)));
        System.out.println("Título Original: " + tituloOriginal);
        System.out.println("Onde Assistir: " + ondeAssistir);

        // Informações sobre consumo/avaliação
        System.out.println("Assistido: " + isConsumido());
        if (isConsumido()) {
            System.out.println("Nota: " + getAvaliacao() + " estrelas");
            System.out.println("Review: " + getReview());
            System.out.println("Data de Visualização: " + getDataConsumido());
        }

        // Rodapé para separar visualmente
        System.out.println("-----------------------------");
    }
}