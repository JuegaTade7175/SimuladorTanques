package com.ejercito.simulador.render;

import com.ejercito.simulador.fisica.Vec3d;
import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;

/** Utilidades de dibujo y conversión entre el núcleo (double) y jME (float). */
final class Graficos {

    private Graficos() {
    }

    static Vector3f vec(Vec3d v) {
        return new Vector3f((float) v.x, (float) v.y, (float) v.z);
    }

    static Vector3f vec(Vec3d v, Vector3f destino) {
        return destino.set((float) v.x, (float) v.y, (float) v.z);
    }

    static Quaternion rotY(double angulo, Quaternion destino) {
        return destino.fromAngleAxis((float) angulo, Vector3f.UNIT_Y);
    }

    static Material iluminado(AssetManager am, ColorRGBA color) {
        Material mat = new Material(am, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", color);
        mat.setColor("Ambient", color.mult(0.55f));
        mat.setColor("Specular", ColorRGBA.White.mult(0.12f));
        mat.setFloat("Shininess", 8f);
        return mat;
    }

    static Material plano(AssetManager am, ColorRGBA color) {
        Material mat = new Material(am, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        return mat;
    }

    static Geometry caja(Node padre, String nombre, Material mat,
                         float sx, float sy, float sz, float px, float py, float pz) {
        Geometry g = new Geometry(nombre, new Box(sx, sy, sz));
        g.setMaterial(mat);
        g.setLocalTranslation(px, py, pz);
        padre.attachChild(g);
        return g;
    }

    static ColorRGBA rgb(int r, int g, int b) {
        return ColorRGBA.fromRGBA255(r, g, b, 255);
    }
}
