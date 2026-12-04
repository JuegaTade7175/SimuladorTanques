package com.ejercito.simulador.render;

import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.mundo.Tanque;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

/**
 * Dos vistas: exterior (detrás de la torreta, siguiendo la línea de mira) y
 * mira del artillero con aumento. Clic derecho o V para alternar.
 */
public class EstadoCamara extends BaseAppState implements ActionListener {

    private static final String CAMBIAR = "CambiarVista";
    private static final float FOV_EXTERIOR = 55f;
    private static final float AUMENTO_MIRA = 8f;
    private static final float LEJANO = 7000f;

    private final Tanque tanque;
    private final Vector3f pos = new Vector3f();
    private final Vector3f dir = new Vector3f();
    private boolean enMira;

    public EstadoCamara(Tanque tanque) {
        this.tanque = tanque;
    }

    public boolean isEnMira() {
        return enMira;
    }

    /** 1 en vista exterior; AUMENTO_MIRA en la mira. Sirve para ajustar la sensibilidad. */
    public float getAumento() {
        return enMira ? AUMENTO_MIRA : 1f;
    }

    @Override
    protected void initialize(Application app) {
        aplicarLente();
    }

    private void aplicarLente() {
        Camera cam = getApplication().getCamera();
        float aspecto = (float) cam.getWidth() / cam.getHeight();
        if (enMira) {
            cam.setFrustumPerspective(FOV_EXTERIOR / AUMENTO_MIRA, aspecto, 1f, LEJANO);
        } else {
            cam.setFrustumPerspective(FOV_EXTERIOR, aspecto, 0.3f, LEJANO);
        }
    }

    @Override
    public void update(float tpf) {
        Camera cam = getApplication().getCamera();
        Vec3d mira = tanque.direccionMira();
        if (enMira) {
            Graficos.vec(tanque.posicionMira().masEscalado(mira, 0.4), pos);
            Graficos.vec(mira, dir);
        } else {
            Vec3d atras = Vec3d.direccion(tanque.getAzimutMira(), 0).por(-14);
            Graficos.vec(tanque.getPosicion().mas(atras).mas(new Vec3d(0, 5.5, 0)), pos);
            Graficos.vec(Vec3d.direccion(tanque.getAzimutMira(), tanque.getElevacionMira() - 0.08), dir);
        }
        cam.setLocation(pos);
        cam.lookAtDirection(dir, Vector3f.UNIT_Y);
    }

    @Override
    public void onAction(String nombre, boolean pulsado, float tpf) {
        if (CAMBIAR.equals(nombre) && pulsado) {
            enMira = !enMira;
            aplicarLente();
        }
    }

    @Override
    protected void onEnable() {
        InputManager in = getApplication().getInputManager();
        in.addMapping(CAMBIAR, new MouseButtonTrigger(MouseInput.BUTTON_RIGHT), new KeyTrigger(KeyInput.KEY_V));
        in.addListener(this, CAMBIAR);
    }

    @Override
    protected void onDisable() {
        InputManager in = getApplication().getInputManager();
        if (in.hasMapping(CAMBIAR)) in.deleteMapping(CAMBIAR);
        in.removeListener(this);
    }

    @Override
    protected void cleanup(Application app) {
    }
}
