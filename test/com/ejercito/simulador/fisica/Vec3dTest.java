package com.ejercito.simulador.fisica;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Vec3dTest {

    private static final double EPS = 1e-9;

    private static void assertVec(Vec3d esperado, Vec3d real, double tolerancia) {
        assertEquals("x", esperado.x, real.x, tolerancia);
        assertEquals("y", esperado.y, real.y, tolerancia);
        assertEquals("z", esperado.z, real.z, tolerancia);
    }

    @Test
    public void rumboCeroMiraHaciaMenosZ() {
        assertVec(new Vec3d(0, 0, -1), Vec3d.direccion(0, 0), EPS);
    }

    @Test
    public void rumboPositivoGiraALaIzquierda() {
        // 90° a la izquierda desde -Z es -X.
        assertVec(new Vec3d(-1, 0, 0), Vec3d.direccion(Math.PI / 2, 0), EPS);
    }

    @Test
    public void rotarYCoincideConDireccion() {
        double angulo = 0.73;
        assertVec(Vec3d.direccion(angulo, 0), new Vec3d(0, 0, -1).rotarY(angulo), EPS);
    }

    @Test
    public void direccionEsUnitariaYRespetaLaElevacion() {
        Vec3d d = Vec3d.direccion(1.1, Math.toRadians(15));
        assertEquals(1.0, d.longitud(), EPS);
        assertEquals(Math.sin(Math.toRadians(15)), d.y, EPS);
    }

    @Test
    public void operacionesBasicas() {
        Vec3d a = new Vec3d(1, 2, 3);
        Vec3d b = new Vec3d(4, 5, 6);
        assertVec(new Vec3d(5, 7, 9), a.mas(b), EPS);
        assertVec(new Vec3d(-3, -3, -3), a.menos(b), EPS);
        assertVec(new Vec3d(9, 12, 15), a.masEscalado(b, 2), EPS);
        assertEquals(32, a.punto(b), EPS);
        assertVec(new Vec3d(2.5, 3.5, 4.5), a.interpolar(b, 0.5), EPS);
        assertEquals(5, new Vec3d(3, 100, 4).longitudHorizontal(), EPS);
    }

    @Test
    public void normalizarElVectorCeroNoDaNaN() {
        assertVec(Vec3d.CERO, Vec3d.CERO.normalizado(), 0);
    }
}
