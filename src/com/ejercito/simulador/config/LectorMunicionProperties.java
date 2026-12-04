package com.ejercito.simulador.config;

import com.ejercito.simulador.modelos.DatosProyectil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Lee los tipos de munición de un .properties. Si falta el archivo o una clave,
 * usa los valores por defecto de DatosProyectil para que el juego siempre arranque.
 *
 * Formato:
 *   municion.tipos=APFSDS-T,HEAT-MP,HE-FRAG
 *   APFSDS-T.nombre=Flecha APFSDS-T
 *   APFSDS-T.velocidad=1650   (m/s)
 *   APFSDS-T.masa=4.6         (kg)
 *   APFSDS-T.diametro=0.027   (m)
 *   APFSDS-T.cd=0.45
 *   APFSDS-T.penetracion=600  (mm)
 *   APFSDS-T.rebote=80        (grados)
 */
public final class LectorMunicionProperties {

    private static final String TIPOS_POR_DEFECTO = "APFSDS-T,HEAT-MP,HE-FRAG";

    private LectorMunicionProperties() {
    }

    public static List<DatosProyectil> cargar(File archivo) {
        Properties p = new Properties();
        if (archivo.isFile()) {
            try (InputStream in = new FileInputStream(archivo)) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException e) {
                System.err.println("No se pudo leer " + archivo + ": " + e.getMessage());
            }
        }
        List<DatosProyectil> lista = new ArrayList<>();
        for (String id : p.getProperty("municion.tipos", TIPOS_POR_DEFECTO).split(",")) {
            id = id.trim();
            if (id.isEmpty()) continue;
            DatosProyectil base = DatosProyectil.porDefectoPara(id);
            lista.add(new DatosProyectil(id,
                    p.getProperty(id + ".nombre", base.nombre),
                    numero(p, id + ".velocidad", base.velocidadBoca),
                    numero(p, id + ".masa", base.masa),
                    numero(p, id + ".diametro", base.diametro),
                    numero(p, id + ".cd", base.coefArrastre),
                    numero(p, id + ".penetracion", base.penetracionMm),
                    numero(p, id + ".rebote", base.anguloReboteGrados)));
        }
        if (lista.isEmpty()) {
            lista.add(DatosProyectil.flechaPorDefecto());
        }
        return lista;
    }

    private static double numero(Properties p, String clave, double porDefecto) {
        String valor = p.getProperty(clave);
        if (valor == null) return porDefecto;
        try {
            return Double.parseDouble(valor.trim());
        } catch (NumberFormatException e) {
            System.err.println("Valor no valido en " + clave + ": " + valor);
            return porDefecto;
        }
    }
}
