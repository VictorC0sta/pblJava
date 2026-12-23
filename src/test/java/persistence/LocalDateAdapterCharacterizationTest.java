package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LocalDateAdapterCharacterizationTest {

    @Test
    void writesIsoAndReadsValidNullAndInvalidValues() throws Exception {
        LocalDateAdapter adapter = new LocalDateAdapter();

        StringWriter text = new StringWriter();
        adapter.write(new JsonWriter(text), LocalDate.of(2024, 2, 29));
        assertEquals("\"2024-02-29\"", text.toString());

        assertEquals(LocalDate.of(2024, 2, 29),
                adapter.read(new JsonReader(new StringReader("\"2024-02-29\""))));
        assertNull(adapter.read(new JsonReader(new StringReader("null"))));
        // caracterização: comportamento anterior convertia a data inválida em null.
        JsonParseException exception = assertThrows(JsonParseException.class,
                () -> adapter.read(new JsonReader(new StringReader("\"31/02/2024\""))));
        assertTrue(exception.getMessage().contains("31/02/2024"));
        assertTrue(exception.getMessage().contains("YYYY-MM-DD"));
    }
}
