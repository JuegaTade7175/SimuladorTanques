package com.ejercito.simulador.render;

import com.ejercito.simulador.mundo.Mundo;
import com.ejercito.simulador.modelos.DatosTanque;
import com.ejercito.simulador.mundo.Tanque;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Cylinder;
import com.jme3.scene.shape.Sphere;

/**
 * Tanque del jugador: modelo jerárquico (casco > torreta > cañón) sincronizado con
 * mundo.Tanque, y la entrada de teclado y ratón.
 *
 * Controles: W/S acelerar/frenar, A/D girar, ratón o flechas para apuntar,
 * clic izquierdo o Espacio dispara, L o E láser, Q cambia munición,
 * R repone desde el pañol, M alterna carga manual.
 */
public class EstadoTanqueJugador extends BaseAppState implements ActionListener, AnalogListener {

    private static final String ADELANTE = "Adelante";
    private static final String ATRAS = "Atras";
    private static final String IZQUIERDA = "Izquierda";
    private static final String DERECHA = "Derecha";
    private static final String MIRA_IZQ = "MiraIzquierda";
    private static final String MIRA_DER = "MiraDerecha";
    private static final String MIRA_ARRIBA = "MiraArriba";
    private static final String MIRA_ABAJO = "MiraAbajo";
    private static final String TECLA_IZQ = "TeclaMiraIzquierda";
    private static final String TECLA_DER = "TeclaMiraDerecha";
    private static final String TECLA_ARRIBA = "TeclaMiraArriba";
    private static final String TECLA_ABAJO = "TeclaMiraAbajo";
    private static final String DISPARAR = "Disparar";
    private static final String LASER = "Laser";
    private static final String MUNICION = "Municion";
    private static final String REPONER = "Reponer";
    private static final String MANUAL = "CargaManual";
    private static final String[] MAPEOS = {ADELANTE, ATRAS, IZQUIERDA, DERECHA,
            MIRA_IZQ, MIRA_DER, MIRA_ARRIBA, MIRA_ABAJO,
            TECLA_IZQ, TECLA_DER, TECLA_ARRIBA, TECLA_ABAJO, DISPARAR, LASER, MUNICION, REPONER, MANUAL};

    /** Radianes por unidad de movimiento de ratón de jME (≈ 1/1024 de pantalla). */
    private static final float SENSIBILIDAD_RATON = 1.2f;
    /** rad/s con las flechas, sin zoom. */
    private static final float VELOCIDAD_TECLAS = 0.5f;

    private final Mundo mundo;
    private final Tanque tanque;
    private final Node nodoTanque = new Node("Tanque jugador");
    private final Node nodoTorreta = new Node("Torreta");
    private final Node nodoCanon = new Node("Canon");
    private final Quaternion rot = new Quaternion();
    private final Vector3f tmp = new Vector3f();

    private boolean adelante, atras, izquierda, derecha;

    public EstadoTanqueJugador(Mundo mundo) {
        this.mundo = mundo;
        this.tanque = mundo.getTanque();
    }

    @Override
    protected void initialize(Application app) {
        construirModelo(app.getAssetManager());
    }

