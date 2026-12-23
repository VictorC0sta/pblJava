package model;

import java.util.ArrayList;
import java.util.List;

public class Series extends Media {
    private int anoEncerramento;
    private List<String> elenco;
    private String tituloOriginal;
    private String ondeAssistir;
    private List<Season> temporadas;

    public Series(String titulo, String genero, int anoLancamento, int anoEncerramento,
                 List<String> elenco, String tituloOriginal, String ondeAssistir) {
        super(titulo, genero, anoLancamento);
        this.anoEncerramento = anoEncerramento;
        this.elenco = elenco;
        this.tituloOriginal = tituloOriginal;
        this.ondeAssistir = ondeAssistir;
        this.temporadas = new ArrayList<>();
    }

    // Getters e Setters
    public int getAnoEncerramento() {
        return anoEncerramento;
    }

    public void setAnoEncerramento(int anoEncerramento) {
        this.anoEncerramento = anoEncerramento;
    }

    public List<String> getElenco() {
        return elenco;
    }

    public void setElenco(List<String> elenco) {
        this.elenco = elenco;
    }

    public String getTituloOriginal() {
        return tituloOriginal;
    }

    public void setTituloOriginal(String tituloOriginal) {
        this.tituloOriginal = tituloOriginal;
    }

    public String getOndeAssistir() {
        return ondeAssistir;
    }

    public void setOndeAssistir(String ondeAssistir) {
        this.ondeAssistir = ondeAssistir;
    }

    public List<Season> getTemporadas() {
        return temporadas;
    }

    public void setTemporadas(List<Season> temporadas) {
        this.temporadas = temporadas;
    }

    public void adicionarTemporada(Season temporada) {
        if (temporada == null) {
            throw new IllegalArgumentException("Temporada não pode ser nula");
        }
        temporadas.add(temporada);
    }

    public double calcularAvaliacaoMedia() {
        if (temporadas == null || temporadas.isEmpty()) return 0.0;

        double soma = 0;
        int temporadasAvaliadas = 0;

        for (Season t : temporadas) {
            if (t != null && t.getAvaliacao() > 0) {
                soma += t.getAvaliacao();
                temporadasAvaliadas++;
            }
        }

        return temporadasAvaliadas > 0 ? soma / temporadasAvaliadas : 0.0;
    }

    @Override
    public void exibirDetalhes() {
        System.out.println("=== Detalhes da Série ===");
        System.out.println("Título: " + getTitulo());
        System.out.println("Gênero: " + getGenero());
        System.out.println("Ano de Lançamento: " + getAno());
        System.out.println("Ano de Encerramento: " + anoEncerramento);
        System.out.println("Elenco: " + (elenco == null ? "indisponível" : String.join(", ", elenco)));
        System.out.println("Título Original: " + tituloOriginal);
        System.out.println("Onde Assistir: " + ondeAssistir);
        System.out.println("Nota Média: " + calcularAvaliacaoMedia() + " estrelas");
        System.out.println("Temporadas:");

        for (Season temporada : temporadas) {
            System.out.println("  Temporada " + temporada.getNumero() + ":");
            System.out.println("    Ano: " + temporada.getAno());
            System.out.println("    Episódios: " + temporada.getQuantidadeEpisodios());
            if (temporada.getAvaliacao() > 0) {
                System.out.println("    Nota: " + temporada.getAvaliacao() + " estrelas");
                System.out.println("    Review: " + temporada.getReview());
            }
        }
        System.out.println("-----------------------------");
    }


}