package com.ejercito.simulador.config;

import com.ejercito.simulador.modelos.DatosProyectil;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class LectorMunicionPropertiesTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private File archivo(String contenido) throws IOException {
        File f = carpeta.newFile("balistica.properties");
        Files.write(f.toPath(), contenido.getBytes(StandardCharsets.UTF_8));
        return f;
    }

    @Test
    public void sinArchivoUsaLosValoresPorDefecto() {
        List<DatosProyectil> lista = LectorMunicionProperties.cargar(new File(carpeta.getRoot(), "no-existe.properties"));
        assertEquals(3, lista.size());
        assertEquals("APFSDS-T", lista.get(0).id);
        assertEquals("HEAT-MP", lista.get(1).id);
        assertEquals("HE-FRAG", lista.get(2).id);
    }

    @Test
    public void leeLosValoresYCompletaLosQueFaltan() throws IOException {
        List<DatosProyectil> lista = LectorMunicionProperties.cargar(archivo(
                "municion.tipos=APFSDS-T\nAPFSDS-T.velocidad=1500\nAPFSDS-T.penetracion=650\n"));
        assertEquals(1, lista.size());
        DatosProyectil d = lista.get(0);
        assertEquals(1500, d.velocidadBoca, 0);
        assertEquals(650, d.penetracionMm, 0);
        assertEquals(DatosProyectil.flechaPorDefecto().masa, d.masa, 0);
    }

    @Test
    public void unValorNoNumericoUsaElPorDefecto() throws IOException {
        List<DatosProyectil> lista = LectorMunicionProperties.cargar(archivo(
                "municion.tipos=HEAT-MP\nHEAT-MP.velocidad=rapido\n"));
        assertEquals(DatosProyectil.cargaHuecaPorDefecto().velocidadBoca, lista.get(0).velocidadBoca, 0);
    }

    @Test
    public void losValoresPorDefectoDependenDelPrefijoDelId() {
        assertEquals(DatosProyectil.cargaHuecaPorDefecto().velocidadBoca,
                DatosProyectil.porDefectoPara("HEAT-XYZ").velocidadBoca, 0);
        assertEquals(DatosProyectil.rompedoraPorDefecto().velocidadBoca,
                DatosProyectil.porDefectoPara("HE-XYZ").velocidadBoca, 0);
        assertEquals(DatosProyectil.flechaPorDefecto().velocidadBoca,
                DatosProyectil.porDefectoPara("OTRA").velocidadBoca, 0);
    }

    @Test
    public void elArchivoDelProyectoTieneLasTresMuniciones() {
        // Requiere ejecutar los tests con la carpeta del proyecto como directorio de trabajo.
        List<DatosProyectil> lista = LectorMunicionProperties.cargar(new File("recursos/balistica.properties"));
        assertEquals(3, lista.size());
        assertEquals("Flecha APFSDS-T", lista.get(0).nombre);
        assertEquals("HE-FRAG", lista.get(2).id);
    }
}
