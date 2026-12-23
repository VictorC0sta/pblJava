package domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Notas pessoais por temporada e média derivada da série. */
public final class Serie {
    private final List<AvaliacaoTemporada> temporadas = new ArrayList<>();

    public Serie() {
    }

    public Serie(List<AvaliacaoTemporada> temporadas) {
        if (temporadas == null) {
            throw new IllegalArgumentException("A lista de temporadas é obrigatória.");
        }
        temporadas.forEach(this::adicionarTemporada);
    }

    public void adicionarTemporada(AvaliacaoTemporada temporada) {
        if (temporada == null) {
            throw new IllegalArgumentException("A avaliação da temporada é obrigatória.");
        }
        temporadas.add(temporada);
    }

    public List<AvaliacaoTemporada> getTemporadas() {
        return List.copyOf(temporadas);
    }

    public Optional<BigDecimal> calcularNotaMedia() {
        List<BigDecimal> notas = temporadas.stream()
                .map(AvaliacaoTemporada::nota)
                .filter(nota -> nota != null)
                .toList();
        if (notas.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal soma = notas.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return Optional.of(soma.divide(BigDecimal.valueOf(notas.size()), 1, RoundingMode.HALF_UP));
    }
}
