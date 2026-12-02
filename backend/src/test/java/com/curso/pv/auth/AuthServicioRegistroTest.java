package com.curso.pv.auth;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioConsultasInseguras;
import com.curso.pv.usuario.UsuarioRepositorio;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** V-03: el autorregistro no permite elegir el rol (escalada de privilegios). */
class AuthServicioRegistroTest {

    @Test
    void registrarseConRolAdminCreaUnVendedor() {
        UsuarioRepositorio usuarios = mock(UsuarioRepositorio.class);
        UsuarioConsultasInseguras consultas = mock(UsuarioConsultasInseguras.class);
        when(consultas.porUsername("intruso")).thenReturn(null);
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        AuthServicio servicio = new AuthServicio(usuarios, consultas, mock(ServicioAuditoria.class));

        Map<String, Object> respuesta = servicio.registrar(
                Map.of("username", "intruso", "password", "123", "rol", "ADMIN", "nombre", "X"), null);

        Usuario creado = (Usuario) respuesta.get("usuario");
        assertEquals("VENDEDOR", creado.getRol());
    }
}
