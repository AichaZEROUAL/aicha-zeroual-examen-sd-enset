package ma.uca.ebank.transferservice.command.controllers;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.queryhandling.NoHandlerForQueryException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    /** Commande refusee par l'agregat (regle metier non respectee). */
    @ExceptionHandler(CommandExecutionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handle(CommandExecutionException exception) {
        return Map.of("error", String.valueOf(exception.getMessage()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handle(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(Map.of("error", String.valueOf(exception.getReason())));
    }

    /** Le beneficiary-service est arrete : la verification est impossible. */
    @ExceptionHandler(NoHandlerForQueryException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> handle(NoHandlerForQueryException exception) {
        return Map.of("error", "Service des beneficiaires indisponible");
    }
}
