package ru.urfu.media.dto;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

final class PublicationDateDeserializer extends StdDeserializer<LocalDate> {
    private static final Pattern DATE = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");

    PublicationDateDeserializer() {
        super(LocalDate.class);
    }

    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.hasToken(JsonToken.VALUE_STRING)) {
            String value = parser.getText();
            if (DATE.matcher(value).matches()) {
                try {
                    LocalDate date = LocalDate.parse(value);
                    if (date.getYear() > 0) {
                        return date;
                    }
                } catch (DateTimeParseException ignored) {
                    // Report invalid dates through Jackson's request error handling.
                }
            }
        }
        return context.reportInputMismatch(LocalDate.class, "Expected a publication date in YYYY-MM-DD format");
    }
}
