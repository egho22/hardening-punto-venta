package com.curso.pv.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * V-05 (corregida): el cliente recibe un mensaje generico y un identificador de
 * referencia; el stack trace, la clase de la excepcion y la causa se quedan en el
 * log del servidor, donde el equipo puede buscarlos por esa referencia.
 */
@RestControllerAdvice
public class ManejadorGlobalDeErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalDeErrores.class);

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> noAutenticado(AuthenticationException excepcion) {
        return respuesta(HttpStatus.UNAUTHORIZED, "Credenciales invalidas", null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> sinPermiso(AccessDeniedException excepcion) {
        return respuesta(HttpStatus.FORBIDDEN, "No tienes permiso para esta operacion", null);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> conEstado(ResponseStatusException excepcion) {
        HttpStatus estado = HttpStatus.resolve(excepcion.getStatusCode().value());
        return respuesta(estado != null ? estado : HttpStatus.BAD_REQUEST, "Solicitud no valida", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejar(Exception excepcion) {
        String referencia = UUID.randomUUID().toString().substring(0, 8);
        // El detalle tecnico solo va al log del servidor
        log.error("Error no controlado ref={}", referencia, excepcion);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrio un error interno. Reporta la referencia al administrador.", referencia);
    }

    private ResponseEntity<Map<String, Object>> respuesta(HttpStatus estado, String mensaje, String referencia) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", estado.value());
        cuerpo.put("error", mensaje);
        if (referencia != null) {
            cuerpo.put("referencia", referencia);
        }
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
