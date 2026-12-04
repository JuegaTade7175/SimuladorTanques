package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fisica.Vec3d;

/**
 * Blanco blindado: caja orientada por rumbo, con espesor distinto por cara.
 * La cara frontal mira hacia su -Z local (igual que el tanque del jugador).
 */
public class Blanco {

    public enum Cara { FRONTAL, LATERAL, TRASERA, SUPERIOR, INFERIOR }

    /** Resultado de cruzar un segmento con el blanco. */
    public static final class Interseccion {
        /** Fracción del segmento (0 = inicio, 1 = fin). */
        public final double t;
        public final Vec3d punto;
        /** Normal hacia fuera, en coordenadas de mundo. */
        public final Vec3d normal;
        public final Cara cara;

        Interseccion(double t, Vec3d punto, Vec3d normal, Cara cara) {
            this.t = t;
            this.punto = punto;
            this.normal = normal;
            this.cara = cara;
        }
    }

    public final String nombre;
    /** Medio ancho (X), media altura (Y) y medio largo (Z) en metros. */
    public final Vec3d semiejes;
    public double espesorFrontal = 450;
    public double espesorLateral = 120;
    public double espesorTrasero = 60;
    public double espesorSuperior = 40;

    private Vec3d centro;
    private double rumbo;
    private boolean destruido;

    // Patrulla simple de ida y vuelta (velocidad 0 = estático).
    private double velocidadPatrulla;
    private double rangoPatrulla;
    private Vec3d origenPatrulla;

    public Blanco(String nombre, Vec3d centro, Vec3d semiejes, double rumbo) {
        this.nombre = nombre;
        this.centro = centro;
        this.semiejes = semiejes;
        this.rumbo = rumbo;
    }

    /** Espesores en mm: frontal, lateral, trasero y superior. */
    public Blanco conEspesores(double frontal, double lateral, double trasero, double superior) {
        this.espesorFrontal = frontal;
        this.espesorLateral = lateral;
        this.espesorTrasero = trasero;
        this.espesorSuperior = superior;
        return this;
    }

    public Blanco conPatrulla(double velocidad, double rango) {
        this.velocidadPatrulla = velocidad;
        this.rangoPatrulla = rango;
        this.origenPatrulla = centro;
        return this;
    }

    public void actualizar(double dt) {
        if (destruido || velocidadPatrulla == 0) return;
        centro = centro.masEscalado(Vec3d.direccion(rumbo, 0), velocidadPatrulla * dt);
        Vec3d desplazamiento = centro.menos(origenPatrulla);
        boolean alejandose = desplazamiento.punto(Vec3d.direccion(rumbo, 0)) > 0;
        if (desplazamiento.longitudHorizontal() > rangoPatrulla && alejandose) {
            rumbo += Math.PI;
        }
    }

    public double espesor(Cara cara) {
        switch (cara) {
            case FRONTAL: return espesorFrontal;
            case TRASERA: return espesorTrasero;
            case SUPERIOR: return espesorSuperior;
            case INFERIOR: return espesorSuperior;
            default: return espesorLateral;
        }
    }

    /** Intersección del segmento [a, b] con la caja orientada, o null. */
    public Interseccion intersectar(Vec3d a, Vec3d b) {
        Vec3d p = a.menos(centro).rotarY(-rumbo);
        Vec3d d = b.menos(a).rotarY(-rumbo);
        double[] origen = {p.x, p.y, p.z};
        double[] delta = {d.x, d.y, d.z};
        double[] semi = {semiejes.x, semiejes.y, semiejes.z};
        double tMin = 0;
        double tMax = 1;
        int eje = -1;
        double signo = 0;
        for (int i = 0; i < 3; i++) {
            if (Math.abs(delta[i]) < 1e-12) {
                if (Math.abs(origen[i]) > semi[i]) return null;
                continue;
            }
            double t1 = (-semi[i] - origen[i]) / delta[i];
            double t2 = (semi[i] - origen[i]) / delta[i];
            double cerca = Math.min(t1, t2);
            double lejos = Math.max(t1, t2);
            if (cerca > tMin) {
                tMin = cerca;
                eje = i;
                signo = t1 < t2 ? -1 : 1;
            }
            tMax = Math.min(tMax, lejos);
            if (tMin > tMax) return null;
        }
        if (eje < 0) return null; // el segmento empieza dentro: lo ignoramos
        Vec3d normalLocal = new Vec3d(eje == 0 ? signo : 0, eje == 1 ? signo : 0, eje == 2 ? signo : 0);
        Cara cara;
        if (eje == 0) cara = Cara.LATERAL;
        else if (eje == 1) cara = signo > 0 ? Cara.SUPERIOR : Cara.INFERIOR;
        else cara = signo < 0 ? Cara.FRONTAL : Cara.TRASERA;
        return new Interseccion(tMin, a.interpolar(b, tMin), normalLocal.rotarY(rumbo), cara);
    }

    public Vec3d getCentro() { return centro; }
    public double getRumbo() { return rumbo; }
    public boolean isDestruido() { return destruido; }
    public void destruir() { destruido = true; }
}
