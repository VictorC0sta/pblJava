package domain.repository;

import domain.UserRecord;

import java.util.Optional;
import java.util.UUID;

/** Contrato de persistência para os registros pessoais do domínio. */
public interface RecordRepository {
    /** Busca um registro pelo identificador. */
    Optional<UserRecord> buscarPorId(UUID id);

    /** Busca o registro de um usuário associado a uma obra. */
    Optional<UserRecord> buscarPorUsuarioEObra(UUID usuarioId, UUID obraId);

    /** Salva um registro. */
    void salvar(UserRecord registro);

    /**
     * Remove um registro somente quando o identificador e o usuário proprietário correspondem.
     *
     * @return {@code true} se um registro foi removido; {@code false} caso contrário
     */
    boolean removerPorIdEDono(UUID registroId, UUID usuarioId);
}
