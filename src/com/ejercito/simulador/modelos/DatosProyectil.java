package com.ejercito.simulador.modelos;

/**
 * Datos balísticos de un tipo de munición. Se cargan de recursos/balistica.properties.
 * Cuántos disparos lleva el tanque y cuánto tarda en cargarlos está en DatosTanque.
 */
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

    public DatosProyectil(String id, String nombre, double velocidadBoca, double masa, double diametro,
                          double coefArrastre, double penetracionMm, double anguloReboteGrados) {
        this.id = id;
        this.nombre = nombre;
        this.velocidadBoca = velocidadBoca;
        this.masa = masa;
        this.diametro = diametro;
        this.coefArrastre = coefArrastre;
        this.penetracionMm = penetracionMm;
        this.anguloReboteGrados = anguloReboteGrados;
    }

    /** Área frontal en m². */
    public double area() {
        return Math.PI * diametro * diametro / 4.0;
    }

    /** Valores por defecto según el id: HEAT..., HE... o, si no, flecha. */
    public static DatosProyectil porDefectoPara(String id) {
        if (id.startsWith("HEAT")) return cargaHuecaPorDefecto();
        if (id.startsWith("HE")) return rompedoraPorDefecto();
        return flechaPorDefecto();
    }

    /** Flecha subcalibrada con trazador: muy rápida, poca caída. Valores ficticios de juego. */
    public static DatosProyectil flechaPorDefecto() {
        return new DatosProyectil("APFSDS-T", "Flecha APFSDS-T", 1650, 4.6, 0.027, 0.45, 600, 80);
    }

    /** Carga hueca multipropósito: más lenta, más caída, perfora igual a cualquier distancia. */
    public static DatosProyectil cargaHuecaPorDefecto() {
        return new DatosProyectil("HEAT-MP", "Carga hueca HEAT-MP", 1140, 13.5, 0.12, 0.30, 500, 75);
    }

    /** Rompedora de fragmentación: para blancos sin blindaje. */
    public static DatosProyectil rompedoraPorDefecto() {
        return new DatosProyectil("HE-FRAG", "Rompedora HE-FRAG", 850, 17.5, 0.12, 0.32, 40, 85);
    }
}
