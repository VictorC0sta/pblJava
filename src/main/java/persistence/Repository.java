package persistence;

import model.Media;
import java.util.List;

/**
 * Interface que define o contrato para operações de persistência de objetos Media.
 * <p>
 * Fornece os métodos básicos para salvar e carregar listas de mídias.
 * </p>
 */
public interface Repository {

    /**
     * Persiste a lista de mídias no repositório.
     *
     * @param midias Lista de objetos Media a serem salvos
     */
    void salvar(List<Media> midias);

    /**
     * Recupera a lista de mídias do repositório.
     *
     * @return Lista de objetos Media carregados
     */
    List<Media> carregar();
}