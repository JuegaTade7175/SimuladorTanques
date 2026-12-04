package com.ejercito.simulador.fisica;

/**
 * Espesor efectivo en línea de visión (LOS) y resultado de un impacto contra una placa.
 * Modelo de juego: espesor efectivo = espesor / cos(θ), rebote por encima de un ángulo límite.
 */
public final class CalculadorBlindaje {

    public enum Resultado { PENETRA, NO_PENETRA, REBOTE }

    /** Resultado detallado, útil para el HUD. */
    public static final class Evaluacion {
        public final Resultado resultado;
        public final double anguloGrados;
        public final double espesorEfectivoMm;

        Evaluacion(Resultado resultado, double anguloGrados, double espesorEfectivoMm) {
            this.resultado = resultado;
            this.anguloGrados = anguloGrados;
            this.espesorEfectivoMm = espesorEfectivoMm;
        }
    }

    private CalculadorBlindaje() {
    }

    /**
     * Ángulo de incidencia en radianes entre la trayectoria y la normal de la placa.
     * 0 = impacto perpendicular. direccion y normal (hacia fuera) deben ser unitarios.
     */
    public static double anguloIncidencia(Vec3d direccion, Vec3d normal) {
        double c = -direccion.punto(normal);
        c = Math.max(-1.0, Math.min(1.0, c));
        return Math.acos(c);
    }

    public static double espesorEfectivo(double espesorMm, double anguloIncidencia) {
        double c = Math.cos(anguloIncidencia);
        return c <= 1e-6 ? Double.POSITIVE_INFINITY : espesorMm / c;
    }

    public static Evaluacion evaluar(double penetracionMm, double anguloReboteGrados,
                                     double espesorMm, Vec3d direccion, Vec3d normal) {
        double angulo = anguloIncidencia(direccion.normalizado(), normal);
        double grados = Math.toDegrees(angulo);
        double efectivo = espesorEfectivo(espesorMm, angulo);
        Resultado r;
        if (grados >= anguloReboteGrados) {
            r = Resultado.REBOTE;
        } else if (penetracionMm >= efectivo) {
            r = Resultado.PENETRA;
        } else {
            r = Resultado.NO_PENETRA;
        }
        return new Evaluacion(r, grados, efectivo);
    }
}
