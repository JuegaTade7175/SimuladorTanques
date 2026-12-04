package com.ejercito.simulador.render;

import com.ejercito.simulador.fisica.Proyectil;
import com.ejercito.simulador.mundo.Blanco;
import com.ejercito.simulador.mundo.Impacto;
import com.ejercito.simulador.mundo.Mundo;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Sphere;
import jme3tools.optimize.GeometryBatchFactory;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Dibuja terreno, luces, blancos, trazadoras e impactos a partir del Mundo. */
public class EscenaMundo extends BaseAppState {

    private static final float VIDA_EFECTO = 0.6f;

    private final Mundo mundo;
    private final Node raiz = new Node("Escena");
    private final Map<Blanco, Node> nodosBlanco = new IdentityHashMap<>();
    private final Map<Proyectil, Geometry> trazadoras = new IdentityHashMap<>();
    private final List<Efecto> efectos = new ArrayList<>();
    private final Quaternion rot = new Quaternion();
    private final Vector3f tmp = new Vector3f();

    private AssetManager am;
    private Material matDestruido;
    private Material matTrazadora;

    private static final class Efecto {
        final Geometry geometria;
        float edad;

        Efecto(Geometry geometria) {
            this.geometria = geometria;
        }
    }

    public EscenaMundo(Mundo mundo) {
        this.mundo = mundo;
    }

    @Override
    protected void initialize(Application app) {
        am = app.getAssetManager();
        app.getViewPort().setBackgroundColor(new ColorRGBA(0.55f, 0.70f, 0.85f, 1f));
        matDestruido = Graficos.iluminado(am, Graficos.rgb(35, 32, 30));
        matTrazadora = Graficos.plano(am, new ColorRGBA(1f, 0.75f, 0.25f, 1f));

        crearLuces(((SimpleApplication) app).getRootNode());
        crearTerreno();
        crearVegetacion();
        for (Blanco b : mundo.getBlancos()) {
            crearBlanco(b);
        }
    }

    /** Las luces van en la raíz para que iluminen también al tanque del jugador. */
    private void crearLuces(Node raizApp) {
        AmbientLight ambiente = new AmbientLight(new ColorRGBA(0.6f, 0.6f, 0.6f, 1f));
        raizApp.addLight(ambiente);
        DirectionalLight sol = new DirectionalLight(
                new Vector3f(-0.5f, -1f, -0.35f).normalizeLocal(), ColorRGBA.White);
        raizApp.addLight(sol);
    }

    private void crearTerreno() {
        float lado = (float) mundo.getTerreno().limite();
        Graficos.caja(raiz, "Terreno", Graficos.iluminado(am, Graficos.rgb(92, 110, 66)),
                lado, 0.1f, lado, 0, -0.1f, 0);
    }

    /** Arbustos y rocas: dan sensación de velocidad y de distancia. Se agrupan en pocos lotes. */
    private void crearVegetacion() {
        Node lote = new Node("Vegetacion");
        Material arbusto = Graficos.iluminado(am, Graficos.rgb(55, 75, 40));
        Material roca = Graficos.iluminado(am, Graficos.rgb(120, 115, 105));
        Random r = new Random(42);
        float lim = (float) mundo.getTerreno().limite() - 50;
        for (int i = 0; i < 900; i++) {
            float radio = i < 300 ? 400 : lim;
            float x = (r.nextFloat() * 2 - 1) * radio;
            float z = (r.nextFloat() * 2 - 1) * radio;
            if (Math.abs(x) < 12 && Math.abs(z) < 12) continue;
            boolean esRoca = r.nextFloat() < 0.3f;
            float s = esRoca ? 0.4f + r.nextFloat() * 0.8f : 0.8f + r.nextFloat() * 1.6f;
            Geometry g = Graficos.caja(lote, "v" + i, esRoca ? roca : arbusto,
                    s, s * (esRoca ? 0.6f : 0.9f), s, x, s * 0.5f, z);
            g.setLocalRotation(new Quaternion().fromAngleAxis(r.nextFloat() * 3f, Vector3f.UNIT_Y));
        }
        GeometryBatchFactory.optimize(lote);
        raiz.attachChild(lote);
    }

