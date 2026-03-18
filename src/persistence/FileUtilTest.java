package persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de testes para a classe utilitária FileUtil.
 * <p>
 * Testa as operações de escrita e leitura de arquivos em diversos cenários.
 * </p>
 */
class FileUtilTest {

    // Anotação do JUnit 5 que cria um diretório temporário para cada método de teste,
    // garantindo que os testes não interfiram uns com os outros e não deixem lixo no sistema.
    @TempDir
    Path diretorioTemporario;

    /**
     * Testa se a operação de escrita básica funciona, criando um arquivo com o conteúdo esperado.
     */
    @Test
    @DisplayName("Teste de escrita bem-sucedida em arquivo")
    void escreverEmArquivo_DeveCriarArquivoComConteudo() throws IOException {
        // Preparação (Arrange)
        Path arquivoDeTeste = diretorioTemporario.resolve("teste_escrita.txt");
        String conteudo = "Conteúdo de teste para o arquivo.";

        // Ação (Act)
        FileUtil.writeToFile(arquivoDeTeste.toString(), conteudo);

        // Verificação (Assert)
        assertTrue(Files.exists(arquivoDeTeste), "O arquivo deveria ter sido criado no diretório temporário.");
        assertEquals(conteudo, Files.readString(arquivoDeTeste), "O conteúdo do arquivo deveria ser exatamente o que foi escrito.");
    }

    /**
     * Testa o comportamento do método ao tentar escrever em um caminho que não existe ou é inválido.
     * O teste espera que o método lide com o erro internamente e não lance uma exceção,
     * o que é uma decisão de design (tratar o erro de forma silenciosa).
     */
    @Test
    @DisplayName("Teste de escrita em um caminho inválido")
    void escreverEmArquivo_DeveLidarComCaminhoInvalidoSemLancarExcecao() {
        // Preparação
        String caminhoInvalido = "/caminho/que/nao/existe/arquivo.txt"; // Exemplo para Linux/Mac
        String conteudo = "Qualquer conteúdo";

        // Ação e Verificação
        // Verifica se a chamada do método com um caminho inválido NÃO lança uma exceção.
        assertDoesNotThrow(() -> FileUtil.writeToFile(caminhoInvalido, conteudo),
                "A escrita em um caminho inválido não deveria lançar uma exceção.");
    }

    /**
     * Testa se a operação de leitura de um arquivo existente retorna seu conteúdo corretamente.
     */
    @Test
    @DisplayName("Teste de leitura de arquivo existente")
    void lerDeArquivo_DeveRetornarConteudoDoArquivo() throws IOException {
        // Preparação
        Path arquivoDeTeste = diretorioTemporario.resolve("teste_leitura.txt");
        String conteudoEsperado = "Olá, mundo da leitura de arquivos!";
        Files.writeString(arquivoDeTeste, conteudoEsperado); // Prepara o arquivo com conteúdo

        // Ação
        String conteudoLido = FileUtil.readFromFile(arquivoDeTeste.toString());

        // Verificação
        assertEquals(conteudoEsperado, conteudoLido, "O conteúdo lido deve ser igual ao conteúdo original do arquivo.");
    }

    /**
     * Testa o comportamento do método ao tentar ler um arquivo que não existe.
     * Espera-se que o método retorne `null` neste cenário.
     */
    @Test
    @DisplayName("Teste de leitura de arquivo inexistente")
    void lerDeArquivo_DeveRetornarNuloParaArquivoInexistente() {
        // Preparação
        Path arquivoInexistente = diretorioTemporario.resolve("nao_existe.txt");

        // Ação
        String conteudo = FileUtil.readFromFile(arquivoInexistente.toString());

        // Verificação
        assertNull(conteudo, "A leitura de um arquivo que não existe deveria retornar null.");
    }

    /**
     * Teste de ciclo completo: escreve dados em um arquivo e depois os lê de volta,
     * verificando se a informação permanece íntegra, incluindo caracteres especiais e quebras de linha.
     */
    @Test
    @DisplayName("Teste de ciclo de escrita e leitura")
    void escreverEler_DeveManterIntegridadeDoConteudo() throws IOException {
        // Preparação
        Path arquivoDeTeste = diretorioTemporario.resolve("teste_integridade.txt");
        String conteudoOriginal = "Conteúdo com acentuação (á, é, ç)\nE com múltiplas linhas.\nFim do teste.";

        // Ação
        FileUtil.writeToFile(arquivoDeTeste.toString(), conteudoOriginal);
        String conteudoLido = FileUtil.readFromFile(arquivoDeTeste.toString());

        // Verificação
        assertEquals(conteudoOriginal, conteudoLido, "O conteúdo lido após a escrita deve ser idêntico ao original.");
    }
    /**
     * Testa se o método de escrita sobrescreve o conteúdo de um arquivo que já existe.
     */
    @Test
    @DisplayName("Teste de sobrescrita de arquivo")
    void escreverEmArquivo_DeveSobrescreverConteudoExistente() throws IOException {
        // Preparação
        Path arquivoDeTeste = diretorioTemporario.resolve("teste_sobrescrita.txt");
        String conteudoAntigo = "Este é o conteúdo original.";
        String conteudoNovo = "Este conteúdo é novo e deve substituir o antigo.";

        // Ação
        FileUtil.writeToFile(arquivoDeTeste.toString(), conteudoAntigo); // Escreve a primeira vez
        FileUtil.writeToFile(arquivoDeTeste.toString(), conteudoNovo);   // Escreve a segunda vez no mesmo arquivo

        // Verificação
        String conteudoFinal = FileUtil.readFromFile(arquivoDeTeste.toString());
        assertEquals(conteudoNovo, conteudoFinal, "O conteúdo do arquivo deveria ter sido sobrescrito.");
        assertNotEquals(conteudoAntigo, conteudoFinal, "O conteúdo antigo não deveria mais existir no arquivo.");
    }
}