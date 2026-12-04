package com.ejercito.simulador.fisica;

/**
 * Vector 3D inmutable en doble precisión para el núcleo físico.
 * Convención de ejes (igual que jME): Y arriba, -Z es "adelante" con rumbo 0,
 * y un ángulo positivo alrededor de Y gira hacia la izquierda visto desde arriba.
 */
public final class Vec3d {

    public static final Vec3d CERO = new Vec3d(0, 0, 0);
    public static final Vec3d ARRIBA = new Vec3d(0, 1, 0);

    public final double x;
    public final double y;
    public final double z;

    public Vec3d(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3d mas(Vec3d o) {
        return new Vec3d(x + o.x, y + o.y, z + o.z);
    }

    public Vec3d menos(Vec3d o) {
        return new Vec3d(x - o.x, y - o.y, z - o.z);
    }

    public Vec3d por(double k) {
        return new Vec3d(x * k, y * k, z * k);
    }

    /** this + o * k, sin crear un vector intermedio. */
    public Vec3d masEscalado(Vec3d o, double k) {
        return new Vec3d(x + o.x * k, y + o.y * k, z + o.z * k);
    }

    public double punto(Vec3d o) {
        return x * o.x + y * o.y + z * o.z;
    }

    public double longitud() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double longitudHorizontal() {
        return Math.sqrt(x * x + z * z);
    }

    public Vec3d normalizado() {
        double l = longitud();
        return l == 0 ? CERO : por(1.0 / l);
    }

    /** Rota alrededor del eje Y (mismo sentido que Quaternion.fromAngleAxis de jME). */
    public Vec3d rotarY(double angulo) {
        double c = Math.cos(angulo);
        double s = Math.sin(angulo);
        return new Vec3d(x * c + z * s, y, -x * s + z * c);
    }

    /** Interpolación lineal entre this (t=0) y o (t=1). */
    public Vec3d interpolar(Vec3d o, double t) {
        return new Vec3d(x + (o.x - x) * t, y + (o.y - y) * t, z + (o.z - z) * t);
    }

    /** Dirección unitaria a partir de azimut (rumbo en mundo) y elevación, en radianes. */
    public static Vec3d direccion(double azimut, double elevacion) {
        double ce = Math.cos(elevacion);
        return new Vec3d(-Math.sin(azimut) * ce, Math.sin(elevacion), -Math.cos(azimut) * ce);
    }

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f, %.2f)", x, y, z);
    }
}
