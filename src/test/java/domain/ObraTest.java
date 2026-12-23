package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ObraTest {

    @Test
    void requiresCatalogIdTypeAndNonBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> obra(null, TipoObra.LIVRO, "Título"));
        assertThrows(IllegalArgumentException.class,
                () -> obra(UUID.randomUUID(), null, "Título"));
        assertThrows(IllegalArgumentException.class,
                () -> obra(UUID.randomUUID(), TipoObra.LIVRO, "  "));
    }

    @Test
    void copiesElencoToKeepCatalogMetadataImmutable() {
        ArrayList<String> elenco = new ArrayList<>(List.of("Pessoa"));
        Obra obra = new Obra(UUID.randomUUID(), TipoObra.FILME, "Filme", null, null, null, null,
                null, null, null, null, null, elenco, null, null);
        elenco.add("Outra Pessoa");

        assertEquals(List.of("Pessoa"), obra.elenco());
        assertThrows(UnsupportedOperationException.class, () -> obra.elenco().add("Terceira Pessoa"));
    }

    private Obra obra(UUID id, TipoObra tipo, String titulo) {
        return new Obra(id, tipo, titulo, null, null, null, null,
                null, null, null, null, null, null, null, null);
    }
}
