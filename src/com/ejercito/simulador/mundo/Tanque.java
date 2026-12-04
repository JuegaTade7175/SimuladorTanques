package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fcs.ControladorTorreta;
import com.ejercito.simulador.fisica.Transmision;
import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.modelos.DatosProyectil;

import java.util.List;

/**
 * Estado del tanque del jugador. La geometría (pivotes, largo del cañón) la comparten
 * la física y el render, así el proyectil sale exactamente de la boca que se dibuja.
 *
 * La línea de mira (LOS) está estabilizada en coordenadas de mundo: girar el casco no
 * mueve la puntería; la torreta la persigue con su velocidad máxima.
 */
public class Tanque {

    // Geometría compartida con el render (metros).
    public static final Vec3d PIVOTE_TORRETA = new Vec3d(0, 1.7, 0.3);   // relativo al casco
    public static final Vec3d PIVOTE_CANON = new Vec3d(0, 0.5, -1.2);    // relativo a la torreta
    public static final Vec3d POSICION_MIRA = new Vec3d(0.55, 1.0, -0.9); // relativo a la torreta
    public static final double LARGO_CANON = 5.2;
    public static final double ELEVACION_MIN = Math.toRadians(-9);
    public static final double ELEVACION_MAX = Math.toRadians(20);

    /** Mandos del conductor, en [-1, 1]. Los escribe la capa de entrada. */
    public double acelerador;
    public double giro;

    private final Transmision transmision = new Transmision();
    private final ControladorTorreta torreta = new ControladorTorreta();
    private final List<DatosProyectil> municiones;
    private final int[] cantidades;
    private int municionActual;
    private double recarga;

    private Vec3d posicion = Vec3d.CERO;
    private double rumbo;

    private double azimutMira;
    private double elevacionMira;
    private double distanciaLaser = Double.NaN;
    private double superelevacion;
    private double correccionAzimut;

    public Tanque(List<DatosProyectil> municiones) {
        this.municiones = municiones;
        this.cantidades = new int[municiones.size()];
        for (int i = 0; i < cantidades.length; i++) {
            cantidades[i] = municiones.get(i).cantidadInicial;
        }
        this.recarga = municiones.get(0).tiempoRecarga;
    }

    public void actualizar(double dt, Terreno terreno) {
        transmision.actualizar(acelerador, dt);
        rumbo = ControladorTorreta.normalizarAngulo(rumbo + giro * transmision.tasaGiro() * dt);

        Vec3d nueva = posicion.masEscalado(adelante(), transmision.getVelocidad() * dt);
        double lim = terreno.limite() - 10;
        if (Math.abs(nueva.x) > lim || Math.abs(nueva.z) > lim) {
            transmision.detener();
            nueva = posicion;
        }
        posicion = new Vec3d(nueva.x, terreno.altura(nueva.x, nueva.z), nueva.z);

        double azObjetivo = azimutMira + correccionAzimut - rumbo;
        torreta.actualizar(azObjetivo, elevacionMira + superelevacion, dt);

        if (recarga > 0) recarga = Math.max(0, recarga - dt);
    }

    /** Mueve la línea de mira (ratón). Ángulos en radianes. */
    public void apuntar(double deltaAzimut, double deltaElevacion) {
        azimutMira = ControladorTorreta.normalizarAngulo(azimutMira + deltaAzimut);
        elevacionMira = Math.max(ELEVACION_MIN, Math.min(ELEVACION_MAX, elevacionMira + deltaElevacion));
    }

    // ---- Geometría en mundo ----

    public Vec3d adelante() {
        return Vec3d.direccion(rumbo, 0);
    }

    public double azimutTorretaMundo() {
        return rumbo + torreta.getAzimut();
    }

    public Vec3d pivoteTorreta() {
        return posicion.mas(PIVOTE_TORRETA.rotarY(rumbo));
    }

    public Vec3d pivoteCanon() {
        return pivoteTorreta().mas(PIVOTE_CANON.rotarY(azimutTorretaMundo()));
    }

    public Vec3d direccionCanon() {
        return Vec3d.direccion(azimutTorretaMundo(), torreta.getElevacion());
    }

    public Vec3d bocaCanon() {
        return pivoteCanon().masEscalado(direccionCanon(), LARGO_CANON);
    }

    public Vec3d posicionMira() {
        return pivoteTorreta().mas(POSICION_MIRA.rotarY(azimutTorretaMundo()));
    }

    public Vec3d direccionMira() {
        return Vec3d.direccion(azimutMira, elevacionMira);
    }

    // ---- Munición ----

    public DatosProyectil municion() {
        return municiones.get(municionActual);
    }

    public int cantidad() {
        return cantidades[municionActual];
    }

    public boolean listoParaDisparar() {
        return recarga <= 0 && cantidades[municionActual] > 0;
    }

    void registrarDisparo() {
        cantidades[municionActual]--;
        recarga = municion().tiempoRecarga;
    }

    /** Cambia al siguiente tipo; el cargador tiene que volver a cargar. */
    void siguienteMunicion() {
        municionActual = (municionActual + 1) % municiones.size();
        recarga = municion().tiempoRecarga;
    }

    void fijarSolucion(double distancia, double superelevacion, double correccionAzimut) {
        this.distanciaLaser = distancia;
        this.superelevacion = superelevacion;
        this.correccionAzimut = correccionAzimut;
    }

    // ---- Lectura ----

    public Vec3d getPosicion() { return posicion; }
    public double getRumbo() { return rumbo; }
    public double getVelocidad() { return transmision.getVelocidad(); }
    public int getMarcha() { return transmision.marcha(); }
    public double getAzimutTorreta() { return torreta.getAzimut(); }
    public double getElevacionCanon() { return torreta.getElevacion(); }
    public double getAzimutMira() { return azimutMira; }
    public double getElevacionMira() { return elevacionMira; }
    public double getDistanciaLaser() { return distanciaLaser; }
    public double getSuperelevacion() { return superelevacion; }
    public double getRecarga() { return recarga; }
}
