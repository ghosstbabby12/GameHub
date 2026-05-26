package com.gamehub.store.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(String titulo, int solicitado, int disponible) {
        super("Stock insuficiente para '" + titulo + "'. Solicitado: "
                + solicitado + ", disponible: " + disponible);
    }
}
