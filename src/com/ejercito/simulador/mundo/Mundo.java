package com.ejercito.simulador.mundo;

import com.ejercito.simulador.fcs.ComputadoraTiro;
import com.ejercito.simulador.fcs.ControladorTorreta;
import com.ejercito.simulador.fisica.CalculadorBlindaje;
import com.ejercito.simulador.fisica.Proyectil;
import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.modelos.DatosProyectil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Estado completo de la partida, en Java puro. Se avanza con paso fijo desde fuera
 * (ver render.EstadoSimulacion) para que la balística sea igual en cualquier PC.
 */
public class Mundo {

    public static final double PASO = 1.0 / 120.0;
    public static final double ALCANCE_LASER = 5000;
    private static final double VIDA_MAXIMA_PROYECTIL = 12;

    private final Terreno terreno;
    private final Tanque tanque;
    private final List<Blanco> blancos = new ArrayList<>();
    private final List<Proyectil> proyectiles = new ArrayList<>();
    private final List<Impacto> impactosPendientes = new ArrayList<>();
    private Vec3d viento = Vec3d.CERO;
    private double tiempo;
    private String mensaje = "";
    private double tiempoMensaje = -100;

    public Mundo(Terreno terreno, List<DatosProyectil> municiones) {
        this.terreno = terreno;
        this.tanque = new Tanque(municiones);
    }

    /** Campo de tiro de práctica: blancos a distintas distancias y ángulos. */
    public static Mundo campoDeTiro(List<DatosProyectil> municiones) {
        Mundo m = new Mundo(new TerrenoPlano(3000), municiones);
        Vec3d semi = new Vec3d(1.8, 1.2, 3.5);
        double y = semi.y;
        m.agregarBlanco(new Blanco("B1 frente 600 m", new Vec3d(-60, y, -600), semi, Math.PI));
        m.agregarBlanco(new Blanco("B2 en angulo 900 m", new Vec3d(150, y, -900), semi, Math.PI - 0.5));
        m.agregarBlanco(new Blanco("B3 de costado 1300 m", new Vec3d(-250, y, -1300), semi, Math.PI / 2));
        m.agregarBlanco(new Blanco("B4 muy angulado 1800 m", new Vec3d(80, y, -1800), semi, Math.PI - 0.9));
        m.agregarBlanco(new Blanco("B5 en movimiento 1100 m", new Vec3d(0, y, -1100), semi, -Math.PI / 2)
                .conPatrulla(6, 150));
        m.setViento(new Vec3d(3, 0, 0));
        return m;
    }

    public void agregarBlanco(Blanco b) {
        blancos.add(b);
    }

    public void paso(double dt) {
        tiempo += dt;
        tanque.actualizar(dt, terreno);
        for (Blanco b : blancos) {
            b.actualizar(dt);
        }
        Iterator<Proyectil> it = proyectiles.iterator();
        while (it.hasNext()) {
            Proyectil p = it.next();
            p.paso(dt, viento);
            resolverColision(p);
            Vec3d pos = p.getPosicion();
            boolean fuera = Math.abs(pos.x) > terreno.limite() || Math.abs(pos.z) > terreno.limite();
            if (!p.isActivo() || fuera || p.getTiempoVuelo() > VIDA_MAXIMA_PROYECTIL) {
                it.remove();
            }
        }
    }

    // ---- Acciones del jugador ----

    public boolean disparar() {
        if (!tanque.listoParaDisparar()) {
            avisar(tanque.cantidad() == 0 ? "Sin municion " + tanque.municion().id : "Cargando...");
            return false;
        }
        DatosProyectil datos = tanque.municion();
        Vec3d velocidad = tanque.direccionCanon().por(datos.velocidadBoca)
                .masEscalado(tanque.adelante(), tanque.getVelocidad());
        proyectiles.add(new Proyectil(datos, tanque.bocaCanon(), velocidad));
        tanque.registrarDisparo();
        return true;
    }

    /** Telémetro láser + cálculo de la solución de tiro. */
    public void medirDistancia() {
        Vec3d origen = tanque.posicionMira();
        Vec3d dir = tanque.direccionMira();
        double distancia = distanciaRayo(origen, dir, ALCANCE_LASER);
        if (Double.isNaN(distancia)) {
            tanque.fijarSolucion(Double.NaN, 0, 0);
            avisar("Laser: sin retorno");
            return;
        }
        calcularSolucion(origen.masEscalado(dir, distancia), distancia);
    }

    public void cambiarMunicion() {
        tanque.siguienteMunicion();
        avisar("Municion: " + tanque.municion().nombre);
        double d = tanque.getDistanciaLaser();
        if (!Double.isNaN(d)) {
            calcularSolucion(tanque.posicionMira().masEscalado(tanque.direccionMira(), d), d);
        }
    }

