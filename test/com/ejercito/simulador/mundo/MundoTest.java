package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.modelos.DatosProyectil;
import com.ejercito.simulador.modelos.DatosTanque;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** Pruebas de punta a punta: apuntar, medir, disparar e impactar, sin abrir ninguna ventana. */
public class MundoTest {

    private static final DatosProyectil FLECHA = DatosProyectil.flechaPorDefecto();
    private static final DatosProyectil HEAT = DatosProyectil.cargaHuecaPorDefecto();
    private static final DatosProyectil HE = DatosProyectil.rompedoraPorDefecto();
    private static final List<DatosProyectil> MUNICIONES = Arrays.asList(FLECHA, HEAT, HE);
    /** Un ciclo del autocargador (6,67 s) con margen. */
    private static final double CICLO = 7;

    private Mundo mundo;
    private Tanque tanque;
    private Blanco blanco;

    @Before
    public void preparar() {
        // Blanco blindado de frente a 1000 m, centro a 1,2 m de altura.
        crearMundo(new Blanco("B", new Vec3d(0, 1.2, -1000), new Vec3d(1.8, 1.2, 3.5), Math.PI));
    }

    private void crearMundo(Blanco b) {
        mundo = new Mundo(new TerrenoPlano(3000), new DatosTanque(), MUNICIONES);
        tanque = mundo.getTanque();
        blanco = b;
        mundo.agregarBlanco(b);
    }

    private List<Impacto> simular(double segundos) {
        List<Impacto> impactos = new ArrayList<>();
        int pasos = (int) Math.round(segundos / Mundo.PASO);
        for (int i = 0; i < pasos; i++) {
            mundo.paso(Mundo.PASO);
            impactos.addAll(mundo.tomarImpactos());
        }
        return impactos;
    }

    /** Baja la línea de mira para que apunte al centro del blanco. */
    private void apuntarAlCentroDelBlanco() {
        Vec3d mira = tanque.posicionMira();
        double distancia = -(blanco.getCentro().z - mira.z);
        tanque.apuntar(0, Math.atan2(blanco.getCentro().y - mira.y, distancia));
    }

    private Impacto unicoImpacto(List<Impacto> impactos) {
        assertEquals(1, impactos.size());
        return impactos.get(0);
    }

    @Test
    public void elLaserMideLaDistanciaAlBlanco() {
        apuntarAlCentroDelBlanco();
        mundo.medirDistancia();
        // Cara frontal en z = -996,5; la mira está en z ≈ -0,6.
        assertEquals(995.9, tanque.getDistanciaLaser(), 1.0);
        assertTrue(tanque.getSuperelevacion() > 0);
    }

    @Test
    public void elLaserAlCieloNoTieneRetorno() {
        tanque.apuntar(0, 0.3);
        mundo.medirDistancia();
        assertTrue(Double.isNaN(tanque.getDistanciaLaser()));
    }

    @Test
    public void noDisparaMientrasCarga() {
        assertFalse(mundo.disparar());
        assertTrue(mundo.getProyectiles().isEmpty());
    }

    @Test
    public void conSolucionDeTiroLaFlechaPerforaElBlancoDeFrente() {
        apuntarAlCentroDelBlanco();
        mundo.medirDistancia();
        simular(CICLO);
        assertTrue(mundo.disparar());

        Impacto i = unicoImpacto(simular(3));
        assertEquals(i.descripcion, Impacto.Tipo.PENETRACION, i.tipo);
        assertTrue(blanco.isDestruido());
        assertEquals(1, mundo.blancosDestruidos());
        assertTrue("el proyectil se elimina tras el impacto", mundo.getProyectiles().isEmpty());
    }

    @Test
    public void sinLaserLaCaidaHaceFallarALaCargaHueca() {
        // Sin medir distancia no hay superelevación: la HEAT cae unos 4-5 m en 1000 m.
        apuntarAlCentroDelBlanco();
        mundo.cambiarMunicion();
        simular(CICLO);
        assertSame(HEAT, tanque.municion());
        assertTrue(mundo.disparar());
        assertEquals(Impacto.Tipo.SUELO, unicoImpacto(simular(3)).tipo);
        assertFalse(blanco.isDestruido());
    }

    @Test
    public void laRompedoraNoPerforaElFrenteDeUnTanque() {
        apuntarAlCentroDelBlanco();
        mundo.cambiarMunicion();
        mundo.cambiarMunicion();
        mundo.medirDistancia();
        simular(CICLO);
        assertSame(HE, tanque.municion());
        assertTrue(mundo.disparar());
        Impacto i = unicoImpacto(simular(3));
        assertEquals(i.descripcion, Impacto.Tipo.NO_PENETRA, i.tipo);
    }

    @Test
    public void laRompedoraDestruyeUnVehiculoLigero() {
        crearMundo(new Blanco("Ligero", new Vec3d(0, 1.4, -800), new Vec3d(1.25, 1.4, 3.5), Math.PI)
                .conEspesores(15, 10, 8, 8));
        apuntarAlCentroDelBlanco();
        mundo.cambiarMunicion();
        mundo.cambiarMunicion();
        mundo.medirDistancia();
        simular(CICLO);
        assertTrue(mundo.disparar());
        Impacto i = unicoImpacto(simular(3));
        assertEquals(i.descripcion, Impacto.Tipo.PENETRACION, i.tipo);
        assertTrue(blanco.isDestruido());
    }

    @Test
    public void cambiarDeMunicionNoCambiaElDisparoYaCargado() {
        simular(CICLO);
        mundo.cambiarMunicion();
        assertSame(FLECHA, tanque.municion());
        assertTrue(mundo.disparar());
        assertSame(FLECHA, mundo.getProyectiles().get(0).datos);
    }

    @Test
    public void laSolucionSeRecalculaCuandoEntraOtraMunicion() {
        apuntarAlCentroDelBlanco();
        simular(CICLO);
        mundo.medirDistancia();
        double conFlecha = tanque.getSuperelevacion();

        mundo.cambiarMunicion();
        mundo.disparar();
        simular(CICLO);
        assertSame(HEAT, tanque.municion());
        assertTrue("la HEAT cae mas: necesita mas superelevacion", tanque.getSuperelevacion() > conFlecha);
    }

    @Test
    public void disparoHaciaAbajoImpactaEnElSuelo() {
        tanque.apuntar(0, -1);
        simular(CICLO);
        assertTrue(mundo.disparar());
        Impacto i = unicoImpacto(simular(1));
        assertEquals(Impacto.Tipo.SUELO, i.tipo);
        assertEquals(0, i.posicion.y, 1e-6);
    }

    @Test
    public void cadaDisparoSaleDelAutocargador() {
        Autocargador a = tanque.getAutocargador();
        int antes = a.enAutocargador(0);
        simular(CICLO);
        assertEquals("el primero ya esta en la recamara", antes - 1, a.enAutocargador(0));
        mundo.disparar();
        assertFalse("tiene que cargar otro", tanque.listoParaDisparar());
    }

    @Test
    public void tomarImpactosVaciaLaLista() {
        tanque.apuntar(0, -1);
        simular(CICLO);
        mundo.disparar();
        assertFalse(simular(1).isEmpty());
        assertTrue(mundo.tomarImpactos().isEmpty());
    }

    @Test
    public void elCampoDeTiroTieneSeisBlancosYViento() {
        Mundo campo = Mundo.campoDeTiro(new DatosTanque(), MUNICIONES);
        assertEquals(6, campo.getBlancos().size());
        assertTrue(campo.getViento().longitud() > 0);
    }
}
