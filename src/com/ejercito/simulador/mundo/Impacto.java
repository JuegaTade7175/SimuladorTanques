package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fisica.Vec3d;

/** Evento de impacto que el render convierte en efecto visual y el HUD en mensaje. */
public class Impacto {

    public enum Tipo { PENETRACION, NO_PENETRA, REBOTE, SUELO }

    public final Tipo tipo;
    public final Vec3d posicion;
    public final String descripcion;

    public Impacto(Tipo tipo, Vec3d posicion, String descripcion) {
        this.tipo = tipo;
        this.posicion = posicion;
        this.descripcion = descripcion;
    }
}
