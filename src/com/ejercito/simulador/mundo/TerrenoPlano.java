package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fisica.Vec3d;

/** Terreno plano a altura 0. */
public class TerrenoPlano implements Terreno {

    private final double limite;

    public TerrenoPlano(double limite) {
        this.limite = limite;
    }

    @Override
    public double altura(double x, double z) {
        return 0;
    }

    @Override
    public double interseccion(Vec3d origen, Vec3d dir, double max) {
        if (origen.y <= 0) return 0;
        if (dir.y >= 0) return Double.NaN;
        double t = -origen.y / dir.y;
        return t <= max ? t : Double.NaN;
    }

    @Override
    public double limite() {
        return limite;
    }
}
