package com.ejercito.simulador;

import com.ejercito.simulador.config.CargadorDatosTanque;
import com.ejercito.simulador.config.LectorMunicionProperties;
import com.ejercito.simulador.modelos.DatosProyectil;
import com.ejercito.simulador.modelos.DatosTanque;
import com.ejercito.simulador.mundo.Mundo;
import com.ejercito.simulador.render.EscenaMundo;
import com.ejercito.simulador.render.EstadoCamara;
import com.ejercito.simulador.render.EstadoHUD;
import com.ejercito.simulador.render.EstadoSimulacion;
import com.ejercito.simulador.render.EstadoTanqueJugador;
import com.jme3.app.SimpleApplication;
import com.jme3.audio.AudioListenerState;
import com.jme3.system.AppSettings;

import java.io.File;
import java.util.List;

/**
 * Punto de entrada. Solo arma las piezas: la lógica vive en mundo/fisica/fcs
 * (Java puro) y el dibujo/entrada en render/.
 *
 * Argumento opcional: --sin-dialogo para saltar la ventana de configuración de jME.
 */
public class SimuladorPrincipal extends SimpleApplication {

    public static void main(String[] args) {
        SimuladorPrincipal app = new SimuladorPrincipal();
        AppSettings ajustes = new AppSettings(true);
        ajustes.setTitle("TIFON-2EP - Campo de tiro");
        ajustes.setResolution(1280, 720);
        ajustes.setVSync(true);
        ajustes.setSamples(4);
        app.setSettings(ajustes);
        app.setShowSettings(!contiene(args, "--sin-dialogo"));
        app.start();
    }

    public SimuladorPrincipal() {
        // Sin FlyCam ni estadísticas: la cámara la controla EstadoCamara.
        super(new AudioListenerState());
    }

    @Override
    public void simpleInitApp() {
        List<DatosProyectil> municiones = LectorMunicionProperties.cargar(new File("recursos/balistica.properties"));
        DatosTanque ficha = CargadorDatosTanque.cargar(new File("recursos/datos_tanque.json"));
        Mundo mundo = Mundo.campoDeTiro(ficha, municiones);

        // El orden importa: primero se simula, después se dibuja.
        stateManager.attach(new EstadoSimulacion(mundo));
        stateManager.attach(new EstadoTanqueJugador(mundo));
        stateManager.attach(new EscenaMundo(mundo));
        stateManager.attach(new EstadoCamara(mundo.getTanque()));
        stateManager.attach(new EstadoHUD(mundo));
    }

    private static boolean contiene(String[] args, String valor) {
        for (String a : args) {
            if (valor.equals(a)) return true;
        }
        return false;
    }
}