    private void calcularSolucion(Vec3d punto, double distancia) {
        Vec3d relativo = punto.menos(tanque.pivoteCanon());
        double elevacion = ComputadoraTiro.resolverElevacion(tanque.municion(),
                relativo.longitudHorizontal(), relativo.y, Tanque.LARGO_CANON);
        if (Double.isNaN(elevacion)) {
            tanque.fijarSolucion(distancia, 0, 0);
            avisar(String.format("Laser %.0f m: fuera de alcance", distancia));
            return;
        }
        // Paralaje: la mira no está en el eje del cañón.
        double azimut = Math.atan2(-relativo.x, -relativo.z);
        double correccionAz = ControladorTorreta.normalizarAngulo(azimut - tanque.getAzimutMira());
        tanque.fijarSolucion(distancia, elevacion - tanque.getElevacionMira(), correccionAz);
        avisar(String.format("Laser %.0f m - solucion calculada", distancia));
    }

    // ---- Colisiones ----

    private void resolverColision(Proyectil p) {
        Vec3d a = p.getPosicionAnterior();
        Vec3d b = p.getPosicion();
        double largo = b.menos(a).longitud();
        if (largo == 0) return;

        Blanco golpeado = null;
        Blanco.Interseccion mejor = null;
        for (Blanco blanco : blancos) {
            Blanco.Interseccion i = blanco.intersectar(a, b);
            if (i != null && (mejor == null || i.t < mejor.t)) {
                mejor = i;
                golpeado = blanco;
            }
        }
        double tSuelo = terreno.interseccion(a, b.menos(a).normalizado(), largo);
        tSuelo = Double.isNaN(tSuelo) ? Double.NaN : tSuelo / largo;

        if (mejor != null && (Double.isNaN(tSuelo) || mejor.t <= tSuelo)) {
            impactarBlanco(p, golpeado, mejor);
            p.desactivar();
        } else if (!Double.isNaN(tSuelo)) {
            Vec3d punto = a.interpolar(b, tSuelo);
            registrar(new Impacto(Impacto.Tipo.SUELO, punto, "Fallo: impacto en el suelo"));
            p.desactivar();
        }
    }

    private void impactarBlanco(Proyectil p, Blanco blanco, Blanco.Interseccion i) {
        DatosProyectil d = p.datos;
        CalculadorBlindaje.Evaluacion e = CalculadorBlindaje.evaluar(d.penetracionMm,
                d.anguloReboteGrados, blanco.espesor(i.cara), p.getVelocidad(), i.normal);
        String detalle = String.format("%s, cara %s, %.0f grados, %.0f mm efectivos",
                blanco.nombre, i.cara.name().toLowerCase(), e.anguloGrados, e.espesorEfectivoMm);
        Impacto.Tipo tipo;
        String texto;
        switch (e.resultado) {
            case PENETRA:
                tipo = Impacto.Tipo.PENETRACION;
                texto = blanco.isDestruido() ? "Impacto en casco ya destruido" : "PENETRACION - blanco destruido";
                blanco.destruir();
                break;
            case REBOTE:
                tipo = Impacto.Tipo.REBOTE;
                texto = "REBOTE";
                break;
            default:
                tipo = Impacto.Tipo.NO_PENETRA;
                texto = "NO PENETRA";
                break;
        }
        registrar(new Impacto(tipo, i.punto, texto + " (" + detalle + ")"));
    }

    private double distanciaRayo(Vec3d origen, Vec3d dir, double max) {
        double mejor = terreno.interseccion(origen, dir, max);
        Vec3d fin = origen.masEscalado(dir, max);
        for (Blanco b : blancos) {
            Blanco.Interseccion i = b.intersectar(origen, fin);
            if (i != null && (Double.isNaN(mejor) || i.t * max < mejor)) {
                mejor = i.t * max;
            }
        }
        return mejor;
    }

    private void registrar(Impacto impacto) {
        impactosPendientes.add(impacto);
        avisar(impacto.descripcion);
    }

    private void avisar(String texto) {
        mensaje = texto;
        tiempoMensaje = tiempo;
    }

    // ---- Lectura ----

    /** Devuelve y vacía los impactos ocurridos desde la última llamada. */
    public List<Impacto> tomarImpactos() {
        if (impactosPendientes.isEmpty()) return Collections.emptyList();
        List<Impacto> copia = new ArrayList<>(impactosPendientes);
        impactosPendientes.clear();
        return copia;
    }

    public int blancosDestruidos() {
        int n = 0;
        for (Blanco b : blancos) {
            if (b.isDestruido()) n++;
        }
        return n;
    }

    public Terreno getTerreno() { return terreno; }
    public Tanque getTanque() { return tanque; }
    public List<Blanco> getBlancos() { return Collections.unmodifiableList(blancos); }
    public List<Proyectil> getProyectiles() { return Collections.unmodifiableList(proyectiles); }
    public Vec3d getViento() { return viento; }
    public void setViento(Vec3d viento) { this.viento = viento; }
    public double getTiempo() { return tiempo; }
    public String getMensaje() { return mensaje; }
    public double getEdadMensaje() { return tiempo - tiempoMensaje; }
}
