package controller;

import model.*; // Importa todas as suas classes de modelo
import persistence.MidiaRepositoryGson;
import persistence.Repository; // Sua interface Repository

import java.util.*;
import java.util.stream.Collectors;

/**
 * Classe controladora principal para gerenciar mídias (Livros, Filmes, Séries).
 * <p>
 * Esta classe é responsável pela lógica de negócios central da aplicação,
 * gerenciando uma coleção de objetos {@link Midia}. Ela lida com:
 * <ul>
 *     <li>Cadastro de novas mídias.</li>
 *     <li>Coleta interativa de dados do usuário para criação de mídias.</li>
 *     <li>Busca de mídias baseada em diversos critérios.</li>
 *     <li>Listagem e filtragem de mídias.</li>
 *     <li>Interação com a camada de persistência através de uma interface {@link Repository}
 *         para carregar e salvar dados de mídias.</li>
 * </ul>
 * A interação com o usuário para entrada de dados é realizada através de um {@link Scanner}.
 * </p>
 */
public class MidiaController {
    /**
     * Nome padrão do arquivo de dados utilizado pelo construtor padrão
     * ao instanciar {@link MidiaRepositoryGson}.
     */
    private static final String NOME_ARQUIVO_DADOS = "midias_app_data.json";

    /**
     * Lista em memória de todas as mídias gerenciadas pelo controller.
     * Esta lista é carregada do repositório na inicialização e atualizada
     * conforme novas mídias são cadastradas.
     */
    private List<Midia> midias;

    /**
     * Instância do repositório responsável pela persistência dos dados das mídias.
     * Abstrai os detalhes de como e onde os dados são armazenados (ex: arquivo JSON, banco de dados).
     */
    private final Repository repository;

    /**
     * Scanner utilizado para coletar entrada de dados do usuário via console.
     * Pode ser substituído para fins de teste.
     */
    private Scanner scanner;

    /**
     * Constrói o controller com um repositório padrão ({@link MidiaRepositoryGson})
     * que utiliza o arquivo definido por {@link #NOME_ARQUIVO_DADOS}.
     * Inicializa o {@link Scanner} para entrada do sistema (System.in) e carrega
     * as mídias existentes do repositório. Se nenhuma mídia for carregada,
     * inicializa com uma lista vazia.
     */
    public MidiaController() {
        this(new MidiaRepositoryGson(NOME_ARQUIVO_DADOS));
        // O scanner já é inicializado no construtor this(repository)
    }

    /**
     * Constrói o controller com uma implementação customizada de {@link Repository}.
     * Inicializa o {@link Scanner} para entrada do sistema (System.in) e carrega
     * as mídias existentes do repositório fornecido. Se nenhuma mídia for carregada
     * (repositório retorna null), inicializa com uma lista vazia.
     *
     * @param repository Implementação customizada de {@link Repository} a ser utilizada
     *                   para carregar e salvar dados. Não pode ser nulo.
     * @throws NullPointerException se o {@code repository} fornecido for nulo.
     */
    public MidiaController(Repository repository) {
        this.repository = Objects.requireNonNull(repository, "Repositório não pode ser nulo.");
        this.midias = this.repository.carregar();
        this.scanner = new Scanner(System.in); // Inicialização garantida

        if (this.midias == null) {
            this.midias = new ArrayList<>();
            System.err.println("MidiaController: Repositório retornou lista nula ao carregar. Iniciando com lista vazia.");
        }
    }

