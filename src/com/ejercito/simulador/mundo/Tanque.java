package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fcs.ControladorTorreta;
import com.ejercito.simulador.fisica.Transmision;
import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.modelos.DatosProyectil;
import com.ejercito.simulador.modelos.DatosTanque;

import java.util.List;

/**
 * Estado del tanque del jugador. La geometría sale de la ficha (DatosTanque) y la
 * comparten la física y el render, así el proyectil sale exactamente de la boca que se dibuja.
 *
 * La línea de mira (LOS) está estabilizada en coordenadas de mundo: girar el casco no
 * mueve la puntería; la torreta la persigue con su velocidad máxima.
 */
public class Tanque {

    /** Por debajo de esta velocidad (m/s) se considera detenido para reponer munición. */
    private static final double VELOCIDAD_DETENIDO = 0.5;

    /** Mandos del conductor, en [-1, 1]. Los escribe la capa de entrada. */
    public double acelerador;
    public double giro;

    private final DatosTanque datos;
    private final Vec3d pivoteTorretaLocal;
    private final Vec3d pivoteCanonLocal;
    private final Vec3d posicionMiraLocal;
    private final double largoCanon;
    private final double elevacionMin;
    private final double elevacionMax;

    private final Transmision transmision;
    private final ControladorTorreta torreta = new ControladorTorreta();
    private final Autocargador autocargador;

    private Vec3d posicion = Vec3d.CERO;
    private double rumbo;
    private double autonomiaKm;

    private double azimutMira;
    private double elevacionMira;
    private double distanciaLaser = Double.NaN;
    private double superelevacion;
    private double correccionAzimut;

    public Tanque(DatosTanque datos, List<DatosProyectil> municiones) {
        this.datos = datos;
        this.pivoteTorretaLocal = vec(datos.pivoteTorreta);
        this.pivoteCanonLocal = vec(datos.pivoteCanon);
        this.posicionMiraLocal = vec(datos.posicionMira);
        this.largoCanon = datos.largoCanon;
        this.elevacionMin = Math.toRadians(datos.elevacionMinGrados);
        this.elevacionMax = Math.toRadians(datos.elevacionMaxGrados);
        this.transmision = new Transmision(datos);
        this.autocargador = Autocargador.desdeFicha(datos, municiones);
        this.autonomiaKm = datos.autonomiaKm;
        torreta.velocidadAzimut = Math.toRadians(datos.giroTorretaGradosS);
        torreta.velocidadElevacion = Math.toRadians(datos.elevacionCanonGradosS);
        torreta.elevacionMin = elevacionMin;
        torreta.elevacionMax = elevacionMax;
    }

    private static Vec3d vec(double[] v) {
        return new Vec3d(v[0], v[1], v[2]);
    }

    public void actualizar(double dt, Terreno terreno) {
        transmision.actualizar(autonomiaKm > 0 ? acelerador : 0, dt);
        rumbo = ControladorTorreta.normalizarAngulo(rumbo + giro * transmision.tasaGiro() * dt);

        double avance = transmision.getVelocidad() * dt;
        Vec3d nueva = posicion.masEscalado(adelante(), avance);
        double lim = terreno.limite() - 10;
        if (Math.abs(nueva.x) > lim || Math.abs(nueva.z) > lim) {
            transmision.detener();
            nueva = posicion;
            avance = 0;
        }
        posicion = new Vec3d(nueva.x, terreno.altura(nueva.x, nueva.z), nueva.z);
        autonomiaKm = Math.max(0, autonomiaKm - Math.abs(avance) / 1000.0);

        double azObjetivo = azimutMira + correccionAzimut - rumbo;
        torreta.actualizar(azObjetivo, elevacionMira + superelevacion, dt);

        autocargador.actualizar(dt, Math.abs(transmision.getVelocidad()) < VELOCIDAD_DETENIDO);
    }

    /** Mueve la línea de mira (ratón). Ángulos en radianes. */
    public void apuntar(double deltaAzimut, double deltaElevacion) {
        azimutMira = ControladorTorreta.normalizarAngulo(azimutMira + deltaAzimut);
        elevacionMira = Math.max(elevacionMin, Math.min(elevacionMax, elevacionMira + deltaElevacion));
    }

    // ---- Geometría en mundo ----

    public Vec3d adelante() {
        return Vec3d.direccion(rumbo, 0);
    }

    public double azimutTorretaMundo() {
        return rumbo + torreta.getAzimut();
    }

    public Vec3d pivoteTorreta() {
        return posicion.mas(pivoteTorretaLocal.rotarY(rumbo));
    }

    public Vec3d pivoteCanon() {
        return pivoteTorreta().mas(pivoteCanonLocal.rotarY(azimutTorretaMundo()));
    }

    public Vec3d direccionCanon() {
        return Vec3d.direccion(azimutTorretaMundo(), torreta.getElevacion());
    }

    public Vec3d bocaCanon() {
        return pivoteCanon().masEscalado(direccionCanon(), largoCanon);
    }

    public Vec3d posicionMira() {
        return pivoteTorreta().mas(posicionMiraLocal.rotarY(azimutTorretaMundo()));
    }

    public Vec3d direccionMira() {
        return Vec3d.direccion(azimutMira, elevacionMira);
    }

    // ---- Munición ----

    /** El disparo en la recámara; si no hay, el tipo seleccionado (para la computadora de tiro). */
    public DatosProyectil municion() {
        DatosProyectil d = autocargador.getEnRecamara();
        return d != null ? d : autocargador.getSeleccion();
    }

    public boolean listoParaDisparar() {
        return autocargador.isListo();
    }

    /** Saca el disparo de la recámara (lo usa Mundo al disparar). */
    DatosProyectil extraerDisparo() {
        return autocargador.disparar();
    }

    void fijarSolucion(double distancia, double superelevacion, double correccionAzimut) {
        this.distanciaLaser = distancia;
        this.superelevacion = superelevacion;
        this.correccionAzimut = correccionAzimut;
    }

    // ---- Lectura ----

    public DatosTanque getDatos() { return datos; }
    public Autocargador getAutocargador() { return autocargador; }
    public Transmision getTransmision() { return transmision; }
    public Vec3d getPivoteTorretaLocal() { return pivoteTorretaLocal; }
    public Vec3d getPivoteCanonLocal() { return pivoteCanonLocal; }
    public Vec3d getPosicionMiraLocal() { return posicionMiraLocal; }
    public double getLargoCanon() { return largoCanon; }
    public double getElevacionMin() { return elevacionMin; }
    public double getElevacionMax() { return elevacionMax; }
    public Vec3d getPosicion() { return posicion; }
    public double getRumbo() { return rumbo; }
    public double getVelocidad() { return transmision.getVelocidad(); }
    public int getMarcha() { return transmision.getMarcha(); }
    public double getRpm() { return transmision.getRpm(); }
    public double getAutonomiaKm() { return autonomiaKm; }
    public double getAzimutTorreta() { return torreta.getAzimut(); }
    public double getElevacionCanon() { return torreta.getElevacion(); }
    public double getAzimutMira() { return azimutMira; }
    public double getElevacionMira() { return elevacionMira; }
    public double getDistanciaLaser() { return distanciaLaser; }
    public double getSuperelevacion() { return superelevacion; }
}
