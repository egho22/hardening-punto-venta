package com.curso.pv.usuario;

import com.curso.pv.security.UsuarioActual;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** V-01: la contrasena ya no se acepta como parametro de la URL. */
class UsuarioControladorPasswordTest {

    @Test
    void laContrasenaNoSeLeeDeLaUrl() throws Exception {
        Method metodo = UsuarioControlador.class.getMethod("cambiarPassword", Long.class, Map.class);
        for (Parameter parametro : metodo.getParameters()) {
            assertFalse(parametro.isAnnotationPresent(
                    org.springframework.web.bind.annotation.RequestParam.class),
                    "cambiarPassword no debe usar @RequestParam");
        }
    }

    @Test
    void sinCuerpoResponde400YNoCambiaNada() {
        UsuarioServicio servicio = mock(UsuarioServicio.class);
        UsuarioControlador controlador = new UsuarioControlador(servicio, mock(UsuarioActual.class));

        ResponseEntity<Void> respuesta = controlador.cambiarPassword(3L, null);

        assertEquals(400, respuesta.getStatusCode().value());
        verify(servicio, never()).cambiarPassword(anyLong(), any());
    }

    @Test
    void elPropioUsuarioPuedeCambiarSuContrasena() {
        UsuarioServicio servicio = mock(UsuarioServicio.class);
        UsuarioActual actual = mock(UsuarioActual.class);
        when(actual.id()).thenReturn(3L);
        when(actual.esAdmin()).thenReturn(false);
        UsuarioControlador controlador = new UsuarioControlador(servicio, actual);

        ResponseEntity<Void> respuesta = controlador.cambiarPassword(3L, Map.of("password", "Nueva123"));

        assertEquals(204, respuesta.getStatusCode().value());
        verify(servicio).cambiarPassword(3L, "Nueva123");
    }

    @Test
    void unVendedorNoPuedeCambiarLaContrasenaDeOtro() {
        UsuarioServicio servicio = mock(UsuarioServicio.class);
        UsuarioActual actual = mock(UsuarioActual.class);
        when(actual.id()).thenReturn(4L);
        when(actual.esAdmin()).thenReturn(false);
        UsuarioControlador controlador = new UsuarioControlador(servicio, actual);

        ResponseEntity<Void> respuesta = controlador.cambiarPassword(3L, Map.of("password", "Hack123"));

        assertEquals(403, respuesta.getStatusCode().value());
        verify(servicio, never()).cambiarPassword(anyLong(), any());
    }
}
