package com.ejercito.simulador.render;

import com.ejercito.simulador.mundo.Mundo;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;

/**
 * Avanza el mundo con paso fijo (Mundo.PASO) usando un acumulador, independiente de los FPS.
 * Debe adjuntarse antes que los estados que dibujan, para que lean el mundo ya actualizado.
 */
public class EstadoSimulacion extends BaseAppState {

    private static final int MAX_PASOS_POR_CUADRO = 12;

    private final Mundo mundo;
    private double acumulador;

    public EstadoSimulacion(Mundo mundo) {
        this.mundo = mundo;
    }

    public Mundo getMundo() {
        return mundo;
    }

    @Override
    public void update(float tpf) {
        acumulador += tpf;
        int pasos = 0;
        while (acumulador >= Mundo.PASO && pasos < MAX_PASOS_POR_CUADRO) {
            mundo.paso(Mundo.PASO);
            acumulador -= Mundo.PASO;
            pasos++;
        }
        if (pasos == MAX_PASOS_POR_CUADRO) {
            acumulador = 0; // el PC va lento: preferimos ralentizar a entrar en espiral
        }
    }

    @Override protected void initialize(Application app) { }
    @Override protected void cleanup(Application app) { }
    @Override protected void onEnable() { }
    @Override protected void onDisable() { }
}
