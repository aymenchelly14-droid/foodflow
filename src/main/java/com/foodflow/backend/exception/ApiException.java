package com.foodflow.backend.exception;

import org.springframework.http.HttpStatus;

/** Exception métier portant son code HTTP. */
public class ApiException extends RuntimeException {

    private final HttpStatus statut;

    public ApiException(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    public HttpStatus getStatut() {
        return statut;
    }

    public static ApiException introuvable(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException regle(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    public static ApiException conflit(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }

    public static ApiException nonAutorise(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, message);
    }
}
