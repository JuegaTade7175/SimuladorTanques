package com.ejercito.simulador.mundo;

import com.ejercito.simulador.modelos.DatosProyectil;
import com.ejercito.simulador.modelos.DatosTanque;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class AutocargadorTest {

    private static final double DT = 1.0 / 120;
    private static final int FLECHA = 0;
    private static final int HEAT = 1;
    private static final int HE = 2;

    private final DatosTanque.Autocargador datos = new DatosTanque().autocargador;
    private final DatosProyectil flecha = DatosProyectil.flechaPorDefecto();
    private final DatosProyectil heat = DatosProyectil.cargaHuecaPorDefecto();
    private final DatosProyectil he = DatosProyectil.rompedoraPorDefecto();
    private Autocargador a;

    @Before
    public void preparar() {
        a = crear(new int[]{8, 6, 4}, new int[]{4, 4, 4});
    }

    private Autocargador crear(int[] auto, int[] panol) {
        return new Autocargador(datos, Arrays.asList(flecha, heat, he), auto, panol);
    }

    private void durante(double segundos, boolean detenido) {
        int pasos = (int) Math.round(segundos / DT);
        for (int i = 0; i < pasos; i++) {
            a.actualizar(DT, detenido);
        }
    }

    @Test
    public void elCicloEsDeNueveDisparosPorMinuto() {
        assertEquals(60.0 / 9, a.getTiempoCiclo(), 1e-12);
        durante(6.5, true);
        assertFalse(a.isListo());
        assertEquals(Autocargador.Estado.CARGANDO, a.getEstado());
        durante(0.3, true);
        assertTrue(a.isListo());
        assertEquals(7, a.enAutocargador(FLECHA));
    }

    @Test
    public void disparaNueveVecesEnUnMinuto() {
        a = crear(new int[]{12, 3, 3}, new int[]{4, 4, 4}); // suficientes flechas para un minuto
        int disparos = 0;
        for (int i = 0; i < 61 * 120; i++) {
            a.actualizar(DT, false);
            if (a.isListo()) {
                a.disparar();
                disparos++;
            }
        }
        assertEquals(9, disparos);
    }

    @Test
    public void dispararVaciaLaRecamara() {
        durante(7, true);
        assertSame(flecha, a.disparar());
        assertFalse(a.isListo());
        assertNull(a.disparar());
    }

    @Test
    public void cambiarDeTipoNoSacaElDisparoDeLaRecamara() {
        durante(7, true);
        a.siguienteTipo();
        assertSame(heat, a.getSeleccion());
        assertSame("sigue la flecha en la recamara", flecha, a.getEnRecamara());
        assertSame(flecha, a.disparar());
        durante(7, true);
        assertSame("la siguiente carga es del tipo seleccionado", heat, a.getEnRecamara());
        assertEquals(5, a.enAutocargador(HEAT));
    }

    @Test
    public void cambiarDeTipoDuranteLaCargaLaReinicia() {
        durante(5, true);
        a.siguienteTipo();
        durante(2, true);
        assertFalse("la carga empezo de nuevo", a.isListo());
        durante(5, true);
        assertSame(heat, a.getEnRecamara());
        assertEquals("la flecha no se gasto", 8, a.enAutocargador(FLECHA));
    }

    @Test
    public void sinEseTipoEnElAutocargadorNoCarga() {
        a = crear(new int[]{8, 6, 0}, new int[]{4, 4, 4});
        a.siguienteTipo();
        a.siguienteTipo();
        durante(10, true);
        assertEquals(Autocargador.Estado.SIN_MUNICION, a.getEstado());
    }

    @Test
    public void reponerDesdeElPanolConElTanqueDetenido() {
        a = crear(new int[]{8, 6, 0}, new int[]{4, 4, 4});
        a.siguienteTipo();
        a.siguienteTipo();
        assertTrue(a.alternarReposicion());
        durante(datos.tiempoReposicionS + 0.1, true);
        assertEquals(3, a.enPanol(HE));
        // El disparo repuesto entra en el ciclo de carga.
        durante(7, true);
        assertSame(he, a.getEnRecamara());
    }

    @Test
    public void laReposicionSePausaEnMovimiento() {
        a = crear(new int[]{8, 6, 0}, new int[]{4, 4, 4});
        a.siguienteTipo();
        a.siguienteTipo();
        a.alternarReposicion();
        durante(30, false);
        assertEquals(4, a.enPanol(HE));
        assertTrue(a.isReponiendo());
    }

    @Test
    public void laReposicionParaAlLlenarElAutocargador() {
        a = crear(new int[]{8, 6, 2}, new int[]{4, 4, 4}); // 16 de 18
        a.siguienteTipo();
        a.siguienteTipo();
        a.alternarReposicion();
        durante(60, true);
        assertFalse(a.isReponiendo());
        // 18 entre autocargador y recámara: 2 repuestos, y uno de ellos ya cargado.
        assertEquals(2, a.enPanol(HE));
        assertEquals(17, a.totalAutocargador());
        assertTrue(a.isListo());
    }

    @Test
    public void conElAutocargadorLlenoNoHayNadaQueReponer() {
        a = crear(new int[]{8, 6, 4}, new int[]{4, 4, 4});
        assertEquals(18, a.ocupacion());
        assertFalse(a.alternarReposicion());
    }

    @Test
    public void elDisparoEnLaRecamaraCuentaDentroDeLos18() {
        durante(7, true);
        assertEquals(17, a.totalAutocargador());
        assertEquals(18, a.ocupacion());
        assertFalse("no cabe nada mas", a.alternarReposicion());
    }

    @Test
    public void laCargaManualEsMasLentaYPuedeUsarElPanol() {
        a = crear(new int[]{0, 6, 4}, new int[]{4, 4, 4});
        durante(10, true);
        assertFalse("sin flechas en el autocargador", a.isListo());

        a.alternarManual();
        durante(datos.tiempoCargaManualS - 1, true);
        assertFalse(a.isListo());
        durante(1.1, true);
        assertSame(flecha, a.getEnRecamara());
        assertEquals("salio del panol", 3, a.enPanol(FLECHA));
    }
}
