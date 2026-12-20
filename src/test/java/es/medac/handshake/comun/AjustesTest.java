package es.medac.handshake.comun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AjustesTest {

    @Test
    void idaYVueltaPorElProtocolo() {
        Ajustes a = Ajustes.desde("240;5;20");
        assertEquals(new Ajustes(240, 5, 20), a);
        assertEquals("240;5;20", a.aTexto());
    }

    @Test
    void valoresPorDefecto() {
        assertEquals("180;4;10", Ajustes.POR_DEFECTO.aTexto());
    }

    @Test
    void fueraDeRangoSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new Ajustes(10, 4, 10));
        assertThrows(IllegalArgumentException.class, () -> new Ajustes(180, 7, 10));
        assertThrows(IllegalArgumentException.class, () -> new Ajustes(180, 4, -1));
    }

    @Test
    void textoMalFormadoSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> Ajustes.desde("180;4"));
        assertThrows(IllegalArgumentException.class, () -> Ajustes.desde("tres;4;10"));
        assertThrows(IllegalArgumentException.class, () -> Ajustes.desde(null));
    }
}
