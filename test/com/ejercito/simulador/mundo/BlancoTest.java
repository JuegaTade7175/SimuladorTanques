package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fisica.Vec3d;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BlancoTest {

    private static final Vec3d SEMI = new Vec3d(1.8, 1.2, 3.5);

    /** Blanco en el origen con el frente mirando hacia +Z (hacia un tirador situado en +Z). */
    private static Blanco blancoDeFrente() {
        return new Blanco("prueba", new Vec3d(0, 1.2, 0), SEMI, Math.PI);
    }

    @Test
    public void disparoDeFrenteGolpeaLaCaraFrontal() {
        Blanco.Interseccion i = blancoDeFrente().intersectar(new Vec3d(0, 1.2, 100), new Vec3d(0, 1.2, -100));
        assertNotNull(i);
        assertEquals(Blanco.Cara.FRONTAL, i.cara);
        assertEquals(3.5, i.punto.z, 1e-9);
        assertEquals((100 - 3.5) / 200, i.t, 1e-9);
        assertEquals(1, i.normal.z, 1e-9);
    }

    @Test
    public void disparoDesdeElCostadoGolpeaLaCaraLateral() {
        Blanco.Interseccion i = blancoDeFrente().intersectar(new Vec3d(100, 1.2, 0), new Vec3d(-100, 1.2, 0));
        assertNotNull(i);
        assertEquals(Blanco.Cara.LATERAL, i.cara);
        assertEquals(1, i.normal.x, 1e-9);
        assertEquals(1.8, i.punto.x, 1e-9);
    }

    @Test
    public void disparoDesdeArribaGolpeaLaCaraSuperior() {
        Blanco.Interseccion i = blancoDeFrente().intersectar(new Vec3d(0, 50, 0), new Vec3d(0, -1, 0));
        assertNotNull(i);
        assertEquals(Blanco.Cara.SUPERIOR, i.cara);
        assertEquals(2.4, i.punto.y, 1e-9);
    }

    @Test
    public void disparoPorEncimaNoGolpea() {
        assertNull(blancoDeFrente().intersectar(new Vec3d(0, 5, 100), new Vec3d(0, 5, -100)));
    }

    @Test
    public void segmentoQueNoLlegaNoGolpea() {
        assertNull(blancoDeFrente().intersectar(new Vec3d(0, 1.2, 100), new Vec3d(0, 1.2, 10)));
    }

    @Test
    public void cadaCaraTieneSuEspesor() {
        Blanco b = blancoDeFrente();
        assertEquals(b.espesorFrontal, b.espesor(Blanco.Cara.FRONTAL), 0);
        assertEquals(b.espesorLateral, b.espesor(Blanco.Cara.LATERAL), 0);
        assertEquals(b.espesorTrasero, b.espesor(Blanco.Cara.TRASERA), 0);
        assertEquals(b.espesorSuperior, b.espesor(Blanco.Cara.SUPERIOR), 0);
        assertTrue(b.espesorFrontal > b.espesorLateral);
    }

    @Test
    public void laPatrullaVaYVuelveDentroDeSuRango() {
        // Rumbo -90° = avanza hacia +X.
        Blanco b = new Blanco("movil", new Vec3d(0, 1.2, 0), SEMI, -Math.PI / 2).conPatrulla(6, 150);
        double minX = 0;
        double maxX = 0;
        for (int i = 0; i < 200 * 120; i++) {
            b.actualizar(1.0 / 120);
            minX = Math.min(minX, b.getCentro().x);
            maxX = Math.max(maxX, b.getCentro().x);
        }
        assertTrue("maxX = " + maxX, maxX > 140 && maxX < 151);
        assertTrue("minX = " + minX, minX < -140 && minX > -151);
    }

    @Test
    public void unBlancoDestruidoNoSeMueve() {
        Blanco b = new Blanco("movil", new Vec3d(0, 1.2, 0), SEMI, -Math.PI / 2).conPatrulla(6, 150);
        b.destruir();
        b.actualizar(10);
        assertEquals(0, b.getCentro().x, 0);
        assertTrue(b.isDestruido());
    }

    @Test
    public void unBlancoNuevoNoEstaDestruido() {
        assertFalse(blancoDeFrente().isDestruido());
    }
}
