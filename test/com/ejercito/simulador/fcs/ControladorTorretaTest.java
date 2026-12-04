package com.ejercito.simulador.fcs;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ControladorTorretaTest {

    private static final double EPS = 1e-9;

    @Test
    public void normalizaAnguloAlIntervaloMenosPiPi() {
        assertEquals(-Math.PI / 2, ControladorTorreta.normalizarAngulo(3 * Math.PI / 2), EPS);
        assertEquals(Math.PI / 2, ControladorTorreta.normalizarAngulo(-3 * Math.PI / 2), EPS);
        assertEquals(Math.PI, ControladorTorreta.normalizarAngulo(-Math.PI), EPS);
        assertEquals(0.3, ControladorTorreta.normalizarAngulo(0.3 + 4 * Math.PI), EPS);
    }

    @Test
    public void respetaLaVelocidadMaximaDeGiro() {
        ControladorTorreta c = new ControladorTorreta();
        c.actualizar(1.0, 0, 0.5);
        assertEquals(c.velocidadAzimut * 0.5, c.getAzimut(), EPS);
    }

    @Test
    public void giraPorElCaminoMasCorto() {
        ControladorTorreta c = new ControladorTorreta();
        // 350° equivale a -10°: debe girar hacia la derecha (negativo), no dar casi la vuelta.
        c.actualizar(Math.toRadians(350), 0, 0.1);
        assertEquals(Math.toRadians(-4), c.getAzimut(), EPS);
    }

    @Test
    public void llegaAlObjetivoSinPasarse() {
        ControladorTorreta c = new ControladorTorreta();
        for (int i = 0; i < 300; i++) {
            c.actualizar(0.4, 0.05, 1.0 / 120);
        }
        assertEquals(0.4, c.getAzimut(), EPS);
        assertEquals(0.05, c.getElevacion(), EPS);
    }

    @Test
    public void limitaLaElevacion() {
        ControladorTorreta c = new ControladorTorreta();
        for (int i = 0; i < 100; i++) {
            c.actualizar(0, 1.0, 0.1);
        }
        assertEquals(c.elevacionMax, c.getElevacion(), EPS);
        for (int i = 0; i < 100; i++) {
            c.actualizar(0, -1.0, 0.1);
        }
        assertEquals(c.elevacionMin, c.getElevacion(), EPS);
    }
}
