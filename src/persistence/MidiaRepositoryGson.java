package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import model.*;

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
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Falha crítica ao salvar dados no arquivo '" + this.filePath + "': " + e.getMessage());
            // e.printStackTrace(); // Uncomment for debugging
        }
    }

    @Override
    public List<Midia> carregar() {
        String json = FileUtil.readFromFile(filePath);

        if (json == null || json.trim().isEmpty() || "null".equalsIgnoreCase(json.trim())) {
            return new ArrayList<>(); // Retorna lista vazia se o arquivo não existe ou está vazio
        }

        try {
            AllMidiasContainer container = gson.fromJson(json, AllMidiasContainer.class);
            if (container != null) {
                return container.getAllMidiasCombined(); // Helper method in AllMidiasContainer
            }
        } catch (JsonSyntaxException e) {
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Erro de sintaxe ao desserializar JSON do arquivo: '" + filePath + "'. Verifique o formato do arquivo.");
            System.err.println("Exceção Gson: " + e.getMessage());
            // Tentar carregar como formato antigo (lista plana de Midia) como fallback?
            // Isso adicionaria complexidade. Por agora, vamos assumir que se o arquivo existe
            // com este repositório, ele está no novo formato.
        } catch (Exception e) {
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Erro inesperado ao carregar mídias do arquivo: '" + filePath + "'.");
            // e.printStackTrace(); // Uncomment for debugging
        }
        return new ArrayList<>(); // Retorna lista vazia em caso de erro
    }

    // --- Métodos Opcionais para carregar listas específicas ---
    // Estes não fazem parte da interface Repository, mas podem ser úteis
    // se o Controller for adaptado para usá-los.

    public List<Livro> carregarApenasLivros() {
        String json = FileUtil.readFromFile(filePath);
        if (json == null || json.trim().isEmpty() || "null".equalsIgnoreCase(json.trim())) {
            return new ArrayList<>();
        }
        try {
            AllMidiasContainer container = gson.fromJson(json, AllMidiasContainer.class);
            return (container != null && container.getLivros() != null) ? new ArrayList<>(container.getLivros()) : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Erro ao carregar apenas livros: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Filme> carregarApenasFilmes() {
        String json = FileUtil.readFromFile(filePath);
        if (json == null || json.trim().isEmpty() || "null".equalsIgnoreCase(json.trim())) {
            return new ArrayList<>();
        }
        try {
            AllMidiasContainer container = gson.fromJson(json, AllMidiasContainer.class);
            return (container != null && container.getFilmes() != null) ? new ArrayList<>(container.getFilmes()) : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Erro ao carregar apenas filmes: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Serie> carregarApenasSeries() {
        String json = FileUtil.readFromFile(filePath);
        if (json == null || json.trim().isEmpty() || "null".equalsIgnoreCase(json.trim())) {
            return new ArrayList<>();
        }
        try {
            AllMidiasContainer container = gson.fromJson(json, AllMidiasContainer.class);
            return (container != null && container.getSeries() != null) ? new ArrayList<>(container.getSeries()) : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("MidiaRepositoryGsonComListasSeparadas: Erro ao carregar apenas séries: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}