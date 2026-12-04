package com.ejercito.simulador.fisica;

import com.ejercito.simulador.modelos.DatosTanque;

/**
 * Motor + transmisión automática secuencial (7 adelante, 5 atrás).
 *
 * Modelo: par motor plano hasta la rpm máxima. Cada marcha queda definida por la
 * velocidad que alcanza a rpm máxima, así que la fuerza en las orugas es
 *   F = par · ω_max · eficiencia / v_max_marcha
 * (el radio de la rueda motriz se cancela). Se resta la rodadura (Crr·m·g) y las
 * pérdidas internas (k·v). Cambia arriba al 92 % de la rpm máxima y abajo al 50 %;
 * durante el cambio no hay tracción. En la última marcha un regulador corta la
 * inyección al llegar a la rpm máxima.
 */
public class Transmision {

    private static final double G = 9.81;
    private static final double SUBIR = 0.92;
    private static final double BAJAR = 0.50;
    private static final double BANDA_REGULADOR = 0.005;

    private final double masa;
    private final double par;
    private final double omegaMax;
    private final double rpmMaxima;
    private final double rpmRalenti;
    private final double[] vAdelante;
    private final double[] vAtras;
    private final double eficiencia;
    private final double rodadura;
    private final double perdidas;
    private final double frenado;
    private final double tiempoCambio;
    private final double giroMaximo;

    private double velocidad;
    /** Positiva adelante (1..7), negativa atrás (-1..-5), 0 punto muerto. */
    private int marcha;
    private double cambiando;
    private double rpm;

    public Transmision(DatosTanque datos) {
        DatosTanque.Motor m = datos.motor;
        DatosTanque.Tren t = datos.tren;
        masa = datos.masaKg();
        par = m.parMaximoNm;
        rpmMaxima = m.rpmMaxima;
        rpmRalenti = m.rpmRalenti;
        omegaMax = m.rpmMaxima * 2 * Math.PI / 60.0;
        vAdelante = aMetrosPorSegundo(t.velocidadMarchasAdelanteKmh);
        vAtras = aMetrosPorSegundo(t.velocidadMarchasAtrasKmh);
        eficiencia = t.eficiencia;
        rodadura = t.resistenciaRodadura;
        perdidas = t.perdidasPorVelocidad;
        frenado = t.frenadoMs2;
        tiempoCambio = t.tiempoCambioS;
        giroMaximo = Math.toRadians(t.giroMaximoGradosS);
        rpm = rpmRalenti;
    }

    /** acelerador en [-1, 1]: positivo adelante, negativo atrás o freno. */
    public void actualizar(double acelerador, double dt) {
        acelerador = Math.max(-1, Math.min(1, acelerador));
        double resistencia = (rodadura * masa * G + perdidas * Math.abs(velocidad)) / masa;

        boolean frenando = acelerador != 0 && Math.abs(velocidad) > 0.05
                && Math.signum(acelerador) != Math.signum(velocidad);
        if (frenando) {
            velocidad = haciaCero(velocidad, (frenado * Math.abs(acelerador) + resistencia) * dt);
            if (velocidad == 0) marcha = 0;
            actualizarRpm();
            return;
        }

        if (acelerador > 0 && marcha <= 0) {
            marcha = 1;
        } else if (acelerador < 0 && marcha >= 0) {
            marcha = -1;
        } else if (acelerador == 0 && Math.abs(velocidad) < 0.05) {
            marcha = 0;
        }

        cambiarSiHaceFalta(acelerador);

        if (cambiando > 0) {
            cambiando = Math.max(0, cambiando - dt);
        } else if (acelerador != 0 && marcha != 0) {
            double vMarcha = velocidadMaximaMarcha(marcha);
            double fraccionRpm = Math.abs(velocidad) / vMarcha;
            double regulador = esUltimaMarcha()
                    ? Math.max(0, Math.min(1, (1 - fraccionRpm) / BANDA_REGULADOR))
                    : 1;
            double fuerza = par * omegaMax * eficiencia / vMarcha * Math.abs(acelerador) * regulador;
            velocidad += Math.signum(marcha) * fuerza / masa * dt;
        }
        velocidad = haciaCero(velocidad, resistencia * dt);
        actualizarRpm();
    }

    private void cambiarSiHaceFalta(double acelerador) {
        if (marcha == 0 || cambiando > 0) return;
        double fraccion = Math.abs(velocidad) / velocidadMaximaMarcha(marcha);
        int signo = marcha > 0 ? 1 : -1;
        if (fraccion >= SUBIR && !esUltimaMarcha() && acelerador != 0) {
            marcha += signo;
            cambiando = tiempoCambio;
        } else if (fraccion < BAJAR && Math.abs(marcha) > 1) {
            marcha -= signo;
        }
    }

    private void actualizarRpm() {
        if (marcha == 0) {
            rpm = rpmRalenti;
            return;
        }
        rpm = Math.max(rpmRalenti, rpmMaxima * Math.abs(velocidad) / velocidadMaximaMarcha(marcha));
    }

    private boolean esUltimaMarcha() {
        return marcha > 0 ? marcha == vAdelante.length : -marcha == vAtras.length;
    }

    private double velocidadMaximaMarcha(int m) {
        return m > 0 ? vAdelante[m - 1] : vAtras[-m - 1];
    }

    /** Velocidad de giro disponible: máxima pivotando, la mitad a velocidad máxima. */
    public double tasaGiro() {
        double fraccion = Math.min(1.0, Math.abs(velocidad) / getVelocidadMaxAdelante());
        return giroMaximo * (1.0 - 0.5 * fraccion);
    }

    public void detener() {
        velocidad = 0;
        marcha = 0;
        cambiando = 0;
        rpm = rpmRalenti;
    }

    public double getVelocidad() { return velocidad; }
    public int getMarcha() { return marcha; }
    public double getRpm() { return rpm; }
    public boolean isCambiando() { return cambiando > 0; }
    public int getMarchasAdelante() { return vAdelante.length; }
    public int getMarchasAtras() { return vAtras.length; }
    public double getVelocidadMaxAdelante() { return vAdelante[vAdelante.length - 1]; }
    public double getVelocidadMaxAtras() { return vAtras[vAtras.length - 1]; }
    public double getRpmMaxima() { return rpmMaxima; }

    private static double[] aMetrosPorSegundo(double[] kmh) {
        double[] r = new double[kmh.length];
        for (int i = 0; i < kmh.length; i++) {
            r[i] = kmh[i] / 3.6;
        }
        return r;
    }

    private static double haciaCero(double v, double cantidad) {
        if (v > 0) return Math.max(0, v - cantidad);
        if (v < 0) return Math.min(0, v + cantidad);
        return 0;
    }
}
