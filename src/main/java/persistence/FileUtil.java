package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/**
 * Classe utilitária para operações de leitura e escrita em arquivos de forma segura e eficiente.
 * <p>
 * Fornece métodos estáticos para manipulação de arquivos com tratamento de erros adequado,
 * criação automática de diretórios e codificação UTF-8 garantida.
 * </p>
 *
 * <p><b>Exemplo de uso:</b></p>
 * <pre>
 * // Escrever em arquivo
 * FileUtil.writeToFile("caminho/arquivo.txt", "Conteúdo do arquivo");
 *
 * // Ler de arquivo
 * String conteudo = FileUtil.readFromFile("caminho/arquivo.txt");
 * </pre>
 */
public class FileUtil {

    /**
     * Escreve o conteúdo fornecido em um arquivo no caminho especificado.
     * <p>
     * Características:
     * <ul>
     *   <li>Cria automaticamente os diretórios pais se não existirem</li>
     *   <li>Sobrescreve o arquivo se ele já existir</li>
     *   <li>Usa codificação UTF-8</li>
     *   <li>Trata erros de IO e segurança</li>
     * </ul>
     * </p>
     *
     * @param filePath O caminho completo para o arquivo (relativo ou absoluto).
     *        Não pode ser nulo ou vazio.
     * @param content  O conteúdo a ser escrito no arquivo. Se nulo, será tratado como string vazia.
     *
     * @throws IllegalArgumentException Se filePath for nulo ou vazio
     * @throws SecurityException Se não houver permissão para criar diretórios ou escrever no arquivo
     * @throws IOException Se ocorrer um erro de I/O durante a escrita
     *
     * @see StandardOpenOption#CREATE
     * @see StandardOpenOption#TRUNCATE_EXISTING
     * @see StandardOpenOption#WRITE
     */
    public static void writeToFile(String filePath, String content) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Caminho do arquivo não pode ser nulo ou vazio");
        }

        Path path = Paths.get(filePath);
        Path temporaryPath = null;
        try {
            Path absolutePath = path.toAbsolutePath();
            Path parentDir = absolutePath.getParent();
            Files.createDirectories(parentDir);
            String prefix = path.getFileName() == null ? "arquivo" : path.getFileName().toString();
            if (prefix.length() < 3) {
                prefix = "tmp-" + prefix;
            }
            temporaryPath = Files.createTempFile(parentDir, prefix, ".tmp");
            Files.write(temporaryPath,
                    (content != null ? content : "").getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
            try {
                Files.move(temporaryPath, absolutePath,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaryPath, absolutePath, StandardCopyOption.REPLACE_EXISTING);
            }
            temporaryPath = null;
        } catch (IOException e) {
            if (temporaryPath != null) {
                try {
                    Files.deleteIfExists(temporaryPath);
                } catch (IOException cleanupException) {
                    e.addSuppressed(cleanupException);
                }
            }
            throw new RuntimeException("Falha ao escrever no arquivo: " + path.toAbsolutePath(), e);
        } catch (SecurityException se) {
            if (temporaryPath != null) {
                try {
                    Files.deleteIfExists(temporaryPath);
                } catch (IOException cleanupException) {
                    se.addSuppressed(cleanupException);
                }
            }
            throw new SecurityException("Permissão negada para acessar o arquivo: " + path.toAbsolutePath(), se);
        }
    }

    /**
     * Lê todo o conteúdo de um arquivo como uma String.
     * <p>
     * Características:
     * <ul>
     *   <li>Usa codificação UTF-8</li>
     *   <li>Verifica se o arquivo existe e é legível antes de tentar ler</li>
     *   <li>Retorna null se o arquivo não existir ou não puder ser lido</li>
     *   <li>Trata erros de IO e segurança</li>
     * </ul>
     * </p>
     *
     * @param filePath O caminho completo para o arquivo a ser lido (relativo ou absoluto).
     *        Não pode ser nulo ou vazio.
     * @return O conteúdo do arquivo como String, ou null se:
     *         - O arquivo não existir
     *         - Não puder ser lido
     *         - Estiver vazio
     *
     * @throws IllegalArgumentException Se filePath for nulo ou vazio
     * @throws SecurityException Se não houver permissão para ler o arquivo
     * @throws IOException Se ocorrer um erro de I/O durante a leitura
     *
     * @see Files#readString(Path, java.nio.charset.Charset)
     */
    public static String readFromFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Caminho do arquivo não pode ser nulo ou vazio");
        }

        Path path = Paths.get(filePath);
        try {
            if (!Files.exists(path) || !Files.isReadable(path)) {
                return null;
            }
            String content = Files.readString(path, StandardCharsets.UTF_8);
            return content.isEmpty() ? null : content;
        } catch (IOException e) {
            throw new RuntimeException("Falha ao ler o arquivo: " + path.toAbsolutePath(), e);
        } catch (SecurityException se) {
            throw new SecurityException("Permissão negada para ler o arquivo: " + path.toAbsolutePath(), se);
        }
    }
}