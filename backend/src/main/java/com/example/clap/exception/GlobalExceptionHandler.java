package com.example.clap.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // Le indica que esta clase se encargará de gestionar las excepciones que se
                      // produzcan en nuestros controladores.
public class GlobalExceptionHandler {

        // Gestionar los errores de validación (@NotBlank, @Email...)
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> manejarErroresValidacion(
                        MethodArgumentNotValidException e) {

                // Obtener el mensaje de la primera validación que ha fallado
                String mensaje = e.getBindingResult()
                                .getFieldErrors()
                                .get(0)
                                .getDefaultMessage();

                // Crear la respuesta con el código y el mensaje
                Map<String, Object> respuesta = Map.of(
                                "status", 400,
                                "mensaje", mensaje);

                // Devolver 400 Bad Request con la respuesta JSON
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(respuesta);
        }

        // Gestionar los errores de correos electrónicos duplicados
        @ExceptionHandler(CorreoDuplicadoException.class)
        public ResponseEntity<Map<String, Object>> manejarCorreoDuplicado(
                        CorreoDuplicadoException e) {

                // Crear la respuesta con el código y el mensaje
                Map<String, Object> respuesta = Map.of(
                                "status", 409,
                                "mensaje", e.getMessage());

                // Devolver 409 Conflict con la respuesta JSON
                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(respuesta);
        }

}
