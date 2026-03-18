package persistence; // Ou o pacote onde seus testes estão (ex: controller)

import model.Midia;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/**
 * Implementação Fake da interface Repository para testes unitários do MidiaController.
 * Esta classe simula o comportamento de um repositório de persistência, mas armazena
 * os dados em memória, permitindo controle total sobre os dados carregados e salvos
 * durante os testes.
 */
public class FakeRepository implements Repository {

    private List<Midia> midiasArmazenadas = new ArrayList<>();
    private boolean salvarFoiChamado = false;
    private List<Midia> ultimaListaSalva = null;

    /**
     * Simula o carregamento de mídias. Retorna uma cópia da lista de mídias
     * atualmente configurada para ser "carregada".
     *
     * @return Uma nova lista contendo as mídias, ou null se configurado para tal.
     */
    @Override
    public List<Midia> carregar() {
        if (midiasArmazenadas == null) {
            return null; // Simula o caso de não haver dados ou erro ao carregar
        }
        // Retorna uma nova lista (cópia superficial) para simular que o chamador
        // recebe uma cópia, e não a referência interna, protegendo o estado do Fake.
        return new ArrayList<>(midiasArmazenadas);
    }

    /**
     * Simula o salvamento de uma lista de mídias. Substitui as mídias armazenadas
     * internamente pela nova lista fornecida.
     *
     * @param midias A lista de mídias a ser "salva".
     */
    @Override
    public void salvar(List<Midia> midias) {
        if (midias == null) {
            // Decide como lidar com `salvar(null)`. Pode lançar exceção ou tratar como lista vazia.
            // Para este fake, vamos tratar como se uma lista vazia fosse salva.
            this.midiasArmazenadas = new ArrayList<>();
            this.ultimaListaSalva = new ArrayList<>();
        } else {
            this.midiasArmazenadas = new ArrayList<>(midias); // Salva uma cópia
            this.ultimaListaSalva = new ArrayList<>(midias); // Guarda a lista exata que foi salva
        }
        this.salvarFoiChamado = true;
    }

    // --- Métodos auxiliares para configuração e verificação em testes ---

    /**
     * Configura o estado inicial das mídias que serão retornadas pelo método {@link #carregar()}.
     * Este método DEVE ser chamado ANTES que o MidiaController seja instanciado
     * (ou uma nova instância seja criada) se você quiser que ele carregue esses dados
     * específicos em seu construtor.
     *
     * @param midias A lista de mídias a ser pré-carregada, ou null para simular
     *               a ausência de dados.
     */
    public void preCarregarMidias(List<Midia> midias) {
        if (midias == null) {
            this.midiasArmazenadas = null;
        } else {
            this.midiasArmazenadas = new ArrayList<>(midias);
        }
        // Reseta flags para a próxima operação de teste, pois um novo "carregamento"
        // geralmente precede uma nova sequência de operações.
        resetFlagsDeTeste();
    }

    /**
     * Retorna uma visão não modificável da lista de mídias atualmente "armazenadas"
     * internamente no FakeRepository.
     *
     * @return Uma lista não modificável das mídias armazenadas.
     */
    public List<Midia> getMidiasArmazenadasInternamente() {
        if (midiasArmazenadas == null) {
            return Collections.emptyList(); // Retorna lista vazia se o armazenamento interno for null
        }
        return Collections.unmodifiableList(new ArrayList<>(midiasArmazenadas));
    }

    /**
     * Verifica se o método {@link #salvar(List)} foi chamado desde o último reset das flags.
     *
     * @return true se salvar() foi chamado, false caso contrário.
     */
    public boolean foiSalvarChamado() {
        return salvarFoiChamado;
    }

    /**
     * Retorna uma cópia não modificável da última lista de mídias que foi passada
     * para o método {@link #salvar(List)}.
     *
     * @return A última lista salva, ou null se salvar() não foi chamado ou se null foi salvo.
     */
    public List<Midia> getUltimaListaSalva() {
        if (ultimaListaSalva == null) {
            return null;
        }
        return Collections.unmodifiableList(new ArrayList<>(ultimaListaSalva));
    }

    /**
     * Reseta as flags de verificação de chamadas de métodos (como salvarFoiChamado)
     * para preparar o FakeRepository para uma nova interação de teste.
     */
    public void resetFlagsDeTeste() {
        this.salvarFoiChamado = false;
        this.ultimaListaSalva = null;
    }

    /**
     * Limpa todas as mídias "armazenadas" internamente e reseta as flags de teste.
     * Útil para garantir um estado limpo entre testes ou cenários de teste.
     */
    public void limparDadosArmazenados() {
        this.midiasArmazenadas = new ArrayList<>();
        resetFlagsDeTeste();
    }
}
