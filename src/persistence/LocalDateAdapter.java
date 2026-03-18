package persistence;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Adaptador Gson para serializar e desserializar objetos {@link java.time.LocalDate}.
 * Converte LocalDate para uma string no formato ISO (YYYY-MM-DD) e vice-versa.
 * Este adaptador é necessário porque o Gson, por padrão, pode ter problemas
 * para serializar/desserializar tipos do pacote java.time em ambientes Java 9+
 * devido ao sistema de módulos (JPMS).
 */
public class LocalDateAdapter extends TypeAdapter<LocalDate> {

    /**
     * Formato padrão para serializar/desserializar LocalDate.
     * ISO_LOCAL_DATE produz/espera strings como "2023-10-27".
     */
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Escreve um objeto LocalDate como uma string JSON formatada.
     *
     * @param out   O stream de escrita JSON.
     * @param value O objeto LocalDate a ser serializado. Pode ser null.
     * @throws IOException Se ocorrer um erro de IO durante a escrita.
     */
    @Override
    public void write(JsonWriter out, LocalDate value) throws IOException {
        if (value == null) {
            // Se o valor LocalDate for nulo, escreve um valor JSON nulo.
            out.nullValue();
        } else {
            // Formata o LocalDate para uma string usando o FORMATTER e a escreve.
            out.value(value.format(FORMATTER));
        }
    }

    /**
     * Lê uma string JSON e a converte de volta para um objeto LocalDate.
     *
     * @param in O stream de leitura JSON.
     * @return O objeto LocalDate desserializado, ou null se o valor JSON for nulo
     *         ou se a string não puder ser parseada para uma data válida.
     * @throws IOException Se ocorrer um erro de IO durante a leitura.
     */
    @Override
    public LocalDate read(JsonReader in) throws IOException {
        // Verifica se o próximo token no stream JSON é um valor nulo.
        if (in.peek() == JsonToken.NULL) {
            in.nextNull(); // Consome o token nulo.
            return null;   // Retorna null para o objeto LocalDate.
        } else {
            // Lê o próximo valor como uma string.
            String dateString = in.nextString();
            // Se a string lida for nula ou vazia, considera como data nula.
            if (dateString == null || dateString.trim().isEmpty()) {
                return null;
            }
            try {
                // Tenta parsear a string para um LocalDate usando o FORMATTER.
                return LocalDate.parse(dateString, FORMATTER);
            } catch (DateTimeParseException e) {
                // Se ocorrer um erro ao parsear (formato inválido), loga o erro e retorna null.
                // Em uma aplicação real, pode ser preferível lançar uma exceção mais específica
                // ou ter uma estratégia de tratamento de erro mais robusta.
                System.err.println("LocalDateAdapter: Erro ao parsear data da string JSON '" + dateString + "'. Formato esperado: YYYY-MM-DD. Erro: " + e.getMessage());
                return null;
            }
        }
    }
}