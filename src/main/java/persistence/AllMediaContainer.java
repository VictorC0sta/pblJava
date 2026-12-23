package persistence; // Ou um pacote de modelo/dto adequado

import model.Movie;
import model.Book;
import model.Media;
import model.Series;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe contêiner para armazenar listas separadas de diferentes tipos de Mídia para serialização JSON.
 */
class AllMediaContainer {
    private List<Book> livros;
    private List<Movie> filmes;
    private List<Series> series;

    // O Gson precisa de um construtor sem argumentos
    public AllMediaContainer() {
        this.livros = new ArrayList<>();
        this.filmes = new ArrayList<>();
        this.series = new ArrayList<>();
    }

    // Getters são necessários para a serialização do Gson e para nosso acesso após a desserialização
    public List<Book> getLivros() {
        return livros;
    }

    public List<Movie> getFilmes() {
        return filmes;
    }

    public List<Series> getSeries() {
        return series;
    }

    // Setters podem ser úteis, mas não são estritamente necessários se populamos as listas diretamente
    public void setLivros(List<Book> livros) {
        this.livros = livros;
    }

    public void setFilmes(List<Movie> filmes) {
        this.filmes = filmes;
    }

    public void setSeries(List<Series> series) {
        this.series = series;
    }

    // Método para adicionar mídia à lista correta
    public void addMidia(Media midia) {
        if (midia instanceof Book) {
            livros.add((Book) midia);
        } else if (midia instanceof Movie) {
            filmes.add((Movie) midia);
        } else if (midia instanceof Series) {
            series.add((Series) midia);
        }
    }

    // Método para combinar todas as mídias em uma única lista
    public List<Media> getAllMidiasCombined() {
        List<Media> todas = new ArrayList<>();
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