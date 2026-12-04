package com.ejercito.simulador.fisica;

import com.ejercito.simulador.modelos.DatosProyectil;

/**
 * Proyectil en vuelo: gravedad + arrastre cuadrático (½·ρ·v²·Cd·A) relativo al viento.
 * Integración Euler semi-implícita; estable y suficiente con el paso fijo del mundo.
 */
public class Proyectil {

    public static final double GRAVEDAD = 9.81;
    public static final double DENSIDAD_AIRE = 1.225;

    public final DatosProyectil datos;
    private final double kArrastre; // ½·ρ·Cd·A / m
    private Vec3d posicion;
    private Vec3d posicionAnterior;
    private Vec3d velocidad;
    private double tiempoVuelo;
    private boolean activo = true;

    public Proyectil(DatosProyectil datos, Vec3d posicion, Vec3d velocidad) {
        this.datos = datos;
        this.posicion = posicion;
        this.posicionAnterior = posicion;
        this.velocidad = velocidad;
        this.kArrastre = 0.5 * DENSIDAD_AIRE * datos.coefArrastre * datos.area() / datos.masa;
    }

    /** Avanza dt segundos. viento en m/s (puede ser Vec3d.CERO). */
    public void paso(double dt, Vec3d viento) {
        Vec3d relativa = velocidad.menos(viento);
        double v = relativa.longitud();
        Vec3d aceleracion = new Vec3d(
                -kArrastre * v * relativa.x,
                -kArrastre * v * relativa.y - GRAVEDAD,
                -kArrastre * v * relativa.z);
        velocidad = velocidad.masEscalado(aceleracion, dt);
        posicionAnterior = posicion;
        posicion = posicion.masEscalado(velocidad, dt);
        tiempoVuelo += dt;
    }

    public Vec3d getPosicion() { return posicion; }
    public Vec3d getPosicionAnterior() { return posicionAnterior; }
    public Vec3d getVelocidad() { return velocidad; }
    public double getTiempoVuelo() { return tiempoVuelo; }
    public boolean isActivo() { return activo; }
    public void desactivar() { activo = false; }
}
