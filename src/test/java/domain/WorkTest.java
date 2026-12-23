package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WorkTest {

    @Test
    void requiresCatalogIdTypeAndNonBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> obra(null, WorkType.LIVRO, "Título"));
        assertThrows(IllegalArgumentException.class,
                () -> obra(UUID.randomUUID(), null, "Título"));
        assertThrows(IllegalArgumentException.class,
                () -> obra(UUID.randomUUID(), WorkType.LIVRO, "  "));
    }

    @Test
    void copiesElencoToKeepCatalogMetadataImmutable() {
        ArrayList<String> elenco = new ArrayList<>(List.of("Pessoa"));
        Work obra = new Work(UUID.randomUUID(), WorkType.FILME, "Filme", null, null, null, null,
                null, null, null, null, null, elenco, null, null);
        elenco.add("Outra Pessoa");

        assertEquals(List.of("Pessoa"), obra.elenco());
        assertThrows(UnsupportedOperationException.class, () -> obra.elenco().add("Terceira Pessoa"));
    }

    private Work obra(UUID id, WorkType tipo, String titulo) {
        return new Work(id, tipo, titulo, null, null, null, null,
                null, null, null, null, null, null, null, null);
    }
}
