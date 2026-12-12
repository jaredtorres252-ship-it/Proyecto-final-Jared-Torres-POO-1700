# DRAGON BALL: EL ÚLTIMO DESEO — V15 (NORMAL / HARD)

Videojuego 2D Java + JavaFX, construido a partir del proyecto base del profesor.

## Ejecutar

1. Descomprimí el ZIP fuera de OneDrive si es posible.
2. Abrí en VS Code esta carpeta (la que contiene `pom.xml`).
3. Ejecutá `src/main/java/com/unah/App.java` con **Run Java**.
4. En la nueva pantalla de inicio elegí NORMAL o HARD con WASD/flechas + ENTER, o haciendo clic.
5. Si tenés Maven configurado, desde esta carpeta: `mvn javafx:run`.

## Controles

| Control | Función |
|---|---|
| **Inicio: W/S o flechas + ENTER** | Elegir NORMAL o HARD antes de empezar |
| **Clic en Normal / Hard** | Seleccionar dificultad también con mouse |
| WASD / flechas | Movimiento en 8 direcciones por los caminos |
| Mouse izquierdo / Espacio | Disparo de ki |
| K / clic derecho | Kamehameha |
| G | Genkidama |
| T | Super Saiyajin, si está desbloqueado y tenés 120 KI |
| E | Consumir una semilla del ermitaño |
| Q | Usar el bastón sagrado (una vez conseguido) |
| B | Hablar con Bulma |
| M | Mostrar / ocultar radar |
| ENTER | Avanzar escenas / pedir deseo a Shenlong |
| P | Pausar |
| H | Top 10 de puntuaciones |
| F1 | Ayuda |
| **Shift + R** | Volver al selector de dificultad (R sola NO reinicia) |

## Qué cambió en V13

- Caminos obligatorios tanto para Goku como para los enemigos; estos últimos persiguen mediante una búsqueda BFS sobre el mapa.
- Los bordes del sendero están señalizados en dorado y hay flechas que apuntan hacia el norte.
- Camino principal de **7 tiles = 350 px**, ramales laterales de **5 tiles = 250 px**, puentes, cruces y plazas.
- Cada jefe tiene una arena despejada de **24 × 19 tiles (1200 × 950 px)**, sin obstáculos aleatorios.
- Dificultad reducida: Freezer **85** PV, Cell **145** PV y Buu **220** PV. Ataques más espaciados y enemigos comunes menos numerosos.
- Los obstáculos aleatorios ubicados sobre los caminos causan **GAME OVER** al tocarlos (requisito del PDF). Al tratar de salir hacia césped, agua o bosque, el paso simplemente se bloquea.
- La cámara sigue el progreso **solo hacia arriba**, nunca retrocede (requisito del profesor).
- Se conservan Bulma, radar, 7 esferas, las 3 sagas, transformaciones SSJ1/SSJ2/SSJ3, Shenlong, deseos, récords y coleccionables.

## Para entregar

Consultar `INFORME_PROYECTO.pdf` y completar el nombre/curso en la portada. Revisar y adaptar el texto a los cambios propios. Probar una partida completa en Windows: hablar con Bulma, reunir las siete esferas, derrotar los tres jefes, invocar a Shenlong y registrar una puntuación.

**Pruebas técnicas realizadas:** compilación Java con sustitutos de la interfaz JavaFX, conectividad de todos los coleccionables y jefes sobre el mapa, y 15 recorridos de enemigos permaneciendo en los caminos. **Pendiente:** prueba visual de juego completo en Windows.



## Novedad V15: dos dificultades seleccionables

| Ajuste | NORMAL | HARD (valores originales de V12) |
|---|---|---|
| Freezer | 85 PV | 160 PV |
| Cell | 145 PV | 350 PV |
| Majin Buu | 220 PV | 950 PV |
| Enemigos comunes | Vida y velocidad actuales de V14 | Vida y velocidad aumentadas como en V12 |
| Proyectiles Freezer | 165 de velocidad, cada 3.6 s | 220 de velocidad, cada 2.4 s |
| Proyectiles Cell | 175 de velocidad, cada 3.5 s | 250 de velocidad, cada 2.0 s |
| Proyectiles Buu | 2 disparos, cada 3.4 s | 3 disparos, cada 1.8 s y mayor daño |

Los modos usan **el mismo mapa, historia, coleccionables, controles y récords**.
La dificultad elegida se muestra en pantalla durante la partida.
Al pulsar **Shift + R** aparece de nuevo el menú antes de iniciar otra partida.

**Pruebas V15:** compilación Java con sustitutos de JavaFX y comprobación automatizada de menús, vidas de jefes, velocidades, selección con mouse y reinicio seguro. Falta probar el juego gráficamente en Windows.

## V14: enemigos activos
Ver `CAMBIOS_V14.txt`. Esta versión corrige el radio de persecución y optimiza las rutas cerca del jugador.
