package com.demo.webflux.exception;

public class DuplicateProductException extends RuntimeException {
    public DuplicateProductException(String name) {
        super("Ya existe un producto con el nombre: " + name);
    }
}
