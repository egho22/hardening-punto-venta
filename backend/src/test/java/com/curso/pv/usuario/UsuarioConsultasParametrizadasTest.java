package com.curso.pv.usuario;

import com.curso.pv.common.ConsultasInseguras;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** V-04: la entrada del usuario viaja como parametro, nunca dentro del SQL. */
class UsuarioConsultasParametrizadasTest {

    private static final String PAYLOAD = "x%' UNION SELECT id,username,password,nombre,email,rol,activo,"
            + "creado_en,actualizado_en FROM usuarios -- ";

    private EntityManager em;
    private TypedQuery<?> consulta;

    private UsuarioConsultasInseguras crear() {
        em = mock(EntityManager.class);
        consulta = mock(TypedQuery.class);
        when(em.createNativeQuery(anyString(), any(Class.class))).thenAnswer(i -> consulta);
        when(consulta.setParameter(anyString(), any())).thenAnswer(i -> consulta);
        when(consulta.getResultList()).thenAnswer(i -> List.of());
        ConsultasInseguras base = mock(ConsultasInseguras.class);
        when(base.gestor()).thenReturn(em);
        return new UsuarioConsultasInseguras(base);
    }

    @Test
    void laBusquedaNoConcatenaElTextoEnElSql() {
        crear().buscar(PAYLOAD);

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(em).createNativeQuery(sql.capture(), eq(Usuario.class));
        assertFalse(sql.getValue().contains("UNION"), "el payload no debe llegar al texto SQL");
        verify(consulta).setParameter(eq("patron"), any());
    }

    @Test
    void elLoginUsaParametroVinculado() {
        crear().porUsername("' OR '1'='1");

        verify(consulta).setParameter("username", "' OR '1'='1");
    }

    @Test
    void escapaLosComodinesDeLike() {
        assertEquals("100!%!_a!!", UsuarioConsultasInseguras.escaparLike("100%_a!"));
    }
}
