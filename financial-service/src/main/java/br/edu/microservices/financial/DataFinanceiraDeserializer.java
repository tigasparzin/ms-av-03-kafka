package br.edu.microservices.financial;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class DataFinanceiraDeserializer extends ValueDeserializer<LocalDate> {
    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) {
        if (parser.currentToken() != JsonToken.VALUE_STRING) {
            return context.reportInputMismatch(LocalDate.class, "Informe uma data como texto AAAA-MM-DD.");
        }
        String value = parser.getString();
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw context.weirdStringException(value, LocalDate.class, "Use o formato AAAA-MM-DD.");
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw context.weirdStringException(value, LocalDate.class, "Informe uma data existente no calendário.");
        }
    }
}
