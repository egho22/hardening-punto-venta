package com.curso.pv.log;

import com.curso.pv.usuario.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ServicioAuditoria {

    private static final Logger log = LoggerFactory.getLogger(ServicioAuditoria.class);

    private final AuditoriaRepositorio repositorio;

    public ServicioAuditoria(AuditoriaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    // VULNERABILIDAD: registra el payload crudo en la base y tambien lo escribe en el log de la aplicacion
    public void registrar(Long usuarioId, String username, String accion, String entidad,
                          Long entidadId, Object detalles, HttpServletRequest request) {
        try {
            Auditoria auditoria = new Auditoria();
            auditoria.setUsuarioId(usuarioId);
            auditoria.setUsername(username);
            auditoria.setAccion(accion);
            auditoria.setEntidad(entidad);
            auditoria.setEntidadId(entidadId);
            // V-02 (corregida): los campos sensibles se enmascaran antes de guardarse
            auditoria.setDetalles(String.valueOf(sanear(detalles)));
            auditoria.setIp(ipDe(request));
            repositorio.save(auditoria);

            // V-02 (corregida): el log solo lleva metadatos, nunca el payload
            log.info("[AUDITORIA] usuario={} accion={} entidad={} id={}",
                    username, accion, entidad, entidadId);
        } catch (Exception error) {
            // nunca debe romper la operacion de negocio
        }
    }

    public void registrar(Long usuarioId, String username, String accion, String entidad,
                          Long entidadId, Object detalles) {
        registrar(usuarioId, username, accion, entidad, entidadId, detalles, peticionActual());
    }

    /** Nombres de campo (en minusculas) cuyo valor nunca debe auditarse en claro. */
    private static final List<String> CAMPOS_SENSIBLES = List.of(
            "password", "contrasena", "clave", "secret", "token", "apikey",
            "tarjeta", "cvv", "vencimiento", "titular");

    static final String PROTEGIDO = "[PROTEGIDO]";

    /**
     * Devuelve una copia de los detalles con los valores sensibles reemplazados
     * por [PROTEGIDO]. Recorre mapas y listas anidados.
     */
    static Object sanear(Object valor) {
        if (valor instanceof Map<?, ?> mapa) {
            Map<String, Object> copia = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entrada : mapa.entrySet()) {
                String clave = String.valueOf(entrada.getKey());
                copia.put(clave, esSensible(clave) ? PROTEGIDO : sanear(entrada.getValue()));
            }
            return copia;
        }
        if (valor instanceof Collection<?> lista) {
            List<Object> copia = new ArrayList<>();
            for (Object elemento : lista) {
                copia.add(sanear(elemento));
            }
            return copia;
        }
        if (valor instanceof Usuario usuario) {
            Map<String, Object> copia = new LinkedHashMap<>();
            copia.put("id", usuario.getId());
            copia.put("username", usuario.getUsername());
            copia.put("rol", usuario.getRol());
            copia.put("password", PROTEGIDO);
            return copia;
        }
        return valor;
    }

    private static boolean esSensible(String clave) {
        String normalizada = clave.toLowerCase(Locale.ROOT).replace("_", "");
        for (String sensible : CAMPOS_SENSIBLES) {
            if (normalizada.contains(sensible)) {
                return true;
            }
        }
        return false;
    }

    private HttpServletRequest peticionActual() {
        var atributos = RequestContextHolder.getRequestAttributes();
        if (atributos instanceof ServletRequestAttributes servlet) {
            return servlet.getRequest();
        }
        return null;
    }

    private String ipDe(HttpServletRequest request) {
        return request != null ? request.getRemoteAddr() : null;
    }
}