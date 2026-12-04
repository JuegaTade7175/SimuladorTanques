package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fisica.Vec3d;

/**
 * Lo que el resto del juego (física, IA, láser) necesita saber del suelo.
 * Hoy es plano; mañana un heightmap, sin cambiar a quien lo usa.
 */
public interface Terreno {

    double altura(double x, double z);

    /** Distancia a lo largo de dir (unitario) hasta el suelo, o NaN si no lo toca antes de max. */
    double interseccion(Vec3d origen, Vec3d dir, double max);

    /** Medio lado del área jugable, en metros. */
    double limite();
}
