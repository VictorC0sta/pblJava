package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import model.*;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MidiaRepositoryGson implements Repository {
    private final String filePath;
    private final Gson gson;

    /**
     * Constrói um repositório GSON com o caminho de arquivo especificado.
     * Os dados serão armazenados em um JSON estruturado com listas separadas para Livros, Filmes e Séries.
     *
     * @param filePath Caminho do arquivo JSON para persistência.
     */
    public MidiaRepositoryGson(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            this.filePath = "midias_app_data_structured.json"; // Default filename
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Caminho do arquivo não fornecido ou inválido. Usando padrão: " + this.filePath);
        } else {
            this.filePath = filePath;
        }

        try {
            Paths.get(this.filePath).toAbsolutePath(); // Validate path
        } catch (InvalidPathException e) {
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Caminho do arquivo '" + this.filePath + "' é inválido: " + e.getMessage() +
                    ". A persistência pode falhar.");
        }

        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter()) // Assuming you have this
                .setPrettyPrinting()
                .enableComplexMapKeySerialization() // Good to have
                // Não precisamos de RuntimeTypeAdapterFactory aqui porque estamos serializando
                // listas de tipos concretos (List<Livro>, List<Filme>, List<Serie>)
                // dentro do AllMidiasContainer. O Gson já sabe como lidar com isso.
                .create();
    }

    @Override
    public void salvar(List<Midia> midias) {
        AllMidiasContainer container = new AllMidiasContainer();
        if (midias != null) {
            for (Midia midia : midias) {
                container.addMidia(midia); // Helper method in AllMidiasContainer
            }
        }

        try {
            String json = gson.toJson(container);
            FileUtil.writeToFile(filePath, json); // Assuming you have FileUtil
        } catch (Exception e) { // Catch broader exceptions from Gson or FileUtil
            throw new IllegalStateException("Falha ao salvar mídias no arquivo '" + this.filePath + "': " + e.getMessage(), e);
        }
    }

    @Override
    public List<Midia> carregar() {
        AllMidiasContainer container = carregarContainer();
        return container.getAllMidiasCombined();
    }

    // --- Métodos Opcionais para carregar listas específicas ---
    // Estes não fazem parte da interface Repository, mas podem ser úteis
    // se o Controller for adaptado para usá-los.

    public List<Livro> carregarApenasLivros() {
        AllMidiasContainer container = carregarContainer();
        return container.getLivros() != null ? new ArrayList<>(container.getLivros()) : new ArrayList<>();
    }

    public List<Filme> carregarApenasFilmes() {
        AllMidiasContainer container = carregarContainer();
        return container.getFilmes() != null ? new ArrayList<>(container.getFilmes()) : new ArrayList<>();
    }

    public List<Serie> carregarApenasSeries() {
        AllMidiasContainer container = carregarContainer();
        return container.getSeries() != null ? new ArrayList<>(container.getSeries()) : new ArrayList<>();
    }

    private AllMidiasContainer carregarContainer() {
        java.nio.file.Path path = Paths.get(filePath);
        if (Files.notExists(path)) {
            return new AllMidiasContainer();
        }
        if (!Files.exists(path)) {
            throw new IllegalStateException("Não foi possível verificar o arquivo de mídias: '" + filePath + "'.");
        }

        String json;
        try {
            json = FileUtil.readFromFile(filePath);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Falha ao ler o arquivo de mídias '" + filePath + "': " + e.getMessage(), e);
        }
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalStateException("O arquivo de mídias '" + filePath + "' está vazio ou ilegível; os dados não foram alterados.");
        }

        try {
            AllMidiasContainer container = gson.fromJson(json, AllMidiasContainer.class);
            if (container == null) {
                throw new JsonSyntaxException("O JSON não contém um objeto de mídias.");
            }
            return container;
        } catch (JsonSyntaxException e) {
            throw new IllegalStateException("JSON inválido no arquivo de mídias '" + filePath + "'; o arquivo original foi preservado.", e);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Falha ao carregar o arquivo de mídias '" + filePath + "'; o arquivo original foi preservado.", e);
        }
    }
}