package com.ejercito.simulador.modelos;

/** Datos de un tipo de munición. Se cargan de recursos/balistica.properties. */
public class DatosProyectil {

    public final String id;
    public final String nombre;
    /** m/s */
    public final double velocidadBoca;
    /** kg (masa del proyectil en vuelo) */
    public final double masa;
    /** m */
    public final double diametro;
    /** coeficiente de arrastre adimensional */
    public final double coefArrastre;
    /** mm de blindaje homogéneo que perfora a incidencia normal */
    public final double penetracionMm;
    /** por encima de este ángulo de incidencia (desde la normal) rebota */
    public final double anguloReboteGrados;
    /** s */
    public final double tiempoRecarga;
    public final int cantidadInicial;

    public DatosProyectil(String id, String nombre, double velocidadBoca, double masa, double diametro,
                          double coefArrastre, double penetracionMm, double anguloReboteGrados,
                          double tiempoRecarga, int cantidadInicial) {
        this.id = id;
        this.nombre = nombre;
        this.velocidadBoca = velocidadBoca;
        this.masa = masa;
        this.diametro = diametro;
        this.coefArrastre = coefArrastre;
        this.penetracionMm = penetracionMm;
        this.anguloReboteGrados = anguloReboteGrados;
        this.tiempoRecarga = tiempoRecarga;
        this.cantidadInicial = cantidadInicial;
    }

    /** Área frontal en m². */
    public double area() {
        return Math.PI * diametro * diametro / 4.0;
    }

    /** Flecha subcalibrada: muy rápida, poca caída. Valores ficticios de juego. */
    public static DatosProyectil flechaPorDefecto() {
        return new DatosProyectil("APFSDS", "Flecha APFSDS", 1650, 4.6, 0.027, 0.45, 600, 80, 6.0, 20);
    }

    /** Carga hueca: más lenta, más caída, no le importa la velocidad para perforar. */
    public static DatosProyectil cargaHuecaPorDefecto() {
        return new DatosProyectil("HEAT", "Carga hueca HEAT", 1140, 13.5, 0.12, 0.30, 500, 75, 6.0, 15);
    }
}
