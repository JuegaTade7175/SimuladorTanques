package com.ejercito.simulador.render;

import com.ejercito.simulador.fcs.ComputadoraTiro;
import com.ejercito.simulador.fisica.Vec3d;
import com.ejercito.simulador.mundo.Mundo;
import com.ejercito.simulador.mundo.Tanque;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

/**
 * HUD del artillero: datos digitales, mensajes, retícula (línea de mira) y
 * marca de dónde apunta realmente el cañón.
 * Los textos van sin tildes porque la fuente por defecto de jME no las garantiza.
 */
public class EstadoHUD extends BaseAppState {

    private final Mundo mundo;
    private final Tanque tanque;
    private final Node raiz = new Node("HUD");
    private final Node reticula = new Node("Reticula");
    private final Node marcaCanon = new Node("Marca canon");
    private BitmapText datos;
    private BitmapText mensaje;
    private BitmapText ayuda;

    public EstadoHUD(Mundo mundo) {
        this.mundo = mundo;
        this.tanque = mundo.getTanque();
    }

    @Override
    protected void initialize(Application app) {
        BitmapFont fuente = app.getAssetManager().loadFont("Interface/Fonts/Default.fnt");
        Camera cam = app.getCamera();

        datos = new BitmapText(fuente);
        datos.setColor(new ColorRGBA(0.75f, 1f, 0.75f, 1f));
        datos.setLocalTranslation(16, cam.getHeight() - 14, 0);
        raiz.attachChild(datos);

        mensaje = new BitmapText(fuente);
        mensaje.setColor(ColorRGBA.Yellow);
        raiz.attachChild(mensaje);

        ayuda = new BitmapText(fuente);
        ayuda.setSize(fuente.getCharSet().getRenderedSize() * 0.85f);
        ayuda.setColor(new ColorRGBA(1f, 1f, 1f, 0.8f));
        ayuda.setText("W/S avanzar/frenar  A/D girar  Raton/flechas apuntar  Clic/Espacio disparar  "
                + "L/E laser  Q municion  Clic der./V mira  Esc salir");
        ayuda.setLocalTranslation(16, ayuda.getLineHeight() + 10, 0);
        raiz.attachChild(ayuda);

        Material verde = Graficos.plano(app.getAssetManager(), new ColorRGBA(0.3f, 1f, 0.3f, 1f));
        Material rojo = Graficos.plano(app.getAssetManager(), new ColorRGBA(1f, 0.3f, 0.2f, 1f));
        barra(reticula, verde, -22, -1, 14, 2);
        barra(reticula, verde, 8, -1, 14, 2);
        barra(reticula, verde, -1, -22, 2, 14);
        barra(reticula, verde, -1, 8, 2, 14);
        barra(marcaCanon, rojo, -3, -3, 6, 6);
        raiz.attachChild(reticula);
        raiz.attachChild(marcaCanon);
    }

    private static void barra(Node padre, Material mat, float x, float y, float w, float h) {
        Geometry g = new Geometry("barra", new Quad(w, h));
        g.setMaterial(mat);
        g.setLocalTranslation(x, y, 0);
        padre.attachChild(g);
    }

    @Override
    public void update(float tpf) {
        Camera cam = getApplication().getCamera();
        double laser = tanque.getDistanciaLaser();
        double distanciaMarca = Double.isNaN(laser) ? 1500 : laser;

        proyectar(cam, reticula, tanque.posicionMira().masEscalado(tanque.direccionMira(), distanciaMarca));
        proyectar(cam, marcaCanon, tanque.pivoteCanon().masEscalado(tanque.direccionCanon(), distanciaMarca));

        double azimutReloj = Math.toDegrees(-tanque.getAzimutTorreta());
        azimutReloj = (azimutReloj % 360 + 360) % 360;
        String estadoCarga = tanque.cantidad() == 0 ? "VACIO"
                : tanque.getRecarga() > 0 ? String.format("CARGANDO %.1f s", tanque.getRecarga()) : "LISTO";
        Vec3d viento = mundo.getViento();
        StringBuilder sb = new StringBuilder();
        sb.append("TIFON-2EP  |  CAMPO DE TIRO").append(getState(EstadoCamara.class).isEnMira() ? "  |  MIRA x8" : "").append('\n');
        sb.append(String.format("Velocidad %3.0f km/h   Marcha %s%n",
                Math.abs(tanque.getVelocidad()) * 3.6, marcha(tanque.getMarcha())));
        sb.append(String.format("Torreta %03.0f grados   Canon %+.1f grados%n",
                azimutReloj, Math.toDegrees(tanque.getElevacionCanon())));
        sb.append(String.format("Municion %s x%d   %s%n", tanque.municion().id, tanque.cantidad(), estadoCarga));
        sb.append(Double.isNaN(laser) ? "Laser ----  m" : String.format("Laser %4.0f m", laser));
        sb.append(String.format("   Superelevacion %.1f mils%n", ComputadoraTiro.aMilesimas(tanque.getSuperelevacion())));
        sb.append(String.format("Viento %.1f m/s lateral%n", viento.longitud()));
        sb.append(String.format("Blancos destruidos %d/%d", mundo.blancosDestruidos(), mundo.getBlancos().size()));
        datos.setText(sb.toString());

        if (mundo.getEdadMensaje() < 4.0) {
            mensaje.setText(mundo.getMensaje());
            mensaje.setLocalTranslation((cam.getWidth() - mensaje.getLineWidth()) / 2f, cam.getHeight() * 0.28f, 0);
            mensaje.setCullHint(Node.CullHint.Never);
        } else {
            mensaje.setCullHint(Node.CullHint.Always);
        }
    }

    private static String marcha(int m) {
        return m < 0 ? "R" : m == 0 ? "N" : String.valueOf(m);
    }

    private static void proyectar(Camera cam, Node marca, Vec3d punto) {
        Vector3f pantalla = cam.getScreenCoordinates(Graficos.vec(punto));
        if (pantalla.z < 0 || pantalla.z > 1) {
            marca.setCullHint(Node.CullHint.Always);
        } else {
            marca.setCullHint(Node.CullHint.Never);
            marca.setLocalTranslation(pantalla.x, pantalla.y, 0);
        }
    }

    @Override
    protected void onEnable() {
        ((SimpleApplication) getApplication()).getGuiNode().attachChild(raiz);
    }

    @Override
    protected void onDisable() {
        raiz.removeFromParent();
    }

    @Override
    protected void cleanup(Application app) {
    }
}
