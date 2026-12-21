package persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import controller.MidiaController;
import model.Livro;
import model.Midia;
import com.google.gson.GsonBuilder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
     * Testa a falha ao usar um diretório existente como destino de arquivo.
     */
    @Test
    @DisplayName("Teste de escrita em um caminho inválido")
    void writeToFile_whenTargetIsDirectory_throwsIOException() {
        // Preparação
        Path caminhoInvalido = diretorioTemporario;

        // Ação e verificação
        assertThrows(RuntimeException.class,
                () -> FileUtil.writeToFile(caminhoInvalido.toString(), "Conteúdo"),
                "A escrita sobre um diretório deve informar a falha.");
    }

    @Test
    @DisplayName("JSON corrompido preserva o arquivo original")
    void load_whenJsonIsCorrupted_throwsAndPreservesOriginalFile() throws IOException {
        Path jsonFile = diretorioTemporario.resolve("midias.json");
        String corruptedJson = "{ JSON inválido";
        Files.writeString(jsonFile, corruptedJson);
        MidiaRepositoryGson repository = new MidiaRepositoryGson(jsonFile.toString());

        assertThrows(IllegalStateException.class, repository::carregar,
                "JSON corrompido deve gerar erro explícito.");
        assertEquals(corruptedJson, Files.readString(jsonFile),
                "O conteúdo original deve permanecer intacto.");
    }

    @Test
    @DisplayName("Falha de persistência não exibe sucesso no cadastro")
    void cadastrarLivro_whenPersistenceFails_doesNotReportSuccess() {
        Repository failingRepository = new Repository() {
            @Override
            public void salvar(List<Midia> midias) {
                throw new IllegalStateException("falha simulada");
            }

            @Override
            public List<Midia> carregar() {
                return new ArrayList<>();
            }
        };
        MidiaController controller = new MidiaController(failingRepository);
        Livro livro = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create()
                .fromJson("{}", Livro.class);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayOutputStream error = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        try (PrintStream capturedOut = new PrintStream(output);
             PrintStream capturedErr = new PrintStream(error)) {
            System.setOut(capturedOut);
            System.setErr(capturedErr);
            controller.cadastrarLivro(livro);
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        assertFalse(output.toString().contains("cadastrado com sucesso"),
                "Falha de persistência não deve exibir mensagem de sucesso.");
        assertTrue(error.toString().contains("Falha ao cadastrar"),
                "A falha deve ser informada em português.");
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