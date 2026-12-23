package domain.repository;

import domain.Work;
import domain.WorkType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Contrato de consulta para as obras do domínio. */
public interface WorkRepository {
    /** Busca uma obra pelo identificador. */
    Optional<Work> buscarPorId(UUID id);

    /** Lista todas as obras disponíveis. */
    List<Work> listar();

    /** Busca obras cujo título corresponda ao termo informado. */
    List<Work> buscarPorTitulo(String titulo);

    /** Busca obras de um tipo específico. */
    List<Work> buscarPorTipo(WorkType tipo);

    /** Busca obras de um ano específico. */
    List<Work> buscarPorAno(Integer ano);
}
