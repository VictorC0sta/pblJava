package persistence; // Ou um pacote de modelo/dto adequado

import model.Filme;
import model.Livro;
import model.Midia;
import model.Serie;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe contêiner para armazenar listas separadas de diferentes tipos de Mídia para serialização JSON.
 */
class AllMidiasContainer {
    private List<Livro> livros;
    private List<Filme> filmes;
    private List<Serie> series;

    // O Gson precisa de um construtor sem argumentos
    public AllMidiasContainer() {
        this.livros = new ArrayList<>();
        this.filmes = new ArrayList<>();
        this.series = new ArrayList<>();
    }

    // Getters são necessários para a serialização do Gson e para nosso acesso após a desserialização
    public List<Livro> getLivros() {
        return livros;
    }

    public List<Filme> getFilmes() {
        return filmes;
    }

    public List<Serie> getSeries() {
        return series;
    }

    // Setters podem ser úteis, mas não são estritamente necessários se populamos as listas diretamente
    public void setLivros(List<Livro> livros) {
        this.livros = livros;
    }

    public void setFilmes(List<Filme> filmes) {
        this.filmes = filmes;
    }

    public void setSeries(List<Serie> series) {
        this.series = series;
    }

    // Método para adicionar mídia à lista correta
    public void addMidia(Midia midia) {
        if (midia instanceof Livro) {
            livros.add((Livro) midia);
        } else if (midia instanceof Filme) {
            filmes.add((Filme) midia);
        } else if (midia instanceof Serie) {
            series.add((Serie) midia);
        }
    }

    // Método para combinar todas as mídias em uma única lista
    public List<Midia> getAllMidiasCombined() {
        List<Midia> todas = new ArrayList<>();
        if (livros != null) {
            todas.addAll(livros);
        }
        if (filmes != null) {
            todas.addAll(filmes);
        }
        if (series != null) {
            todas.addAll(series);
        }
        return todas;
    }
}