package domain;

import java.util.List;
import java.util.UUID;

/**
 * Obra informativa do catálogo, sem estado pessoal de consumo ou avaliação.
 *
 * @param id identificador UUID da obra no catálogo
 * @param tipo categoria da obra
 * @param titulo título de exibição
 * @param genero gênero principal
 * @param ano ano de lançamento ou publicação
 * @param tituloOriginal título original, se conhecido
 * @param ondeAssistir disponibilidade para filmes ou séries
 * @param autor autoria de livro
 * @param editora editora de livro
 * @param isbn ISBN de livro
 * @param direcao direção de filme
 * @param roteiro roteiro de filme
 * @param elenco elenco de filme ou série
 * @param duracaoMinutos duração de filme
 * @param anoEncerramento ano de encerramento de série, se conhecido
 */
public record Obra(
        UUID id,
        TipoObra tipo,
        String titulo,
        String genero,
        Integer ano,
        String tituloOriginal,
        String ondeAssistir,
        String autor,
        String editora,
        String isbn,
        String direcao,
        String roteiro,
        List<String> elenco,
        Integer duracaoMinutos,
        Integer anoEncerramento) {

    /**
     * Valida o identificador, o tipo e o título, e protege a lista de elenco.
     *
     * @throws IllegalArgumentException se id, tipo ou título forem inválidos
     */
    public Obra {
        if (id == null) {
            throw new IllegalArgumentException("O identificador UUID da obra é obrigatório.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da obra é obrigatório.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título da obra não pode estar vazio.");
        }
        elenco = elenco == null ? null : List.copyOf(elenco);
    }
}
