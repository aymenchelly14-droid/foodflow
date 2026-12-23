package com.foodflow.backend.exception;

import com.foodflow.backend.dto.ErreurResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.stream.Collectors;

/** Transforme les exceptions en réponses JSON lisibles par le front-end. */
@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErreurResponse> gererApiException(ApiException exception) {
        return ResponseEntity.status(exception.getStatut())
                .body(new ErreurResponse(exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> gererValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .collect(Collectors.joining(" ; "));
        return ResponseEntity.badRequest().body(new ErreurResponse(message));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErreurResponse> gererFichierTropGrand(MaxUploadSizeExceededException exception) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(new ErreurResponse("L'image ne doit pas dépasser 5 Mo."));
    }
}
