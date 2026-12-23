package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObraTest {

    @Test
    void requiresCatalogIdTypeAndNonBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> obra("", TipoObra.LIVRO, "Título"));
        assertThrows(IllegalArgumentException.class, () -> obra("obra-1", null, "Título"));
        assertThrows(IllegalArgumentException.class, () -> obra("obra-1", TipoObra.LIVRO, "  "));
    }

    @Test
    void copiesElencoToKeepCatalogMetadataImmutable() {
        ArrayList<String> elenco = new ArrayList<>(List.of("Pessoa"));
        Obra obra = new Obra("obra-1", TipoObra.FILME, "Filme", null, null, null, null,
                null, null, null, null, null, elenco, null, null);
        elenco.add("Outra Pessoa");

        assertEquals(List.of("Pessoa"), obra.elenco());
        assertThrows(UnsupportedOperationException.class, () -> obra.elenco().add("Terceira Pessoa"));
    }

    private Obra obra(String id, TipoObra tipo, String titulo) {
        return new Obra(id, tipo, titulo, null, null, null, null,
                null, null, null, null, null, null, null, null);
    }
}
