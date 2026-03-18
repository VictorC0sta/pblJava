package persistence;

import model.Midia;
import java.util.List;

/**
 * Interface que define o contrato para operações de persistência de objetos Midia.
 * <p>
 * Fornece os métodos básicos para salvar e carregar listas de mídias.
 * </p>
 */
public interface Repository {

    /**
     * Persiste a lista de mídias no repositório.
     *
     * @param midias Lista de objetos Midia a serem salvos
     */
    void salvar(List<Midia> midias);

    /**
     * Recupera a lista de mídias do repositório.
     *
     * @return Lista de objetos Midia carregados
     */
    List<Midia> carregar();
}