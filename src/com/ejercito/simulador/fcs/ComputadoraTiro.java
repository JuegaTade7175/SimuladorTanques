package com.ejercito.simulador.fcs;

import com.ejercito.simulador.fisica.Proyectil;
import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.modelos.DatosProyectil;

/**
 * Computadora de tiro: con la distancia del telémetro láser calcula el ángulo de tiro
 * que compensa la caída del proyectil. Usa el mismo integrador que el mundo, sin viento
 * (el viento queda como error residual que el jugador corrige a ojo).
 */
public final class ComputadoraTiro {

    private static final double DT = 1.0 / 500.0;
    private static final int ITERACIONES = 40;

    private ComputadoraTiro() {
    }

    /**
     * Ángulo de elevación absoluto (rad) para que un disparo desde el pivote del cañón pase
     * por un punto a distanciaHorizontal metros y altura metros por encima del pivote.
     *
     * @return el ángulo, o NaN si el blanco está fuera de alcance
     */
    public static double resolverElevacion(DatosProyectil datos, double distanciaHorizontal,
                                           double altura, double largoCanon) {
        double directo = Math.atan2(altura, distanciaHorizontal);
        double bajo = directo - 0.02;
        double alto = directo + 0.25;
        if (errorVertical(datos, alto, distanciaHorizontal, altura, largoCanon) < 0) {
            return Double.NaN;
        }
        for (int i = 0; i < ITERACIONES; i++) {
            double medio = 0.5 * (bajo + alto);
            if (errorVertical(datos, medio, distanciaHorizontal, altura, largoCanon) < 0) {
                bajo = medio;
            } else {
                alto = medio;
            }
        }
        return 0.5 * (bajo + alto);
    }

    /** Altura del proyectil al llegar a la distancia horizontal, menos la altura buscada. */
    static double errorVertical(DatosProyectil datos, double elevacion, double distancia,
                                double altura, double largoCanon) {
        Vec3d dir = Vec3d.direccion(0, elevacion);
        Proyectil p = new Proyectil(datos, dir.por(largoCanon), dir.por(datos.velocidadBoca));
        while (-p.getPosicion().z < distancia) {
            p.paso(DT, Vec3d.CERO);
            if (p.getTiempoVuelo() > 15 || p.getPosicion().y < altura - 500) {
                return -1e9;
            }
        }
        Vec3d a = p.getPosicionAnterior();
        Vec3d b = p.getPosicion();
        double t = (distancia + a.z) / (a.z - b.z);
        return a.y + (b.y - a.y) * t - altura;
    }

    /** Radianes a milésimas OTAN (6400 por vuelta). */
    public static double aMilesimas(double radianes) {
        return radianes * 6400.0 / (2 * Math.PI);
    }
}