    /**
     * Define um {@link Scanner} customizado para o controller.
     * <p>
     * Este método é particularmente útil para fins de teste, permitindo injetar
     * um Scanner que simula a entrada do usuário a partir de uma String ou arquivo,
     * em vez de depender diretamente do {@link System#in}.
     * </p>
     *
     * @param scanner A instância de {@link Scanner} configurada a ser utilizada.
     *                Não pode ser nulo.
     * @throws NullPointerException se o {@code scanner} fornecido for nulo.
     */
    public void setScanner(Scanner scanner) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner não pode ser nulo.");
    }

    // ========== MÉTODOS DE CADASTRO (COM PERSISTÊNCIA) ==========

    /**
     * Cadastra um novo livro no sistema.
     * <p>
     * O livro é adicionado à lista de mídias em memória e, em seguida,
     * toda a lista de mídias é persistida utilizando o {@link Repository} configurado.
     * Uma mensagem de sucesso é impressa no console. Se o livro fornecido for {@code null},
     * um erro é logado e a operação é ignorada.
     * </p>
     *
     * @param livro O objeto {@link Livro} a ser cadastrado.
     *              Se {@code null}, a operação é ignorada e um erro é registrado.
     */
    public void cadastrarLivro(Livro livro) {
        if (livro != null) {
            this.midias.add(livro);
            this.repository.salvar(this.midias);
            System.out.println("Livro '" + livro.getTitulo() + "' cadastrado com sucesso!");
        } else {
            System.err.println("MidiaController: Tentativa de cadastrar um objeto Livro nulo. Operação ignorada.");
        }
    }

    /**
     * Cadastra um novo filme no sistema.
     * <p>
     * O filme é adicionado à lista de mídias em memória e, em seguida,
     * toda a lista de mídias é persistida utilizando o {@link Repository} configurado.
     * Uma mensagem de sucesso é impressa no console. Se o filme fornecido for {@code null},
     * um erro é logado e a operação é ignorada.
     * </p>
     *
     * @param filme O objeto {@link Filme} a ser cadastrado.
     *              Se {@code null}, a operação é ignorada e um erro é registrado.
     */
    public void cadastrarFilme(Filme filme) {
        if (filme != null) {
            this.midias.add(filme);
            this.repository.salvar(this.midias);
            System.out.println("Filme '" + filme.getTitulo() + "' cadastrado com sucesso!");
        } else {
            System.err.println("MidiaController: Tentativa de cadastrar um objeto Filme nulo. Operação ignorada.");
        }
    }

    /**
     * Cadastra uma nova série no sistema.
     * <p>
     * A série é adicionada à lista de mídias em memória e, em seguida,
     * toda a lista de mídias é persistida utilizando o {@link Repository} configurado.
     * Uma mensagem de sucesso é impressa no console.
     * Adicionalmente, se a série possuir temporadas com avaliações, a avaliação média
     * da série é calculada e exibida. Se a série fornecida for {@code null},
     * um erro é logado e a operação é ignorada.
     * </p>
     *
     * @param serie O objeto {@link Serie} a ser cadastrado.
     *              Se {@code null}, a operação é ignorada e um erro é registrado.
     */
    public void cadastrarSerie(Serie serie) {
        if (serie != null) {
            this.midias.add(serie);
            this.repository.salvar(this.midias);
            System.out.println("Série '" + serie.getTitulo() + "' cadastrada com sucesso!");

            // Verifica se há temporadas e se alguma delas foi avaliada
            boolean hasEvaluation = serie.getTemporadas() != null &&
                    !serie.getTemporadas().isEmpty() &&
                    serie.getTemporadas().stream().anyMatch(t -> t != null && t.getAvaliacao() > 0);

            if (hasEvaluation) {
                System.out.printf("Avaliação média da série '%s': %.1f estrelas%n", serie.getTitulo(), serie.calcularAvaliacaoMedia());
            }
        } else {
            System.err.println("MidiaController: Tentativa de cadastrar um objeto Serie nulo. Operação ignorada.");
        }
    }

    // ========== MÉTODOS DE COLETA DE DADOS ==========

    /**
     * Coleta interativamente os dados do usuário para criar um novo objeto {@link Livro}.
     * <p>
     * Utiliza o {@link Scanner} configurado para ler a entrada do usuário para cada campo
     * do livro (título, autor, editora, ISBN, ano, gênero, posse de exemplar físico).
     * Realiza validações para campos obrigatórios e formatações numéricas.
     * Em caso de erro de validação (ex: campo vazio obrigatório) ou erro inesperado
     * durante a coleta (ex: {@link Scanner} fechado), uma mensagem de erro é impressa
     * e o método retorna {@code null}.
     * </p>
     *
     * @return Um novo objeto {@link Livro} preenchido com os dados fornecidos pelo usuário.
     *         Retorna {@code null} se ocorrer um erro de validação, se o usuário fornecer
     *         dados inválidos que não podem ser corrigidos, ou se um erro inesperado
     *         acontecer durante a coleta.
     */
    // ========== MÉTODOS DE COLETA DE DADOS ==========
    // ========== MÉTODOS DE COLETA DE DADOS ==========
    public Livro coletarDadosLivro() {
        try {
            System.out.println("\nCadastro de Livro");

            System.out.print("Título: ");
            String titulo = validarCampoVazio(scanner.nextLine(), "Título");

            System.out.print("Autor: ");
            String autor = validarCampoVazio(scanner.nextLine(), "Autor");

            System.out.print("Editora: ");
            String editora = validarCampoVazio(scanner.nextLine(), "Editora");

            System.out.print("ISBN: ");
            String isbn = validarCampoVazio(scanner.nextLine(), "ISBN");

            System.out.print("Ano de publicação: ");
            int ano = lerInteiroPositivo("Ano de publicação");

            System.out.print("Gênero: ");
            String genero = validarCampoVazio(scanner.nextLine(), "Gênero");

            System.out.print("Possui exemplar? (S/N): ");
            boolean possuiExemplar = lerSimNao();

            // Cria o objeto Livro
            Livro livro = new Livro(titulo, autor, editora, isbn, ano, genero, possuiExemplar);

            // Pergunta sobre o consumo e avaliação
            System.out.print("O livro já foi lido? (S/N): ");
            if (lerSimNao()) {
                System.out.print("Avaliação do livro (1-5 estrelas): ");
                int avaliacao = lerAvaliacao(); // Usa o método que valida 1-5

                System.out.print("Review sobre o livro (opcional): ");
                String review = scanner.nextLine();
                livro.avaliar(avaliacao, review); // Método da classe Midia
            }

            return livro;

        } catch (IllegalArgumentException e) {
            System.err.println("Erro no cadastro do Livro: " + e.getMessage());
            return null;
        } catch (Exception e) { // Captura mais genérica para outros imprevistos
            System.err.println("Ocorreu um erro inesperado ao coletar dados do livro: " + e.getMessage());
            e.printStackTrace(); // Ajuda a depurar
            return null;
        }
    }

    public Filme coletarDadosFilme() {
        try {
            System.out.println("\nCadastro de Filme");

            System.out.print("Título: ");
            String titulo = validarCampoVazio(scanner.nextLine(), "Título");

            System.out.print("Gênero: ");
            String genero = validarCampoVazio(scanner.nextLine(), "Gênero");

            System.out.print("Ano de lançamento: ");
            int ano = lerInteiroPositivo("Ano de lançamento");

            System.out.print("Duração (minutos): ");
            int duracao = lerInteiroPositivo("Duração");

            System.out.print("Direção: ");
            String direcao = validarCampoVazio(scanner.nextLine(), "Direção");

            System.out.print("Roteiro: ");
            String roteiro = validarCampoVazio(scanner.nextLine(), "Roteiro");

            System.out.print("Elenco (separado por vírgula): ");
            List<String> elenco = lerLista("Elenco"); // Seu método lerLista já trata a entrada

            System.out.print("Título original (opcional, deixe em branco se não houver): "); // Deixando claro que é opcional
            String tituloOriginal = scanner.nextLine(); // Não precisa validar como campo vazio se for opcional

            System.out.print("Onde assistir: ");
            String ondeAssistir = validarCampoVazio(scanner.nextLine(), "Onde assistir"); // Mantido como obrigatório

            // Cria o objeto Filme
            Filme filme = new Filme(titulo, genero, ano, duracao, direcao, roteiro,
                    elenco, tituloOriginal, ondeAssistir);

            // Pergunta sobre o consumo e avaliação
            System.out.print("O filme já foi assistido? (S/N): ");
            if (lerSimNao()) {
                System.out.print("Avaliação do filme (1-5 estrelas): ");
                int avaliacao = lerAvaliacao(); // Usa o método que valida 1-5

                System.out.print("Review sobre o filme (opcional): ");
                String review = scanner.nextLine();
                filme.avaliar(avaliacao, review); // Método da classe Midia
            }

            return filme;

        } catch (IllegalArgumentException e) {
            System.err.println("Erro no cadastro do Filme: " + e.getMessage());
            return null;
        } catch (Exception e) { // Captura mais genérica para outros imprevistos
            System.err.println("Ocorreu um erro inesperado ao coletar dados do filme: " + e.getMessage());
            e.printStackTrace(); // Ajuda a depurar
            return null;
        }
    }
    public Serie coletarDadosSerie() {
        try {
            System.out.println("\nCadastro de Série");

            // Coleta dos dados básicos da série
            System.out.print("Título: ");
            String titulo = validarCampoVazio(scanner.nextLine(), "Título");

            System.out.print("Gênero: ");
            String genero = validarCampoVazio(scanner.nextLine(), "Gênero");

            System.out.print("Ano de lançamento: ");
            int anoLancamento = lerInteiroPositivo("Ano de lançamento");

            System.out.print("Ano de encerramento (0 se não encerrada): ");
            int anoEncerramento = lerInteiroNaoNegativo("Ano de encerramento");
            validarAnoEncerramento(anoLancamento, anoEncerramento);

            System.out.print("Elenco (separado por vírgula): ");
            List<String> elenco = lerLista("Elenco");

            System.out.print("Título original: ");
            String tituloOriginal = scanner.nextLine();

            System.out.print("Onde assistir: ");
            String ondeAssistir = validarCampoVazio(scanner.nextLine(), "Local de exibição");

            // Cria a série
            Serie serie = new Serie(titulo, genero, anoLancamento, anoEncerramento,
                    elenco, tituloOriginal, ondeAssistir);

            // Cadastro das temporadas assistidas e avaliações
            System.out.print("\nQuantidade de temporadas assistidas: ");
            int qtdTemporadasAssistidas = lerInteiroPositivo("Quantidade de temporadas assistidas");

            for (int i = 1; i <= qtdTemporadasAssistidas; i++) {
                System.out.println("\n=== TEMPORADA " + i + " ===");

                System.out.print("Quantidade de episódios: ");
                int episodios = lerInteiroPositivo("Quantidade de episódios");

                System.out.print("Ano da temporada: ");
                int anoTemporada = lerInteiroPositivo("Ano da temporada");

                // Cria e adiciona a temporada
                Temporada temporada = new Temporada(i, episodios, anoTemporada);

                // Avaliação da temporada
                System.out.print("Avaliação da temporada (1-5 estrelas): ");
                int avaliacao = lerAvaliacao();

                System.out.print("Review (opcional): ");
                String review = scanner.nextLine();

                // Marca como assistida e avalia
                temporada.avaliar(avaliacao, review);
                serie.adicionarTemporada(temporada);
            }

            return serie;

        } catch (IllegalArgumentException e) {
            System.err.println("Erro: " + e.getMessage());
            return null;
        }
    }

    // ========== MÉTODOS DE BUSCA ==========

    /**
     * Retorna um array de strings contendo os nomes dos critérios de busca válidos
     * para um tipo específico de mídia.
     * <p>
     * Os critérios variam conforme o tipo de mídia:
     * <ul>
     *     <li>Livro (1): "titulo", "autor", "genero", "ano", "isbn"</li>
     *     <li>Filme (2): "titulo", "diretor", "ator", "genero", "ano"</li>
     *     <li>Série (3): "titulo", "genero", "ano" (ano de lançamento)</li>
     * </ul>
     * Se um tipo de mídia inválido for fornecido, um erro é logado e um array
     * contendo apenas "titulo" é retornado como padrão.
     * </p>
     *
     * @param tipoMidia O tipo de mídia para o qual os critérios são solicitados
     *                  (1 para Livro, 2 para Filme, 3 para Série).
     * @return Um array de {@code String} com os nomes dos critérios de busca aplicáveis.
     *         Retorna {@code {"titulo"}} como padrão para tipos de mídia desconhecidos.
     */
    public String[] getCriteriosBusca(int tipoMidia) {
        return switch (tipoMidia) {
            case 1 -> new String[]{"titulo", "autor", "genero", "ano", "isbn"};
            case 2 -> new String[]{"titulo", "diretor", "ator", "genero", "ano"};
            case 3 -> new String[]{"titulo", "genero", "ano"}; // 'ano' para séries refere-se ao ano de lançamento.
            default -> {
                System.err.println("MidiaController.getCriteriosBusca: Tipo de mídia desconhecido (" + tipoMidia + "). Retornando critério padrão 'titulo'.");
                yield new String[]{"titulo"}; // Default case
            }
        };
    }

    /**
     * Busca livros na lista de mídias gerenciadas com base em um termo de pesquisa e um critério.
     * <p>
     * A busca por campos de texto (título, autor, gênero, ISBN) é case-insensitive e
     * verifica se o campo contém o termo de pesquisa.
     * A busca por "ano" requer uma correspondência exata da string do ano.
     * </p>
     *
     * @param termo     O valor a ser procurado. Será normalizado (trim e lowercase) para buscas textuais.
     *                  Para busca por "ano", deve ser a representação exata em string do ano.
     * @param tipoBusca O critério de busca (ex: "titulo", "autor", "ano", "isbn", "genero").
     *                  A comparação do tipo de busca é case-insensitive.
     * @return Uma {@link List} de objetos {@link Livro} que correspondem aos critérios de busca.
     *         Retorna uma lista vazia se nenhum livro for encontrado, se o tipo de busca
     *         for inválido para livros, ou se a lista de mídias estiver vazia.
     */
    public List<Livro> buscarLivros(String termo, String tipoBusca) {
        if (termo == null || tipoBusca == null) return Collections.emptyList(); // Defensiva
        String termoLower = termo.trim().toLowerCase();
        String tipoBuscaLower = tipoBusca.toLowerCase();

        return midias.stream()
                .filter(m -> m instanceof Livro)
                .map(m -> (Livro) m)
                .filter(livro -> {
                    switch (tipoBuscaLower) {
                        case "titulo": return livro.getTitulo().toLowerCase().contains(termoLower);
                        case "autor":  return livro.getAutor().toLowerCase().contains(termoLower);
                        case "genero": return livro.getGenero().toLowerCase().contains(termoLower);
                        case "ano":    return String.valueOf(livro.getAno()).equals(termo.trim()); // Comparação exata para ano
                        case "isbn":   return livro.getIsbn().toLowerCase().contains(termoLower);
                        default:       return false;
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Busca filmes na lista de mídias gerenciadas com base em um termo e critério.
     * <p>
     * A busca por campos de texto (título, diretor, ator, gênero) é case-insensitive e
     * verifica se o campo contém o termo. A busca por "ator" verifica se algum nome no elenco contém o termo.
     * A busca por "ano" requer uma correspondência exata da string do ano.
     * </p>
     *
     * @param termo     O valor a ser procurado. Normalizado para buscas textuais.
     * @param tipoBusca O critério de busca (ex: "titulo", "diretor", "ator", "genero", "ano"). Case-insensitive.
     * @return Uma {@link List} de objetos {@link Filme} que correspondem.
     *         Retorna lista vazia se nada for encontrado ou se os parâmetros forem inválidos.
     */
    public List<Filme> buscarFilmes(String termo, String tipoBusca) {
        if (termo == null || tipoBusca == null) return Collections.emptyList();
        String termoLower = termo.trim().toLowerCase();
        String tipoBuscaLower = tipoBusca.toLowerCase();

        return midias.stream()
                .filter(m -> m instanceof Filme)
                .map(m -> (Filme) m)
                .filter(filme -> {
                    switch (tipoBuscaLower) {
                        case "titulo":  return filme.getTitulo().toLowerCase().contains(termoLower);
                        case "diretor": return filme.getDirecao().toLowerCase().contains(termoLower);
                        case "ator":    return filme.getElenco() != null && filme.getElenco().stream()
                                .anyMatch(ator -> ator.toLowerCase().contains(termoLower));
                        case "genero":  return filme.getGenero().toLowerCase().contains(termoLower);
                        case "ano":     return String.valueOf(filme.getAno()).equals(termo.trim());
                        default:        return false;
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Busca séries na lista de mídias gerenciadas com base em um termo e critério.
     * <p>
     * A busca por campos de texto (título, gênero) é case-insensitive (contains).
     * A busca por "ano" (ano de lançamento) é uma correspondência exata da string.
     * </p>
     *
     * @param termo     O valor a ser procurado. Normalizado para buscas textuais.
     * @param tipoBusca O critério de busca (ex: "titulo", "genero", "ano"). Case-insensitive.
     * @return Uma {@link List} de objetos {@link Serie} que correspondem.
     *         Retorna lista vazia se nada for encontrado ou se os parâmetros forem inválidos.
     */
    public List<Serie> buscarSeries(String termo, String tipoBusca) {
        if (termo == null || tipoBusca == null) return Collections.emptyList();
        String termoLower = termo.trim().toLowerCase();
        String tipoBuscaLower = tipoBusca.toLowerCase();

        return midias.stream()
                .filter(m -> m instanceof Serie)
                .map(m -> (Serie) m)
                .filter(serie -> {
                    switch (tipoBuscaLower) {
                        case "titulo": return serie.getTitulo().toLowerCase().contains(termoLower);
                        case "genero": return serie.getGenero().toLowerCase().contains(termoLower);
                        case "ano":    return String.valueOf(serie.getAno()).equals(termo.trim()); // Ano de lançamento
                        default:       return false;
                    }
                })
                .collect(Collectors.toList());
    }

    // ========== MÉTODOS DE EXIBIÇÃO E LISTAGEM ==========

    /**
     * Exibe os detalhes das mídias encontradas em uma busca ou listagem.
     * <p>
     * Itera sobre a lista de resultados fornecida. Para cada mídia, imprime um
     * cabeçalho "Resultado X" seguido pelos detalhes da mídia, obtidos chamando
     * o método {@link Midia#exibirDetalhes()} da respectiva instância.
     * Se a lista de resultados for {@code null} ou vazia, uma mensagem indicando
     * que nenhum resultado foi encontrado é impressa.
     * </p>
     *
     * @param resultados Uma lista de mídias (pode conter {@link Livro}, {@link Filme},
     *                   {@link Serie}, ou qualquer subclasse de {@link Midia}).
     *                   Se {@code null} ou vazia, uma mensagem apropriada é exibida.
     */
    public void exibirResultadosBusca(List<? extends Midia> resultados) {
        if (resultados == null || resultados.isEmpty()) {
            System.out.println("Nenhum resultado encontrado para a busca ou listagem.");
            return;
        }
        System.out.println("\n=== RESULTADOS (" + resultados.size() + " encontrado(s)) ===");
        for (int i = 0; i < resultados.size(); i++) {
            System.out.println("\n--- Resultado " + (i + 1) + " ---");
            Midia midia = resultados.get(i);
            if (midia != null) {
                midia.exibirDetalhes(); // Polimorfismo: chama o exibirDetalhes específico do tipo de mídia
            } else {
                System.out.println("Mídia nula encontrada na lista de resultados.");
            }
        }
    }

    /**
     * Lista mídias que foram marcadas como consumidas e possuem uma avaliação positiva (maior que 0).
     * <p>
     * As mídias são filtradas para incluir apenas aquelas com {@code midia.isConsumido() == true}
     * e {@code midia.getAvaliacao() > 0}.
     * A lista resultante é ordenada pela avaliação e, como critério de desempate,
     * pelo título da mídia (case-insensitive).
     * </p>
     *
     * @param melhorAvaliados Se {@code true}, as mídias com maior avaliação aparecem primeiro
     *                        (ordem decrescente de avaliação).
     *                        Se {@code false}, as mídias com menor avaliação (mas ainda > 0)
     *                        aparecem primeiro (ordem crescente de avaliação).
     * @return Uma {@link List} de objetos {@link Midia} ordenadas conforme os critérios.
     *         Retorna uma lista vazia se nenhuma mídia atender aos critérios.
     */
    public List<Midia> listarPorAvaliacao(boolean melhorAvaliados) {
        return midias.stream()
                .filter(m -> m != null && m.isConsumido() && m.getAvaliacao() > 0)
                .sorted((m1, m2) -> {
                    int cmpAvaliacao = melhorAvaliados ?
                            Integer.compare(m2.getAvaliacao(), m1.getAvaliacao()) : // Decrescente
                            Integer.compare(m1.getAvaliacao(), m2.getAvaliacao());  // Crescente
                    // Desempate pelo título
                    return cmpAvaliacao == 0 ? m1.getTitulo().compareToIgnoreCase(m2.getTitulo()) : cmpAvaliacao;
                })
                .collect(Collectors.toList());
    }

    /**
     * Filtra todas as mídias por um gênero específico.
     * <p>
     * A comparação do gênero é case-insensitive e verifica se o gênero da mídia
     * contém a string de gênero fornecida (correspondência parcial).
     * Os resultados são ordenados alfabeticamente pelo título da mídia (case-insensitive).
     * Se o gênero fornecido for nulo, vazio ou apenas espaços em branco, uma mensagem
     * é impressa e todas as mídias são retornadas (ou uma lista vazia, dependendo da
     * implementação de {@link #listarTodasAsMidias()}).
     * </p>
     *
     * @param genero O gênero (ou parte do gênero) a ser filtrado. O valor é normalizado
     *               (trim e lowercase) antes da busca.
     * @return Uma {@link List} de objetos {@link Midia} que pertencem ao gênero especificado,
     *         ordenada por título. Retorna todas as mídias se o gênero for inválido/vazio,
     *         ou uma lista vazia se nenhuma mídia corresponder.
     */
    public List<Midia> filtrarPorGenero(String genero) {
        if (genero == null || genero.trim().isEmpty()) {
            System.out.println("Filtro por gênero: Gênero não pode ser vazio. Retornando todas as mídias.");
            return listarTodasAsMidias(); // Ou Collections.emptyList() se preferir
        }
        String generoLower = genero.trim().toLowerCase();
        return midias.stream()
                .filter(m -> m != null && m.getGenero() != null && m.getGenero().toLowerCase().contains(generoLower))
                .sorted(Comparator.comparing(Midia::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * Retorna uma cópia não modificável de todas as mídias atualmente gerenciadas pelo controller.
     * <p>
     * Esta cópia protege a lista interna de mídias contra modificações externas.
     * É útil para listagens gerais ou visualizações que não devem alterar o estado
     * das mídias no controller.
     * </p>
     *
     * @return Uma {@link List} não modificável contendo todos os objetos {@link Midia}
     *         atualmente na coleção. Retorna uma lista vazia não modificável se
     *         não houver mídias ou se a lista interna for {@code null} (caso defensivo).
     * @see Collections#unmodifiableList(List)
     */
    public List<Midia> listarTodasAsMidias() {
        if (this.midias == null) { // Caso defensivo, embora o construtor deva inicializar
            return Collections.unmodifiableList(new ArrayList<>());
        }
        // Retorna uma cópia para que a lista original não seja exposta,
        // e torna essa cópia não modificável.
        return Collections.unmodifiableList(new ArrayList<>(this.midias));
    }

    // ========== MÉTODOS AUXILIARES DE LEITURA E VALIDAÇÃO ==========

    /**
     * Lê um valor inteiro positivo (maior que zero) do usuário através do {@link Scanner}.
     * Continua solicitando a entrada até que um valor numérico inteiro e positivo seja inserido.
     * O prompt específico para o campo (ex: "Ano de publicação: ") deve ser impresso
     * <em>antes</em> de chamar este método.
     *
     * @param campo O nome do campo sendo solicitado (ex: "Ano de publicação").
     *              Usado em mensagens de erro/prompt para nova tentativa.
     * @return O valor inteiro positivo lido do usuário.
     */
    private int lerInteiroPositivo(String campo) {
        int valor;
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()){
                    System.out.print("'" + campo + "' não pode ser vazio. Digite novamente: ");
                    continue;
                }
                valor = Integer.parseInt(input);
                if (valor <= 0) {
                    System.out.print("'" + campo + "' deve ser um número positivo. Digite novamente: ");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida para '" + campo + "'. Deve ser um número inteiro. Digite novamente: ");
            }
        }
    }

    /**
     * Lê um valor inteiro não negativo (zero ou positivo) do usuário através do {@link Scanner}.
     * Continua solicitando a entrada até que um valor numérico inteiro e não negativo seja inserido.
     * O prompt específico para o campo deve ser impresso <em>antes</em> de chamar este método.
     *
     * @param campo Nome do campo sendo solicitado (ex: "Ano de encerramento").
     *              Usado em mensagens de erro/prompt para nova tentativa.
     * @return O valor inteiro não negativo lido do usuário.
     */
    private int lerInteiroNaoNegativo(String campo) {
        int valor;
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()){ // Permite entrada vazia se o campo for opcional e tratado posteriormente, mas aqui esperamos um número.
                    System.out.print("'" + campo + "' não pode ser vazio se um número é esperado. Digite 0 ou um valor positivo: ");
                    continue;
                }
                valor = Integer.parseInt(input);
                if (valor < 0) {
                    System.out.print("'" + campo + "' não pode ser negativo. Digite 0 ou um valor positivo: ");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida para '" + campo + "'. Deve ser um número inteiro. Digite novamente: ");
            }
        }
    }

    /**
     * Lê uma avaliação do usuário, que deve ser um número inteiro entre 0 e 5 (inclusive).
     * O valor 0 pode ser interpretado como "não avaliado" ou "sem avaliação".
     * Continua solicitando a entrada até que um valor válido seja inserido.
     * O prompt específico deve ser impresso <em>antes</em> de chamar este método.
     *
     * @return A avaliação lida (um inteiro de 0 a 5).
     */
    private int lerAvaliacaoOuZero() {
        int valor;
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()){
                    System.out.print("Avaliação não pode ser vazia. Digite um número entre 0 e 5: ");
                    continue;
                }
                valor = Integer.parseInt(input);
                if (valor < 0 || valor > 5) {
                    System.out.print("Avaliação deve ser um número entre 0 (não avaliado) e 5. Digite novamente: ");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida para avaliação. Deve ser um número inteiro. Digite novamente: ");
            }
        }
    }

    /**
     * Lê uma resposta "Sim" ou "Não" (S/N) do usuário através do {@link Scanner}.
     * A entrada é convertida para maiúsculas e comparada com "S" ou "N".
     * Continua solicitando a entrada até que 'S' ou 'N' seja digitado.
     * O prompt específico (ex: "Possui exemplar físico? (S/N): ") deve ser impresso
     * <em>antes</em> de chamar este método.
     *
     * @return {@code true} se o usuário digitar 'S' (ou 's'), {@code false} se digitar 'N' (ou 'n').
     */
    private boolean lerSimNao() {
        while (true) {
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("S")) return true;
            if (input.equals("N")) return false;
            System.out.print("Opção inválida. Por favor, digite S para Sim ou N para Não: ");
        }
    }

    /**
     * Lê uma lista de strings do usuário, onde os itens são separados por vírgula.
     * <p>
     * Este método imprime o prompt, que inclui o {@code campoLabel} e a instrução
     * sobre a separação por vírgula.
     * Se o {@code campoLabel} contiver a palavra "opcional" (case-insensitive),
     * uma entrada em branco resultará em uma lista vazia. Caso contrário, se a entrada
     * for em branco para um campo obrigatório, o usuário será solicitado novamente.
     * As strings resultantes são trimadas e entradas vazias (após o split) são removidas.
     * </p>
     *
     * @param campoLabel O rótulo do campo a ser exibido no prompt (ex: "Elenco principal").
     *                   Pode indicar opcionalidade (ex: "Elenco (opcional)").
     * @return Uma {@link List} de strings contendo os itens fornecidos pelo usuário.
     *         Retorna uma lista vazia se a entrada for em branco e o campo for opcional,
     *         ou se nenhum item válido for fornecido após o split.
     */
    private List<String> lerLista(String campoLabel) {
        System.out.print(campoLabel + " (separado por vírgula): ");
        while (true) {
            String input = scanner.nextLine().trim();
            // A opcionalidade é verificada pela presença de "(opcional)" no label,
            // mas a lógica de validação de campo vazio é melhor tratada no método chamador
            // ou por um 'validarCampoVazioListaNaoOpcional' se necessário.
            // Aqui, se o campoLabel não indica opcionalidade explícita, e o usuário
            // digita enter, a lista será vazia. O 'validarCampoVazio' é para strings únicas.
            // Para listas, a validação de "não pode ser vazio" se aplica a cada item *após* o split,
            // ou ao input como um todo se nenhum item for obrigatório.

            // Se o campo é obrigatório e o usuário não digitou nada, validarCampoVazio o pegaria antes se fosse uma string única.
            // Para listas, se for obrigatório ter pelo menos um item, a validação seria:
            // if (input.isBlank() && !campoLabel.toLowerCase().contains("opcional")) {
            //     System.out.print("'" + campoLabel.replaceFirst("\\s*\\(.*?\\):*$", "").trim() +
            //                       "' requer pelo menos um item. Digite novamente: ");
            //     continue;
            // }

            if (input.isBlank()) {
                // Se for opcional ou se uma lista vazia for aceitável por padrão
                return new ArrayList<>();
            }

            List<String> items = Arrays.stream(input.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty()) // Remove strings vazias resultantes de ",,", ou "item1, ,item2"
                    .collect(Collectors.toList());

            // Se o campo não é opcional e a lista resultante está vazia (ex: usuário digitou só vírgulas)
            if (items.isEmpty() && !campoLabel.toLowerCase().contains("opcional")) {
                System.out.print("'" + campoLabel.replaceFirst("\\s*\\(.*?\\):*$", "").trim() +
                        "' requer pelo menos um item válido. Digite novamente: ");
                continue;
            }
            return items;
        }
    }

    /**
     * Valida se uma string fornecida não está em branco (ou seja, não é {@code null},
     * vazia ou composta apenas por espaços em branco).
     * <p>
     * Se a string for inválida (em branco), lança uma {@link IllegalArgumentException}
     * com uma mensagem formatada incluindo o nome do campo.
     * Caso contrário, retorna a string original com espaços em branco das extremidades removidos.
     * </p>
     *
     * @param valor O valor da string a ser validada.
     * @param campo O nome do campo que está sendo validado (usado na mensagem de exceção).
     *              Ex: "Título", "Autor".
     * @return A string original, trimada, se for válida.
     * @throws IllegalArgumentException se o {@code valor} for {@code null} ou em branco.
     *         A mensagem da exceção será "O campo '[campo]' não pode estar vazio."
     */
    private String validarCampoVazio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo '" + campo + "' não pode estar vazio.");
        }
        return valor.trim();
    }
    private int lerAvaliacao() {
        while (true) {
            try {
                System.out.print("Avaliação (1-5): "); // Adicionei o prompt aqui para ficar mais claro
                String input = scanner.nextLine().trim();
                if (input.isEmpty()){
                    System.out.print("Avaliação não pode ser vazia. Digite um número entre 1 e 5: ");
                    continue;
                }
                int avaliacao = Integer.parseInt(input);
                if (avaliacao < 1 || avaliacao > 5) {
                    System.out.print("Avaliação deve ser entre 1 e 5. Digite novamente: ");
                    continue; // Adicionado para garantir que o loop continue na falha
                }
                return avaliacao;
            } catch (NumberFormatException e) {
                System.out.print("Valor inválido. Digite um número entre 1 e 5: ");
            }
        }
    }
    /**
     * Valida se o ano de encerramento de uma série não é anterior ao ano de lançamento.
     * <p>
     * Um ano de encerramento igual a 0 (zero) é considerado válido, indicando que
     * a série ainda não encerrou ou está em andamento.
     * Se a validação falhar (ano de encerramento < ano de lançamento e ano de encerramento != 0),
     * uma {@link IllegalArgumentException} é lançada.
     * </p>
     *
     * @param anoLancamento   O ano de lançamento da série.
     * @param anoEncerramento O ano de encerramento da série.
     * @throws IllegalArgumentException se {@code anoEncerramento != 0} e
     *                                  {@code anoEncerramento < anoLancamento}.
     */
    private void validarAnoEncerramento(int anoLancamento, int anoEncerramento) {
        if (anoEncerramento != 0 && anoEncerramento < anoLancamento) {
            throw new IllegalArgumentException("O ano de encerramento (" + anoEncerramento +
                    ") não pode ser anterior ao ano de lançamento (" + anoLancamento + ").");
        }
    }
}