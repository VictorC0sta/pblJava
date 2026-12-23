package model;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Classe de testes para a classe {@link Movie}.
 * <p>
 * Contém testes unitários para todos os métodos getters/setters e principais comportamentos da classe Filme.
 * </p>
 */
public class MovieTest {

    private Movie filme;
    private List<String> elenco;

    /**
     * Configura o ambiente de teste antes de cada método de teste.
     * <p>
     * Inicializa um objeto Filme com valores padrão para ser usado nos testes.
     * </p>
     */
    @BeforeEach
    void setUp() {
        elenco = Arrays.asList("Ator 1", "Ator 2", "Atriz 1");
        filme = new Movie("Interestelar", "Ficção Científica", 2014, 169,
                "Christopher Nolan", "Jonathan Nolan", elenco,
                "Interstellar", "Netflix");
    }

    /**
     * Testa o método getDuracao() da classe Filme.
     * Verifica se retorna a duração correta configurada no setUp.
     */
    @Test
    void testGetDuracao() {
        assertEquals(169, filme.getDuracao(), "Duração do filme deveria ser 169 minutos");
    }

    /**
     * Testa o método setDuracao() da classe Filme.
     * Verifica se a duração é atualizada corretamente.
     */
    @Test
    void testSetDuracao() {
        filme.setDuracao(180);
        assertEquals(180, filme.getDuracao(), "Duração do filme deveria ser atualizada para 180 minutos");
    }

    /**
     * Testa o método getDirecao() da classe Filme.
     * Verifica se retorna o diretor correto configurado no setUp.
     */
    @Test
    void testGetDirecao() {
        assertEquals("Christopher Nolan", filme.getDirecao(), "Diretor deveria ser Christopher Nolan");
    }

    /**
     * Testa o método setDirecao() da classe Filme.
     * Verifica se o diretor é atualizado corretamente.
     */
    @Test
    void testSetDirecao() {
        filme.setDirecao("Quentin Tarantino");
        assertEquals("Quentin Tarantino", filme.getDirecao(), "Diretor deveria ser atualizado para Quentin Tarantino");
    }

    /**
     * Testa o método getRoteiro() da classe Filme.
     * Verifica se retorna o roteirista correto configurado no setUp.
     */
    @Test
    void testGetRoteiro() {
        assertEquals("Jonathan Nolan", filme.getRoteiro(), "Roteirista deveria ser Jonathan Nolan");
    }

    /**
     * Testa o método setRoteiro() da classe Filme.
     * Verifica se o roteirista é atualizado corretamente.
     */
    @Test
    void testSetRoteiro() {
        filme.setRoteiro("Steven Spielberg");
        assertEquals("Steven Spielberg", filme.getRoteiro(), "Roteirista deveria ser atualizado para Steven Spielberg");
    }

    /**
     * Testa o método getElenco() da classe Filme.
     * Verifica se retorna o elenco correto configurado no setUp.
     */
    @Test
    void testGetElenco() {
        assertEquals(elenco, filme.getElenco(), "Elenco deveria corresponder ao configurado");
    }

    /**
     * Testa o método setElenco() da classe Filme.
     * Verifica se o elenco é atualizado corretamente.
     */
    @Test
    void testSetElenco() {
        List<String> novoElenco = Arrays.asList("Ator 3", "Atriz 2");
        filme.setElenco(novoElenco);
        assertEquals(novoElenco, filme.getElenco(), "Elenco deveria ser atualizado para nova lista");
    }

    /**
     * Testa o método getTituloOriginal() da classe Filme.
     * Verifica se retorna o título original correto configurado no setUp.
     */
    @Test
    void testGetTituloOriginal() {
        assertEquals("Interstellar", filme.getTituloOriginal(), "Título original deveria ser Interstellar");
    }

    /**
     * Testa o método setTituloOriginal() da classe Filme.
     * Verifica se o título original é atualizado corretamente.
     */
    @Test
    void testSetTituloOriginal() {
        filme.setTituloOriginal("Original Title");
        assertEquals("Original Title", filme.getTituloOriginal(), "Título original deveria ser atualizado");
    }

    /**
     * Testa o método getOndeAssistir() da classe Filme.
     * Verifica se retorna a plataforma correta configurada no setUp.
     */
    @Test
    void testGetOndeAssistir() {
        assertEquals("Netflix", filme.getOndeAssistir(), "Plataforma deveria ser Netflix");
    }

    /**
     * Testa o método setOndeAssistir() da classe Filme.
     * Verifica se a plataforma é atualizada corretamente.
     */
    @Test
    void testSetOndeAssistir() {
        filme.setOndeAssistir("Amazon Prime");
        assertEquals("Amazon Prime", filme.getOndeAssistir(), "Plataforma deveria ser atualizada para Amazon Prime");
    }

    /**
     * Testa o método exibirDetalhes() da classe Filme.
     * Verifica se o método executa sem lançar exceções.
     */
    @Test
    void testExibirDetalhes() {
        assertDoesNotThrow(() -> filme.exibirDetalhes(),
                "exibirDetalhes() deveria executar sem lançar exceções");
    }

    @Test
    void testExibirDetalhesComElencoNulo() {
        filme.setElenco(null);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        // caracterização: comportamento anterior lançava NullPointerException.
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            assertDoesNotThrow(filme::exibirDetalhes);
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(output.toString(StandardCharsets.UTF_8).lines()
                .anyMatch(line -> line.equals("Elenco: indisponível")));
    }
}