    private void crearBlanco(Blanco b) {
        Node n = new Node(b.nombre);
        Material casco = Graficos.iluminado(am, Graficos.rgb(151, 75, 53));
        Material torre = Graficos.iluminado(am, Graficos.rgb(130, 62, 45));
        float sx = (float) b.semiejes.x;
        float sy = (float) b.semiejes.y;
        float sz = (float) b.semiejes.z;
        Graficos.caja(n, "Casco", casco, sx, sy, sz, 0, 0, 0);
        Graficos.caja(n, "Torreta", torre, sx * 0.6f, 0.45f, sz * 0.4f, 0, sy + 0.45f, 0.3f);
        // Marca blanca en la cara frontal para distinguir el frente.
        Graficos.caja(n, "Frente", Graficos.plano(am, ColorRGBA.White), sx * 0.8f, 0.1f, 0.02f, 0, sy * 0.4f, -sz - 0.02f);
        nodosBlanco.put(b, n);
        raiz.attachChild(n);
    }

    @Override
    public void update(float tpf) {
        for (Map.Entry<Blanco, Node> e : nodosBlanco.entrySet()) {
            Blanco b = e.getKey();
            Node n = e.getValue();
            n.setLocalTranslation(Graficos.vec(b.getCentro(), tmp));
            n.setLocalRotation(Graficos.rotY(b.getRumbo(), rot));
            if (b.isDestruido() && n.getUserData("destruido") == null) {
                n.setMaterial(matDestruido);
                n.setUserData("destruido", true);
            }
        }
        actualizarTrazadoras();
        for (Impacto i : mundo.tomarImpactos()) {
            crearEfecto(i);
        }
        actualizarEfectos(tpf);
    }

    private void actualizarTrazadoras() {
        List<Proyectil> vivos = mundo.getProyectiles();
        Iterator<Map.Entry<Proyectil, Geometry>> it = trazadoras.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Proyectil, Geometry> e = it.next();
            if (!vivos.contains(e.getKey())) {
                e.getValue().removeFromParent();
                it.remove();
            }
        }
        for (Proyectil p : vivos) {
            Geometry g = trazadoras.get(p);
            if (g == null) {
                g = new Geometry("Trazadora", new Box(0.12f, 0.12f, 4f));
                g.setMaterial(matTrazadora);
                raiz.attachChild(g);
                trazadoras.put(p, g);
            }
            Vector3f pos = Graficos.vec(p.getPosicion());
            g.setLocalTranslation(pos);
            g.lookAt(pos.add(Graficos.vec(p.getVelocidad())), Vector3f.UNIT_Y);
        }
    }

    private void crearEfecto(Impacto i) {
        ColorRGBA color;
        float radio;
        switch (i.tipo) {
            case PENETRACION: color = new ColorRGBA(1f, 0.35f, 0.05f, 1f); radio = 3.5f; break;
            case NO_PENETRA: color = new ColorRGBA(1f, 0.9f, 0.2f, 1f); radio = 1.3f; break;
            case REBOTE: color = ColorRGBA.White.clone(); radio = 1.0f; break;
            default: color = new ColorRGBA(0.45f, 0.38f, 0.28f, 1f); radio = 4f; break;
        }
        Geometry g = new Geometry("Impacto", new Sphere(10, 10, radio));
        g.setMaterial(Graficos.plano(am, color));
        g.setLocalTranslation(Graficos.vec(i.posicion));
        raiz.attachChild(g);
        efectos.add(new Efecto(g));
    }

    private void actualizarEfectos(float tpf) {
        Iterator<Efecto> it = efectos.iterator();
        while (it.hasNext()) {
            Efecto e = it.next();
            e.edad += tpf;
            if (e.edad >= VIDA_EFECTO) {
                e.geometria.removeFromParent();
                it.remove();
            } else {
                e.geometria.setLocalScale(0.4f + e.edad / VIDA_EFECTO);
            }
        }
    }

    @Override
    protected void onEnable() {
        ((SimpleApplication) getApplication()).getRootNode().attachChild(raiz);
    }

    @Override
    protected void onDisable() {
        raiz.removeFromParent();
    }

    @Override
    protected void cleanup(Application app) {
    }
}
