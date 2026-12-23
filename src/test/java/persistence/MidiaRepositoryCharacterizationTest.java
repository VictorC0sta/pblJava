package persistence;

import model.Livro;
import model.Midia;
import model.Serie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import model.Filme;
import model.Temporada;

import static org.junit.jupiter.api.Assertions.*;

class MidiaRepositoryCharacterizationTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void fixtureRoundTripPreservesLegacyJsonData() throws Exception {
        Path fixture = Path.of("src/test/resources/fixtures/midias-legado.json");
        assertTrue(Files.exists(fixture));

        Path fixtureCopy = temporaryDirectory.resolve("fixture-original.json");
        Files.copy(fixture, fixtureCopy);
        MidiaRepositoryGson fixtureRepository = new MidiaRepositoryGson(fixtureCopy.toString());
        List<Midia> fixtureItems = fixtureRepository.carregar();
        assertEquals(3, fixtureItems.size());

        Path destination = temporaryDirectory.resolve("midias.json");
        MidiaRepositoryGson repository = new MidiaRepositoryGson(destination.toString());
        repository.salvar(fixtureItems);

        List<Midia> loaded = repository.carregar();
        assertEquals(3, loaded.size());

        Livro livro = (Livro) loaded.get(0);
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

        Filme filme = (Filme) loaded.get(1);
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

        Serie serie = (Serie) loaded.get(2);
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

        Temporada temporada = serie.getTemporadas().getFirst();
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
        MidiaRepositoryGson repository = new MidiaRepositoryGson(destination.toString());
        Livro livro = new Livro("Livro com data", "Autora", "Editora", "1",
                2020, "Drama", true);
        livro.avaliar(4, "Resenha");
        assertEquals(LocalDate.now(), livro.getDataConsumido());

        repository.salvar(List.of(livro));
        String json = Files.readString(destination);
        assertTrue(json.contains(LocalDate.now().toString()));

        List<Midia> loaded = repository.carregar();
        assertEquals(LocalDate.now(), loaded.getFirst().getDataConsumido());
    }

    @Test
    void corruptJsonAndInvalidDateRemainExplicit() throws Exception {
        Path invalidJson = temporaryDirectory.resolve("corrompido.json");
        Files.writeString(invalidJson, "{ invalido");
        MidiaRepositoryGson repository = new MidiaRepositoryGson(invalidJson.toString());

        assertThrows(IllegalStateException.class, repository::carregar);
        assertEquals("{ invalido", Files.readString(invalidJson));

        String invalidDateJson = Files.readString(
                Path.of("src/test/resources/fixtures/midias-legado.json"))
                .replace("2024-02-29", "31/02/2024");
        Path invalidDateFile = temporaryDirectory.resolve("data-invalida.json");
        Files.writeString(invalidDateFile, invalidDateJson);

        List<Midia> loaded = new MidiaRepositoryGson(invalidDateFile.toString()).carregar();
        assertNull(((Livro) loaded.getFirst()).getDataConsumido());
    }
}
