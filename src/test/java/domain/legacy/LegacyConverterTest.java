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
import org.junit.jupiter.api.Test;
import persistence.MediaRepositoryGson;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class LegacyConverterTest {
    private static final LocalDate DATA_CONSUMIDO = LocalDate.of(2024, 2, 29);

    @Test
    void convertsUnconsumedMediaToWantToConsumeWithoutNoteOrCompletionDate() {
        Book livro = livro();
        LegacyConverter.Conversion conversao = conversor().converter(livro);

        assertEquals(RecordStatus.QUERO_CONSUMIR, conversao.registro().getStatus());
        assertNull(conversao.registro().getNota());
        assertNull(conversao.registro().getDataConclusao());
        assertNull(conversao.registro().getUsuarioId());
    }

    @Test
    void convertsConsumedMediaAndPreservesLegacyRatingScaleAndDate() {
        Book livro = livro();
        livro.setConsumido(true);
        livro.setAvaliacao(4);
        livro.setDataConsumido(DATA_CONSUMIDO);

        LegacyConverter.Conversion conversao = conversor().converter(livro);

        assertEquals(RecordStatus.CONCLUIDO, conversao.registro().getStatus());
        assertEquals(new BigDecimal("4.0"), conversao.registro().getNota());
        assertEquals(DATA_CONSUMIDO, conversao.registro().getDataConclusao());
    }

    @Test
    void consumedMediaWithZeroRatingRemainsCompletedWithoutNote() {
        Book livro = livro();
        livro.setConsumido(true);
        livro.setAvaliacao(0);

        LegacyConverter.Conversion conversao = conversor().converter(livro);

        // Consumido determina o status; a nota zero legada significa ausência, não nota zero.
        assertEquals(RecordStatus.CONCLUIDO, conversao.registro().getStatus());
        assertNull(conversao.registro().getNota());
    }

    @Test
    void convertsRatingFiveToFivePointZero() {
        Book livro = livro();
        livro.setAvaliacao(5);

        assertEquals(new BigDecimal("5.0"),
                conversor().converter(livro).registro().getNota());
    }

    @Test
    void rejectsLegacyRatingsOutsideZeroToFive() {
        for (int avaliacao : List.of(6, -1)) {
            Book livro = livro();
            livro.setAvaliacao(avaliacao);
            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> conversor().converter(livro));
            assertEquals("A avaliação legada deve estar entre 0 e 5.", erro.getMessage());
        }
    }

    @Test
    void rejectsEmptyTitle() {
        Book livro = livro();
        livro.setTitulo(" \t ");

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> conversor().converter(livro));

        assertEquals("O título da mídia não pode estar vazio.", erro.getMessage());
    }

    @Test
    void rejectsNullInputsAndNullUuidFromGenerator() {
        LegacyConverter conversor = conversor();

        assertThrows(IllegalArgumentException.class, () -> conversor.converter((Media) null));
        assertThrows(IllegalArgumentException.class,
                () -> conversor.converter((model.Series) null));
        assertThrows(IllegalArgumentException.class,
                () -> new LegacyConverter(() -> null).converter(livro()));
    }

    @Test
    void convertsOnlyRatedSeasonsAndUsesTheDomainAverage() {
        model.Series serieLegada = serieLegada();
        adicionarTemporada(serieLegada, 1, 5);
        adicionarTemporada(serieLegada, 2, 0);
        adicionarTemporada(serieLegada, 3, 4);

        domain.Series serieConvertida = conversor().converter(serieLegada);
        List<SeasonRating> temporadas = serieConvertida.getTemporadas();

        assertEquals(2, temporadas.size());
        assertEquals(List.of(1, 3), temporadas.stream()
                .map(SeasonRating::numeroTemporada).toList());
        assertEquals(Optional.of(new BigDecimal("4.5")), serieConvertida.calcularNotaMedia());
        assertEquals(serieLegada.calcularAvaliacaoMedia(),
                serieConvertida.calcularNotaMedia().orElseThrow().doubleValue());
    }

    @Test
    void seriesWithoutRatedSeasonsHaveNoDomainAverage() {
        model.Series serieLegada = serieLegada();
        adicionarTemporada(serieLegada, 1, 0);

        assertEquals(Optional.empty(), conversor().converter(serieLegada).calcularNotaMedia());
    }

    @Test
    void conversionDoesNotModifyLegacyMediaOrSeasonData() {
        Book livro = livro();
        livro.setConsumido(true);
        livro.setAvaliacao(4);
        livro.setReview("Resenha preservada");
        livro.setDataConsumido(DATA_CONSUMIDO);
        String tituloOriginal = livro.getTitulo();
        String reviewOriginal = livro.getReview();
        int avaliacaoOriginal = livro.getAvaliacao();
        LocalDate dataOriginal = livro.getDataConsumido();

        conversor().converter(livro);

        assertEquals(tituloOriginal, livro.getTitulo());
        assertEquals(reviewOriginal, livro.getReview());
        assertEquals(avaliacaoOriginal, livro.getAvaliacao());
        assertEquals(dataOriginal, livro.getDataConsumido());

        model.Series serie = serieLegada();
        adicionarTemporada(serie, 1, 5);
        adicionarTemporada(serie, 2, 0);
        List<Integer> notasOriginais = serie.getTemporadas().stream()
                .map(Season::getAvaliacao).toList();

        conversor().converter(serie);

        assertEquals(notasOriginais, serie.getTemporadas().stream()
                .map(Season::getAvaliacao).toList());
        assertEquals(2, serie.getTemporadas().size());
    }

    @Test
    void fixtureItemsConvertToDomainResultsWithoutChangingExpectedCounts() {
        List<Media> midias = new MediaRepositoryGson(
                Path.of("src/test/resources/fixtures/midias-legado.json").toString()).carregar();
        LegacyConverter conversor = conversor();
        int contagemObrasERegistros = 0;
        int contagemSeries = 0;
        int contagemAvaliacoesTemporada = 0;

        for (Media midia : midias) {
            if (midia instanceof model.Series serieLegada) {
                domain.Series serie = conversor.converter(serieLegada);
                contagemSeries++;
                contagemAvaliacoesTemporada += serie.getTemporadas().size();
            } else {
                LegacyConverter.Conversion conversao = conversor.converter(midia);
                assertNotNull(conversao.obra().id());
                assertNull(conversao.registro().getUsuarioId());
                contagemObrasERegistros++;
            }
        }

        assertEquals(3, midias.size());
        assertEquals(2, contagemObrasERegistros);
        assertEquals(1, contagemSeries);
        assertEquals(1, contagemAvaliacoesTemporada);
    }

    @Test
    void mapsBookAndFilmMetadataToTheMatchingWorkTypes() {
        LegacyConverter conversor = conversor();
        Book livro = livro();
        Movie filme = new Movie("Filme", "Drama", 2021, 100,
                "Direção", "Roteiro", List.of("Elenco"), "Original", "Plataforma");

        Work obraLivro = conversor.converter(livro).obra();
        Work obraFilme = conversor.converter(filme).obra();

        assertEquals(WorkType.LIVRO, obraLivro.tipo());
        assertEquals("Autora", obraLivro.autor());
        assertEquals(WorkType.FILME, obraFilme.tipo());
        assertEquals(100, obraFilme.duracaoMinutos());
        assertEquals(List.of("Elenco"), obraFilme.elenco());
    }

    @Test
    void generatedIdentifiersComeFromTheInjectedSupplier() {
        LegacyConverter conversor = conversor();

        LegacyConverter.Conversion conversao = conversor.converter(livro());

        assertEquals(new UUID(0L, 1L), conversao.obra().id());
        assertEquals(new UUID(0L, 2L), conversao.registro().getId());
    }

    private static LegacyConverter conversor() {
        return new LegacyConverter(geradorUuid());
    }

    private static Supplier<UUID> geradorUuid() {
        AtomicLong contador = new AtomicLong();
        return () -> new UUID(0L, contador.incrementAndGet());
    }

    private static Book livro() {
        return new Book("Livro", "Autora", "Editora", "123", 2020, "Drama", true);
    }

    private static model.Series serieLegada() {
        return new model.Series("Série", "Drama", 2020, 2022,
                List.of("Elenco"), "Original", "Plataforma");
    }

    private static void adicionarTemporada(model.Series serie, int numero, int avaliacao) {
        Season temporada = new Season(numero, 8, 2020);
        temporada.setAvaliacao(avaliacao);
        serie.adicionarTemporada(temporada);
    }
}
