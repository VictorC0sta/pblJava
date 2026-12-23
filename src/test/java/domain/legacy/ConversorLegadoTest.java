package domain.legacy;

import domain.AvaliacaoTemporada;
import domain.Obra;
import domain.Registro;
import domain.StatusRegistro;
import domain.TipoObra;
import model.Filme;
import model.Livro;
import model.Midia;
import model.Temporada;
import org.junit.jupiter.api.Test;
import persistence.MidiaRepositoryGson;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class ConversorLegadoTest {
    private static final LocalDate DATA_CONSUMIDO = LocalDate.of(2024, 2, 29);

    @Test
    void convertsUnconsumedMediaToWantToConsumeWithoutNoteOrCompletionDate() {
        Livro livro = livro();
        ConversorLegado.Conversao conversao = conversor().converter(livro);

        assertEquals(StatusRegistro.QUERO_CONSUMIR, conversao.registro().getStatus());
        assertNull(conversao.registro().getNota());
        assertNull(conversao.registro().getDataConclusao());
        assertNull(conversao.registro().getUsuarioId());
    }

    @Test
    void convertsConsumedMediaAndPreservesLegacyRatingScaleAndDate() {
        Livro livro = livro();
        livro.setConsumido(true);
        livro.setAvaliacao(4);
        livro.setDataConsumido(DATA_CONSUMIDO);

        ConversorLegado.Conversao conversao = conversor().converter(livro);

        assertEquals(StatusRegistro.CONCLUIDO, conversao.registro().getStatus());
        assertEquals(new BigDecimal("4.0"), conversao.registro().getNota());
        assertEquals(DATA_CONSUMIDO, conversao.registro().getDataConclusao());
    }

    @Test
    void consumedMediaWithZeroRatingRemainsCompletedWithoutNote() {
        Livro livro = livro();
        livro.setConsumido(true);
        livro.setAvaliacao(0);

        ConversorLegado.Conversao conversao = conversor().converter(livro);

        // Consumido determina o status; a nota zero legada significa ausência, não nota zero.
        assertEquals(StatusRegistro.CONCLUIDO, conversao.registro().getStatus());
        assertNull(conversao.registro().getNota());
    }

    @Test
    void convertsRatingFiveToFivePointZero() {
        Livro livro = livro();
        livro.setAvaliacao(5);

        assertEquals(new BigDecimal("5.0"),
                conversor().converter(livro).registro().getNota());
    }

    @Test
    void rejectsLegacyRatingsOutsideZeroToFive() {
        for (int avaliacao : List.of(6, -1)) {
            Livro livro = livro();
            livro.setAvaliacao(avaliacao);
            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> conversor().converter(livro));
            assertEquals("A avaliação legada deve estar entre 0 e 5.", erro.getMessage());
        }
    }

    @Test
    void rejectsEmptyTitle() {
        Livro livro = livro();
        livro.setTitulo(" \t ");

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> conversor().converter(livro));

        assertEquals("O título da mídia não pode estar vazio.", erro.getMessage());
    }

    @Test
    void rejectsNullInputsAndNullUuidFromGenerator() {
        ConversorLegado conversor = conversor();

        assertThrows(IllegalArgumentException.class, () -> conversor.converter((Midia) null));
        assertThrows(IllegalArgumentException.class,
                () -> conversor.converter((model.Serie) null));
        assertThrows(IllegalArgumentException.class,
                () -> new ConversorLegado(() -> null).converter(livro()));
    }

    @Test
    void convertsOnlyRatedSeasonsAndUsesTheDomainAverage() {
        model.Serie serieLegada = serieLegada();
        adicionarTemporada(serieLegada, 1, 5);
        adicionarTemporada(serieLegada, 2, 0);
        adicionarTemporada(serieLegada, 3, 4);

        domain.Serie serieConvertida = conversor().converter(serieLegada);
        List<AvaliacaoTemporada> temporadas = serieConvertida.getTemporadas();

        assertEquals(2, temporadas.size());
        assertEquals(List.of(1, 3), temporadas.stream()
                .map(AvaliacaoTemporada::numeroTemporada).toList());
        assertEquals(Optional.of(new BigDecimal("4.5")), serieConvertida.calcularNotaMedia());
        assertEquals(serieLegada.calcularAvaliacaoMedia(),
                serieConvertida.calcularNotaMedia().orElseThrow().doubleValue());
    }

    @Test
    void seriesWithoutRatedSeasonsHaveNoDomainAverage() {
        model.Serie serieLegada = serieLegada();
        adicionarTemporada(serieLegada, 1, 0);

        assertEquals(Optional.empty(), conversor().converter(serieLegada).calcularNotaMedia());
    }

    @Test
    void conversionDoesNotModifyLegacyMediaOrSeasonData() {
        Livro livro = livro();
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

        model.Serie serie = serieLegada();
        adicionarTemporada(serie, 1, 5);
        adicionarTemporada(serie, 2, 0);
        List<Integer> notasOriginais = serie.getTemporadas().stream()
                .map(Temporada::getAvaliacao).toList();

        conversor().converter(serie);

        assertEquals(notasOriginais, serie.getTemporadas().stream()
                .map(Temporada::getAvaliacao).toList());
        assertEquals(2, serie.getTemporadas().size());
    }

    @Test
    void fixtureItemsConvertToDomainResultsWithoutChangingExpectedCounts() {
        List<Midia> midias = new MidiaRepositoryGson(
                Path.of("src/test/resources/fixtures/midias-legado.json").toString()).carregar();
        ConversorLegado conversor = conversor();
        int contagemObrasERegistros = 0;
        int contagemSeries = 0;
        int contagemAvaliacoesTemporada = 0;

        for (Midia midia : midias) {
            if (midia instanceof model.Serie serieLegada) {
                domain.Serie serie = conversor.converter(serieLegada);
                contagemSeries++;
                contagemAvaliacoesTemporada += serie.getTemporadas().size();
            } else {
                ConversorLegado.Conversao conversao = conversor.converter(midia);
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
        ConversorLegado conversor = conversor();
        Livro livro = livro();
        Filme filme = new Filme("Filme", "Drama", 2021, 100,
                "Direção", "Roteiro", List.of("Elenco"), "Original", "Plataforma");

        Obra obraLivro = conversor.converter(livro).obra();
        Obra obraFilme = conversor.converter(filme).obra();

        assertEquals(TipoObra.LIVRO, obraLivro.tipo());
        assertEquals("Autora", obraLivro.autor());
        assertEquals(TipoObra.FILME, obraFilme.tipo());
        assertEquals(100, obraFilme.duracaoMinutos());
        assertEquals(List.of("Elenco"), obraFilme.elenco());
    }

    @Test
    void generatedIdentifiersComeFromTheInjectedSupplier() {
        ConversorLegado conversor = conversor();

        ConversorLegado.Conversao conversao = conversor.converter(livro());

        assertEquals(new UUID(0L, 1L), conversao.obra().id());
        assertEquals(new UUID(0L, 2L), conversao.registro().getId());
    }

    private static ConversorLegado conversor() {
        return new ConversorLegado(geradorUuid());
    }

    private static Supplier<UUID> geradorUuid() {
        AtomicLong contador = new AtomicLong();
        return () -> new UUID(0L, contador.incrementAndGet());
    }

    private static Livro livro() {
        return new Livro("Livro", "Autora", "Editora", "123", 2020, "Drama", true);
    }

    private static model.Serie serieLegada() {
        return new model.Serie("Série", "Drama", 2020, 2022,
                List.of("Elenco"), "Original", "Plataforma");
    }

    private static void adicionarTemporada(model.Serie serie, int numero, int avaliacao) {
        Temporada temporada = new Temporada(numero, 8, 2020);
        temporada.setAvaliacao(avaliacao);
        serie.adicionarTemporada(temporada);
    }
}
