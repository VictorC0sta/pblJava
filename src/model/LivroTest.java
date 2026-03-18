package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Classe de testes para a classe Livro.
 * Verifica o funcionamento dos métodos getters, setters e lógica básica.
 */
public class LivroTest {

    private Livro livro;

    /**
     * Configura o ambiente de teste antes de cada método de teste.
     * Cria uma instância de Livro com valores padrão para os testes.
     */
    @BeforeEach
    void setUp() {
        livro = new Livro("O Senhor dos Anéis", "J.R.R. Tolkien",
                "HarperCollins", "978-0-061-23425-4", 1990,
                "Fantasia", true);
    }

    /**
     * Testa o método getAutor() da classe Livro.
     * Verifica se retorna o autor correto configurado no setUp.
     */
    @Test
    void testGetAutor() {
        assertEquals("J.R.R. Tolkien", livro.getAutor());
    }

    /**
     * Testa o método setAutor() da classe Livro.
     * Verifica se o autor é alterado corretamente.
     */
    @Test
    void testSetAutor() {
        livro.setAutor("George R.R. Martin");
        assertEquals("George R.R. Martin", livro.getAutor());
    }

    /**
     * Testa o método getEditora() da classe Livro.
     * Verifica se retorna a editora correta configurada no setUp.
     */
    @Test
    void testGetEditora() {
        assertEquals("HarperCollins", livro.getEditora());
    }

    /**
     * Testa o método setEditora() da classe Livro.
     * Verifica se a editora é alterada corretamente.
     */
    @Test
    void testSetEditora() {
        livro.setEditora("Penguin");
        assertEquals("Penguin", livro.getEditora());
    }

    /**
     * Testa o método getIsbn() da classe Livro.
     * Verifica se retorna o ISBN correto configurado no setUp.
     */
    @Test
    void testGetIsbn() {
        assertEquals("978-0-061-23425-4", livro.getIsbn());
    }

    /**
     * Testa o método setIsbn() da classe Livro.
     * Verifica se o ISBN é alterado corretamente.
     */
    @Test
    void testSetIsbn() {
        livro.setIsbn("123-4567890123");
        assertEquals("123-4567890123", livro.getIsbn());
    }

    /**
     * Testa o método isPossuiExemplar() da classe Livro.
     * Verifica se retorna o valor booleano correto configurado no setUp.
     */
    @Test
    void testPossuiExemplar() {
        assertTrue(livro.isPossuiExemplar());
    }

    /**
     * Testa o método setPossuiExemplar() da classe Livro.
     * Verifica se o status de possuir exemplar é alterado corretamente.
     */
    @Test
    void testSetPossuiExemplar() {
        livro.setPossuiExemplar(false);
        assertFalse(livro.isPossuiExemplar());
    }
}