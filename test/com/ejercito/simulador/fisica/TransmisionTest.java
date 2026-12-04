package com.ejercito.simulador.fisica;

import com.ejercito.simulador.modelos.DatosTanque;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class TransmisionTest {

    private static final double DT = 1.0 / 120;
    private final DatosTanque ficha = new DatosTanque();
    private Transmision t;

    @Before
    public void preparar() {
        t = new Transmision(ficha);
    }

    private void durante(double acelerador, double segundos) {
        int pasos = (int) Math.round(segundos / DT);
        for (int i = 0; i < pasos; i++) {
            t.actualizar(acelerador, DT);
        }
    }

    private static double kmh(double ms) {
        return ms * 3.6;
    }

    @Test
    public void llegaA65KmhEnSeptimaYNoPasa() {
        durante(1, 90);
        assertEquals(65, kmh(t.getVelocidad()), 1.0);
        assertTrue(kmh(t.getVelocidad()) <= 65.05);
        assertEquals(7, t.getMarcha());
    }

    @Test
    public void llegaA35KmhMarchaAtrasEnQuinta() {
        durante(-1, 60);
        assertEquals(-35, kmh(t.getVelocidad()), 1.0);
        assertEquals(-5, t.getMarcha());
    }

    @Test
    public void subeLasSieteMarchasDeUnaEnUna() {
        int anterior = 0;
        int maxima = 0;
        for (int i = 0; i < 90 * 120; i++) {
            t.actualizar(1, DT);
            int m = t.getMarcha();
            assertTrue("salto de " + anterior + " a " + m, m - anterior <= 1);
            anterior = m;
            maxima = Math.max(maxima, m);
        }
        assertEquals(7, maxima);
        assertEquals(7, t.getMarchasAdelante());
        assertEquals(5, t.getMarchasAtras());
    }

    @Test
    public void aceleracionRazonableParaCuarentaYOchoToneladas() {
        double tiempo = 0;
        while (kmh(t.getVelocidad()) < 32 && tiempo < 60) {
            t.actualizar(1, DT);
            tiempo += DT;
        }
        // Tanques de esta clase: unos 5-10 s de 0 a 32 km/h.
        assertTrue("0-32 km/h en " + tiempo + " s", tiempo > 3 && tiempo < 12);
    }

    @Test
    public void lasRpmNoSuperanLaMaxima() {
        for (int i = 0; i < 90 * 120; i++) {
            t.actualizar(1, DT);
            assertTrue("rpm = " + t.getRpm(), t.getRpm() <= ficha.motor.rpmMaxima * 1.001);
        }
        assertTrue(t.getRpm() > ficha.motor.rpmMaxima * 0.95);
    }

    @Test
    public void enRalentiAlEstarDetenido() {
        durante(0, 1);
        assertEquals(ficha.motor.rpmRalenti, t.getRpm(), 0);
        assertEquals(0, t.getMarcha());
    }

    @Test
    public void pedirElSentidoContrarioFrena() {
        durante(1, 90);
        double antes = t.getVelocidad();
        durante(-1, 1);
        // Al menos los 7 m/s² del freno.
        assertTrue(antes - t.getVelocidad() >= 7.0);
        assertTrue(t.getVelocidad() > 0);
    }

    @Test
    public void alSoltarElAceleradorSeDetiene() {
        durante(1, 90);
        durante(0, 60);
        assertEquals(0, t.getVelocidad(), 0);
        assertEquals(0, t.getMarcha());
    }

    @Test
    public void giraEnElSitioYMenosAAltaVelocidad() {
        assertEquals(Math.toRadians(ficha.tren.giroMaximoGradosS), t.tasaGiro(), 1e-9);
        durante(1, 90);
        assertTrue(t.tasaGiro() < Math.toRadians(ficha.tren.giroMaximoGradosS) * 0.52);
    }

    @Test
    public void masPesadoAceleraMasDespacio() {
        DatosTanque pesado = new DatosTanque();
        pesado.masaToneladas = 70;
        Transmision t2 = new Transmision(pesado);
        for (int i = 0; i < 5 * 120; i++) {
            t.actualizar(1, DT);
            t2.actualizar(1, DT);
        }
        assertTrue(t2.getVelocidad() < t.getVelocidad());
    }
}
