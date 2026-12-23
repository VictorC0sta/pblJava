package controller;

import model.Movie;
import model.Book;
import model.Media;
import model.Series;
import model.Season;
import persistence.Repository;

import java.util.List;
import java.util.Scanner;

final class MediaRegistrationService {
    private final List<Media> midias;
    private final Repository repository;
    private final InputHelper input;

    MediaRegistrationService(List<Media> midias, Repository repository, Scanner scanner) {
        this.midias = midias;
        this.repository = repository;
        this.input = new InputHelper(scanner);
    }

    void setScanner(Scanner scanner) {
        input.setScanner(scanner);
    }

    Scanner getScanner() {
        return input.getScanner();
    }

    void cadastrarLivro(Book livro) {
        if (livro != null) {
            midias.add(livro);
            try {
                repository.salvar(midias);
            } catch (RuntimeException e) {
                midias.remove(midias.size() - 1);
                System.err.println("Falha ao cadastrar o livro '" + livro.getTitulo() + "': " + e.getMessage());
                return;
            }
            System.out.println("Livro '" + livro.getTitulo() + "' cadastrado com sucesso!");
        } else {
            System.err.println("MediaController: Tentativa de cadastrar um objeto Livro nulo. Operação ignorada.");
        }
    }

    void cadastrarFilme(Movie filme) {
        if (filme != null) {
            midias.add(filme);
            try {
                repository.salvar(midias);
            } catch (RuntimeException e) {
                midias.remove(midias.size() - 1);
                System.err.println("Falha ao cadastrar o filme '" + filme.getTitulo() + "': " + e.getMessage());
                return;
            }
            System.out.println("Filme '" + filme.getTitulo() + "' cadastrado com sucesso!");
        } else {
            System.err.println("MediaController: Tentativa de cadastrar um objeto Filme nulo. Operação ignorada.");
        }
    }

    void cadastrarSerie(Series serie) {
        if (serie != null) {
            midias.add(serie);
            try {
                repository.salvar(midias);
            } catch (RuntimeException e) {
                midias.remove(midias.size() - 1);
                System.err.println("Falha ao cadastrar a série '" + serie.getTitulo() + "': " + e.getMessage());
                return;
            }
            System.out.println("Série '" + serie.getTitulo() + "' cadastrada com sucesso!");

            boolean hasEvaluation = serie.getTemporadas() != null &&
                    !serie.getTemporadas().isEmpty() &&
                    serie.getTemporadas().stream().anyMatch(t -> t != null && t.getAvaliacao() > 0);
            if (hasEvaluation) {
                System.out.printf("Nota média da série '%s': %.1f estrelas%n",
                        serie.getTitulo(), serie.calcularAvaliacaoMedia());
            }
        } else {
            System.err.println("MediaController: Tentativa de cadastrar um objeto Serie nulo. Operação ignorada.");
        }
    }

