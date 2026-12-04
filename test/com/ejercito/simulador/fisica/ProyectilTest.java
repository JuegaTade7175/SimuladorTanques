package com.ejercito.simulador.fisica;

import com.ejercito.simulador.modelos.DatosProyectil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ProyectilTest {

    private static final double DT = 1.0 / 120.0;

    /** Avanza en horizontal (hacia -Z) hasta recorrer la distancia y devuelve el proyectil. */
    private static Proyectil volarHasta(DatosProyectil datos, double distancia, Vec3d viento) {
        Proyectil p = new Proyectil(datos, Vec3d.CERO, new Vec3d(0, 0, -datos.velocidadBoca));
        while (-p.getPosicion().z < distancia) {
            p.paso(DT, viento);
        }
        return p;
    }

    @Test
    public void sinArrastreCaeComoEnElVacio() {
        DatosProyectil sinAire = new DatosProyectil("X", "Vacio", 100, 1, 0.1, 0.0, 0, 90);
        Proyectil p = new Proyectil(sinAire, Vec3d.CERO, new Vec3d(0, 0, -100));
        double dt = 1.0 / 1000.0;
        for (int i = 0; i < 1000; i++) {
            p.paso(dt, Vec3d.CERO);
        }
        assertEquals(1.0, p.getTiempoVuelo(), 1e-9);
        assertEquals("½·g·t²", -0.5 * Proyectil.GRAVEDAD, p.getPosicion().y, 0.01);
        assertEquals("sin aire no pierde velocidad horizontal", -100, p.getPosicion().z, 1e-9);
    }

    @Test
    public void laFlechaPierdePocaVelocidadEnUnKilometro() {
        Proyectil p = volarHasta(DatosProyectil.flechaPorDefecto(), 1000, Vec3d.CERO);
        double v = p.getVelocidad().longitud();
        // Modelo: v = v0·e^(-k·x) ≈ 1594 m/s.
        assertTrue("v = " + v, v > 1570 && v < 1620);
    }

    @Test
    public void laCargaHuecaFrenaMasQueLaFlecha() {
        DatosProyectil flecha = DatosProyectil.flechaPorDefecto();
        DatosProyectil heat = DatosProyectil.cargaHuecaPorDefecto();
        double perdidaFlecha = 1 - volarHasta(flecha, 1000, Vec3d.CERO).getVelocidad().longitud() / flecha.velocidadBoca;
        double perdidaHeat = 1 - volarHasta(heat, 1000, Vec3d.CERO).getVelocidad().longitud() / heat.velocidadBoca;
        assertTrue(perdidaHeat > perdidaFlecha);
    }

    @Test
    public void laCargaHuecaCaeMasQueLaFlecha() {
        double caidaFlecha = volarHasta(DatosProyectil.flechaPorDefecto(), 1500, Vec3d.CERO).getPosicion().y;
        double caidaHeat = volarHasta(DatosProyectil.cargaHuecaPorDefecto(), 1500, Vec3d.CERO).getPosicion().y;
        assertTrue(caidaFlecha < 0);
        assertTrue(caidaHeat < caidaFlecha);
    }

    @Test
    public void elVientoLateralEmpujaElProyectil() {
        Proyectil p = volarHasta(DatosProyectil.cargaHuecaPorDefecto(), 1000, new Vec3d(3, 0, 0));
        assertTrue("x = " + p.getPosicion().x, p.getPosicion().x > 0);
    }

    @Test
    public void guardaLaPosicionAnteriorParaLasColisiones() {
        Proyectil p = new Proyectil(DatosProyectil.flechaPorDefecto(), Vec3d.CERO, new Vec3d(0, 0, -1650));
        p.paso(DT, Vec3d.CERO);
        Vec3d antes = p.getPosicion();
        p.paso(DT, Vec3d.CERO);
        assertEquals(antes.z, p.getPosicionAnterior().z, 0);
        assertTrue(p.getPosicion().z < antes.z);
    }
}
