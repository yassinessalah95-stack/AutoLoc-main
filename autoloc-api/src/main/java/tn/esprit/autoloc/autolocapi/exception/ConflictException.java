package tn.esprit.autoloc.autolocapi.exception;

/** Requête valide mais incompatible avec l'état actuel des données (HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
