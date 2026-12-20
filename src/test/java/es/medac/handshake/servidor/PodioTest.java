package es.medac.handshake.servidor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PodioTest {

    @Test
    void vaciarBorraSoloLaTematica(@TempDir Path dir) throws Exception {
        Podio podio = new Podio(dir.resolve("test.db").toString());
        podio.guardar("CajaFuerte", "A", "DAM", 50, 1, true);
        podio.guardar("CajaFuerte", "B", "DAW", 70, 0, false);
        podio.guardar("Cocina", "C", "ASIR", 40, 0, true);

        assertEquals(2, podio.vaciar("CajaFuerte"));
        assertTrue(podio.top5("CajaFuerte").isEmpty());
        assertEquals(1, podio.top5("Cocina").size());
    }
}
