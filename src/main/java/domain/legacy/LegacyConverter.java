package domain.legacy;

import domain.SeasonRating;
import domain.Work;
import domain.UserRecord;
import domain.RecordStatus;
import domain.WorkType;
import model.Movie;
import model.Book;
import model.Media;
import model.Season;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/** Converte os dados do modelo legado para os tipos do domínio novo. */
public final class LegacyConverter {
    public record Conversion(Work obra, UserRecord registro) {
    }

    private final Supplier<UUID> geradorUuid;

    public LegacyConverter(Supplier<UUID> geradorUuid) {
        if (geradorUuid == null) {
            throw new IllegalArgumentException("O gerador de UUID é obrigatório.");
        }
        this.geradorUuid = geradorUuid;
    }

    public Conversion converter(Media midia) {
        if (midia == null) {
            throw new IllegalArgumentException("A mídia legada não pode ser nula.");
        }
        validarTitulo(midia.getTitulo());
        validarAvaliacao(midia.getAvaliacao());

        Work obra;
        if (midia instanceof Book livro) {
            obra = new Work(novoUuid(), WorkType.LIVRO, livro.getTitulo(), livro.getGenero(),
                    livro.getAno(), null, null, livro.getAutor(), livro.getEditora(), livro.getIsbn(),
                    null, null, null, null, null);
        } else if (midia instanceof Movie filme) {
            obra = new Work(novoUuid(), WorkType.FILME, filme.getTitulo(), filme.getGenero(),
                    filme.getAno(), filme.getTituloOriginal(), filme.getOndeAssistir(),
                    null, null, null, filme.getDirecao(), filme.getRoteiro(),
                    filme.getElenco(), filme.getDuracao(), null);
        } else {
            throw new IllegalArgumentException(
                    "Somente livros e filmes podem ser convertidos para obra e registro.");
        }

        RecordStatus status = midia.isConsumido()
                ? RecordStatus.CONCLUIDO
                : RecordStatus.QUERO_CONSUMIR;
        LocalDate dataConclusao = status == RecordStatus.CONCLUIDO
                ? midia.getDataConsumido()
                : null;
        BigDecimal nota = converterAvaliacao(midia.getAvaliacao());
        UserRecord registro = UserRecord.legadoSemDono(
                novoUuid(), obra.id(), status, nota, midia.getReview(), dataConclusao,
                Clock.systemDefaultZone());
        return new Conversion(obra, registro);
    }

    public domain.Series converter(model.Series serie) {
        if (serie == null) {
            throw new IllegalArgumentException("A série legada não pode ser nula.");
        }
        validarTitulo(serie.getTitulo());
        validarAvaliacao(serie.getAvaliacao());
        List<Season> temporadasLegadas = serie.getTemporadas();
        if (temporadasLegadas == null) {
            throw new IllegalArgumentException("A lista de temporadas não pode ser nula.");
        }

        List<SeasonRating> avaliacoes = new ArrayList<>();
        for (Season temporada : temporadasLegadas) {
            if (temporada == null) {
                throw new IllegalArgumentException("A temporada legada não pode ser nula.");
            }
            int avaliacao = temporada.getAvaliacao();
            validarAvaliacao(avaliacao);
            if (avaliacao == 0) {
                continue;
            }
            avaliacoes.add(new SeasonRating(
                    novoUuid(), temporada.getNumero(), converterAvaliacao(avaliacao)));
        }
        return new domain.Series(avaliacoes);
    }

    private UUID novoUuid() {
        UUID uuid = geradorUuid.get();
        if (uuid == null) {
            throw new IllegalArgumentException("O gerador de UUID não pode retornar nulo.");
        }
        return uuid;
    }

    private static void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título da mídia não pode estar vazio.");
        }
    }

    private static void validarAvaliacao(int avaliacao) {
        if (avaliacao < 0 || avaliacao > 5) {
            throw new IllegalArgumentException("A avaliação legada deve estar entre 0 e 5.");
        }
    }

    private static BigDecimal converterAvaliacao(int avaliacao) {
        return avaliacao == 0 ? null : BigDecimal.valueOf(avaliacao).setScale(1);
    }
}
