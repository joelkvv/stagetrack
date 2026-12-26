package com.stagetrack.api.erreur;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.TreeMap;

/** Toutes les erreurs sortent au même format (ProblemDetail, la norme RFC 9457). */
@RestControllerAdvice
public class GestionErreurs extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders entetes, HttpStatusCode code, WebRequest requete) {
        Map<String, String> erreurs = new TreeMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> erreurs.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Certains champs sont incorrects");
        probleme.setProperty("erreurs", erreurs);
        return handleExceptionInternal(ex, probleme, entetes, code, requete);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders entetes, HttpStatusCode code, WebRequest requete) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Le contenu envoyé est illisible : vérifiez les dates et le statut");
        return handleExceptionInternal(ex, probleme, entetes, code, requete);
    }
}
