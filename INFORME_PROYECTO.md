# INFORME DEL PROYECTO — DRAGON BALL: EL ÚLTIMO DESEO

**Asignatura:** Programación Orientada a Objetos, POO 1700.  
**Estudiante:** Jared Adonai Torres Izaguirre.
**Docente:** Ing. Erick Vladimir Reyes Marín.  
**Período:** 2026.

## 1. Introducción

El proyecto consiste en un videojuego 2D programado en Java con JavaFX y Canvas. El protagonista es Goku, quien debe recorrer siete regiones en dirección norte, encontrar las siete Esferas del Dragón y superar tres sagas antes de pedir un deseo a Shenlong. El juego utiliza las clases y el ciclo de juego del proyecto base proporcionado en clase.

## 2. Historia

Las Fuerzas Especiales Ginyu, el ejército de Cell y los seguidores de Majin Buu amenazan con apoderarse de las Esferas del Dragón. Goku encuentra a Bulma, recibe un radar y comienza una aventura por bosques, desiertos, ruinas y santuarios. Vence primero a Freezer para desbloquear el Super Saiyajin 1; después a Cell, con el que consigue el Super Saiyajin 2. Frente a Majin Buu protagoniza una escena en la que presenta sus transformaciones hasta la fase 3. Tras reunir las siete esferas y derrotar a Buu llega al santuario, invoca a Shenlong y escribe su deseo.

## 3. Personajes y objetos

- **Goku:** jugador principal; se mueve en ocho direcciones, utiliza ki y ataques especiales, puede transformarse según la saga y administrar su vida.
- **Bulma:** personaje que explica la misión y proporciona el Radar del Dragón.
- **Enemigos comunes:** Patrulla Roja, Guldo, Recoome, Burter, Jeice, Capitán Ginyu, Cell Jr., Spopovich, Yamu, Pui Pui, Yakon, Babidi y Dabura.
- **Jefes únicos:** Freezer (85 puntos de vida), Cell (145) y Majin Buu (220); aparecen en zonas planificadas y poseen arenas amplias.
- **Esferas del Dragón:** siete coleccionables imprescindibles para la victoria.
- **Objetos de apoyo:** semillas del ermitaño, bastón sagrado y cristales de ki.
- **Shenlong:** aparece al final e interpreta el deseo del jugador.

## 4. Implementación técnica

- **Lenguaje y GUI:** Java, JavaFX, Canvas, AnimationTimer.
- **Orientación a objetos:** clase abstracta `Enemigo` y subclases; métodos sobrescritos y sobrecargados; objetos independientes para proyectiles, obstáculos y coleccionables.
- **Mapa:** matriz bidimensional de 30 × 440 tiles (cada uno de 50 píxeles), total 1500 × 22000 píxeles. Se pintan únicamente las casillas visibles para evitar cargar todo el escenario en cada fotograma.
- **Caminos:** ruta principal de 350 píxeles de ancho, ramales de 250, cruces y arenas de jefes de 1200 × 950 píxeles. Tanto Goku como los enemigos están limitados a las casillas transitables. Los enemigos calculan rutas mediante una búsqueda en anchura (BFS).
- **Colisiones:** el terreno exterior bloquea el movimiento; tocar una roca/obstáculo aleatorio del sendero termina la partida conforme al documento de requisitos. Se utilizan rectángulos y cajas de colisión.
- **Dificultad:** los jefes atacan con proyectiles más pausados y ofrecen espacio para esquivarlos. Los enemigos aparecen en posiciones planificadas, mientras los obstáculos aparecen de forma aleatoria y desaparecen al salir de pantalla.
- **Cámara:** desplazamiento vertical de abajo hacia arriba; no retrocede.
- **Recursos y archivos:** imágenes PNG precargadas en `HashMap`; personajes, objetos y ataques almacenados en `ArrayList`; récord de diez mejores puntuaciones en archivo TXT con solicitud de nombre por diálogo.

## 5. Recursos utilizados

Proyecto base de Java entregado por el profesor; JavaFX/Canvas; recursos gráficos del proyecto original; sprites e imágenes adicionales incorporados y adaptados durante el desarrollo; editor Visual Studio Code; herramientas de asistencia de IA autorizadas por el docente. Revisar las fuentes y licencias de cualquier imagen externa utilizada.

## 6. Retos y conclusiones

Uno de los retos técnicos fue controlar el movimiento sobre un mapa más grande que la pantalla, con cámara que no retrocediera. Otro fue impedir que Goku y los enemigos atravesaran árboles o zonas fuera del sendero. Se utilizaron colisiones por casillas y un cálculo de rutas BFS para resolverlo. También se equilibraron las batallas de jefes para mantener un desafío progresivo sin impedir completar la misión. El proyecto permitió aplicar herencia, colecciones, representación gráfica, lectura y escritura de archivos y un ciclo continuo de actualización y dibujo.

**Antes de entregar:** sustituir los campos de estudiante, comprobar los recursos usados y verificar una partida completa en la computadora donde se evaluará.


## Ampliación V15: selección de dificultad

Se incorporó un menú inicial que ofrece **Normal** y **Hard**, seleccionables mediante teclado o mouse. En Normal se conservan la vida, velocidad y ataques equilibrados de V14, mientras que Hard reproduce el desafío anterior: enemigos comunes más resistentes, Freezer con 160 PV, Cell con 350 PV y Majin Buu con 950 PV, además de ataques más rápidos. La misma historia de las tres sagas, el mapa Tile Map y los coleccionables se usan en ambos modos. Esta ampliación muestra el uso de condicionales, métodos, clases, herencia y control de eventos de JavaFX.
