package com.curso.pv.log;

import com.curso.pv.usuario.Usuario;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** V-02: los datos sensibles no llegan en claro a la auditoria. */
class ServicioAuditoriaSanearTest {

    @Test
    void enmascaraContrasenasYDatosDeTarjeta() {
        Map<String, Object> pago = Map.of(
                "ventaId", 1,
                "numeroTarjeta", "4111111111111111",
                "cvv", "123",
                "titular", "Ana",
                "fechaVencimiento", "12/29");

        String auditado = String.valueOf(ServicioAuditoria.sanear(pago));

        assertFalse(auditado.contains("4111111111111111"));
        assertFalse(auditado.contains("123"));
        assertFalse(auditado.contains("Ana"));
        assertEquals("1", String.valueOf(((Map<?, ?>) ServicioAuditoria.sanear(pago)).get("ventaId")));
    }

    @Test
    void recorreMapasYListasAnidados() {
        Map<String, Object> datos = Map.of("usuarios", List.of(Map.of("username", "x", "password", "secreta")));

        String auditado = String.valueOf(ServicioAuditoria.sanear(datos));

        assertFalse(auditado.contains("secreta"));
    }

    @Test
    void unaEntidadUsuarioNuncaExponeSuContrasena() {
        Usuario usuario = new Usuario();
        usuario.setUsername("vendedor");
        usuario.setPassword("vendedor123");

        String auditado = String.valueOf(ServicioAuditoria.sanear(usuario));

        assertFalse(auditado.contains("vendedor123"));
    }
}
