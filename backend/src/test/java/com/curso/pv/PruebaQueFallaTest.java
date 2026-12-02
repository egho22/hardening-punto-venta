package com.curso.pv;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Prueba rota A PROPOSITO para demostrar que la proteccion de rama bloquea el
 * merge cuando el CI falla. Este PR NO debe mergearse; se cierra despues de la captura.
 */
class PruebaQueFallaTest {

    @Test
    void estoVaAFallar() {
        assertEquals(5, 2 + 2, "Esto va a fallar");
    }
}
