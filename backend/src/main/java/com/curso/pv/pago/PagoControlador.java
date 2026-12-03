package com.curso.pv.pago;

import com.curso.pv.venta.VentaServicio;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
// VULNERABILIDAD (BAC): sin control de acceso, cualquiera consulta o ejecuta pagos
public class PagoControlador {

    private final PagoServicio servicio;
    private final VentaServicio ventas;

    public PagoControlador(PagoServicio servicio, VentaServicio ventas) {
        this.servicio = servicio;
        this.ventas = ventas;
    }

    // V-03 (corregida): solo se cobran ventas propias (o cualquiera si es ADMIN)
    @PostMapping("/procesar")
    public ResponseEntity<Map<String, Object>> procesar(@RequestBody Map<String, Object> datos) {
        Long ventaId = Long.valueOf(String.valueOf(datos.get("ventaId")));
        if (!ventas.puedeVer(ventaId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(servicio.procesar(datos));
    }

    // VULNERABILIDAD: devuelve PAN y CVV de todas las tarjetas
    @GetMapping
    public List<Pago> listar() {
        return servicio.listar();
    }

    @GetMapping("/venta/{ventaId}")
    public ResponseEntity<List<Pago>> porVenta(@PathVariable Long ventaId) {
        if (!ventas.puedeVer(ventaId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(servicio.porVenta(ventaId));
    }

    // VULNERABILIDAD: permite enumerar tarjetas por numero completo
    @GetMapping("/tarjeta")
    public List<?> porTarjeta(@RequestParam String numero) {
        return servicio.porTarjeta(numero);
    }

    // VULNERABILIDAD: expone apiKey y apiSecret de la pasarela
    @GetMapping("/configuracion")
    public Map<String, Object> configuracion() {
        return servicio.configuracionPasarela();
    }
}