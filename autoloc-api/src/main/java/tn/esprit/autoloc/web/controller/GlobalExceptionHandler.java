
package tn.esprit.autoloc.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Atelier 9 : Erreurs de validation DTO

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> erreurs = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors()
                .forEach(erreur ->
                        erreurs.put(
                                erreur.getField(),
                                erreur.getDefaultMessage()
                        )
                );

        return ResponseEntity.badRequest().body(erreurs);
    }

    // Ressource introuvable : 404

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex) {

        return construireReponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    // Erreur métier : 400

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            IllegalArgumentException ex) {

        return construireReponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    // Construire une réponse d'erreur

    private ResponseEntity<Map<String, Object>> construireReponse(
            HttpStatus statut, String message) {

        Map<String, Object> erreur = new LinkedHashMap<>();

        erreur.put("statut", statut.value());
        erreur.put("message", message);
        erreur.put("horodatage",
                LocalDateTime.now(
                        ZoneId.of("Africa/Tunis")
                ).toString());

        return ResponseEntity.status(statut).body(erreur);
    }
}
