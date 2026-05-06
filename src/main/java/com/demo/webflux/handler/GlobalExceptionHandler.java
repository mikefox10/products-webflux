package com.demo.webflux.handler;

import com.demo.webflux.exception.DuplicateProductException;
import com.demo.webflux.exception.ProductNotFoundException;
import com.demo.webflux.model.dto.ApiResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 - Producto no encontrado
    @ExceptionHandler(ProductNotFoundException.class)
    public Mono<ResponseEntity<ApiResponseDTO<Void>>> handleNotFound(ProductNotFoundException ex) {
        return Mono.just(ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponseDTO.error(ex.getMessage())));
    }

    // 409 - Producto duplicado
    @ExceptionHandler(DuplicateProductException.class)
    public Mono<ResponseEntity<ApiResponseDTO<Void>>> handleDuplicate(DuplicateProductException ex) {
        return Mono.just(ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponseDTO.error(ex.getMessage())));
    }

    // 400 - Errores de validación (jakarta.validation)
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ApiResponseDTO<Map<String, String>>>> handleValidation(WebExchangeBindException ex) {
        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Error de validación",
                        (e1, e2) -> e1 // en caso de claves duplicadas, conservar la primera
                ));

        ApiResponseDTO<Map<String, String>> response = ApiResponseDTO.<Map<String, String>>builder()
                .success(false)
                .message("Error de validación en los campos")
                .data(errors)
                .build();

        return Mono.just(ResponseEntity.badRequest().body(response));
    }

    // 500 - Error genérico
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiResponseDTO<Void>>> handleGeneric(Exception ex) {
        return Mono.just(ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponseDTO.error("Error interno del servidor: " + ex.getMessage())));
    }
}
