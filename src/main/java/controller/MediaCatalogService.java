package controller;

import model.Movie;
import model.Book;
import model.Media;
import model.Series;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

final class MediaCatalogService {
    private final List<Media> midias;

    MediaCatalogService(List<Media> midias) {
        this.midias = midias;
    }

    String[] getCriteriosBusca(int tipoMidia) {
        return switch (tipoMidia) {
            case 1 -> new String[]{"titulo", "autor", "genero", "ano", "isbn"};
            case 2 -> new String[]{"titulo", "diretor", "ator", "genero", "ano"};
            case 3 -> new String[]{"titulo", "genero", "ano"};
            default -> {
                System.err.println("MediaController.getCriteriosBusca: Tipo de mídia desconhecido (" + tipoMidia + "). Retornando critério padrão 'titulo'.");
                yield new String[]{"titulo"};
            }
        };
    }

    List<Book> buscarLivros(String termo, String tipoBusca) {
        if (termo == null || tipoBusca == null) return Collections.emptyList();
        String termoLower = termo.trim().toLowerCase();
        String tipoBuscaLower = tipoBusca.toLowerCase();

        return midias.stream()
                .filter(m -> m instanceof Book)
                .map(m -> (Book) m)
                .filter(livro -> {
                    switch (tipoBuscaLower) {
                        case "titulo": return livro.getTitulo().toLowerCase().contains(termoLower);
                        case "autor": return livro.getAutor().toLowerCase().contains(termoLower);
                        case "genero": return livro.getGenero().toLowerCase().contains(termoLower);
                        case "ano": return String.valueOf(livro.getAno()).equals(termo.trim());
                        case "isbn": return livro.getIsbn().toLowerCase().contains(termoLower);
                        default: return false;
                    }
                })
                .collect(Collectors.toList());
    }

    List<Movie> buscarFilmes(String termo, String tipoBusca) {
        if (termo == null || tipoBusca == null) return Collections.emptyList();
        String termoLower = termo.trim().toLowerCase();
        String tipoBuscaLower = tipoBusca.toLowerCase();

        return midias.stream()
                .filter(m -> m instanceof Movie)
                .map(m -> (Movie) m)
                .filter(filme -> {
                    switch (tipoBuscaLower) {
                        case "titulo": return filme.getTitulo().toLowerCase().contains(termoLower);
                        case "diretor": return filme.getDirecao().toLowerCase().contains(termoLower);
                        case "ator": return filme.getElenco() != null && filme.getElenco().stream()
                                .anyMatch(ator -> ator.toLowerCase().contains(termoLower));
                        case "genero": return filme.getGenero().toLowerCase().contains(termoLower);
                        case "ano": return String.valueOf(filme.getAno()).equals(termo.trim());
                        default: return false;
                    }
                })
                .collect(Collectors.toList());
    }

    List<Series> buscarSeries(String termo, String tipoBusca) {
        if (termo == null || tipoBusca == null) return Collections.emptyList();
        String termoLower = termo.trim().toLowerCase();
        String tipoBuscaLower = tipoBusca.toLowerCase();

        return midias.stream()
                .filter(m -> m instanceof Series)
                .map(m -> (Series) m)
                .filter(serie -> {
                    switch (tipoBuscaLower) {
                        case "titulo": return serie.getTitulo().toLowerCase().contains(termoLower);
                        case "genero": return serie.getGenero().toLowerCase().contains(termoLower);
                        case "ano": return String.valueOf(serie.getAno()).equals(termo.trim());
                        default: return false;
                    }
                })
                .collect(Collectors.toList());
    }

    void exibirResultadosBusca(List<? extends Media> resultados) {
        if (resultados == null || resultados.isEmpty()) {
            System.out.println("Nenhum resultado encontrado para a busca ou listagem.");
            return;
        }
        System.out.println("\n=== RESULTADOS (" + resultados.size() + " encontrado(s)) ===");
        for (int i = 0; i < resultados.size(); i++) {
            System.out.println("\n--- Resultado " + (i + 1) + " ---");
            Media midia = resultados.get(i);
            if (midia != null) {
                midia.exibirDetalhes();
            } else {
                System.out.println("Mídia nula encontrada na lista de resultados.");
            }
        }
    }

    List<Media> listarPorAvaliacao(boolean melhorAvaliados) {
        return midias.stream()
                .filter(m -> m != null && obterAvaliacaoParaListagem(m) > 0)
                .sorted((m1, m2) -> {
                    double avaliacao1 = obterAvaliacaoParaListagem(m1);
                    double avaliacao2 = obterAvaliacaoParaListagem(m2);
                    int cmpAvaliacao = melhorAvaliados
                            ? Double.compare(avaliacao2, avaliacao1)
                            : Double.compare(avaliacao1, avaliacao2);
                    return cmpAvaliacao == 0
                            ? m1.getTitulo().compareToIgnoreCase(m2.getTitulo())
                            : cmpAvaliacao;
                })
                .collect(Collectors.toList());
    }

    List<Media> filtrarPorGenero(String genero) {
        if (genero == null || genero.trim().isEmpty()) {
            System.out.println("Filtro por gênero: Gênero não pode ser vazio. Retornando todas as mídias.");
            return listarTodasAsMidias();
        }
        String generoLower = genero.trim().toLowerCase();
        return midias.stream()
                .filter(m -> m != null && m.getGenero() != null && m.getGenero().toLowerCase().contains(generoLower))
                .sorted(Comparator.comparing(Media::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    List<Media> listarTodasAsMidias() {
        return Collections.unmodifiableList(new ArrayList<>(midias));
    }

    private double obterAvaliacaoParaListagem(Media midia) {
        if (midia instanceof Series) {
            return ((Series) midia).calcularAvaliacaoMedia();
        }
        return midia.isConsumido() ? midia.getAvaliacao() : 0;
    }
}
