package com.ejercito.simulador.config;

import com.ejercito.simulador.modelos.DatosTanque;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class CargadorDatosTanqueTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private File archivo(String contenido) throws IOException {
        File f = carpeta.newFile("datos_tanque.json");
        Files.write(f.toPath(), contenido.getBytes(StandardCharsets.UTF_8));
        return f;
    }

    @Test
    public void sinArchivoUsaLaFichaPorDefecto() {
        DatosTanque d = CargadorDatosTanque.cargar(new File(carpeta.getRoot(), "no-existe.json"));
        assertEquals("TIFON-2EP", d.nombre);
        assertEquals(48, d.masaToneladas, 0);
    }

    @Test
    public void lasClavesQueFaltanConservanSuValorPorDefecto() throws IOException {
        DatosTanque d = CargadorDatosTanque.cargar(archivo(
                "{ \"masaToneladas\": 50, \"motor\": { \"potenciaCV\": 1200 } }"));
        assertEquals(50, d.masaToneladas, 0);
        assertEquals(1200, d.motor.potenciaCV, 0);
        assertEquals("el par no venia en el JSON", 2588, d.motor.parMaximoNm, 0);
        assertEquals(7, d.tren.velocidadMarchasAdelanteKmh.length);
        assertEquals(3, d.carga.size());
    }

    @Test
    public void unJsonRotoNoImpideArrancar() throws IOException {
        DatosTanque d = CargadorDatosTanque.cargar(archivo("{ esto no es json"));
        assertEquals("TIFON-2EP", d.nombre);
    }

    @Test
    public void laFichaDelProyectoCoincideConLaFichaTecnica() {
        // Requiere ejecutar los tests con la carpeta del proyecto como directorio de trabajo.
        DatosTanque d = CargadorDatosTanque.cargar(new File("recursos/datos_tanque.json"));
        assertEquals(48, d.masaToneladas, 0);
        assertEquals(9.85, d.largoTotal, 0);
        assertEquals(3.65, d.ancho, 0);
        assertEquals(2.45, d.alto, 0);
        assertEquals(1050, d.motor.potenciaCV, 0);
        assertEquals(2588, d.motor.parMaximoNm, 0);
        assertEquals(2850, d.motor.rpmMaxima, 0);
        assertEquals("7 marchas adelante", 7, d.tren.velocidadMarchasAdelanteKmh.length);
        assertEquals("5 marchas atras", 5, d.tren.velocidadMarchasAtrasKmh.length);
        assertEquals(65, d.tren.velocidadMarchasAdelanteKmh[6], 0);
        assertEquals(35, d.tren.velocidadMarchasAtrasKmh[4], 0);
        assertEquals(485, d.autonomiaKm, 0);
        assertEquals(18, d.autocargador.capacidad);
        assertEquals(9, d.autocargador.disparosPorMinuto, 0);

        int auto = 0;
        int panol = 0;
        for (DatosTanque.Carga c : d.carga) {
            auto += c.autocargador;
            panol += c.panol;
        }
        assertEquals("18 en el autocargador", 18, auto);
        assertEquals("12 en el panol", 12, panol);
    }

    @Test
    public void elLargoTotalCuadraConCascoYCanon() {
        // Muñones del cañón respecto al centro del casco + tubo, más la mitad trasera del casco.
        DatosTanque d = CargadorDatosTanque.cargar(new File("recursos/datos_tanque.json"));
        double zMunones = d.pivoteTorreta[2] + d.pivoteCanon[2];
        double largo = -(zMunones - d.largoCanon) + d.largoCasco / 2;
        assertEquals(d.largoTotal, largo, 0.05);
    }
}
