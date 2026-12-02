package com.curso.pv.usuario;

import com.curso.pv.common.ConsultasInseguras;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;

/**
 * V-04 (corregida): las consultas de usuarios usan parametros vinculados
 * (equivalente a PreparedStatement). El valor recibido nunca se concatena en el
 * texto SQL, por lo que una comilla o un UNION se tratan como datos y no como
 * codigo. Esto cubre el login (porUsername), la busqueda y el filtro por rol.
 */
@Repository
public class UsuarioConsultasInseguras {

    private final ConsultasInseguras consultas;

    public UsuarioConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public Usuario porUsername(String username) {
        if (username == null) {
            return null;
        }
        List<?> resultado = gestor()
                .createNativeQuery("SELECT * FROM usuarios WHERE username = :username", Usuario.class)
                .setParameter("username", username)
                .getResultList();
        return resultado.isEmpty() ? null : (Usuario) resultado.get(0);
    }

    public List<?> buscar(String texto) {
        String patron = "%" + escaparLike(texto == null ? "" : texto.toLowerCase(Locale.ROOT)) + "%";
        return gestor()
                .createNativeQuery("SELECT * FROM usuarios "
                        + "WHERE LOWER(nombre) LIKE :patron ESCAPE '!' "
                        + "OR LOWER(username) LIKE :patron ESCAPE '!' "
                        + "ORDER BY nombre", Usuario.class)
                .setParameter("patron", patron)
                .getResultList();
    }

    public List<?> porRol(String rol) {
        return gestor()
                .createNativeQuery("SELECT * FROM usuarios WHERE rol = :rol AND activo = true ORDER BY nombre",
                        Usuario.class)
                .setParameter("rol", rol)
                .getResultList();
    }

    /** Escapa los comodines de LIKE para que % y _ del usuario se busquen literalmente. */
    static String escaparLike(String valor) {
        return valor.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private EntityManager gestor() {
        return consultas.gestor();
    }
}