    Book coletarDadosLivro() {
        try {
            System.out.println("\nCadastro de Livro");

            System.out.print("Título: ");
            String titulo = input.validarCampoVazio(input.lerLinha(), "Título");

            System.out.print("Autor: ");
            String autor = input.validarCampoVazio(input.lerLinha(), "Autor");

            System.out.print("Editora: ");
            String editora = input.validarCampoVazio(input.lerLinha(), "Editora");

            System.out.print("ISBN: ");
            String isbn = input.validarCampoVazio(input.lerLinha(), "ISBN");

            System.out.print("Ano de publicação: ");
            int ano = input.lerInteiroPositivo("Ano de publicação");

            System.out.print("Gênero: ");
            String genero = input.validarCampoVazio(input.lerLinha(), "Gênero");

            System.out.print("Possui exemplar? (S/N): ");
            boolean possuiExemplar = input.lerSimNao();
            Book livro = new Book(titulo, autor, editora, isbn, ano, genero, possuiExemplar);

            System.out.print("O livro já foi lido? (S/N): ");
            if (input.lerSimNao()) {
                System.out.print("Nota do livro (1-5 estrelas): ");
                int avaliacao = input.lerAvaliacao();

                System.out.print("Review sobre o livro (opcional): ");
                String review = input.lerLinha();
                livro.avaliar(avaliacao, review);
            }
            return livro;
        } catch (IllegalArgumentException e) {
            System.err.println("Erro no cadastro do Livro: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Ocorreu um erro inesperado ao coletar dados do livro: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    Movie coletarDadosFilme() {
        try {
            System.out.println("\nCadastro de Filme");

            System.out.print("Título: ");
            String titulo = input.validarCampoVazio(input.lerLinha(), "Título");

            System.out.print("Gênero: ");
            String genero = input.validarCampoVazio(input.lerLinha(), "Gênero");

            System.out.print("Ano de lançamento: ");
            int ano = input.lerInteiroPositivo("Ano de lançamento");

            System.out.print("Duração (minutos): ");
            int duracao = input.lerInteiroPositivo("Duração");

            System.out.print("Direção: ");
            String direcao = input.validarCampoVazio(input.lerLinha(), "Direção");

            System.out.print("Roteiro: ");
            String roteiro = input.validarCampoVazio(input.lerLinha(), "Roteiro");

            System.out.print("Elenco (separado por vírgula): ");
            List<String> elenco = input.lerLista("Elenco");

            System.out.print("Título original (opcional, deixe em branco se não houver): ");
            String tituloOriginal = input.lerLinha();

            System.out.print("Onde assistir: ");
            String ondeAssistir = input.validarCampoVazio(input.lerLinha(), "Onde assistir");
            Movie filme = new Movie(titulo, genero, ano, duracao, direcao, roteiro,
                    elenco, tituloOriginal, ondeAssistir);

            System.out.print("O filme já foi assistido? (S/N): ");
            if (input.lerSimNao()) {
                System.out.print("Nota do filme (1-5 estrelas): ");
                int avaliacao = input.lerAvaliacao();

                System.out.print("Review sobre o filme (opcional): ");
                String review = input.lerLinha();
                filme.avaliar(avaliacao, review);
            }
            return filme;
        } catch (IllegalArgumentException e) {
            System.err.println("Erro no cadastro do Filme: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Ocorreu um erro inesperado ao coletar dados do filme: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    Series coletarDadosSerie() {
        try {
            System.out.println("\nCadastro de Série");

            System.out.print("Título: ");
            String titulo = input.validarCampoVazio(input.lerLinha(), "Título");

            System.out.print("Gênero: ");
            String genero = input.validarCampoVazio(input.lerLinha(), "Gênero");

            System.out.print("Ano de lançamento: ");
            int anoLancamento = input.lerInteiroPositivo("Ano de lançamento");

            System.out.print("Ano de encerramento (0 se não encerrada): ");
            int anoEncerramento = input.lerInteiroNaoNegativo("Ano de encerramento");
            input.validarAnoEncerramento(anoLancamento, anoEncerramento);

            System.out.print("Elenco (separado por vírgula): ");
            List<String> elenco = input.lerLista("Elenco");

            System.out.print("Título original: ");
            String tituloOriginal = input.lerLinha();

            System.out.print("Onde assistir: ");
            String ondeAssistir = input.validarCampoVazio(input.lerLinha(), "Local de exibição");

            Series serie = new Series(titulo, genero, anoLancamento, anoEncerramento,
                    elenco, tituloOriginal, ondeAssistir);

            System.out.print("\nQuantidade de temporadas assistidas (0 se não assistida): ");
            int qtdTemporadasAssistidas = input.lerInteiroNaoNegativo("Quantidade de temporadas assistidas");

            for (int i = 1; i <= qtdTemporadasAssistidas; i++) {
                System.out.println("\n=== TEMPORADA " + i + " ===");

                System.out.print("Quantidade de episódios: ");
                int episodios = input.lerInteiroPositivo("Quantidade de episódios");

                System.out.print("Ano da temporada: ");
                int anoTemporada = input.lerInteiroPositivo("Ano da temporada");

                Season temporada = new Season(i, episodios, anoTemporada);

                System.out.print("Nota da temporada (1-5 estrelas): ");
                int avaliacao = input.lerAvaliacao();

                System.out.print("Review (opcional): ");
                String review = input.lerLinha();

                temporada.avaliar(avaliacao, review);
                serie.adicionarTemporada(temporada);
            }
            return serie;
        } catch (IllegalArgumentException e) {
            System.err.println("Erro: " + e.getMessage());
            return null;
        }
    }
}
