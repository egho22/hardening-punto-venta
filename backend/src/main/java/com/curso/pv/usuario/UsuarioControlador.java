package com.curso.pv.usuario;

import com.curso.pv.security.UsuarioActual;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
// VULNERABILIDAD (BAC): el controlador no exige rol ADMIN, cualquier usuario
// autenticado (o incluso anonimo) puede administrar usuarios
public class UsuarioControlador {

    private final UsuarioServicio servicio;
    private final UsuarioActual usuarioActual;

    public UsuarioControlador(UsuarioServicio servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    public List<Usuario> listar() {
        return servicio.listar();
    }

    @GetMapping("/buscar")
    public List<?> buscar(@RequestParam String texto) {
        // VULNERABILIDAD (SQLi): el texto se concatena en la consulta
        return servicio.buscar(texto);
    }

    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Long id) {
        // VULNERABILIDAD: cualquier id es valido, no se comprueba pertenencia
        return servicio.obtener(id);
    }

    @PostMapping
    public Usuario crear(@RequestBody Usuario usuario) {
        return servicio.crear(usuario);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        return servicio.actualizar(id, usuario);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    /**
     * V-01 (corregida): la nueva contrasena se recibe en el cuerpo JSON
     * {"password":"..."} y nunca en la URL, para que no quede en los access logs,
     * el historial del navegador ni la cabecera Referer.
     */
    @PostMapping("/{id}/password")
    public ResponseEntity<Void> cambiarPassword(@PathVariable Long id,
                                                @RequestBody(required = false) Map<String, String> cuerpo) {
        String password = cuerpo != null ? cuerpo.get("password") : null;
        if (password == null || password.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        // Solo el propio usuario o un ADMIN pueden cambiar la contrasena
        if (!usuarioActual.esAdmin() && !id.equals(usuarioActual.id())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        servicio.cambiarPassword(id, password);
        return ResponseEntity.noContent().build();
    }
}