    /** Modelo de cajas, cilindros y esferas a escala real a partir de la ficha (DatosTanque). */
    private void construirModelo(AssetManager am) {
        DatosTanque d = tanque.getDatos();
        Material arena = Graficos.iluminado(am, Graficos.rgb(190, 165, 115));
        Material arenaOscura = Graficos.iluminado(am, Graficos.rgb(160, 136, 92));
        Material orugas = Graficos.iluminado(am, Graficos.rgb(48, 45, 40));
        Material metal = Graficos.iluminado(am, Graficos.rgb(85, 80, 70));

        float largo = (float) d.largoCasco / 2f;
        float ancho = (float) d.ancho / 2f;
        float alturaCasco = (float) tanque.getPivoteTorretaLocal().y;
        float oruga = 0.29f;
        float altoOruga = 0.95f;
        float libre = 0.43f;

        // Orugas y faldones.
        Graficos.caja(nodoTanque, "Oruga izquierda", orugas, oruga, altoOruga / 2f, largo * 0.98f,
                -(ancho - oruga), altoOruga / 2f, 0);
        Graficos.caja(nodoTanque, "Oruga derecha", orugas, oruga, altoOruga / 2f, largo * 0.98f,
                ancho - oruga, altoOruga / 2f, 0);
        Graficos.caja(nodoTanque, "Faldon izquierdo", arenaOscura, 0.03f, 0.22f, largo * 0.9f,
                -ancho, altoOruga - 0.12f, -0.1f);
        Graficos.caja(nodoTanque, "Faldon derecho", arenaOscura, 0.03f, 0.22f, largo * 0.9f,
                ancho, altoOruga - 0.12f, -0.1f);
        // Casco: parte baja entre orugas y parte alta sobre los guardabarros.
        float anchoInterior = ancho - 2 * oruga;
        Graficos.caja(nodoTanque, "Casco inferior", arena, anchoInterior, (altoOruga - libre) / 2f, largo,
                0, (altoOruga + libre) / 2f, 0);
        Graficos.caja(nodoTanque, "Casco superior", arena, ancho * 0.97f, (alturaCasco - altoOruga) / 2f, largo,
                0, (alturaCasco + altoOruga) / 2f, 0);
        // Glacis inclinado.
        Geometry glacis = Graficos.caja(nodoTanque, "Glacis", arena, ancho * 0.97f, 0.05f, 0.75f,
                0, alturaCasco - 0.35f, -largo - 0.25f);
        glacis.setLocalRotation(new Quaternion().fromAngleAxis(-0.95f, Vector3f.UNIT_X));
        // Escape y cajas de herramientas atrás.
        Graficos.caja(nodoTanque, "Cajas traseras", arenaOscura, ancho * 0.8f, 0.2f, 0.25f,
                0, alturaCasco + 0.1f, largo - 0.3f);

        // Torreta de domo (heredada del T-55A) con el autocargador bustle soldado detrás.
        nodoTorreta.setLocalTranslation(Graficos.vec(tanque.getPivoteTorretaLocal()));
        float altoTorreta = (float) (d.alto - tanque.getPivoteTorretaLocal().y);
        Geometry domo = new Geometry("Torreta", new Sphere(16, 24, 1f));
        domo.setMaterial(arena);
        domo.setLocalScale(1.2f, altoTorreta, 1.4f);
        nodoTorreta.attachChild(domo);
        Graficos.caja(nodoTorreta, "Autocargador bustle", arenaOscura, 0.85f, altoTorreta * 0.38f, 0.6f,
                0, altoTorreta * 0.38f, 1.65f);
        Graficos.caja(nodoTorreta, "Bustle-rack", metal, 1.05f, 0.08f, 0.55f, 0, altoTorreta * 0.25f, 1.7f);
        Graficos.caja(nodoTorreta, "Mira del artillero", metal, 0.15f, 0.12f, 0.22f,
                (float) tanque.getPosicionMiraLocal().x, altoTorreta * 0.85f, (float) tanque.getPosicionMiraLocal().z);
        Graficos.caja(nodoTorreta, "Cupula comandante", arenaOscura, 0.3f, 0.12f, 0.3f,
                -0.5f, altoTorreta * 0.85f, 0.2f);
        Graficos.caja(nodoTorreta, "Ametralladora 12.7", metal, 0.05f, 0.05f, 0.7f,
                -0.5f, altoTorreta + 0.15f, -0.35f);
        nodoTanque.attachChild(nodoTorreta);

        // Cañón 120 mm L/50: mantelete, tubo, extractor de humos y manguito térmico.
        float tubo = (float) tanque.getLargoCanon();
        nodoCanon.setLocalTranslation(Graficos.vec(tanque.getPivoteCanonLocal()));
        Graficos.caja(nodoCanon, "Mantelete", arena, 0.45f, 0.3f, 0.3f, 0, 0, -0.1f);
        cilindro(nodoCanon, "Tubo", metal, 0.09f, tubo, -tubo / 2f);
        cilindro(nodoCanon, "Manguito termico", arenaOscura, 0.115f, tubo * 0.35f, -tubo * 0.25f);
        cilindro(nodoCanon, "Extractor de humos", arenaOscura, 0.17f, 0.7f, -tubo * 0.6f);
        nodoTorreta.attachChild(nodoCanon);
    }

    private static void cilindro(Node padre, String nombre, Material mat, float radio, float largo, float z) {
        Geometry g = new Geometry(nombre, new Cylinder(2, 16, radio, largo, true));
        g.setMaterial(mat);
        g.setLocalTranslation(0, 0, z);
        padre.attachChild(g);
    }

