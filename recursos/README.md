# Recursos de desarrollo

Los archivos editables durante el desarrollo van aquí. La carpeta `Dist/recursos`
se conserva como copia preparada para la distribución portátil.

## Reparto por formato

| Archivo | Contenido | Quién lo escribe | En git |
|---|---|---|---|
| `opciones.cfg` | gráficos, sonido, controles | el jugador | sí |
| `balistica.properties` | munición | desarrollo | sí |
| `misiones.xml` | misiones, blancos, objetivos | desarrollo | sí |
| `datos_tanque.json` | ficha técnica del tanque | desarrollo | sí |
| `records.dat` | partidas y puntuaciones (binario) | el juego | no |
| `simulador.log` | registro de ejecución | el juego | no |
| `simulador.lock` | evita abrir dos instancias | el juego | no |
| `LEEME.txt` | instrucciones para el jugador | desarrollo | sí |

Hoy solo se leen `balistica.properties` y `datos_tanque.json`. `opciones.cfg` y
`misiones.xml` ya tienen los valores que están fijos en el código, para cuando
existan sus cargadores.

Más adelante: `tanques/`, `mapas/`, `audio/` y `shaders/`.

Se mantiene el nombre `recursos` para coincidir con el proyecto. Cuando se configure
el cargador de recursos de jMonkeyEngine, esta carpeta se podrá marcar como raíz de
recursos en IntelliJ.
