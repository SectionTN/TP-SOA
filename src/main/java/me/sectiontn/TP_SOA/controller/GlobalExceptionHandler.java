package me.sectiontn.TP_SOA.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Gestionnaire global d'exceptions : renvoie une réponse JSON propre
 * sans passer par le /error interne de Spring Boot.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Ex. : « Étudiant introuvable » levé par le service. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(ResponseStatusException ex) {
        int status = ex.getStatusCode().value();
        return ErrorMessages.response(status, ex.getReason() != null ? ex.getReason() : ErrorMessages.forStatus(status));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException ex) {
        return ErrorMessages.response(400, "Corps de la requête invalide ou JSON malformé");
    }

    /** Ex. : GET /api/students/abc (l'id doit être un nombre). */
    @ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(TypeMismatchException ex) {
        return ErrorMessages.response(400, "Paramètre invalide : " + ex.getPropertyName());
    }

    /** Ex. : GET /api/auth/login (le login n'accepte que POST). */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(Map.of(
                        "status", 405,
                        "error", ErrorMessages.forStatus(405),
                        "methodesAutorisees", ex.getSupportedMethods() != null ? ex.getSupportedMethods() : new String[0]));
    }

    /** Erreurs MVC standard (404, 415...) avec leur vrai code, sinon 500 journalisé. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        if (ex instanceof ErrorResponse errorResponse) {
            return ErrorMessages.response(errorResponse.getStatusCode().value());
        }
        log.error("Erreur non gérée", ex);
        return ErrorMessages.response(500);
    }
}
