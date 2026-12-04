package com.ejercito.simulador.fcs;

import com.ejercito.simulador.modelos.DatosProyectil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ComputadoraTiroTest {

    private static final double LARGO = 5.2;
    private final DatosProyectil flecha = DatosProyectil.flechaPorDefecto();
    private final DatosProyectil heat = DatosProyectil.cargaHuecaPorDefecto();

    @Test
    public void laSolucionHaceQueElDisparoPasePorElBlanco() {
        for (double distancia : new double[]{500, 1000, 1500, 2500}) {
            double angulo = ComputadoraTiro.resolverElevacion(flecha, distancia, 0, LARGO);
            double error = ComputadoraTiro.errorVertical(flecha, angulo, distancia, 0, LARGO);
            assertEquals("error a " + distancia + " m", 0, error, 0.05);
        }
    }

    @Test
    public void tambienConBlancoMasAltoOMasBajo() {
        double angulo = ComputadoraTiro.resolverElevacion(heat, 1200, -1.5, LARGO);
        assertEquals(0, ComputadoraTiro.errorVertical(heat, angulo, 1200, -1.5, LARGO), 0.05);
        angulo = ComputadoraTiro.resolverElevacion(heat, 1200, 30, LARGO);
        assertEquals(0, ComputadoraTiro.errorVertical(heat, angulo, 1200, 30, LARGO), 0.05);
    }

    @Test
    public void laFlechaA1500MetrosNecesitaPocasMilesimas() {
        double angulo = ComputadoraTiro.resolverElevacion(flecha, 1500, 0, LARGO);
        // Cae unos 4 m en 1500 m: ≈ 3 milésimas.
        double mils = ComputadoraTiro.aMilesimas(angulo);
        assertTrue("mils = " + mils, mils > 1 && mils < 6);
    }

    @Test
    public void masDistanciaNecesitaMasElevacion() {
        double a1000 = ComputadoraTiro.resolverElevacion(flecha, 1000, 0, LARGO);
        double a2000 = ComputadoraTiro.resolverElevacion(flecha, 2000, 0, LARGO);
        assertTrue(a2000 > a1000);
    }

    @Test
    public void laCargaHuecaNecesitaMasElevacionQueLaFlecha() {
        assertTrue(ComputadoraTiro.resolverElevacion(heat, 1500, 0, LARGO)
                > ComputadoraTiro.resolverElevacion(flecha, 1500, 0, LARGO));
    }

    @Test
    public void fueraDeAlcanceDevuelveNaN() {
        assertTrue(Double.isNaN(ComputadoraTiro.resolverElevacion(heat, 20000, 0, LARGO)));
    }

    @Test
    public void milesimasOtan() {
        assertEquals(6400, ComputadoraTiro.aMilesimas(2 * Math.PI), 1e-9);
        assertEquals(1600, ComputadoraTiro.aMilesimas(Math.PI / 2), 1e-9);
    }
}
