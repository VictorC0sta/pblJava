package model;

import java.time.LocalDate;


public abstract class Midia {
    private String titulo;  // Tornado final
    private String genero;  // Tornado final
    private int ano;       // Tornado final
    private boolean consumido;
    private int avaliacao;
    private String review;
    private LocalDate dataConsumido;

    public Midia(String titulo, String genero, int ano) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título não pode ser vazio");
        }
        if ( ano > LocalDate.now().getYear() + 5) {
            throw new IllegalArgumentException("Ano inválido");
        }
        this.titulo = titulo;
        this.genero = genero;
        this.ano = ano;
    }


    // Método para avaliação completa
    public void avaliar(int avaliacao, String review) {
        if (avaliacao < 1 || avaliacao > 5) {
            throw new IllegalArgumentException("Avaliação deve ser entre 1 e 5");
        }
        this.consumido = true;
        this.avaliacao = avaliacao;
        this.review = review;
        this.dataConsumido = LocalDate.now();
    }

    // Getters e Setters
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public boolean isConsumido() {
        return consumido;
    }

    public void setConsumido(boolean consumido) {
        this.consumido = consumido;
    }

    public int getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(int avaliacao) {
        this.avaliacao = avaliacao;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public LocalDate getDataConsumido() {
        return dataConsumido;
    }

    public void setDataConsumido(LocalDate dataConsumido) {
        this.dataConsumido = dataConsumido;
    }

    // Método abstrato para exibir detalhes específicos da mídia
    public abstract void exibirDetalhes();

}
