package com.curso.pv.security;

import com.curso.pv.usuario.UsuarioConsultasInseguras;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

/** V-03: el servidor no confia en el id de usuario que envia el cliente. */
class UsuarioActualTest {

    private UsuarioActual vendedorConId(Long id) {
        UsuarioActual actual = spy(new UsuarioActual(mock(UsuarioConsultasInseguras.class)));
        doReturn(id).when(actual).id();
        doReturn("VENDEDOR").when(actual).rol();
        return actual;
    }

    @Test
    void unVendedorNoPuedeSuplantarAOtroUsuario() {
        UsuarioActual actual = vendedorConId(4L);
        assertEquals(4L, actual.usuarioForzado(1L));
    }

    @Test
    void unVendedorSoloAccedeASusRecursos() {
        UsuarioActual actual = vendedorConId(4L);
        assertTrue(actual.puedeAcceder(4L));
        assertFalse(actual.puedeAcceder(3L));
    }
}