    @Override
    public void update(float tpf) {
        tanque.acelerador = (adelante ? 1 : 0) - (atras ? 1 : 0);
        tanque.giro = (izquierda ? 1 : 0) - (derecha ? 1 : 0);

        nodoTanque.setLocalTranslation(Graficos.vec(tanque.getPosicion(), tmp));
        nodoTanque.setLocalRotation(Graficos.rotY(tanque.getRumbo(), rot));
        nodoTorreta.setLocalRotation(Graficos.rotY(tanque.getAzimutTorreta(), rot));
        nodoCanon.setLocalRotation(rot.fromAngleAxis((float) tanque.getElevacionCanon(), Vector3f.UNIT_X));
    }

    @Override
    public void onAction(String nombre, boolean pulsado, float tpf) {
        switch (nombre) {
            case ADELANTE: adelante = pulsado; break;
            case ATRAS: atras = pulsado; break;
            case IZQUIERDA: izquierda = pulsado; break;
            case DERECHA: derecha = pulsado; break;
            case DISPARAR: if (pulsado) mundo.disparar(); break;
            case LASER: if (pulsado) mundo.medirDistancia(); break;
            case MUNICION: if (pulsado) mundo.cambiarMunicion(); break;
            case REPONER: if (pulsado) mundo.alternarReposicion(); break;
            case MANUAL: if (pulsado) mundo.alternarCargaManual(); break;
            default: break;
        }
    }

    @Override
    public void onAnalog(String nombre, float valor, float tpf) {
        float zoom = getState(EstadoCamara.class).getAumento();
        float raton = valor * SENSIBILIDAD_RATON / zoom;
        float teclas = tpf * VELOCIDAD_TECLAS / zoom;
        switch (nombre) {
            case MIRA_IZQ: tanque.apuntar(raton, 0); break;
            case MIRA_DER: tanque.apuntar(-raton, 0); break;
            case MIRA_ARRIBA: tanque.apuntar(0, raton); break;
            case MIRA_ABAJO: tanque.apuntar(0, -raton); break;
            case TECLA_IZQ: tanque.apuntar(teclas, 0); break;
            case TECLA_DER: tanque.apuntar(-teclas, 0); break;
            case TECLA_ARRIBA: tanque.apuntar(0, teclas); break;
            case TECLA_ABAJO: tanque.apuntar(0, -teclas); break;
            default: break;
        }
    }

    @Override
    protected void onEnable() {
        ((SimpleApplication) getApplication()).getRootNode().attachChild(nodoTanque);
        InputManager in = getApplication().getInputManager();
        in.addMapping(ADELANTE, new KeyTrigger(KeyInput.KEY_W));
        in.addMapping(ATRAS, new KeyTrigger(KeyInput.KEY_S));
        in.addMapping(IZQUIERDA, new KeyTrigger(KeyInput.KEY_A));
        in.addMapping(DERECHA, new KeyTrigger(KeyInput.KEY_D));
        in.addMapping(MIRA_IZQ, new MouseAxisTrigger(MouseInput.AXIS_X, true));
        in.addMapping(MIRA_DER, new MouseAxisTrigger(MouseInput.AXIS_X, false));
        in.addMapping(MIRA_ARRIBA, new MouseAxisTrigger(MouseInput.AXIS_Y, false));
        in.addMapping(MIRA_ABAJO, new MouseAxisTrigger(MouseInput.AXIS_Y, true));
        in.addMapping(TECLA_IZQ, new KeyTrigger(KeyInput.KEY_LEFT));
        in.addMapping(TECLA_DER, new KeyTrigger(KeyInput.KEY_RIGHT));
        in.addMapping(TECLA_ARRIBA, new KeyTrigger(KeyInput.KEY_UP));
        in.addMapping(TECLA_ABAJO, new KeyTrigger(KeyInput.KEY_DOWN));
        in.addMapping(DISPARAR, new MouseButtonTrigger(MouseInput.BUTTON_LEFT), new KeyTrigger(KeyInput.KEY_SPACE));
        in.addMapping(LASER, new KeyTrigger(KeyInput.KEY_L), new KeyTrigger(KeyInput.KEY_E));
        in.addMapping(MUNICION, new KeyTrigger(KeyInput.KEY_Q));
        in.addMapping(REPONER, new KeyTrigger(KeyInput.KEY_R));
        in.addMapping(MANUAL, new KeyTrigger(KeyInput.KEY_M));
        in.addListener(this, MAPEOS);
        in.setCursorVisible(false);
    }

    @Override
    protected void onDisable() {
        nodoTanque.removeFromParent();
        InputManager in = getApplication().getInputManager();
        for (String m : MAPEOS) {
            if (in.hasMapping(m)) in.deleteMapping(m);
        }
        in.removeListener(this);
        in.setCursorVisible(true);
    }

    @Override
    protected void cleanup(Application app) {
    }
}
