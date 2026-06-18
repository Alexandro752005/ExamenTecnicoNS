package com.ns.examentecnico.exception;

// RuntimeException para no obligar a declarar un "throws" en cada firma de método (Clean Code)
public class ReglaNegocioException extends RuntimeException {
    
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}