package com.evaluacion.productosapi.controller;

import com.evaluacion.productosapi.service.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalException {

    private ResponseEntity<Map<String, Object>> crearError(String error, String detalle,
                                                           HttpServletRequest request, HttpStatus status) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", error);
        body.put("detalle", detalle);
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("path", request.getRequestURI());
        return new ResponseEntity<>(body, status);
    }

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> productoNoEncontrado(
            ProductoNoEncontradoException ex, HttpServletRequest request) {
        return crearError("Producto no encontrado", ex.getMessage(), request, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({StockInsuficienteException.class,
            IllegalArgumentException.class,
            CategoriaInvalidaException.class})
    public ResponseEntity<Map<String, Object>> badRequest(
            RuntimeException ex, HttpServletRequest request) {
        return crearError("Error en la solicitud", ex.getMessage(), request, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> errorGeneral(
            Exception ex, HttpServletRequest request) {
        return crearError("Error interno del servidor", ex.getMessage(), request, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}