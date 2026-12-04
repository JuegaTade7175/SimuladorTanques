package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.modelos.DatosProyectil;
import com.ejercito.simulador.modelos.DatosTanque;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TanqueTest {

    private static final double DT = 1.0 / 120;
    private static final List<DatosProyectil> MUNICIONES = Arrays.asList(DatosProyectil.flechaPorDefecto(),
            DatosProyectil.cargaHuecaPorDefecto(), DatosProyectil.rompedoraPorDefecto());

    private final Terreno terreno = new TerrenoPlano(3000);
    private DatosTanque ficha;
    private Tanque tanque;

    @Before
    public void preparar() {
        ficha = new DatosTanque();
        tanque = new Tanque(ficha, MUNICIONES);
    }

    private void durante(double segundos) {
        int pasos = (int) Math.round(segundos / DT);
        for (int i = 0; i < pasos; i++) {
            tanque.actualizar(DT, terreno);
        }
    }

    @Test
    public void avanzaHaciaMenosZConRumboCero() {
        tanque.acelerador = 1;
        durante(2);
        assertTrue(tanque.getPosicion().z < 0);
        assertEquals(0, tanque.getPosicion().x, 1e-9);
    }

    /** El error original: después de girar, el tanque se deslizaba de lado. */
    @Test
    public void despuesDeGirarAvanzaHaciaDondeMiraElCasco() {
        tanque.giro = 1;
        durante(1);
        assertEquals(Math.toRadians(ficha.tren.giroMaximoGradosS), tanque.getRumbo(), 1e-6);

        tanque.giro = 0;
        tanque.acelerador = 1;
        Vec3d inicio = tanque.getPosicion();
        durante(2);
        Vec3d desplazamiento = tanque.getPosicion().menos(inicio).normalizado();
        assertEquals(1.0, desplazamiento.punto(tanque.adelante()), 1e-9);
    }

    @Test
    public void laTorretaSigueLaMiraYEstaEstabilizada() {
        tanque.apuntar(0.5, 0);
        durante(2);
        assertEquals(0.5, tanque.azimutTorretaMundo(), 1e-9);

        // Girar el casco no debe mover la puntería.
        tanque.giro = 1;
        durante(1);
        tanque.giro = 0;
        durante(1);
        assertTrue(Math.abs(tanque.getRumbo()) > 0.5);
        assertEquals(0.5, tanque.azimutTorretaMundo(), 1e-9);
    }

    @Test
    public void laMiraRespetaLosLimitesDeElevacionDeLaFicha() {
        tanque.apuntar(0, 1);
        assertEquals(Math.toRadians(ficha.elevacionMaxGrados), tanque.getElevacionMira(), 1e-12);
        tanque.apuntar(0, -2);
        assertEquals(Math.toRadians(ficha.elevacionMinGrados), tanque.getElevacionMira(), 1e-12);
    }

    @Test
    public void laBocaEstaAlLargoDelCanon() {
        tanque.apuntar(1.0, 0.1);
        durante(2);
        double largo = tanque.bocaCanon().menos(tanque.pivoteCanon()).longitud();
        assertEquals(ficha.largoCanon, largo, 1e-9);
    }

    @Test
    public void conElCanonAlFrenteMideElLargoTotal() {
        // Boca del cañón al frente + mitad trasera del casco = 9,85 m de la ficha.
        double largo = -tanque.bocaCanon().z + ficha.largoCasco / 2;
        assertEquals(ficha.largoTotal, largo, 0.05);
    }

    @Test
    public void empiezaCargandoYQuedaListoTrasUnCiclo() {
        assertFalse(tanque.listoParaDisparar());
        durante(60.0 / ficha.autocargador.disparosPorMinuto + 0.1);
        assertTrue(tanque.listoParaDisparar());
    }

    @Test
    public void elCombustibleBajaConLaDistancia() {
        tanque.acelerador = 1;
        durante(60);
        double recorridoKm = tanque.getPosicion().longitud() / 1000.0;
        assertTrue(recorridoKm > 0.5);
        assertEquals(ficha.autonomiaKm - recorridoKm, tanque.getAutonomiaKm(), 1e-6);
    }

    @Test
    public void sinCombustibleNoAvanza() {
        ficha.autonomiaKm = 0.001; // un metro
        tanque = new Tanque(ficha, MUNICIONES);
        tanque.acelerador = 1;
        durante(30);
        assertEquals(0, tanque.getAutonomiaKm(), 0);
        assertTrue("recorrio " + tanque.getPosicion().longitud() + " m", tanque.getPosicion().longitud() < 5);
    }

    @Test
    public void noSaleDelAreaJugable() {
        tanque.acelerador = 1;
        durante(400);
        assertTrue(Math.abs(tanque.getPosicion().z) < terreno.limite());
        assertEquals(0, tanque.getVelocidad(), 1.0);
    }
}
