package com.ejercito.simulador.fcs;

/**
 * Mueve torreta (azimut relativo al casco) y cañón (elevación) hacia un objetivo
 * con velocidades máximas de giro y límites de elevación.
 */
public class ControladorTorreta {

    /** rad/s (≈ 40°/s) */
    public double velocidadAzimut = Math.toRadians(40);
    /** rad/s (≈ 20°/s) */
    public double velocidadElevacion = Math.toRadians(20);
    public double elevacionMin = Math.toRadians(-9);
    public double elevacionMax = Math.toRadians(20);

    private double azimut;
    private double elevacion;

    public void actualizar(double azimutObjetivo, double elevacionObjetivo, double dt) {
        double diferencia = normalizarAngulo(azimutObjetivo - azimut);
        azimut = normalizarAngulo(azimut + limitar(diferencia, velocidadAzimut * dt));
        double objetivo = Math.max(elevacionMin, Math.min(elevacionMax, elevacionObjetivo));
        elevacion += limitar(objetivo - elevacion, velocidadElevacion * dt);
    }

    public double getAzimut() { return azimut; }
    public double getElevacion() { return elevacion; }

    /** Lleva un ángulo a (-π, π]. */
    public static double normalizarAngulo(double a) {
        a = a % (2 * Math.PI);
        if (a > Math.PI) a -= 2 * Math.PI;
        if (a <= -Math.PI) a += 2 * Math.PI;
        return a;
    }

    private static double limitar(double valor, double maximo) {
        return Math.max(-maximo, Math.min(maximo, valor));
    }
}
