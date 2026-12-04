package com.ejercito.simulador.config;

import com.ejercito.simulador.modelos.DatosTanque;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Lee la ficha del tanque (recursos/datos_tanque.json) con GSON. Las claves que falten
 * conservan el valor por defecto de DatosTanque; si el archivo falta o está mal, se usa
 * la ficha por defecto completa y se avisa por consola.
 */
public final class CargadorDatosTanque {

    private CargadorDatosTanque() {
    }

    public static DatosTanque cargar(File archivo) {
        if (!archivo.isFile()) {
            System.err.println("No existe " + archivo + ": se usan los datos por defecto del tanque");
            return new DatosTanque();
        }
        try (Reader r = new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8)) {
            DatosTanque datos = new Gson().fromJson(r, DatosTanque.class);
            return datos != null ? datos : new DatosTanque();
        } catch (IOException | JsonParseException e) {
            System.err.println("No se pudo leer " + archivo + ": " + e.getMessage());
            return new DatosTanque();
        }
    }
}
