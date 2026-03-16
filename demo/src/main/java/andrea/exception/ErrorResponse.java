package andrea.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        int status,
        String message,
        LocalDateTime timestamp,
        Map<String, String> errors   // null per errori generici, popolato solo per la validazione
) {
    // Factory per errori generici (404, 409, 400 tipo errato)
    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, LocalDateTime.now(), null);
    }

    // Factory per errori di validazione con dettagli campo-per-campo
    public static ErrorResponse ofValidation(Map<String, String> errors) {
        return new ErrorResponse(400, "Errore di validazione", LocalDateTime.now(), errors);
    }
}
