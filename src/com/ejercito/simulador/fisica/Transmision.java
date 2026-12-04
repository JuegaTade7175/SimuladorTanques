package com.ejercito.simulador.fisica;

/**
 * Transmisión simplificada: aceleración que cae con la velocidad, frenado al invertir,
 * resistencia a la rodadura y giro de orugas que se reduce a alta velocidad.
 */
public class Transmision {

    /** m/s (≈ 65 km/h) */
    public double velocidadMaxAdelante = 18.0;
    /** m/s (≈ 29 km/h) */
    public double velocidadMaxAtras = 8.0;
    /** m/s² a baja velocidad */
    public double aceleracion = 3.0;
    /** m/s² al pedir el sentido contrario */
    public double frenado = 7.0;
    /** m/s² al soltar el acelerador */
    public double rodadura = 1.2;
    /** rad/s girando en el sitio */
    public double giroMaximo = 0.65;

    private double velocidad;

    /** acelerador en [-1, 1]. */
    public void actualizar(double acelerador, double dt) {
        acelerador = Math.max(-1, Math.min(1, acelerador));
        if (acelerador != 0 && velocidad != 0 && Math.signum(acelerador) != Math.signum(velocidad)) {
            velocidad = haciaCero(velocidad, frenado * Math.abs(acelerador) * dt);
        } else if (acelerador != 0) {
            double max = acelerador > 0 ? velocidadMaxAdelante : velocidadMaxAtras;
            double factor = 1.0 - 0.7 * Math.min(1.0, Math.abs(velocidad) / max);
            velocidad += acelerador * aceleracion * factor * dt;
            velocidad = Math.max(-velocidadMaxAtras, Math.min(velocidadMaxAdelante, velocidad));
        } else {
            velocidad = haciaCero(velocidad, rodadura * dt);
        }
    }

    /** Velocidad de giro disponible para la velocidad actual. */
    public double tasaGiro() {
        double fraccion = Math.min(1.0, Math.abs(velocidad) / velocidadMaxAdelante);
        return giroMaximo * (1.0 - 0.5 * fraccion);
    }

    /** -1 = marcha atrás, 0 = punto muerto, 1..4 adelante (solo indicativo para el HUD). */
    public int marcha() {
        if (velocidad < -0.3) return -1;
        if (velocidad < 0.3) return 0;
        if (velocidad < 4) return 1;
        if (velocidad < 8) return 2;
        if (velocidad < 13) return 3;
        return 4;
    }

    public double getVelocidad() {
        return velocidad;
    }

    public void detener() {
        velocidad = 0;
    }

    private static double haciaCero(double v, double cantidad) {
        if (v > 0) return Math.max(0, v - cantidad);
        if (v < 0) return Math.min(0, v + cantidad);
        return 0;
    }
}
