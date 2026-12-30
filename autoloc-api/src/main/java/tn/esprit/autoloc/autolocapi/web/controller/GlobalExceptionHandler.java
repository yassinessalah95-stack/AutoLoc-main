package tn.esprit.autoloc.autolocapi.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.esprit.autoloc.autolocapi.exception.ConflictException;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String TIMESTAMP_KEY = "timestamp";
    private static final String STATUS_KEY = "status";
    private static final String ERROR_KEY = "error";
    private static final String MESSAGE_KEY = "message";

    // ── 404 Not Found ──────────────────────────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    // ── 400 Bad Request (validation métier manuelle) ───────────────────────────
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(
            IllegalArgumentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }

    // ── 400 Bad Request (@Valid — erreurs de validation des DTO) ──────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex) {

        // Collecte tous les messages d'erreur par champ
        List<Map<String, String>> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> {
                    Map<String, String> error = new LinkedHashMap<>();
                    error.put("champ", fieldError.getField());
                    error.put("message", fieldError.getDefaultMessage());
                    error.put("valeur", String.valueOf(fieldError.getRejectedValue()));
                    return error;
                })
                .collect(Collectors.toList());

        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put(TIMESTAMP_KEY, LocalDateTime.now(Clock.systemUTC()));
        errorResponse.put(STATUS_KEY, HttpStatus.BAD_REQUEST.value());
        errorResponse.put(ERROR_KEY, "Erreur de validation");
        errorResponse.put("erreurs", fieldErrors);

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // ── 400 Bad Request (JSON illisible, énumération ou date invalide) ─────────
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableException(
            HttpMessageNotReadableException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request",
                "Corps de la requête illisible ou valeur invalide (vérifier le JSON, les énumérations et les dates)");
    }

    // ── 400 Bad Request (paramètre ou identifiant du mauvais type) ─────────────
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatchException(
            MethodArgumentTypeMismatchException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request",
                "Valeur invalide pour le paramètre '" + ex.getName() + "'");
    }

    // ── 409 Conflict ───────────────────────────────────────────────────────────
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> handleConflictException(ConflictException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Conflict", ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityException(
            DataIntegrityViolationException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Conflict",
                "Opération impossible : valeur déjà utilisée, donnée obligatoire absente ou données liées existantes");
    }

    // ── 500 Internal Server Error ──────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        // Erreurs déjà qualifiées par Spring MVC (404, 405, 415, paramètre manquant...)
        if (ex instanceof ErrorResponse erreurSpring) {
            HttpStatus status = HttpStatus.valueOf(erreurSpring.getStatusCode().value());
            return buildResponse(status, status.getReasonPhrase(), erreurSpring.getBody().getDetail());
        }
        log.error("Erreur inattendue", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error", "Erreur interne du serveur");
    }

    // ── Méthode utilitaire ─────────────────────────────────────────────────────
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put(TIMESTAMP_KEY, LocalDateTime.now(Clock.systemUTC()));
        body.put(STATUS_KEY, status.value());
        body.put(ERROR_KEY, error);
        body.put(MESSAGE_KEY, message);
        return new ResponseEntity<>(body, status);
    }
}
