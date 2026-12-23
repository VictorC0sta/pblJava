package persistence;

import model.Book;
import model.Media;
import model.Series;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import model.Movie;
import model.Season;

import static org.junit.jupiter.api.Assertions.*;

class MediaRepositoryCharacterizationTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void fixtureRoundTripPreservesLegacyJsonData() throws Exception {
        Path fixture = Path.of("src/test/resources/fixtures/midias-legado.json");
        assertTrue(Files.exists(fixture));

        Path fixtureCopy = temporaryDirectory.resolve("fixture-original.json");
        Files.copy(fixture, fixtureCopy);
        MediaRepositoryGson fixtureRepository = new MediaRepositoryGson(fixtureCopy.toString());
        List<Media> fixtureItems = fixtureRepository.carregar();
        assertEquals(3, fixtureItems.size());

        Path destination = temporaryDirectory.resolve("midias.json");
        MediaRepositoryGson repository = new MediaRepositoryGson(destination.toString());
        repository.salvar(fixtureItems);

        List<Media> loaded = repository.carregar();
        assertEquals(3, loaded.size());

        Book livro = (Book) loaded.get(0);
        assertEquals("Livro Sintético", livro.getTitulo());
        assertEquals("Drama", livro.getGenero());
        assertEquals(2020, livro.getAno());
        assertEquals("Autora Sintética", livro.getAutor());
        assertEquals("Editora Teste", livro.getEditora());
        assertEquals("000-000", livro.getIsbn());
        assertTrue(livro.isPossuiExemplar());
        assertTrue(livro.isConsumido());
        assertEquals(4, livro.getAvaliacao());
        assertEquals("Resenha sintética", livro.getReview());
        assertEquals(LocalDate.of(2024, 2, 29), livro.getDataConsumido());

        Movie filme = (Movie) loaded.get(1);
        assertEquals("Filme Sintético", filme.getTitulo());
        assertEquals("Drama", filme.getGenero());
        assertEquals(2021, filme.getAno());
        assertEquals(100, filme.getDuracao());
        assertEquals("Direção Sintética", filme.getDirecao());
        assertEquals("Roteiro Sintético", filme.getRoteiro());
        assertEquals(List.of("Pessoa Um", "Pessoa Dois"), filme.getElenco());
        assertEquals("Synthetic Film", filme.getTituloOriginal());
        assertEquals("Plataforma Teste", filme.getOndeAssistir());
        assertFalse(filme.isConsumido());
        assertEquals(0, filme.getAvaliacao());
        assertNull(filme.getReview());
        assertNull(filme.getDataConsumido());

        Series serie = (Series) loaded.get(2);
        assertEquals("Série Sintética", serie.getTitulo());
        assertEquals("Drama", serie.getGenero());
        assertEquals(2022, serie.getAno());
        assertEquals(2022, serie.getAnoEncerramento());
        assertEquals(List.of("Pessoa Um"), serie.getElenco());
        assertEquals("Synthetic Series", serie.getTituloOriginal());
        assertEquals("Plataforma Teste", serie.getOndeAssistir());
        assertTrue(serie.isConsumido());
        assertEquals(5, serie.getAvaliacao());
        assertEquals("Resenha sintética", serie.getReview());
        assertEquals(LocalDate.of(2024, 3, 1), serie.getDataConsumido());
        assertEquals(1, serie.getTemporadas().size());

        Season temporada = serie.getTemporadas().getFirst();
        assertEquals(1, temporada.getNumero());
        assertEquals(8, temporada.getQuantidadeEpisodios());
        assertEquals(2022, temporada.getAno());
        assertEquals(5, temporada.getAvaliacao());
        assertEquals("Temporada sintética", temporada.getReview());
        assertFalse(Files.readString(destination).isBlank());
    }

    @Test
    void localDateAdapterWritesAndReadsIsoDate() throws Exception {
        Path destination = temporaryDirectory.resolve("datas.json");
        MediaRepositoryGson repository = new MediaRepositoryGson(destination.toString());
        Book livro = new Book("Livro com data", "Autora", "Editora", "1",
                2020, "Drama", true);
        livro.avaliar(4, "Resenha");
        assertEquals(LocalDate.now(), livro.getDataConsumido());

        repository.salvar(List.of(livro));
        String json = Files.readString(destination);
        assertTrue(json.contains(LocalDate.now().toString()));

        List<Media> loaded = repository.carregar();
        assertEquals(LocalDate.now(), loaded.getFirst().getDataConsumido());
    }

    @Test
    void corruptJsonAndInvalidDateRemainExplicit() throws Exception {
        Path invalidJson = temporaryDirectory.resolve("corrompido.json");
        Files.writeString(invalidJson, "{ invalido");
        MediaRepositoryGson repository = new MediaRepositoryGson(invalidJson.toString());

        assertThrows(IllegalStateException.class, repository::carregar);
        assertEquals("{ invalido", Files.readString(invalidJson));

        String invalidDateJson = Files.readString(
                Path.of("src/test/resources/fixtures/midias-legado.json"))
                .replace("2024-02-29", "31/02/2024");
        Path invalidDateFile = temporaryDirectory.resolve("data-invalida.json");
        Files.writeString(invalidDateFile, invalidDateJson);

        // caracterização: comportamento anterior carregava a data inválida como null.
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> new MediaRepositoryGson(invalidDateFile.toString()).carregar());
        assertTrue(exception.getMessage().contains(invalidDateFile.toString()));
        assertTrue(exception.getMessage().contains("arquivo original foi preservado"));
        assertEquals(invalidDateJson, Files.readString(invalidDateFile));
    }
}
