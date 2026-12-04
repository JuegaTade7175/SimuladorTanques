package com.ejercito.simulador.modelos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Ficha técnica del tanque, leída de recursos/datos_tanque.json con GSON.
 * Los valores iniciales de cada campo son los del TIFON-2EP y se usan si el JSON
 * no trae esa clave. Unidades: metros, toneladas, km/h, grados y segundos.
 */
public class DatosTanque {

    public String nombre = "TIFON-2EP";

    // ---- Dimensiones ----
    public double masaToneladas = 48;
    public double largoTotal = 9.85;
    public double largoCasco = 6.45;
    public double ancho = 3.65;
    public double alto = 2.45;
    /** 120 mm L/50 = 6,0 m de tubo. */
    public double largoCanon = 6.0;
    /** Relativo al centro del casco a nivel del suelo: x derecha, y arriba, z atrás. */
    public double[] pivoteTorreta = {0, 1.55, -0.1};
    /** Muñones del cañón, relativos al pivote de la torreta. */
    public double[] pivoteCanon = {0, 0.45, -0.55};
    /** Mira del artillero, relativa al pivote de la torreta. */
    public double[] posicionMira = {0.55, 0.9, -0.5};
    public double elevacionMinGrados = -5;
    public double elevacionMaxGrados = 18;
    public double giroTorretaGradosS = 40;
    public double elevacionCanonGradosS = 20;

    public Motor motor = new Motor();
    public Tren tren = new Tren();
    public double autonomiaKm = 485;
    public Autocargador autocargador = new Autocargador();
    /** Reparto de los 30 disparos por tipo (ids de balistica.properties). */
    public List<Carga> carga = new ArrayList<>(Arrays.asList(
            new Carga("APFSDS-T", 8, 4),
            new Carga("HEAT-MP", 6, 4),
            new Carga("HE-FRAG", 4, 4)));

    /** Motor 5TDFMA-1. */
    public static class Motor {
        public String modelo = "5TDFMA-1";
        public double potenciaCV = 1050;
        public double parMaximoNm = 2588;
        public double rpmMaxima = 2850;
        public double rpmRalenti = 800;
    }

    /** Transmisión GOP-900 y tren de rodaje. */
    public static class Tren {
        public String modelo = "GOP-900";
        /** Velocidad a rpm máxima en cada marcha; la última es la velocidad máxima. */
        public double[] velocidadMarchasAdelanteKmh = {7, 10.2, 14.7, 21.3, 30.9, 44.8, 65};
        public double[] velocidadMarchasAtrasKmh = {5, 8.1, 13.2, 21.5, 35};
        /** Fracción de la potencia del motor que llega a las orugas. */
        public double eficiencia = 0.65;
        /** Coeficiente de resistencia a la rodadura de las orugas (terreno firme). */
        public double resistenciaRodadura = 0.04;
        /** Pérdidas internas del tren de rodaje, N por m/s. */
        public double perdidasPorVelocidad = 300;
        public double frenadoMs2 = 7;
        public double tiempoCambioS = 0.35;
        /** Giro neutro (pivotando sobre el centro), en grados/s. */
        public double giroMaximoGradosS = 37;
    }

    /** Autocargador bustle horizontal. */
    public static class Autocargador {
        public int capacidad = 18;
        public double disparosPorMinuto = 9;
        /** Carga manual de respaldo, por disparo. */
        public double tiempoCargaManualS = 15;
        /** Pasar un disparo del pañol al autocargador (tanque detenido). */
        public double tiempoReposicionS = 10;
    }

    public static class Carga {
        public String tipo;
        public int autocargador;
        public int panol;

        public Carga() {
        }

        public Carga(String tipo, int autocargador, int panol) {
            this.tipo = tipo;
            this.autocargador = autocargador;
            this.panol = panol;
        }
    }

    public double masaKg() {
        return masaToneladas * 1000.0;
    }
}
