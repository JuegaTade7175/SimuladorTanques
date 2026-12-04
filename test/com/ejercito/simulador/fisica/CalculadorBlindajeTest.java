package com.ejercito.simulador.fisica;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CalculadorBlindajeTest {

    /** El proyectil viaja hacia -Z; la placa mira hacia +Z inclinada "grados" alrededor de Y. */
    private static final Vec3d DIRECCION = new Vec3d(0, 0, -1);

    private static Vec3d normalInclinada(double grados) {
        double r = Math.toRadians(grados);
        return new Vec3d(Math.sin(r), 0, Math.cos(r));
    }

    @Test
    public void incidenciaPerpendicularEsCeroGrados() {
        assertEquals(0, CalculadorBlindaje.anguloIncidencia(DIRECCION, new Vec3d(0, 0, 1)), 1e-9);
    }

    @Test
    public void espesorEfectivoEsEspesorEntreCoseno() {
        assertEquals(100, CalculadorBlindaje.espesorEfectivo(100, 0), 1e-9);
        assertEquals(200, CalculadorBlindaje.espesorEfectivo(100, Math.toRadians(60)), 1e-6);
    }

    @Test
    public void aNoventaGradosElEspesorEsInfinito() {
        assertTrue(Double.isInfinite(CalculadorBlindaje.espesorEfectivo(100, Math.PI / 2)));
    }

    @Test
    public void perpendicularYConPenetracionSuficientePerfora() {
        CalculadorBlindaje.Evaluacion e = CalculadorBlindaje.evaluar(600, 80, 450, DIRECCION, normalInclinada(0));
        assertEquals(CalculadorBlindaje.Resultado.PENETRA, e.resultado);
        assertEquals(450, e.espesorEfectivoMm, 1e-6);
    }

    @Test
    public void laInclinacionAumentaElEspesorHastaNoPenetrar() {
        // 450 / cos 45° ≈ 636 mm > 600 mm
        CalculadorBlindaje.Evaluacion e = CalculadorBlindaje.evaluar(600, 80, 450, DIRECCION, normalInclinada(45));
        assertEquals(CalculadorBlindaje.Resultado.NO_PENETRA, e.resultado);
        assertEquals(45, e.anguloGrados, 1e-6);
        assertEquals(636.4, e.espesorEfectivoMm, 0.1);
    }

    @Test
    public void unImpactoMuyRasanteRebota() {
        CalculadorBlindaje.Evaluacion e = CalculadorBlindaje.evaluar(600, 80, 10, DIRECCION, normalInclinada(85));
        assertEquals(CalculadorBlindaje.Resultado.REBOTE, e.resultado);
    }

    @Test
    public void laDireccionNoNecesitaSerUnitaria() {
        // evaluar recibe la velocidad tal cual (por ejemplo 1650 m/s).
        CalculadorBlindaje.Evaluacion e = CalculadorBlindaje.evaluar(600, 80, 450,
                new Vec3d(0, 0, -1650), normalInclinada(0));
        assertEquals(0, e.anguloGrados, 1e-6);
    }
}
