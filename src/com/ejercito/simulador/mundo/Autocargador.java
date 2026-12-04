package com.ejercito.simulador.mundo;

import com.ejercito.simulador.modelos.DatosProyectil;
import com.ejercito.simulador.modelos.DatosTanque;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Autocargador bustle con pañol de reserva.
 *
 * - Carga automática desde el autocargador al ritmo de la cadencia (9 disparos/min).
 * - El disparo que ya está en la recámara se queda; cambiar de tipo afecta a la siguiente carga.
 * - Carga manual de respaldo: más lenta, toma del autocargador y, si no hay, del pañol.
 * - Reposición: la tripulación pasa disparos del pañol al autocargador con el tanque detenido.
 */
public class Autocargador {

    public enum Estado { LISTO, CARGANDO, SIN_MUNICION }

    private final List<DatosProyectil> tipos;
    private final int[] enAutocargador;
    private final int[] enPanol;
    private final int capacidad;
    private final double tiempoCiclo;
    private final double tiempoManual;
    private final double tiempoReposicion;

    private int seleccion;
    private DatosProyectil enRecamara;
    private int cargando = -1;      // índice del tipo que se está cargando, -1 si nada
    private double temporizadorCarga;
    private boolean manual;
    private boolean reponiendo;
    private double temporizadorReposicion;

    /** tipos y cantidades van en el mismo orden. */
    public Autocargador(DatosTanque.Autocargador datos, List<DatosProyectil> tipos,
                        int[] enAutocargador, int[] enPanol) {
        if (tipos.isEmpty()) throw new IllegalArgumentException("El autocargador necesita al menos un tipo de municion");
        this.tipos = new ArrayList<>(tipos);
        this.enAutocargador = enAutocargador.clone();
        this.enPanol = enPanol.clone();
        this.capacidad = datos.capacidad;
        this.tiempoCiclo = 60.0 / datos.disparosPorMinuto;
        this.tiempoManual = datos.tiempoCargaManualS;
        this.tiempoReposicion = datos.tiempoReposicionS;
    }

    /** Arma el autocargador a partir de la ficha del tanque y la munición disponible. */
    public static Autocargador desdeFicha(DatosTanque ficha, List<DatosProyectil> municiones) {
        List<DatosProyectil> tipos = new ArrayList<>();
        List<int[]> cantidades = new ArrayList<>();
        for (DatosTanque.Carga c : ficha.carga) {
            DatosProyectil d = buscar(municiones, c.tipo);
            if (d == null) {
                System.err.println("Municion '" + c.tipo + "' no definida en balistica.properties: se ignora");
                continue;
            }
            tipos.add(d);
            cantidades.add(new int[]{c.autocargador, c.panol});
        }
        if (tipos.isEmpty()) {
            for (DatosProyectil d : municiones) {
                tipos.add(d);
                cantidades.add(new int[]{0, 0});
            }
        }
        int[] auto = new int[tipos.size()];
        int[] panol = new int[tipos.size()];
        for (int i = 0; i < tipos.size(); i++) {
            auto[i] = cantidades.get(i)[0];
            panol[i] = cantidades.get(i)[1];
        }
        return new Autocargador(ficha.autocargador, tipos, auto, panol);
    }

    private static DatosProyectil buscar(List<DatosProyectil> lista, String id) {
        for (DatosProyectil d : lista) {
            if (d.id.equals(id)) return d;
        }
        return null;
    }

    /**
     * @param detenido si el tanque está parado (solo así se puede reponer desde el pañol)
     */
    public void actualizar(double dt, boolean detenido) {
        if (enRecamara == null && cargando < 0) {
            iniciarCarga();
        }
        if (cargando >= 0) {
            temporizadorCarga -= dt;
            if (temporizadorCarga <= 0) {
                terminarCarga();
            }
        }
        actualizarReposicion(dt, detenido);
    }

    private void iniciarCarga() {
        boolean disponible = enAutocargador[seleccion] > 0 || (manual && enPanol[seleccion] > 0);
        if (!disponible) return;
        cargando = seleccion;
        temporizadorCarga = manual ? tiempoManual : tiempoCiclo;
    }

    private void terminarCarga() {
        int i = cargando;
        cargando = -1;
        if (enAutocargador[i] > 0) {
            enAutocargador[i]--;
        } else if (manual && enPanol[i] > 0) {
            enPanol[i]--;
        } else {
            return; // se lo llevó la reposición mientras tanto: se reintenta en el próximo paso
        }
        enRecamara = tipos.get(i);
    }

    private void actualizarReposicion(double dt, boolean detenido) {
        if (!reponiendo) return;
        if (ocupacion() >= capacidad || enPanol[seleccion] == 0) {
            reponiendo = false;
            return;
        }
        if (!detenido) return; // en pausa mientras el tanque se mueve
        temporizadorReposicion -= dt;
        if (temporizadorReposicion <= 0) {
            enPanol[seleccion]--;
            enAutocargador[seleccion]++;
            temporizadorReposicion = tiempoReposicion;
        }
    }

    /** Saca el disparo de la recámara, o null si no hay ninguno cargado. */
    public DatosProyectil disparar() {
        DatosProyectil d = enRecamara;
        enRecamara = null;
        return d;
    }

    /** Pasa al siguiente tipo. Si se estaba cargando otro tipo, la carga empieza de nuevo. */
    public void siguienteTipo() {
        seleccion = (seleccion + 1) % tipos.size();
        if (cargando >= 0 && cargando != seleccion) {
            cargando = -1;
        }
        temporizadorReposicion = tiempoReposicion;
    }

    /** Empieza o detiene la reposición desde el pañol del tipo seleccionado. */
    public boolean alternarReposicion() {
        reponiendo = !reponiendo && enPanol[seleccion] > 0 && ocupacion() < capacidad;
        temporizadorReposicion = tiempoReposicion;
        return reponiendo;
    }

    /** Alterna entre carga automática y manual. Una carga en curso empieza de nuevo. */
    public boolean alternarManual() {
        manual = !manual;
        cargando = -1;
        return manual;
    }

    // ---- Lectura ----

    public Estado getEstado() {
        if (enRecamara != null) return Estado.LISTO;
        if (cargando >= 0) return Estado.CARGANDO;
        return Estado.SIN_MUNICION;
    }

    public boolean isListo() { return enRecamara != null; }
    public DatosProyectil getEnRecamara() { return enRecamara; }
    public DatosProyectil getSeleccion() { return tipos.get(seleccion); }
    public List<DatosProyectil> getTipos() { return Collections.unmodifiableList(tipos); }
    public int enAutocargador(int tipo) { return enAutocargador[tipo]; }
    public int enPanol(int tipo) { return enPanol[tipo]; }
    public int getIndiceSeleccion() { return seleccion; }
    public int getCapacidad() { return capacidad; }
    public double getTiempoCiclo() { return tiempoCiclo; }
    public boolean isManual() { return manual; }
    public boolean isReponiendo() { return reponiendo; }

    /** Segundos que faltan para terminar la carga en curso (0 si no carga). */
    public double getTiempoRestante() {
        return cargando >= 0 ? Math.max(0, temporizadorCarga) : 0;
    }

    /** Disparos que ocupan el autocargador, contando el que está en la recámara (máximo: capacidad). */
    public int ocupacion() {
        return totalAutocargador() + (enRecamara != null ? 1 : 0);
    }

    public int totalAutocargador() {
        int n = 0;
        for (int c : enAutocargador) n += c;
        return n;
    }

    public int totalPanol() {
        int n = 0;
        for (int c : enPanol) n += c;
        return n;
    }
}
