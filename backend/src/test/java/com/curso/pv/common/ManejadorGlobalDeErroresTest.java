package com.curso.pv.common;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** V-05: las respuestas de error no exponen detalles internos. */
class ManejadorGlobalDeErroresTest {

    private final ManejadorGlobalDeErrores manejador = new ManejadorGlobalDeErrores();

    @Test
    void unErrorInternoNoDevuelveStackTraceNiClase() {
        Exception excepcion = new IllegalStateException(
                "SQL [SELECT * FROM usuarios WHERE username = 'x'] fallo en com.curso.pv");

        ResponseEntity<Map<String, Object>> respuesta = manejador.manejar(excepcion);

        assertEquals(500, respuesta.getStatusCode().value());
        String cuerpo = String.valueOf(respuesta.getBody());
        assertFalse(cuerpo.contains("stackTrace"));
        assertFalse(cuerpo.contains("IllegalStateException"));
        assertFalse(cuerpo.contains("SELECT"));
        assertFalse(cuerpo.contains("com.curso.pv"));
        assertNotNull(respuesta.getBody().get("referencia"));
    }

    @Test
    void unaDenegacionResponde403() {
        ResponseEntity<Map<String, Object>> respuesta = manejador.sinPermiso(new AccessDeniedException("x"));
        assertEquals(403, respuesta.getStatusCode().value());
    }
}
