package com.unah;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import com.unah.clases.Coleccionable;
import com.unah.clases.Disparo;
import com.unah.clases.AtaqueJefe;
import com.unah.clases.Enemigo;
import com.unah.clases.Item;
import com.unah.clases.JugadorAnimado;
import com.unah.clases.Obstaculo;
import com.unah.clases.RegistroPuntuaciones;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Dragon Ball: Las siete esferas — videojuego JavaFX basado en el proyecto base.
 * La camara SOLO avanza hacia arriba, segun la especificacion del profesor.
 * Goku puede regresar hacia abajo dentro de la zona visible de la camara.
 */
public class App extends Application {
    private static final int ANCHO = 1000;
    private static final int ALTO = 500;
    private static final int TILE = 50;
    private static final int COLUMNAS = 30;
    private static final int FILAS = 440;
    private static final int MUNDO_ANCHO = COLUMNAS * TILE;
    private static final int MUNDO_ALTO = FILAS * TILE;
    private static final int VIDA_MAX = 9;
    private static final double KI_MAX = 120;

    // V15: modo Normal = V14; modo Hard = resistencia/ritmo del antiguo V12.
    private boolean menuDificultad = true;
    private boolean modoDificil = false;
    private int opcionDificultad = 0; // 0: Normal, 1: Hard

    private static final double SEGUNDOS_SAIYAJIN = 25;
    // Al salir del camino se bloquea el paso; tocar una roca/obstaculo del sendero causa derrota.


    private Scene escena;
    private Canvas canvas;
    private GraphicsContext graficos;
    private JugadorAnimado jugador;

    // Variables originales para el movimiento en 8 direcciones.
    public static boolean derecha, izquierda, arriba, abajo;
    public static HashMap<String, Image> imagenes = new HashMap<>();

    private final int[][] mapa = new int[COLUMNAS][FILAS];
    // Mapa de distancias BFS compartido: todos los enemigos respetan senderos.
    private final int[][] distanciaCamino = new int[COLUMNAS][FILAS];
    // Obstaculos cacheados por casilla: evitar crear rectangulos miles de veces.
    private final boolean[][] bloqueadoRuta = new boolean[COLUMNAS][FILAS];
    private static final double RADIO_ALERTA_ENEMIGOS = 950;
    private double tiempoCalculoRutas;
    private final ArrayList<Item> esferas = new ArrayList<>();
    private final ArrayList<Coleccionable> objetos = new ArrayList<>();
    private final ArrayList<Enemigo> enemigos = new ArrayList<>();
    private final ArrayList<Disparo> disparos = new ArrayList<>();
    private final ArrayList<AtaqueJefe> ataquesJefes = new ArrayList<>();
    private final ArrayList<Obstaculo> obstaculos = new ArrayList<>();
    private final Random azar = new Random();
    private final RegistroPuntuaciones records = new RegistroPuntuaciones();

    private double camaraX, camaraY;
    private double mouseX = 500, mouseY = 150;
    private boolean mouseDisparando, espacio, perdio, victoria, pausado;
    private boolean finalProcesado, teclaP, teclaH, teclaT;
    private double recargaDisparo, recargaKame, recargaGenki;
    private double recargaAtaqueJefe;
    private double invulnerable, duracionKame, duracionGenki;
    private double kameX, kameY, kameDX, kameDY;
    private double genkiX, genkiY;
    private int vida = VIDA_MAX;
    private int vidaMaxActual = VIDA_MAX;
    private double regeneracionKi = 14;
    private double ki = KI_MAX;
    private int siguienteFilaObstaculo;
    private int puntosEnemigos, enemigosDestruidos;
    private int puntosObjetos, semillas, semillasRecogidas;
    private boolean baston, ayuda = false;
    private boolean transformado;
    private int nivelSaiyajin; // 0=normal, 1=SSJ1, 2=SSJ2, 3=SSJ3
    private double tiempoTransformacion;
    private double recargaBaston, duracionBaston, tiempoJuego, tiempoMensaje;
    private String mensajeTemporal = "";
    private Enemigo jefeFreezer;
    private Enemigo jefeCell;
    private Enemigo jefeFinal;
    // Desbloqueos progresivos: Freezer -> SSJ1, Cell -> SSJ2, Buu -> SSJ3.
    private int nivelDesbloqueado;
    private boolean escenaMajin, escenaMajinVista;
    private int pasoEscenaMajin;

    // Secuencia del final: las siete esferas, Shenlong y deseo del usuario.
    private double tiempoEscenaFinal;
    private boolean abriendoDeseo, deseoConcedido;
    private String deseoUsuario = "", respuestaDeseo = "";
    private boolean bendicionVidaSiguiente, bendicionKiSiguiente;
    private int puntosDeseo;


    // Mision 1: hablar con Bulma para conseguir el radar del dragon.
    private static final int BULMA_X = MUNDO_ANCHO / 2 + 100;
    private static final int BULMA_Y = MUNDO_ALTO - 380;
    private boolean radarObtenido, radarVisible, teclaM;
    private double tiempoDialogoBulma;
    private int puntosHistoria;

    // Campana narrativa: introduccion, conversacion por turnos y capitulos.
    private boolean introduccion, conversandoBulma, teclaContinuar, jefeAnunciado;
    private int pasoIntroduccion, pasoBulma, ultimaZonaNarrada, capituloVisible;
    private double tiempoCapitulo;

    private static final String[][] INTRO_ESCENAS = {
        {"NARRADOR", "El ejercito de la Patrulla Roja y las Fuerzas Especiales Ginyu",
         "han tomado las primeras rutas hacia las Esferas del Dragon."},
        {"NARRADOR", "Freezer aguarda al final de la primera saga. Mas al norte",
         "Cell prepara a sus Cell Jr. para una nueva batalla."},
        {"BULMA", "Hay una energia terrible cerca del santuario...",
         "Dabura, Spopovich y Babidi protegen el camino a Majin Buu."},
        {"GOKU", "Encontrare a Bulma, reunire las siete esferas",
         "y derrotare a Freezer, Cell y Majin Buu en ese orden."}
    };

    private static final String[][] DIALOGO_BULMA = {
        {"GOKU", "¡Bulma! ¿Que esta pasando con las esferas?"},
        {"BULMA", "Ginyu y sus fuerzas especiales dominan el primer camino.",
         "Freezer es el primer gran jefe que debes derrotar."},
        {"GOKU", "¡Entonces empezare por Freezer!"},
        {"BULMA", "Despues vienen los Cell Jr. y el propio Cell.",
         "Y al final, Dabura, Spopovich, Babidi y Majin Buu."},
        {"BULMA", "Toma este Radar del Dragon. Marca la esfera mas cercana.",
         "Reune las siete, derrota a los jefes y pide tu deseo."},
        {"GOKU", "¡Lo conseguire! ¡Vamos, nube voladora!"}
    };

    private static final String[] CAPITULOS = {
        "SAGA DE FREEZER Y FUERZAS GINYU",
        "SAGA DE CELL Y LOS CELL JR.",
        "SAGA DE MAJIN BUU"
    };
    private static final String[][] FRASES_CAPITULO = {
        {"Primero la Patrulla Roja y las Fuerzas Especiales Ginyu.",
         "Vence a Freezer para desbloquear el Super Saiyajin 1."},
        {"Los Cell Jr. custodian el ejercito de Cell.",
         "Derrota a Cell para desbloquear el Super Saiyajin 2."},
        {"Spopovich, Yamu, Pui Pui, Yakon, Babidi y Dabura.",
         "Al enfrentar a Buu viviras la transformacion SSJ3."}
    };

    // Guion de transformacion compartido por el usuario. ENTER avanza la escena.
    private static final String[][] ESCENA_SSJ3 = {
        {"GOKU", "Bien, pongan mucha atención.",
         "Lo que están viendo ahora es mi estado normal."},
        {"GOKU", "Este es el Super Saiyajin."},
        {"GOKU", "Y este... es el Super Saiyajin que supera al Super Saiyajin ordinario.",
         "Podría decirse que es la transformación del Super Saiyajin fase 2."},
        {"GOKU", "Y esta... ¡es una transformación que supera los poderes",
         "del Super Saiyajin fase 2!"},
        {"GOKU", "Siento mucho haberlos hecho esperar, pero es que aún no me acostumbro",
         "a esta transformación. Esta es la transformación del Super Saiyajin fase 3."}
    };

    private static final String[] ZONAS = {
        "Valle de Karin", "Bosque del Norte", "Lagos Sagrados",
        "Desierto de Yamcha", "Ruinas Antiguas", "Fortaleza de Freezer",
        "Santuario de Shenlong"
    };

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage ventana) {
        Group root = new Group();
        escena = new Scene(root, ANCHO, ALTO);
        escena.setFill(Color.BLACK);
        canvas = new Canvas(ANCHO, ALTO);
        root.getChildren().add(canvas);
        graficos = canvas.getGraphicsContext2D();
        // La imagen conserva su proporción y los controles usan coordenadas lógicas.
        escena.widthProperty().addListener((obs, viejo, nuevo) -> ajustarEscala());
        escena.heightProperty().addListener((obs, viejo, nuevo) -> ajustarEscala());
        cargarImagenes();
        nuevaPartida();
        gestionarEventos();
        ventana.setScene(escena);
        ventana.setTitle("Dragon Ball - Las 7 Esferas | POO 1700");
        ventana.setResizable(true);
        ventana.setMinWidth(720);
        ventana.setMinHeight(420);
        ventana.show();
        ajustarEscala();
        canvas.setFocusTraversable(true);
        canvas.requestFocus();
        cicloJuego();
    }

    /** Agranda el Canvas sin deformar los sprites ni la interfaz. */
    private void ajustarEscala() {
        double anchoVentana = escena.getWidth();
        double altoVentana = escena.getHeight();
        if (anchoVentana <= 0 || altoVentana <= 0) return;
        double escala = Math.min(anchoVentana / ANCHO, altoVentana / ALTO);
        canvas.setScaleX(escala);
        canvas.setScaleY(escala);
        // Canvas usa su centro como pivote de escala; compensamos el centrado.
        canvas.setTranslateX((anchoVentana - ANCHO) / 2.0);
        canvas.setTranslateY((altoVentana - ALTO) / 2.0);
    }

    /** Coordenadas reales del mouse -> mundo lógico de 1000x500. */
    private void actualizarMouse(double xPantalla, double yPantalla) {
        double factor = Math.min(escena.getWidth() / ANCHO, escena.getHeight() / ALTO);
        if (factor <= 0) return;
        double margenX = (escena.getWidth() - ANCHO * factor) / 2.0;
        double margenY = (escena.getHeight() - ALTO * factor) / 2.0;
        mouseX = limitar((xPantalla - margenX) / factor, 0, ANCHO);
        mouseY = limitar((yPantalla - margenY) / factor, 0, ALTO);
    }

    /** Las imagenes se cargan una sola vez y luego se reutilizan por HashMap. */
    private void cargarImagenes() {
        cargarImagen("goku", "goku.png");
        cargarImagen("bulma", "bulma.png");
        cargarImagen("shenlong", "shenlong.png");
        cargarImagen("final_shenlong", "final_shenlong.png");
        cargarImagen("goku-furioso", "goku-furioso.png");
        cargarImagen("goku_ss2", "goku_ss2.png");
        cargarImagen("goku_ss3", "goku_ss3.png");
        cargarImagen("goku_top", "goku_top.png");
        cargarImagen("item", "item.png");
        cargarImagen("cell", "cell.png");
        cargarImagen("freezer", "freezer.png");
        cargarImagen("buu", "buu.png");
        cargarImagen("rr", "rr.png");
        cargarImagen("ginyu", "ginyu.png");
        cargarImagen("guldo", "guldo.png");
        cargarImagen("recoome", "recoome.png");
        cargarImagen("burter", "burter.png");
        cargarImagen("jeice", "jeice.png");
        cargarImagen("celljr", "celljr.png");
        cargarImagen("spopovich", "spopovich.png");
        cargarImagen("yamu", "yamu.png");
        cargarImagen("puipui", "puipui.png");
        cargarImagen("yakon", "yakon.png");
        cargarImagen("babidi", "babidi.png");
        cargarImagen("dabura", "dabura.png");
        cargarImagen("arbol", "arbol.png");
        cargarImagen("roca", "roca.png");
        cargarImagen("semilla", "semilla.png");
        cargarImagen("baston", "baston.png");
        cargarImagen("ki_cristal", "ki_cristal.png");
        cargarImagen("cesped", "cesped.png");
        cargarImagen("camino", "camino.png");
        cargarImagen("arena", "arena.png");
        cargarImagen("piedra_suelo", "piedra_suelo.png");
        cargarImagen("agua", "agua.png");
        cargarImagen("flores", "flores.png");
        cargarImagen("oscuro", "oscuro.png");
    }

    private void cargarImagen(String clave, String archivo) {
        URL recurso = getClass().getResource(archivo);
        if (recurso != null) imagenes.put(clave, new Image(recurso.toExternalForm()));
    }

    private void nuevaPartida() {
        derecha = izquierda = arriba = abajo = espacio = false;
        mouseDisparando = perdio = victoria = pausado = finalProcesado = false;
        teclaP = teclaH = teclaT = false;
        recargaDisparo = recargaKame = recargaGenki = recargaBaston = recargaAtaqueJefe = 0;
        invulnerable = duracionKame = duracionGenki = duracionBaston = 0;
        tiempoJuego = tiempoMensaje = 0;
        mensajeTemporal = "";
        // Las bendiciones de Shenlong se aplican en la SIGUIENTE aventura.
        vidaMaxActual = VIDA_MAX + (bendicionVidaSiguiente ? 3 : 0);
        regeneracionKi = bendicionKiSiguiente ? 30 : 14;
        bendicionVidaSiguiente = false;
        bendicionKiSiguiente = false;
        vida = vidaMaxActual; ki = KI_MAX;
        tiempoEscenaFinal = 0;
        abriendoDeseo = false;
        deseoConcedido = false;
        deseoUsuario = respuestaDeseo = "";
        puntosDeseo = 0;
        transformado = false;
        nivelSaiyajin = 0;
        nivelDesbloqueado = 0;
        escenaMajin = escenaMajinVista = false;
        pasoEscenaMajin = 0;
        tiempoCalculoRutas = 0;
        tiempoTransformacion = 0;
        puntosEnemigos = enemigosDestruidos = puntosObjetos = semillas = semillasRecogidas = 0;
        baston = false; ayuda = false;
        radarObtenido = false;
        radarVisible = true;
        teclaM = false;
        tiempoDialogoBulma = 0;
        puntosHistoria = 0;
        introduccion = true;
        conversandoBulma = teclaContinuar = jefeAnunciado = false;
        pasoIntroduccion = pasoBulma = 0;
        ultimaZonaNarrada = 0;
        capituloVisible = -1;
        tiempoCapitulo = 0;
        siguienteFilaObstaculo = FILAS - 12;
        camaraY = MUNDO_ALTO - ALTO;
        camaraX = (MUNDO_ANCHO - ANCHO) / 2.0;
        jugador = new JugadorAnimado(MUNDO_ANCHO / 2 - 30, MUNDO_ALTO - 230, "goku", 4, "descanso");
        esferas.clear(); objetos.clear(); enemigos.clear(); disparos.clear(); ataquesJefes.clear(); obstaculos.clear();

        // Siete capitulos: cada esfera se encuentra a miles de pixeles de la anterior.
        int[] esferasY = { MUNDO_ALTO - 950, MUNDO_ALTO - 3900,
                MUNDO_ALTO - 7000, MUNDO_ALTO - 10000,
                MUNDO_ALTO - 13100, MUNDO_ALTO - 16200, 1520 };
        int[] esferasX = { 750, 1120, 380, 940, 525, 1070, 750 };
        for (int i = 0; i < 7; i++) agregarEsfera(esferasX[i], esferasY[i]);

        // Semillas recuperables, cristales de energia y baston sagrado unico.
        for (int i = 0; i < 24; i++) {
            int y = MUNDO_ALTO - 530 - i * 840;
            int x = 280 + (i * 251) % 970;
            objetos.add(new Coleccionable(Coleccionable.Tipo.SEMILLA, x, y));
        }
        for (int i = 0; i < 13; i++) {
            int y = MUNDO_ALTO - 1320 - i * 1510;
            int x = 400 + (i * 319) % 770;
            objetos.add(new Coleccionable(Coleccionable.Tipo.CRISTAL_KI, x, y));
        }
        objetos.add(new Coleccionable(Coleccionable.Tipo.BASTON, 1030, 14300));

        // TRES SAGAS. Enemigos comunes distintos de los tres jefes UNICOS.
        // SAGA 1: Patrulla Roja y las cinco Fuerzas Especiales Ginyu.
        for (int i = 0; i < 16; i++) {
            int y = MUNDO_ALTO - 650 - i * 245;
            int x = 400 + (i * 173) % 710;
            enemigos.add(new Enemigo.SoldadoRR(x, y));
        }
        enemigos.add(new Enemigo.Guldo(530, 20130));
        enemigos.add(new Enemigo.Recoome(980, 19200));
        enemigos.add(new Enemigo.Burter(470, 18400));
        enemigos.add(new Enemigo.Jeice(990, 17700));
        enemigos.add(new Enemigo.CapitanGinyu(790, 16850));
        jefeFreezer = new Enemigo.FreezerJefe(735, 15750);
        enemigos.add(jefeFreezer);

        // SAGA 2: oleadas programadas de Cell Jr. y Cell como unico jefe.
        for (int i = 0; i < 16; i++) {
            int y = 15300 - i * 218;
            int x = 375 + (i * 211) % 760;
            enemigos.add(new Enemigo.CellJr(x, y));
        }
        jefeCell = new Enemigo.CellJefe(760, 9160);
        enemigos.add(jefeCell);

        // SAGA 3: enemigos caracteristicos de la saga de Majin Buu.
        for (int i = 0; i < 12; i++) {
            int y = 8550 - i * 310;
            int x = 400 + (i * 193) % 750;
            switch (i % 4) {
                case 0: enemigos.add(new Enemigo.Spopovich(x, y)); break;
                case 1: enemigos.add(new Enemigo.Yamu(x, y)); break;
                case 2: enemigos.add(new Enemigo.PuiPui(x, y)); break;
                default: enemigos.add(new Enemigo.Yakon(x, y)); break;
            }
        }
        enemigos.add(new Enemigo.Babidi(820, 2470));
        enemigos.add(new Enemigo.Dabura(725, 1840));
        jefeFinal = new Enemigo.BuuFinal(765, 710);
        enemigos.add(jefeFinal);
        for (Enemigo enemigo : enemigos) {
            enemigo.configurarDificultad(modoDificil);
        }
        crearMapa();
        colocarEnemigosSobreCaminos();
        aviso("MISION 1: Encuentra a Bulma cerca del inicio. Pulsa B para hablar.");
    }


    private void agregarEsfera(int x, int y) {
        esferas.add(new Item(x, y, 18, 18, "item"));
    }

    /**
     * Tile map: 0=pradera, 1=tierra, 2=arbol, 3=roca, 4=lago.
     * Tiene cruces, senderos laterales y plazas; no es una sola carretera.
     */
    /**
     * Tile map de 30 x 440: siete biomas, campamentos, caminos laterales,
     * lagos, cruces y zonas abiertas. 0=pradera, 1=camino, 2=arbol,
     * 3=roca, 4=agua, 5=arena, 6=piedra, 7=flores, 8=suelo oscuro.
     */
    /**
     * Mundo de 1500 x 22000. SOLO las casillas 1 son transitables.
     * Sendero central ancho, bifurcaciones, puentes, cruces y tres arenas.
     * La vegetacion y los biomas sirven como limites naturales sin matar al rozarlos.
     */
    private void crearMapa() {
        for (int y = 0; y < FILAS; y++) {
            int zona = Math.min(6, (FILAS - 1 - y) / (FILAS / 7));
            int centro = ejeCentral(y);
            int fase = y % 74;
            boolean ramaIzquierda = ((y / 74) % 2 == 0);
            int lado = ramaIzquierda ? 6 : 23;
            for (int x = 0; x < COLUMNAS; x++) {
                int textura = Math.abs(x * 29 + y * 17 + x * y * 3) % 53;
                int piso = 0;
                if (zona == 3 && textura > 11) piso = 5;     // arena
                else if (zona == 4 && textura > 19) piso = 6; // ruinas
                else if (zona == 5 && textura > 27) piso = 8; // tierra oscura
                else if (textura > 45) piso = 7;              // pradera floreada

                // Camino principal de al menos 7 casillas = 350 pixeles.
                boolean principal = Math.abs(x - centro) <= 3;
                // Ramales laterales de 5 casillas que vuelven al camino principal.
                boolean ramal = fase >= 8 && fase <= 64 && Math.abs(x - lado) <= 2;
                boolean enlace = ((fase >= 8 && fase <= 13) ||
                                  (fase >= 59 && fase <= 64)) &&
                                  x >= Math.min(lado, centro) - 2 &&
                                  x <= Math.max(lado, centro) + 2;
                // Plazas y atajos cada cierta distancia.
                boolean plaza = fase >= 30 && fase <= 43 && x >= 5 && x <= 24;
                boolean cruce = (y % 110 >= 53 && y % 110 <= 59) && x >= 4 && x <= 25;
                if (principal || ramal || enlace || plaza || cruce) piso = 1;

                // Lagos exteriores: nunca cortan los caminos.
                int bloque = y / 76;
                int lagoX = bloque % 2 == 0 ? 1 : 28;
                int lagoY = bloque * 76 + 33;
                double dist = Math.pow((x - lagoX) / 4.0, 2)
                            + Math.pow((y - lagoY) / 13.0, 2);
                if ((zona == 1 || zona == 2 || zona == 5) && dist < 1 && piso != 1)
                    piso = 4;
                mapa[x][y] = piso;
            }
        }

        // Vegetacion y rocas solo FUERA de los senderos.
        for (int y = 0; y < FILAS; y++) {
            for (int x = 0; x < COLUMNAS; x++) {
                if (mapa[x][y] != 0 && mapa[x][y] != 7 && mapa[x][y] != 8) continue;
                int valor = Math.abs((x * 47 + y * 31 + x * y * 7) % 101);
                if (valor < 12) mapa[x][y] = 2;
                else if (valor > 94) mapa[x][y] = 3;
            }
        }
        // Arenas de 1200 x 950 aprox., con salida por ambos extremos.
        crearArenaJefe((int) jefeFreezer.getX(), (int) jefeFreezer.getY());
        crearArenaJefe((int) jefeCell.getX(), (int) jefeCell.getY());
        crearArenaJefe((int) jefeFinal.getX(), (int) jefeFinal.getY());

        // Garantizar que cada esfera e item tenga acceso desde el sendero central.
        for (Item esfera : esferas) {
            Rectangle r = esfera.obtenerRectangulo();
            conectarLugar((int) r.getX(), (int) r.getY(), 2);
        }
        for (Coleccionable objeto : objetos)
            conectarLugar(objeto.getX(), objeto.getY(), 2);
        conectarLugar(MUNDO_ANCHO / 2 - 30, MUNDO_ALTO - 230, 3);
        conectarLugar(BULMA_X - 20, BULMA_Y - 25, 3);
        conectarLugar(760, 230, 4); // Santuario de Shenlong
    }

    private int ejeCentral(int fila) {
        return 15 + (int) (3.0 * Math.sin(fila * 0.027)
                        + 1.5 * Math.sin(fila * 0.063));
    }

    /** Plataforma amplia de combate para esquivar proyectiles y moverse en diagonal. */
    private void crearArenaJefe(int px, int py) {
        int cy = Math.max(0, Math.min(FILAS - 1, py / TILE));
        for (int fila = Math.max(0, cy - 9); fila <= Math.min(FILAS - 1, cy + 9); fila++) {
            for (int col = 3; col <= 26; col++) {
                mapa[col][fila] = 1;
            }
        }
    }

    /** Sendero horizontal ancho que une cada tesoro con el camino central. */
    private void conectarLugar(int px, int py, int radio) {
        int col = Math.max(0, Math.min(COLUMNAS - 1, px / TILE));
        int fila = Math.max(0, Math.min(FILAS - 1, py / TILE));
        int eje = ejeCentral(fila);
        for (int y = Math.max(0, fila - 2); y <= Math.min(FILAS - 1, fila + 2); y++) {
            for (int x = Math.max(0, Math.min(col, eje) - 2);
                     x <= Math.min(COLUMNAS - 1, Math.max(col, eje) + 2); x++)
                mapa[x][y] = 1;
        }
        for (int y = Math.max(0, fila - radio); y <= Math.min(FILAS - 1, fila + radio); y++) {
            for (int x = Math.max(0, col - radio); x <= Math.min(COLUMNAS - 1, col + radio); x++)
                mapa[x][y] = 1;
        }
    }

    /** Enemigos planificados; se colocan en la casilla de camino mas cercana. */
    private void colocarEnemigosSobreCaminos() {
        for (Enemigo enemigo : enemigos) {
            int fila = Math.max(0, Math.min(FILAS - 1,
                    (int) ((enemigo.getY() + 20) / TILE)));
            int colOriginal = (int) ((enemigo.getX() + 20) / TILE);
            int mejor = -1, distancia = Integer.MAX_VALUE;
            for (int col = 0; col < COLUMNAS; col++) {
                if (mapa[col][fila] == 1 && Math.abs(col - colOriginal) < distancia) {
                    distancia = Math.abs(col - colOriginal);
                    mejor = col;
                }
            }
            if (mejor >= 0) enemigo.setPosicion(mejor * TILE + 5, fila * TILE + 5);
        }
    }


    /** Roca/arbol aleatorio cada ~300 px ascendidos, en una coleccion propia. */
    private void generarObstaculos() {
        while (siguienteFilaObstaculo > 6 &&
               jugador.getPosY() < (siguienteFilaObstaculo + 4) * TILE) {
            int fila = siguienteFilaObstaculo;
            for (int intento = 0; intento < 35; intento++) {
                int col = 2 + azar.nextInt(COLUMNAS - 4);
                int x = col * TILE;
                int y = fila * TILE;
                if (mapa[col][fila] == 1 && lejosDeEsferas(x, y) &&
                    Math.abs(col - ejeCentral(fila)) > 3 &&
                    !estaEnArenaJefe(y) &&
                    Math.abs(y - BULMA_Y) > 450 &&
                    Math.abs(y - jugador.getPosY()) > 320) {
                    obstaculos.add(new Obstaculo(x, y, azar.nextBoolean()));
                    break;
                }
            }
            siguienteFilaObstaculo -= 6;
        }
        // Limpieza requerida por el enunciado cuando salen por abajo.
        obstaculos.removeIf(o -> o.getY() > camaraY + ALTO + 70);
    }

    private boolean estaEnArenaJefe(int y) {
        return Math.abs(y - jefeFreezer.getY()) < 600 ||
               Math.abs(y - jefeCell.getY()) < 600 ||
               Math.abs(y - jefeFinal.getY()) < 600;
    }

    private boolean lejosDeEsferas(int x, int y) {
        for (Item e : esferas) {
            Rectangle r = e.obtenerRectangulo();
            if (Math.abs(x - r.getX()) < 140 && Math.abs(y - r.getY()) < 120)
                return false;
        }
        return true;
    }

    private void gestionarEventos() {
        escena.setOnKeyPressed(e -> {
            if (menuDificultad) {
                switch (e.getCode()) {
                    case UP: case W: case LEFT: case A:
                        opcionDificultad = 0;
                        break;
                    case DOWN: case S: case RIGHT: case D:
                        opcionDificultad = 1;
                        break;
                    case ENTER: case SPACE:
                        modoDificil = opcionDificultad == 1;
                        nuevaPartida();
                        menuDificultad = false;
                        break;
                    default: break;
                }
                return;
            }
            // Reinicio protegido: vuelve al selector antes de reiniciar.
            if (e.getCode() == KeyCode.R && e.isShiftDown()) {
                opcionDificultad = modoDificil ? 1 : 0;
                menuDificultad = true;
                derecha = izquierda = arriba = abajo = espacio = mouseDisparando = false;
                return;
            }
            if (escenaMajin) {
                if ((e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE)
                        && !teclaContinuar) {
                    pasoEscenaMajin++;
                    if (pasoEscenaMajin >= ESCENA_SSJ3.length) terminarEscenaMajin();
                }
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE)
                    teclaContinuar = true;
                return;
            }
            // ENTER recorre las escenas, sin dejar el juego moviendose detras.
            if (introduccion) {
                if ((e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE)
                        && !teclaContinuar) {
                    pasoIntroduccion++;
                    if (pasoIntroduccion >= INTRO_ESCENAS.length) {
                        introduccion = false;
                        aviso("Encuentra a Bulma. Habla con B para comenzar la busqueda.");
                    }
                }
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE)
                    teclaContinuar = true;
                return;
            }
            if (conversandoBulma) {
                if (e.getCode() == KeyCode.ENTER && !teclaContinuar) {
                    pasoBulma++;
                    if (pasoBulma >= DIALOGO_BULMA.length) {
                        conversandoBulma = false;
                        radarObtenido = true;
                        radarVisible = true;
                        puntosHistoria += 250;
                        mostrarCapitulo(0); // El primer capítulo empieza tras recibir la misión.
                        aviso("¡RADAR DEL DRAGON OBTENIDO! [M] para verlo.");
                    }
                }
                if (e.getCode() == KeyCode.ENTER) teclaContinuar = true;
                return;
            }
            switch (e.getCode()) {
                case RIGHT: case D: derecha = true; break;
                case LEFT: case A: izquierda = true; break;
                case UP: case W: arriba = true; break;
                case DOWN: case S: abajo = true; break;
                case SPACE: espacio = true; break;
                case E: usarSemilla(); break;
                case B: hablarConBulma(); break;
                case M:
                    if (!teclaM) {
                        radarVisible = !radarVisible;
                        if (!radarObtenido) aviso("Antes debes encontrar a Bulma.");
                    }
                    teclaM = true;
                    break;
                case T: if (!teclaT) activarSuperSaiyajin(); teclaT = true; break;
                case F2:
                    aviso("REGLA PDF: fuera del camino no se pasa; roca del camino = derrota.");
                    break;
                case Q: if (!pausado && !perdio && !victoria) golpearConBaston(); break;
                case F1: ayuda = !ayuda; pausado = ayuda; break;
                case K: if (!pausado && !perdio && !victoria) activarKamehameha(); break;
                case G: if (!pausado && !perdio && !victoria) activarGenkidama(); break;
                case P:
                    if (!teclaP && !perdio && !victoria) pausado = !pausado;
                    teclaP = true;
                    break;
                case H:
                    if (!teclaH) mostrarRecords();
                    teclaH = true;
                    break;
                case R:
                    // R sola nunca reinicia.
                    break;
                default:
                    if ("ENTER".equals(e.getCode().name()) && victoria
                            && tiempoEscenaFinal >= 2.6 && !deseoConcedido) {
                        abrirDialogoDeseo();
                    }
                    break;
            }
        });
        escena.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE)
                teclaContinuar = false;
            switch (e.getCode()) {
                case RIGHT: case D: derecha = false; break;
                case LEFT: case A: izquierda = false; break;
                case UP: case W: arriba = false; break;
                case DOWN: case S: abajo = false; break;
                case SPACE: espacio = false; break;
                case P: teclaP = false; break;
                case H: teclaH = false; break;
                case M: teclaM = false; break;
                case T: teclaT = false; break;
                default: break;
            }
        });
        escena.setOnMouseMoved(e -> actualizarMouse(e.getSceneX(), e.getSceneY()));
        escena.setOnMouseDragged(e -> actualizarMouse(e.getSceneX(), e.getSceneY()));
        escena.setOnMousePressed(e -> {
            actualizarMouse(e.getSceneX(), e.getSceneY());
            if (menuDificultad) {
                if (e.getButton() == MouseButton.PRIMARY && mouseX >= 300 && mouseX <= 700) {
                    if (mouseY >= 214 && mouseY <= 276) opcionDificultad = 0;
                    else if (mouseY >= 291 && mouseY <= 353) opcionDificultad = 1;
                    else return;
                    modoDificil = opcionDificultad == 1;
                    nuevaPartida();
                    menuDificultad = false;
                }
                return;
            }
            if (e.getButton() == MouseButton.PRIMARY) mouseDisparando = true;
            if (e.getButton() == MouseButton.SECONDARY && !pausado && !perdio && !victoria)
                activarKamehameha();
        });
        escena.setOnMouseReleased(e -> {
            if (e.getButton() == MouseButton.PRIMARY) mouseDisparando = false;
        });
    }

    private void cicloJuego() {
        AnimationTimer timer = new AnimationTimer() {
            long anterior;
            @Override
            public void handle(long ahora) {
                if (anterior == 0) anterior = ahora;
                double dt = Math.min(0.045, (ahora - anterior) / 1_000_000_000.0);
                anterior = ahora;
                actualizar(dt);
                pintar();
                procesarFinal();
            }
        };
        timer.start();
    }

    public void actualizar(double dt) {
        if (menuDificultad) return;
        // La escena de la invocacion sigue animada aunque el juego termino.
        if (victoria) {
            tiempoEscenaFinal += dt;
            return;
        }
        if (introduccion || conversandoBulma || escenaMajin || perdio || pausado) return;
        tiempoCapitulo = Math.max(0, tiempoCapitulo - dt);
        tiempoJuego += dt;
        tiempoMensaje = Math.max(0, tiempoMensaje - dt);
        tiempoDialogoBulma = Math.max(0, tiempoDialogoBulma - dt);
        recargaBaston = Math.max(0, recargaBaston - dt);
        duracionBaston = Math.max(0, duracionBaston - dt);
        recargaDisparo = Math.max(0, recargaDisparo - dt);
        recargaAtaqueJefe = Math.max(0, recargaAtaqueJefe - dt);
        recargaKame = Math.max(0, recargaKame - dt);
        recargaGenki = Math.max(0, recargaGenki - dt);
        duracionKame = Math.max(0, duracionKame - dt);
        duracionGenki = Math.max(0, duracionGenki - dt);
        invulnerable = Math.max(0, invulnerable - dt);
        // Los tres niveles cuestan 120 KI cada uno. Se recarga incluso transformado
        // para poder subir del SSJ1 al SSJ2 y luego al SSJ3 con la tecla T.
        if (transformado) {
            tiempoTransformacion -= dt;
            if (tiempoTransformacion <= 0) {
                transformado = false;
                nivelSaiyajin = 0;
                tiempoTransformacion = 0;
                jugador.setIndiceImagen("goku");
                aviso("La transformacion termino. Carga 120 KI para volver a usar T.");
            }
        }
        ki = Math.min(KI_MAX, ki + regeneracionKi * dt);

        // Movimiento sobre senderos: el cesped, el agua y el bosque NO son caminos.
        double anteriorX = jugador.getPosX();
        double anteriorY = jugador.getPosY();
        jugador.mover(dt * (1.0 + nivelSaiyajin * 0.22));
        double destinoX = limitar(jugador.getPosX(), 0, MUNDO_ANCHO - JugadorAnimado.ANCHO);
        // La camara no retrocede: regla del profesor.
        double destinoY = limitar(jugador.getPosY(), camaraY + 12,
                camaraY + ALTO - JugadorAnimado.ALTO);
        if (!radarObtenido && destinoY < BULMA_Y - 140) {
            destinoY = BULMA_Y - 140;
            if (tiempoMensaje <= 0) aviso("Goku: Antes de seguir debo hablar con Bulma. [B]");
        }
        // La barrera empieza dentro de la arena, con el jefe visible y alcanzable.
        if (enemigos.contains(jefeFreezer)) destinoY = Math.max(15925, destinoY);
        if (enemigos.contains(jefeCell)) destinoY = Math.max(9335, destinoY);
        if (enemigos.contains(jefeFinal)) destinoY = Math.max(875, destinoY);

        // Si se pisa un obstaculo ALEATORIO del sendero: GAME OVER (PDF).
        if (pisaObstaculoPeligroso(destinoX, destinoY)) {
            perdio = true;
            aviso("GAME OVER: tocaste un obstaculo del camino.");
            return;
        }
        if (esCaminoParaJugador(destinoX, destinoY)) {
            jugador.setPosX(destinoX);
            jugador.setPosY(destinoY);
        } else if (esCaminoParaJugador(destinoX, anteriorY)) {
            jugador.setPosX(destinoX);
            jugador.setPosY(anteriorY);
        } else if (esCaminoParaJugador(anteriorX, destinoY)) {
            jugador.setPosX(anteriorX);
            jugador.setPosY(destinoY);
        } else {
            jugador.setPosX(anteriorX);
            jugador.setPosY(anteriorY);
        }
        int antes = jugador.getPuntuacion();
        if (radarObtenido) {
            for (Item esfera : esferas) jugador.verificarColisiones(esfera);
            if (jugador.getPuntuacion() > antes) {
                int reunidas = jugador.getPuntuacion();
                aviso("¡Esfera " + reunidas + "/7! Sigue el radar de Bulma.");
                // Las esferas avanzan la misión; cada capítulo empieza al vencer un jefe.
            }
        } else if (tiempoMensaje <= 0) {
            for (Item esfera : esferas) {
                if (!esfera.isCapturado() && jugador.obtenerRectangulo()
                    .intersects(esfera.obtenerRectangulo().getBoundsInLocal())) {
                    aviso("¡Primero busca a Bulma para recibir el Radar del Dragon!");
                    break;
                }
            }
        }
        recogerObjetos();
        if (jugador.getPuntuacion() == 7 && !enemigos.contains(jefeFinal)
                && jugador.getPosY() < 480) {
            victoria = true;
            tiempoEscenaFinal = 0;
            aviso("¡Las siete Esferas del Dragon se han reunido!");
            return;
        }

        if (jugador.getPosY() < camaraY + 225) {
            double objetivoCamara = Math.max(0, jugador.getPosY() - 225);
            // Checkpoint: no dejar una esfera olvidada fuera de la pantalla.
            // Asi es posible completar las siete SIN retroceder la camara.
            for (Item esfera : esferas) {
                if (!esfera.isCapturado()) {
                    double ey = esfera.obtenerRectangulo().getY();
                    if (ey >= camaraY && ey <= camaraY + ALTO + 20) {
                        objetivoCamara = Math.max(objetivoCamara, ey - ALTO + 105);
                    }
                }
            }
            camaraY = Math.min(camaraY, objetivoCamara);
        }
        camaraX = limitar(jugador.getPosX() - ANCHO / 2.0,
                0, MUNDO_ANCHO - ANCHO);
        // Los capítulos se anuncian al completar cada etapa de la misión,
        // no por una posición de mapa que puede adelantarse a la historia.
        if (!escenaMajinVista && jugador.getPosY() < 1120
                && !enemigos.contains(jefeFreezer)
                && !enemigos.contains(jefeCell)) {
            iniciarEscenaMajin();
            return;
        }
        generarObstaculos();

        // El campo BFS se calcula SOLO cerca de Goku: evita congelamientos.
        actualizarDistanciasRutas(dt);
        for (Enemigo enemigo : enemigos) {
            double diferenciaY = Math.abs(enemigo.getY() - jugador.getPosY());
            boolean jefe = enemigo == jefeFreezer || enemigo == jefeCell || enemigo == jefeFinal;
            // Los jefes ven a Goku desde mas lejos. Buu espera la cinematica.
            if (diferenciaY <= (jefe ? 1150 : RADIO_ALERTA_ENEMIGOS)
                    && (enemigo != jefeFinal || escenaMajinVista)) {
                moverEnemigoPorRuta(enemigo, dt);
            }
        }

        // Los tres jefes lanzan proyectiles que Goku debe esquivar.
        generarAtaquesJefes();
        actualizarAtaquesJefes(dt);
        if (perdio) return;

        if ((mouseDisparando || espacio) && recargaDisparo <= 0 && ki >= 1) {
            dispararKi();
        }
        for (int i = disparos.size() - 1; i >= 0; i--) {
            Disparo tiro = disparos.get(i);
            tiro.mover(dt);
            boolean impacto = false;
            for (int j = enemigos.size() - 1; j >= 0; j--) {
                Enemigo enemigo = enemigos.get(j);
                if (solapan(tiro.getX(), tiro.getY(), 16, 16,
                            enemigo.getX(), enemigo.getY(), 40, 40)) {
                    danarEnemigo(j, (baston ? 2 : 1) + nivelSaiyajin * 2);
                    impacto = true;
                    break;
                }
            }
            if (impacto || tiro.getX() < -30 || tiro.getX() > MUNDO_ANCHO + 30 ||
                tiro.getY() < camaraY - 65 || tiro.getY() > camaraY + ALTO + 65)
                disparos.remove(i);
        }
        if (invulnerable <= 0) {
            for (Enemigo enemigo : enemigos) {
                if (solapan(jugador.getPosX() + 9, jugador.getPosY() + 8,
                    42, 55, enemigo.getX(), enemigo.getY(), 40, 40)) {
                    vida -= enemigo.getDanoContacto();
                    invulnerable = 1.35;
                    if (vida <= 0) { vida = 0; perdio = true; }
                    break;
                }
            }
        }
    }

    /** Cada jefe tiene un ritmo de ataque propio y dispara solo cuando aparece en la zona visible. */
    private void generarAtaquesJefes() {
        if (recargaAtaqueJefe > 0) return;
        Enemigo jefe = null;
        if (enemigos.contains(jefeFreezer)
                && Math.abs(jefeFreezer.getY() - jugador.getPosY()) < 650) jefe = jefeFreezer;
        else if (enemigos.contains(jefeCell)
                && Math.abs(jefeCell.getY() - jugador.getPosY()) < 650) jefe = jefeCell;
        else if (enemigos.contains(jefeFinal) && escenaMajinVista
                && Math.abs(jefeFinal.getY() - jugador.getPosY()) < 650) jefe = jefeFinal;
        if (jefe == null) return;

        double origenX = jefe.getX() + 20;
        double origenY = jefe.getY() + 20;
        double angulo = Math.atan2(jugador.getPosY() + 35 - origenY,
                                  jugador.getPosX() + 30 - origenX);
        if (jefe == jefeFreezer) {
            ataquesJefes.add(new AtaqueJefe(origenX, origenY,
                Math.cos(angulo), Math.sin(angulo), modoDificil ? 220 : 165, 1, 10, Color.MEDIUMPURPLE));
            recargaAtaqueJefe = modoDificil ? 2.4 : 3.6;
        } else if (jefe == jefeCell) {
            for (double giro : new double[] {-0.15, 0.15}) {
                ataquesJefes.add(new AtaqueJefe(origenX, origenY,
                    Math.cos(angulo + giro), Math.sin(angulo + giro), modoDificil ? 250 : 175, 1, 9, Color.LIMEGREEN));
            }
            recargaAtaqueJefe = modoDificil ? 2.0 : 3.5;
        } else {
            double[] angulos = modoDificil ? new double[] {-0.25, 0, 0.25}
                                             : new double[] {-0.20, 0.20};
            for (double giro : angulos) {
                ataquesJefes.add(new AtaqueJefe(origenX, origenY,
                    Math.cos(angulo + giro), Math.sin(angulo + giro),
                    modoDificil ? 270 : 190, modoDificil ? 2 : 1, 9, Color.HOTPINK));
            }
            recargaAtaqueJefe = modoDificil ? 1.8 : 3.4;
        }
    }

    /** Las bolas de energia no persiguen al jugador: se esquivan con WASD. */
    private void actualizarAtaquesJefes(double dt) {
        for (int i = ataquesJefes.size() - 1; i >= 0; i--) {
            AtaqueJefe ataque = ataquesJefes.get(i);
            ataque.mover(dt);
            if (ataque.getY() < camaraY - 80 || ataque.getY() > camaraY + ALTO + 80
                    || ataque.getX() < camaraX - 80 || ataque.getX() > camaraX + ANCHO + 80) {
                ataquesJefes.remove(i);
                continue;
            }
            double radio = ataque.getRadio();
            if (invulnerable <= 0 && solapan(
                    jugador.getPosX() + 9, jugador.getPosY() + 8, 42, 55,
                    ataque.getX() - radio, ataque.getY() - radio, radio * 2, radio * 2)) {
                vida = Math.max(0, vida - ataque.getDano());
                invulnerable = 1.35;
                ataquesJefes.remove(i);
                if (vida <= 0) { perdio = true; return; }
            }
        }
    }

    /** Recolectar semillas, baston y cristales; no alteran el conteo de las siete esferas. */
    private void recogerObjetos() {
        Rectangle cuerpo = jugador.obtenerRectangulo();
        for (Coleccionable objeto : objetos) {
            if (objeto.isRecogido() ||
                !cuerpo.intersects(objeto.obtenerRectangulo().getBoundsInLocal())) continue;
            objeto.recoger();
            switch (objeto.getTipo()) {
                case SEMILLA:
                    semillas = Math.min(9, semillas + 1);
                    semillasRecogidas++;
                    puntosObjetos += 60;
                    aviso("¡Semilla del ermitaño! Presiona E para curarte.");
                    break;
                case BASTON:
                    baston = true;
                    puntosObjetos += 500;
                    aviso("¡BASTON SAGRADO! Ki mas fuerte y golpe especial con Q.");
                    break;
                case CRISTAL_KI:
                    ki = Math.min(KI_MAX, ki + 45);
                    puntosObjetos += 80;
                    aviso("¡Ki recuperado!");
                    break;
                default: break;
            }
        }
    }

    /** Selecciona la imagen REAL de cada transformacion (no efectos de cabello falsos). */
    private String imagenSaiyajin(int nivel) {
        if (nivel >= 3) return "goku_ss3";
        if (nivel == 2) return "goku_ss2";
        if (nivel == 1) return "goku-furioso";
        return "goku";
    }

    /** T: cada 120 KI mejoran el estado hasta el nivel Super Saiyajin 3. */
    private void activarSuperSaiyajin() {
        if (introduccion || conversandoBulma || pausado || perdio || victoria) return;
        if (nivelSaiyajin >= nivelDesbloqueado) {
            if (nivelDesbloqueado == 0) aviso("Primero vence a Freezer para conseguir SSJ1.");
            else if (nivelDesbloqueado == 1) aviso("Vence a Cell para desbloquear SSJ2.");
            else if (nivelDesbloqueado == 2) aviso("SSJ3 se desbloquea frente a Majin Buu.");
            else aviso("Ya alcanzaste el SUPER SAIYAJIN 3.");
            return;
        }
        if (ki < KI_MAX - 0.001) {
            aviso("Carga 120/120 KI para " + (nivelSaiyajin == 0
                    ? "transformarte" : "subir al siguiente nivel") + ".");
            return;
        }
        ki = 0;
        nivelSaiyajin++;
        transformado = true;
        tiempoTransformacion = SEGUNDOS_SAIYAJIN;
        jugador.setIndiceImagen(imagenSaiyajin(nivelSaiyajin));
        invulnerable = Math.max(invulnerable, 0.8);
        aviso("¡SUPER SAIYAJIN " + nivelSaiyajin
                + "! 120 KI consumidos. Siguiente nivel con T al recargar.");
    }

    /** Escena dramatica antes de enfrentarse a Majin Buu. */
    private void iniciarEscenaMajin() {
        escenaMajinVista = true;
        escenaMajin = true;
        pasoEscenaMajin = 0;
        teclaContinuar = false;
        derecha = izquierda = arriba = abajo = espacio = mouseDisparando = false;
    }

    private void terminarEscenaMajin() {
        escenaMajin = false;
        nivelDesbloqueado = 3;
        transformado = true;
        nivelSaiyajin = 3;
        ki = 0;  // La primera transformacion SSJ3 tambien consume todo el KI.
        tiempoTransformacion = 45;
        invulnerable = Math.max(invulnerable, 2.0);
        jugador.setIndiceImagen(imagenSaiyajin(nivelSaiyajin));
        aviso("¡SUPER SAIYAJIN 3 DESBLOQUEADO! 45 segundos para enfrentar a Buu.");
    }

    /** Cinematica SSJ1 -> SSJ2 -> SSJ3 delante de Buu, con las imagenes del chat. */
    private void pintarEscenaMajin() {
        final int paso = Math.min(pasoEscenaMajin, ESCENA_SSJ3.length - 1);
        final int nivel = (paso == 0) ? 0 : (paso == 1 ? 1 : (paso >= 4 ? 3 : 2));
        final double reloj = System.nanoTime() / 1000000000.0;
        final double pulso = Math.sin(reloj * 9.0);

        // Fondo oscuro para dar protagonismo a las transformaciones.
        graficos.setFill(Color.rgb(4, 9, 25, 0.97));
        graficos.fillRect(0, 0, ANCHO, ALTO);
        graficos.setFill(nivel >= 3 ? Color.rgb(241, 160, 15, 0.23)
                : nivel >= 2 ? Color.rgb(95, 170, 255, 0.12)
                : Color.rgb(255, 195, 49, 0.12));
        graficos.fillOval(250 - pulso * 8, -80 - pulso * 8, 490 + pulso * 16, 485 + pulso * 16);

        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 21));
        graficos.setFill(Color.GOLD);
        graficos.fillText("¡GOKU FRENTE A MAJIN BUU!", 61, 42);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        graficos.setFill(Color.LIGHTGRAY);
        graficos.fillText("LA EVOLUCION DEL SUPER SAIYAJIN", 62, 64);

        // Buu observa la secuencia a la derecha.
        Image buu = imagenes.get("buu");
        if (buu != null && !buu.isError())
            graficos.drawImage(buu, 755, 95, 129, 181);
        graficos.setFill(Color.rgb(255, 185, 207));
        graficos.fillText("MAJIN BUU", 772, 294);

        // Destello y temblor SOLAMENTE en los pasos de mayor poder.
        graficos.save();
        if (paso >= 3) {
            double fuerza = paso == 4 ? 6.0 : 2.0;
            graficos.translate(Math.sin(reloj * 39) * fuerza, Math.cos(reloj * 32) * fuerza);
        }
        if (nivel > 0) {
            graficos.setFill(nivel >= 3 ? Color.rgb(255, 211, 42, 0.24)
                    : Color.rgb(255, 232, 100, 0.13));
            double resplandor = 12 * Math.sin(reloj * 7);
            graficos.fillOval(323 - resplandor, 40 - resplandor,
                    335 + 2 * resplandor, 250 + 2 * resplandor);
        }
        if (paso >= 3) {
            graficos.setStroke(Color.rgb(255, 251, 177));
            graficos.setLineWidth(3);
            for (int i = 0; i < 4; i++) {
                double x = 305 + i * 86 + Math.sin(reloj * 10 + i) * 9;
                graficos.strokeLine(x, 75, x - 19, 128);
                graficos.strokeLine(x - 19, 128, x + 5, 151);
            }
            graficos.setLineWidth(1);
        }

        String claveImagen = imagenSaiyajin(nivel);
        Image gokuEscena = imagenes.get(claveImagen);
        if (gokuEscena != null && !gokuEscena.isError()) {
            double ancho = nivel >= 3 ? 235 : nivel == 2 ? 200 : 164;
            double alto = nivel >= 3 ? 292 : nivel == 2 ? 255 : 218;
            graficos.drawImage(gokuEscena, 493 - ancho / 2, 292 - alto, ancho, alto);
        }
        graficos.restore();

        if (paso >= 4) {
            graficos.setFill(Color.rgb(255, 245, 163, 0.06 + 0.03 * (1 + pulso)));
            graficos.fillRect(0, 0, ANCHO, 307);
        }

        // Caja de dialogo de 3 lineas legibles; nunca se sale de la ventana.
        graficos.setFill(Color.rgb(4, 9, 24, 0.97));
        graficos.fillRoundRect(38, 306, 924, 165, 17, 17);
        graficos.setStroke(Color.GOLD);
        graficos.setLineWidth(2);
        graficos.strokeRoundRect(38, 306, 924, 165, 17, 17);
        graficos.setLineWidth(1);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 17));
        graficos.setFill(Color.GOLD);
        graficos.fillText(ESCENA_SSJ3[paso][0] + "  -  "
                + (nivel == 0 ? "ESTADO NORMAL" : "SUPER SAIYAJIN " + nivel), 65, 340);
        graficos.setFill(Color.WHITE);
        graficos.setFont(Font.font("Verdana", FontWeight.NORMAL, 14));
        for (int i = 1; i < ESCENA_SSJ3[paso].length; i++) {
            graficos.fillText(ESCENA_SSJ3[paso][i], 66, 374 + (i - 1) * 27);
        }
        graficos.setFill(Color.CYAN);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        graficos.fillText("ENTER: continuar  |  " + (paso + 1) + "/" + ESCENA_SSJ3.length,
                749, 445);
        graficos.setFont(Font.getDefault());
    }

    private void pintarBarraJefe() {
        Enemigo jefe = enemigos.contains(jefeFreezer) ? jefeFreezer
                : enemigos.contains(jefeCell) ? jefeCell
                : enemigos.contains(jefeFinal) ? jefeFinal : null;
        if (jefe == null || Math.abs(jefe.getY() - jugador.getPosY()) > 850) return;
        graficos.setFill(Color.rgb(0, 0, 0, 0.84));
        graficos.fillRoundRect(340, 152, 408, 49, 9, 9);
        graficos.setFill(Color.GOLD);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 13));
        graficos.fillText("JEFE: " + jefe.getNombre(), 355, 170);
        graficos.setFill(Color.DARKGRAY);
        graficos.fillRect(355, 177, 370, 12);
        graficos.setFill(Color.RED);
        graficos.fillRect(355, 177,
                370.0 * Math.max(0, jefe.getVida()) / jefe.getVidaMax(), 12);
        graficos.setFont(Font.getDefault());
    }

    /** Primera vez: conversacion completa con ENTER; radar solo al terminar. */
    private void hablarConBulma() {
        if (introduccion || conversandoBulma || pausado || perdio || victoria) return;
        if (distanciaABulma() > 112) {
            if (!radarObtenido) aviso("Acercate a Bulma (cabello azul, cerca del inicio).");
            return;
        }
        if (!radarObtenido) {
            conversandoBulma = true;
            pasoBulma = 0;
            derecha = izquierda = arriba = abajo = espacio = mouseDisparando = false;
        } else {
            tiempoDialogoBulma = 7.0;
        }
    }

    private void mostrarCapitulo(int numero) {
        capituloVisible = numero;
        tiempoCapitulo = 3.3; // Aviso breve, sin bloquear el juego.
    }

    private double distanciaABulma() {
        return Math.hypot(jugador.getPosX() + 30 - BULMA_X,
                jugador.getPosY() + 33 - BULMA_Y);
    }

    private Item esferaMasCercana() {
        Item mejor = null;
        double minimo = Double.POSITIVE_INFINITY;
        for (Item esfera : esferas) {
            if (esfera.isCapturado()) continue;
            Rectangle r = esfera.obtenerRectangulo();
            double d = Math.hypot(r.getX() - jugador.getPosX(),
                                  r.getY() - jugador.getPosY());
            if (d < minimo) { minimo = d; mejor = esfera; }
        }
        return mejor;
    }

    private void usarSemilla() {
        if (semillas < 1 || vida >= vidaMaxActual || perdio || victoria || pausado) return;
        semillas--;
        vida = Math.min(vidaMaxActual, vida + 3);
        invulnerable = Math.max(invulnerable, 1.0);
        aviso("¡Semilla del ermitaño! +3 VIDA");
    }

    /** El baston sagrado permite un ataque circular cercano con Q. */
    private void golpearConBaston() {
        if (!baston || recargaBaston > 0 || ki < 18) {
            if (!baston) aviso("Busca el Baston Sagrado para usar Q.");
            return;
        }
        ki -= 18;
        recargaBaston = 1.6;
        duracionBaston = 0.28;
        double x = jugador.getPosX() + 30;
        double y = jugador.getPosY() + 28;
        for (int j = enemigos.size() - 1; j >= 0; j--) {
            Enemigo e = enemigos.get(j);
            if (Math.hypot(e.getX() + 20 - x, e.getY() + 20 - y) < 115)
                danarEnemigo(j, 4 + 3 * nivelSaiyajin);
        }
    }

    private void aviso(String texto) {
        mensajeTemporal = texto;
        tiempoMensaje = 3.6;
    }

    private int zonaActual() {
        return Math.min(6, Math.max(0,
                (int)((MUNDO_ALTO - jugador.getPosY()) / (MUNDO_ALTO / 7.0))));
    }

    private static double limitar(double valor, double min, double max) {
        return Math.max(min, Math.min(max, valor));
    }

    /** Dispara al puntero si se pulsa mouse, o segun WASD/flechas cuando se usa espacio. */
    private void dispararKi() {
        double origenX = jugador.getPosX() + 30;
        double origenY = jugador.getPosY() + 22;
        double rumboX, rumboY;
        if (mouseDisparando) {
            rumboX = mouseX + camaraX - origenX;
            rumboY = mouseY + camaraY - origenY;
        } else {
            rumboX = (derecha ? 1 : 0) - (izquierda ? 1 : 0);
            rumboY = (abajo ? 1 : 0) - (arriba ? 1 : 0);
            if (rumboX == 0 && rumboY == 0) rumboY = -1;
        }
        disparos.add(new Disparo(origenX, origenY, rumboX, rumboY));
        recargaDisparo = 0.24;
        ki -= 1;
    }

    /** K / clic derecho: rayo hacia el mouse, varios enemigos en linea. */
    private void activarKamehameha() {
        if (recargaKame > 0 || ki < 35) return;
        kameX = jugador.getPosX() + 30;
        kameY = jugador.getPosY() + 25;
        double dx = mouseX + camaraX - kameX;
        double dy = mouseY + camaraY - kameY;
        double distancia = Math.hypot(dx, dy);
        if (distancia < 12) { dx = 0; dy = -1; distancia = 1; }
        kameDX = dx / distancia;
        kameDY = dy / distancia;
        ki -= 35;
        recargaKame = 2.7;
        duracionKame = 0.6;
        double finX = kameX + kameDX * 600;
        double finY = kameY + kameDY * 600;
        for (int j = enemigos.size() - 1; j >= 0; j--) {
            Enemigo e = enemigos.get(j);
            if (distanciaPuntoSegmento(e.getX() + 20, e.getY() + 20,
                       kameX, kameY, finX, finY) < 35) {
                danarEnemigo(j, 8 + 4 * nivelSaiyajin);
            }
        }
    }

    /** G: Genkidama lanzada hacia el puntero; golpe en area. */
    private void activarGenkidama() {
        if (recargaGenki > 0 || ki < 80) return;
        double origenX = jugador.getPosX() + 30;
        double origenY = jugador.getPosY() + 25;
        double destinoX = mouseX + camaraX;
        double destinoY = mouseY + camaraY;
        double dx = destinoX - origenX;
        double dy = destinoY - origenY;
        double distancia = Math.hypot(dx, dy);
        if (distancia > 610) {
            destinoX = origenX + dx / distancia * 610;
            destinoY = origenY + dy / distancia * 610;
        }
        genkiX = limitar(destinoX, 0, MUNDO_ANCHO);
        genkiY = limitar(destinoY, 0, MUNDO_ALTO);
        duracionGenki = 0.8;
        recargaGenki = 9;
        ki -= 80;
        for (int j = enemigos.size() - 1; j >= 0; j--) {
            Enemigo e = enemigos.get(j);
            if (Math.hypot(e.getX() + 20 - genkiX, e.getY() + 20 - genkiY) < 175)
                danarEnemigo(j, 17 + 6 * nivelSaiyajin);
        }
    }

    private static double distanciaPuntoSegmento(double px, double py,
                         double ax, double ay, double bx, double by) {
        double vx = bx - ax;
        double vy = by - ay;
        double t = limitar(((px - ax) * vx + (py - ay) * vy) / (vx * vx + vy * vy), 0, 1);
        return Math.hypot(px - (ax + t * vx), py - (ay + t * vy));
    }

    private void danarEnemigo(int indice, int dano) {
        Enemigo e = enemigos.get(indice);
        if (e.golpeado(dano)) {
            puntosEnemigos += e.getPuntos();
            enemigosDestruidos++;
            enemigos.remove(indice);
            if (e == jefeFreezer) {
                ataquesJefes.clear(); recargaAtaqueJefe = 0;
                nivelDesbloqueado = Math.max(nivelDesbloqueado, 1);
                mostrarCapitulo(1);
                ki = KI_MAX;
                aviso("¡FREEZER DERROTADO! SSJ1 desbloqueado. Pulsa T con 120 KI.");
            } else if (e == jefeCell) {
                ataquesJefes.clear(); recargaAtaqueJefe = 0;
                nivelDesbloqueado = Math.max(nivelDesbloqueado, 2);
                mostrarCapitulo(2);
                ki = KI_MAX;
                aviso("¡CELL DERROTADO! SSJ2 desbloqueado. Pulsa T con 120 KI.");
            } else if (e == jefeFinal) {
                ataquesJefes.clear(); recargaAtaqueJefe = 0;
                aviso("¡MAJIN BUU DERROTADO! Ve al santuario de Shenlong.");
            }
        }
    }

    private static boolean solapan(double ax, double ay, double aw, double ah,
                                   double bx, double by, double bw, double bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    private boolean esCamino(int col, int fila) {
        return col >= 0 && col < COLUMNAS && fila >= 0 && fila < FILAS
               && mapa[col][fila] == 1;
    }

    /** La caja de pies de Goku debe caer enteramente sobre el camino. */
    private boolean esCaminoParaJugador(double x, double y) {
        return rectanguloEnCamino(x + 17, y + 28, 26, 33);
    }

    private boolean rectanguloEnCamino(double x, double y, double w, double h) {
        int colA = (int) Math.floor(x / TILE);
        int colB = (int) Math.floor((x + w - 1) / TILE);
        int filA = (int) Math.floor(y / TILE);
        int filB = (int) Math.floor((y + h - 1) / TILE);
        for (int col = colA; col <= colB; col++)
            for (int fila = filA; fila <= filB; fila++)
                if (!esCamino(col, fila)) return false;
        return true;
    }

    /** No confundir salir del sendero (bloqueo) con chocar con una roca (derrota). */
    private boolean pisaObstaculoPeligroso(double x, double y) {
        for (Obstaculo obstaculo : obstaculos) {
            Rectangle r = obstaculo.obtenerRectangulo();
            if (solapan(x + 18, y + 28, 24, 31,
                    r.getX(), r.getY(), r.getWidth(), r.getHeight())) return true;
        }
        return false;
    }

    private boolean casillaBloqueadaPorRoca(int col, int fila) {
        if (!esCamino(col, fila)) return true;
        double cx = col * TILE + 25;
        double cy = fila * TILE + 25;
        for (Obstaculo o : obstaculos) {
            Rectangle r = o.obtenerRectangulo();
            if (cx >= r.getX() && cx < r.getX() + r.getWidth() &&
                cy >= r.getY() && cy < r.getY() + r.getHeight()) return true;
        }
        return false;
    }

    /**
     * Calcular un campo de rutas cerca de Goku (no en los 22,000 pixeles).
     * Marca primero las piedras y luego usa BFS: O(casillas cercanas).
     */
    private void actualizarDistanciasRutas(double dt) {
        tiempoCalculoRutas -= dt;
        if (tiempoCalculoRutas > 0) return;
        tiempoCalculoRutas = 0.23;

        for (int col = 0; col < COLUMNAS; col++) {
            Arrays.fill(distanciaCamino[col], -1);
            Arrays.fill(bloqueadoRuta[col], false);
        }

        // Cache de casillas ocupadas por obstaculos aleatorios.
        for (Obstaculo o : obstaculos) {
            Rectangle r = o.obtenerRectangulo();
            int colA = Math.max(0, (int) Math.floor(r.getX() / TILE));
            int colB = Math.min(COLUMNAS - 1,
                    (int) Math.floor((r.getX() + r.getWidth() - 1) / TILE));
            int filaA = Math.max(0, (int) Math.floor(r.getY() / TILE));
            int filaB = Math.min(FILAS - 1,
                    (int) Math.floor((r.getY() + r.getHeight() - 1) / TILE));
            for (int col = colA; col <= colB; col++)
                for (int fila = filaA; fila <= filaB; fila++)
                    bloqueadoRuta[col][fila] = true;
        }

        int jugadorCol = Math.max(0, Math.min(COLUMNAS - 1,
                (int) ((jugador.getPosX() + 30) / TILE)));
        int jugadorFila = Math.max(0, Math.min(FILAS - 1,
                (int) ((jugador.getPosY() + 45) / TILE)));
        if (!esCamino(jugadorCol, jugadorFila)) return;

        // Cubre 2,750 pixeles hacia cada lado del jugador, suficiente
        // para rutas alternativas sin recorrer las 440 filas.
        int filaMin = Math.max(0, jugadorFila - 55);
        int filaMax = Math.min(FILAS - 1, jugadorFila + 55);
        int[] cola = new int[COLUMNAS * (filaMax - filaMin + 1)];
        int inicio = 0, fin = 0;
        cola[fin++] = jugadorFila * COLUMNAS + jugadorCol;
        distanciaCamino[jugadorCol][jugadorFila] = 0;
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (inicio < fin) {
            int nodo = cola[inicio++];
            int col = nodo % COLUMNAS, fila = nodo / COLUMNAS;
            for (int k = 0; k < 4; k++) {
                int nx = col + dx[k], ny = fila + dy[k];
                if (nx < 0 || nx >= COLUMNAS || ny < filaMin || ny > filaMax)
                    continue;
                if (distanciaCamino[nx][ny] != -1 || !esCamino(nx, ny)
                        || bloqueadoRuta[nx][ny]) continue;
                distanciaCamino[nx][ny] = distanciaCamino[col][fila] + 1;
                cola[fin++] = ny * COLUMNAS + nx;
            }
        }
    }

    /**
     * Persecucion real: dentro del mismo sector los enemigos se aproximan
     * directamente si el camino es libre; en cruces siguen el BFS.
     * Los jefes guardan una pequeña distancia para pelear y disparar.
     */
    private void moverEnemigoPorRuta(Enemigo enemigo, double dt) {
        double x = enemigo.getX(), y = enemigo.getY();
        int col = (int) ((x + 20) / TILE);
        int fila = (int) ((y + 20) / TILE);
        if (!esCamino(col, fila)) return;
        int d = distanciaCamino[col][fila];
        if (d < 0) return;

        double jugadorX = jugador.getPosX() + 10;
        double jugadorY = jugador.getPosY() + 13;
        boolean jefe = enemigo == jefeFreezer || enemigo == jefeCell || enemigo == jefeFinal;
        if (jefe && Math.hypot(jugadorX - x, jugadorY - y) < 95) return;

        double objetivoX = jugadorX;
        double objetivoY = jugadorY;
        // Si estan en la misma zona abierta, un movimiento directo es natural.
        // La trayectoria solo se acepta cuando todas sus posiciones son camino.
        boolean lineaLibre = true;
        int pasos = Math.max(1, (int) (Math.hypot(jugadorX - x, jugadorY - y) / 22));
        for (int k = 1; k <= pasos; k++) {
            double t = k / (double) pasos;
            double cx = x + (jugadorX - x) * t;
            double cy = y + (jugadorY - y) * t;
            if (!rectanguloEnCamino(cx + 5, cy + 5, 30, 30)
                    || rocaEnPosicion(cx + 5, cy + 5, 30, 30)) {
                lineaLibre = false;
                break;
            }
        }
        if (!lineaLibre && d > 0) {
            int mejorCol = col, mejorFila = fila;
            int mejorDistancia = d;
            int[] dx = {1, -1, 0, 0};
            int[] dy = {0, 0, 1, -1};
            for (int k = 0; k < 4; k++) {
                int nx = col + dx[k], ny = fila + dy[k];
                if (nx >= 0 && nx < COLUMNAS && ny >= 0 && ny < FILAS
                        && distanciaCamino[nx][ny] >= 0
                        && distanciaCamino[nx][ny] < mejorDistancia) {
                    mejorDistancia = distanciaCamino[nx][ny];
                    mejorCol = nx;
                    mejorFila = ny;
                }
            }
            objetivoX = mejorCol * TILE + 5;
            objetivoY = mejorFila * TILE + 5;
        }

        double dx = objetivoX - x, dy = objetivoY - y;
        double longitud = Math.hypot(dx, dy);
        if (longitud < 0.4) return;
        double avance = Math.min(longitud, enemigo.getVelocidad() * dt);
        double mx = x + dx / longitud * avance;
        double my = y + dy / longitud * avance;
        // Intentar diagonal y luego ejes separados. Nunca atravesar el cesped.
        if (rectanguloEnCamino(mx + 5, my + 5, 30, 30)
                && !rocaEnPosicion(mx + 5, my + 5, 30, 30)) {
            enemigo.setPosicion(mx, my);
        } else if (rectanguloEnCamino(mx + 5, y + 5, 30, 30)
                && !rocaEnPosicion(mx + 5, y + 5, 30, 30)) {
            enemigo.setPosicion(mx, y);
        } else if (rectanguloEnCamino(x + 5, my + 5, 30, 30)
                && !rocaEnPosicion(x + 5, my + 5, 30, 30)) {
            enemigo.setPosicion(x, my);
        }
    }

    private boolean rocaEnPosicion(double x, double y, double w, double h) {
        for (Obstaculo o : obstaculos) {
            Rectangle r = o.obtenerRectangulo();
            if (solapan(x, y, w, h, r.getX(), r.getY(), r.getWidth(), r.getHeight()))
                return true;
        }
        return false;
    }

    /** Seleccion de dificultad antes de empezar la historia. */
    private void pintarMenuDificultad() {
        graficos.setFill(Color.rgb(9, 19, 33));
        graficos.fillRect(0, 0, ANCHO, ALTO);
        graficos.setFill(Color.rgb(24, 49, 63));
        graficos.fillRoundRect(190, 55, 620, 405, 22, 22);
        graficos.setFill(Color.GOLD);
        graficos.setFont(Font.font("Arial", FontWeight.BOLD, 29));
        graficos.fillText("DRAGON BALL: EL ULTIMO DESEO", 249, 113);
        graficos.setFont(Font.font("Arial", FontWeight.NORMAL, 17));
        graficos.setFill(Color.WHITE);
        graficos.fillText("Elegi la dificultad para tu aventura", 347, 158);

        for (int i = 0; i < 2; i++) {
            double y = i == 0 ? 214 : 291;
            boolean activo = opcionDificultad == i;
            graficos.setFill(activo ? Color.rgb(244, 177, 63) : Color.rgb(45, 64, 85));
            graficos.fillRoundRect(300, y, 400, 62, 14, 14);
            graficos.setFill(activo ? Color.BLACK : Color.WHITE);
            graficos.setFont(Font.font("Arial", FontWeight.BOLD, 20));
            graficos.fillText(i == 0 ? "NORMAL" : "HARD", 322, y + 27);
            graficos.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
            graficos.fillText(i == 0 ? "Jefes: 85 / 145 / 220 PV"
                                     : "Jefes: 160 / 350 / 950 PV", 322, y + 46);
            if (activo) {
                graficos.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                graficos.fillText("<", 663, y + 35);
            }
        }
        graficos.setFill(Color.rgb(222, 234, 235));
        graficos.setFont(Font.font("Arial", FontWeight.NORMAL, 15));
        graficos.fillText("W/S o flechas: elegir  |  ENTER: jugar  |  CLIC: seleccionar", 274, 395);
        graficos.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        graficos.fillText("SHIFT + R durante la partida: volver a esta pantalla", 344, 424);
    }

    public void pintar() {
        if (menuDificultad) {
            pintarMenuDificultad();
            return;
        }
        if (introduccion) {
            pintarIntroduccion();
            return;
        }
        graficos.setFill(Color.rgb(49, 125, 58));
        graficos.fillRect(0, 0, ANCHO, ALTO);
        graficos.save();
        graficos.translate(-camaraX, -camaraY);

        int desdeY = Math.max(0, (int) camaraY / TILE);
        int hastaY = Math.min(FILAS, (int) (camaraY + ALTO) / TILE + 2);
        int desdeX = Math.max(0, (int) camaraX / TILE);
        int hastaX = Math.min(COLUMNAS, (int) (camaraX + ANCHO) / TILE + 2);
        for (int y = desdeY; y < hastaY; y++) {
            for (int x = desdeX; x < hastaX; x++) pintarTile(x, y);
        }

        for (Obstaculo o : obstaculos) {
            if (o.getY() >= camaraY - 55 && o.getY() <= camaraY + ALTO + 55)
                o.pintar(graficos);
        }
        for (Item esfera : esferas) {
            if (!esfera.isCapturado() &&
                Math.abs(esfera.obtenerRectangulo().getY() - camaraY) < ALTO + 70)
                esfera.pintar(graficos);
        }
        for (Coleccionable objeto : objetos) {
            if (!objeto.isRecogido() && Math.abs(objeto.getY() - camaraY) < ALTO + 90)
                objeto.pintar(graficos, tiempoJuego);
        }
        // Carteles de las tres arenas (unicamente si estan cerca de la camara).
        pintarCartelArena("FREEZER", jefeFreezer, Color.MEDIUMPURPLE);
        pintarCartelArena("CELL", jefeCell, Color.LIMEGREEN);
        pintarCartelArena("MAJIN BUU", jefeFinal, Color.HOTPINK);
        // Santuario de Shenlong en el extremo norte del mundo.
        graficos.setFill(Color.rgb(236, 202, 112, 0.35));
        graficos.fillOval(625, 115, 270, 175);
        graficos.setStroke(Color.GOLD);
        graficos.setLineWidth(6);
        graficos.strokeOval(652, 143, 215, 110);
        graficos.setLineWidth(1);
        graficos.setFill(Color.WHITE);
        graficos.fillText("SANTUARIO DE SHENLONG", 673, 138);
        if (enemigos.contains(jefeFinal)) {
            graficos.setFill(Color.rgb(255, 40, 100, 0.28));
            graficos.fillRect(0, 790, MUNDO_ANCHO, 13);
        }
        // NPC de la mision inicial: Bulma, con su radar.
        if (BULMA_Y >= camaraY - 90 && BULMA_Y <= camaraY + ALTO + 90) {
            Image bulma = imagenes.get("bulma");
            if (bulma != null && !bulma.isError())
                graficos.drawImage(bulma, BULMA_X - 33, BULMA_Y - 48, 66, 88);
            graficos.setFill(Color.rgb(0, 0, 0, 0.83));
            graficos.fillRoundRect(BULMA_X - 59, BULMA_Y - 70, 119, 23, 7, 7);
            graficos.setFill(Color.WHITE);
            graficos.fillText(radarObtenido ? "BULMA [B]" : "BULMA: HABLA [B]",
                    BULMA_X - 51, BULMA_Y - 54);
        }
        for (Enemigo enemigo : enemigos) {
            if (enemigo.getY() >= camaraY - 65 && enemigo.getY() <= camaraY + ALTO + 65)
                enemigo.pintar(graficos);
        }
        for (AtaqueJefe ataque : ataquesJefes) ataque.pintar(graficos);
        for (Disparo disparo : disparos) disparo.pintar(graficos);

        // SSJ1 conserva aura del juego. SSJ2 y SSJ3 traen aura REAL en el PNG.
        if (transformado && nivelSaiyajin == 1) {
            double x = jugador.getPosX(), y = jugador.getPosY();
            double aura = 4 + Math.sin(tiempoJuego * 15) * 4;
            graficos.setStroke(Color.GOLD);
            graficos.setLineWidth(4);
            graficos.strokeOval(x - 12 - aura, y - 6 - aura,
                    83 + 2 * aura, 88 + 2 * aura);
            graficos.setLineWidth(1);
        }
        if (invulnerable <= 0 || ((int)(invulnerable * 10) % 2 == 0)) jugador.pintar(graficos);

        if (duracionKame > 0) {
            graficos.setStroke(Color.rgb(0, 180, 255, 0.45));
            graficos.setLineWidth(46);
            graficos.strokeLine(kameX, kameY, kameX + kameDX * 600, kameY + kameDY * 600);
            graficos.setStroke(Color.CYAN);
            graficos.setLineWidth(25);
            graficos.strokeLine(kameX, kameY, kameX + kameDX * 600, kameY + kameDY * 600);
            graficos.setStroke(Color.WHITE);
            graficos.setLineWidth(8);
            graficos.strokeLine(kameX, kameY, kameX + kameDX * 600, kameY + kameDY * 600);
            graficos.setLineWidth(1);
        }
        if (duracionBaston > 0) {
            graficos.setStroke(Color.rgb(255, 201, 69, 0.75));
            graficos.setLineWidth(12);
            graficos.strokeOval(jugador.getPosX() - 75, jugador.getPosY() - 80, 205, 205);
            graficos.setLineWidth(1);
        }
        if (duracionGenki > 0) {
            graficos.setFill(Color.rgb(0, 135, 255, 0.38));
            graficos.fillOval(genkiX - 175, genkiY - 175, 350, 350);
            graficos.setFill(Color.rgb(90, 220, 255, 0.55));
            graficos.fillOval(genkiX - 110, genkiY - 110, 220, 220);
            graficos.setFill(Color.rgb(235, 250, 255, 0.60));
            graficos.fillOval(genkiX - 60, genkiY - 60, 120, 120);
        }
        graficos.restore();

        pintarMarcadores();
        if (radarObtenido && radarVisible) pintarRadar();
        if (tiempoCapitulo > 0 && !conversandoBulma) pintarCapitulo();
        if (tiempoDialogoBulma > 0) pintarDialogoBulma();
        if (tiempoMensaje > 0 && tiempoDialogoBulma <= 0) {
            graficos.setFill(Color.rgb(0, 0, 0, 0.67));
            graficos.fillRoundRect(ANCHO / 2.0 - 285, ALTO - 99, 570, 38, 13, 13);
            graficos.setFill(Color.GOLD);
            graficos.fillText(mensajeTemporal, ANCHO / 2.0 - 265, ALTO - 75);
        }
        if (ayuda) pintarMensaje("AYUDA / MISION", "7 esferas + Majin Buu final + santuario | F1 para volver");
        else if (pausado) pintarMensaje("PAUSA", "P: continuar | H: top 10");
        if (perdio) pintarMensaje("GAME OVER", "SHIFT + R: reiniciar | H: puntuaciones");
        if (victoria) pintarFinalShenlong();
        if (conversandoBulma) pintarConversacionBulma();
        if (!escenaMajin) pintarBarraJefe();
        if (escenaMajin) pintarEscenaMajin();
    }

    private void pintarCartelArena(String nombre, Enemigo jefe, Color color) {
        if (jefe == null || !enemigos.contains(jefe)) return;
        if (Math.abs(jefe.getY() - (camaraY + ALTO / 2.0)) > 850) return;
        double y = jefe.getY();
        graficos.setStroke(color);
        graficos.setLineWidth(5);
        graficos.strokeRoundRect(155, y - 470, 1160, 900, 32, 32);
        graficos.setLineWidth(1);
        graficos.setFill(Color.rgb(10, 12, 24, 0.86));
        graficos.fillRoundRect(585, y + 365, 320, 42, 12, 12);
        graficos.setFill(Color.WHITE);
        graficos.fillText("ARENA DEL JEFE: " + nombre, 608, y + 391);
    }

    /** Introduccion dramatica antes de habilitar los controles. */
    private void pintarIntroduccion() {
        graficos.setFill(Color.rgb(7, 15, 32));
        graficos.fillRect(0, 0, ANCHO, ALTO);
        graficos.setFill(Color.rgb(22, 42, 68));
        graficos.fillRoundRect(35, 35, 930, 430, 24, 24);
        graficos.setStroke(Color.GOLD);
        graficos.setLineWidth(3);
        graficos.strokeRoundRect(35, 35, 930, 430, 24, 24);
        graficos.setLineWidth(1);

        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 27));
        graficos.setFill(Color.ORANGE);
        graficos.fillText("DRAGON BALL: EL ULTIMO DESEO", 157, 88);
        graficos.setFont(Font.font("Verdana", FontWeight.NORMAL, 14));
        graficos.setFill(Color.LIGHTGRAY);
        graficos.fillText("Una aventura de siete capitulos", 365, 115);

        Image goku = imagenes.get("goku");
        if (goku != null && !goku.isError())
            graficos.drawImage(goku, 80, 153, 150, 172);
        Image bulma = imagenes.get("bulma");
        if (bulma != null && !bulma.isError())
            graficos.drawImage(bulma, 798, 151, 103, 167);

        graficos.setFill(Color.rgb(0, 0, 0, 0.66));
        graficos.fillRoundRect(242, 159, 535, 207, 14, 14);
        graficos.setFill(Color.GOLD);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 18));
        graficos.fillText(INTRO_ESCENAS[pasoIntroduccion][0], 270, 202);
        graficos.setFont(Font.font("Verdana", 14));
        graficos.setFill(Color.WHITE);
        for (int i = 1; i < INTRO_ESCENAS[pasoIntroduccion].length; i++) {
            graficos.fillText(INTRO_ESCENAS[pasoIntroduccion][i],
                    270, 240 + (i - 1) * 35);
        }
        graficos.setFill(Color.rgb(244, 183, 60));
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        graficos.fillText("ENTER para continuar   |   Escena " + (pasoIntroduccion + 1)
                + "/" + INTRO_ESCENAS.length, 335, 414);
        graficos.setFont(Font.getDefault());
    }

    /** Recuadro pequeño entre el HUD izquierdo y el radar. No tapa el escenario. */
    private void pintarCapitulo() {
        if (capituloVisible < 0 || capituloVisible >= CAPITULOS.length) return;
        final double x = 441, y = 67, w = 371, h = 78;
        graficos.setFill(Color.rgb(3, 16, 32, 0.80));
        graficos.fillRoundRect(x, y, w, h, 10, 10);
        graficos.setStroke(Color.GOLD);
        graficos.setLineWidth(1.3);
        graficos.strokeRoundRect(x, y, w, h, 10, 10);
        graficos.setLineWidth(1);
        graficos.setFill(Color.GOLD);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        graficos.fillText(acortarTexto("CAP. " + (capituloVisible + 1) + ": "
                + CAPITULOS[capituloVisible], 49), x + 12, y + 21);
        graficos.setFont(Font.font("Verdana", 10));
        graficos.setFill(Color.WHITE);
        graficos.fillText(acortarTexto(FRASES_CAPITULO[capituloVisible][0], 56), x + 12, y + 44);
        graficos.fillText(acortarTexto(FRASES_CAPITULO[capituloVisible][1], 56), x + 12, y + 63);
        graficos.setFont(Font.getDefault());
    }

    /** Dialogo interactivo de Bulma: B para hablar y ENTER para avanzar. */
    private void pintarConversacionBulma() {
        graficos.setFill(Color.rgb(1, 8, 18, 0.78));
        graficos.fillRect(0, 0, ANCHO, ALTO);
        graficos.setFill(Color.rgb(7, 28, 49));
        graficos.fillRoundRect(118, 243, 770, 206, 18, 18);
        graficos.setStroke(Color.CYAN);
        graficos.setLineWidth(3);
        graficos.strokeRoundRect(118, 243, 770, 206, 18, 18);
        graficos.setLineWidth(1);
        Image retrato = imagenes.get("BULMA".equals(DIALOGO_BULMA[pasoBulma][0])
                ? "bulma" : "goku");
        if (retrato != null && !retrato.isError())
            graficos.drawImage(retrato, 144, 270, 110, 132);
        graficos.setFill(Color.GOLD);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 19));
        graficos.fillText(DIALOGO_BULMA[pasoBulma][0] + ":", 278, 291);
        graficos.setFill(Color.WHITE);
        graficos.setFont(Font.font("Verdana", 14));
        for (int i = 1; i < DIALOGO_BULMA[pasoBulma].length; i++)
            graficos.fillText(DIALOGO_BULMA[pasoBulma][i], 278, 329 + 27 * (i - 1));
        graficos.setFill(Color.CYAN);
        graficos.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        graficos.fillText("ENTER para continuar (" + (pasoBulma + 1) + "/"
                + DIALOGO_BULMA.length + ")", 615, 425);
        graficos.setFont(Font.getDefault());
    }

    private void pintarTile(int x, int y) {
        int tipo = mapa[x][y];
        int px = x * TILE;
        int py = y * TILE;
        String textura = tipo == 1 ? "camino" : tipo == 4 ? "agua"
            : tipo == 5 ? "arena" : tipo == 6 ? "piedra_suelo"
            : tipo == 7 ? "flores" : tipo == 8 ? "oscuro" : "cesped";
        Image suelo = imagenes.get(textura);
        if (suelo != null && !suelo.isError()) graficos.drawImage(suelo, px, py, TILE, TILE);
        else { graficos.setFill(Color.FORESTGREEN); graficos.fillRect(px, py, TILE, TILE); }
        if (tipo == 1) {
            // Bordes dorados para indicar por donde se puede caminar.
            graficos.setStroke(Color.rgb(255, 235, 160, 0.80));
            graficos.setLineWidth(2);
            if (!esCamino(x - 1, y)) graficos.strokeLine(px + 2, py, px + 2, py + TILE);
            if (!esCamino(x + 1, y)) graficos.strokeLine(px + TILE - 2, py, px + TILE - 2, py + TILE);
            if (!esCamino(x, y - 1)) graficos.strokeLine(px, py + 2, px + TILE, py + 2);
            if (!esCamino(x, y + 1)) graficos.strokeLine(px, py + TILE - 2, px + TILE, py + TILE - 2);
            graficos.setLineWidth(1);
            // Flechas norte cada cierto tramo: orientan al jugador hacia el santuario.
            if (y % 24 == 8 && x == ejeCentral(y)) {
                graficos.setStroke(Color.GOLD);
                graficos.setLineWidth(3);
                graficos.strokeLine(px + 25, py + 43, px + 25, py + 12);
                graficos.strokeLine(px + 25, py + 12, px + 14, py + 27);
                graficos.strokeLine(px + 25, py + 12, px + 36, py + 27);
                graficos.setLineWidth(1);
            }
        }
        if (tipo == 2 || tipo == 3) {
            Image img = imagenes.get(tipo == 2 ? "arbol" : "roca");
            if (img != null && !img.isError())
                graficos.drawImage(img, px - 4, py - 7, TILE + 8, TILE + 8);
        }
    }


    /** Radar del dragon: puntos cercanos y flecha hacia la esfera mas proxima. */
    private void pintarRadar() {
        final double cx = ANCHO - 101;
        final double cy = 153;
        final double radio = 53;
        graficos.setFill(Color.rgb(4, 27, 21, 0.91));
        graficos.fillRoundRect(ANCHO - 185, 65, 173, 174, 12, 12);
        graficos.setFill(Color.rgb(166, 255, 179));
        graficos.fillText("RADAR DEL DRAGON [M]", ANCHO - 176, 83);
        graficos.setStroke(Color.rgb(51, 193, 110, 0.75));
        graficos.setLineWidth(1.5);
        graficos.strokeOval(cx - radio, cy - radio, radio * 2, radio * 2);
        graficos.strokeOval(cx - radio / 2, cy - radio / 2, radio, radio);
        graficos.strokeLine(cx - radio, cy, cx + radio, cy);
        graficos.strokeLine(cx, cy - radio, cx, cy + radio);
        graficos.setFill(Color.CYAN);
        graficos.fillOval(cx - 4, cy - 4, 8, 8);
        Item proxima = esferaMasCercana();
        if (proxima != null) {
            double masCerca = Double.POSITIVE_INFINITY;
            for (Item esfera : esferas) {
                if (esfera.isCapturado()) continue;
                Rectangle r = esfera.obtenerRectangulo();
                double dx = r.getX() - jugador.getPosX();
                double dy = r.getY() - jugador.getPosY();
                double d = Math.hypot(dx, dy);
                if (d <= 1300) {
                    graficos.setFill(Color.ORANGE);
                    graficos.fillOval(cx + dx / 1300 * (radio - 7) - 3,
                        cy + dy / 1300 * (radio - 7) - 3, 6, 6);
                }
                masCerca = Math.min(masCerca, d);
            }
            Rectangle destino = proxima.obtenerRectangulo();
            double vx = destino.getX() - jugador.getPosX();
            double vy = destino.getY() - jugador.getPosY();
            double longitud = Math.max(1, Math.hypot(vx, vy));
            double px = cx + vx / longitud * (radio - 7);
            double py = cy + vy / longitud * (radio - 7);
            graficos.setStroke(Color.GOLD);
            graficos.setLineWidth(3);
            graficos.strokeLine(cx, cy, px, py);
            graficos.setFill(Color.GOLD);
            graficos.fillOval(px - 5, py - 5, 10, 10);
            graficos.setLineWidth(1);
            graficos.setFill(Color.WHITE);
            graficos.fillText("Esfera: " + (int)masCerca + " px", ANCHO - 174, 224);
        } else {
            graficos.setFill(Color.GOLD);
            graficos.fillText("¡7/7! Ve al santuario", ANCHO - 174, 224);
        }
    }

    private void pintarDialogoBulma() {
        graficos.setFill(Color.rgb(5, 20, 39, 0.94));
        graficos.fillRoundRect(155, ALTO - 179, 690, 130, 16, 16);
        graficos.setStroke(Color.CYAN);
        graficos.setLineWidth(2);
        graficos.strokeLine(180, ALTO - 148, 818, ALTO - 148);
        graficos.setLineWidth(1);
        graficos.setFill(Color.GOLD);
        graficos.fillText("BULMA - MISION: REUNIR LAS 7 ESFERAS DEL DRAGON", 180, ALTO - 155);
        graficos.setFill(Color.WHITE);
        graficos.fillText("¡Goku! Freezer y Majin Buu dispersaron las siete esferas.", 180, ALTO - 124);
        graficos.fillText("Construí este RADAR: seguí las señales naranjas para encontrarlas.", 180, ALTO - 98);
        graficos.fillText("Derrota al Buu final y ven al santuario para invocar a Shenlong.", 180, ALTO - 72);
    }

    /** Escena 1: las 7 esferas se reunen. Escena 2: aparece Shenlong y se pide el deseo. */
    private void pintarFinalShenlong() {
        // Una transicion de 2.6 segundos para mostrar primero las esferas.
        if (tiempoEscenaFinal < 2.6) {
            graficos.setFill(Color.rgb(5, 13, 37));
            graficos.fillRect(0, 0, ANCHO, ALTO);
            graficos.setFill(Color.GOLD);
            graficos.fillText("¡LAS SIETE ESFERAS DEL DRAGON ESTAN REUNIDAS!", 328, 73);
            double pulso = 8 * Math.sin(tiempoEscenaFinal * 10);
            int[] xs = {360, 455, 550, 645, 407, 502, 597};
            int[] ys = {232, 232, 232, 232, 320, 320, 320};
            for (int i = 0; i < 7; i++) {
                double x = xs[i], y = ys[i];
                graficos.setFill(Color.rgb(255, 180, 0, 0.16));
                graficos.fillOval(x - 22 - pulso / 2, y - 22 - pulso / 2,
                        84 + pulso, 84 + pulso);
                graficos.setFill(Color.ORANGE);
                graficos.fillOval(x, y, 44, 44);
                graficos.setFill(Color.rgb(255, 229, 110));
                graficos.fillOval(x + 7, y + 5, 18, 10);
                graficos.setFill(Color.RED);
                // Cada esfera tiene entre una y siete estrellas.
                for (int estrella = 0; estrella <= i; estrella++) {
                    double angulo = estrella * Math.PI * 2 / (i + 1);
                    graficos.fillOval(x + 20 + 9 * Math.cos(angulo),
                                     y + 20 + 9 * Math.sin(angulo), 5, 5);
                }
            }
            graficos.setFill(Color.WHITE);
            graficos.fillText("¡El cielo se oscurece... Shenlong esta despertando!", 347, 425);
            return;
        }

        // Arte del final creado para la aventura, con las 7 esferas y Shenlong.
        Image finalArte = imagenes.get("final_shenlong");
        if (finalArte != null && !finalArte.isError()) {
            graficos.drawImage(finalArte, 0, 0, ANCHO, ALTO);
        } else {
            graficos.setFill(Color.rgb(6, 18, 14));
            graficos.fillRect(0, 0, ANCHO, ALTO);
            Image dragon = imagenes.get("shenlong");
            if (dragon != null) graficos.drawImage(dragon, 390, 26, 220, 320);
        }
        // Panel dinamico: el deseo escrito por el jugador aparece en el juego.
        graficos.setFill(Color.rgb(2, 5, 22, 0.94));
        graficos.fillRoundRect(88, 375, 824, 116, 18, 18);
        graficos.setStroke(Color.GOLD);
        graficos.setLineWidth(2);
        graficos.strokeLine(88, 375, 912, 375);
        graficos.strokeLine(912, 375, 912, 491);
        graficos.strokeLine(912, 491, 88, 491);
        graficos.strokeLine(88, 491, 88, 375);
        graficos.setLineWidth(1);
        graficos.setFill(Color.GOLD);
        if (!deseoConcedido) {
            graficos.fillText("SHENLONG: ¡Has reunido las siete esferas!", 112, 400);
            graficos.setFill(Color.WHITE);
            graficos.fillText("¿Cual es tu deseo, Goku?", 112, 423);
            graficos.setFill(Color.CYAN);
            graficos.fillText("PULSA ENTER PARA ESCRIBIR TU DESEO", 112, 450);
            graficos.setFill(Color.rgb(200, 205, 214));
            graficos.fillText("Ejemplos: mas vidas, poder saiyajin o riquezas.", 112, 475);
        } else {
            graficos.fillText("DESEO: " + acortarTexto(deseoUsuario, 87), 112, 399);
            graficos.setFill(Color.WHITE);
            graficos.fillText("SHENLONG: " + acortarTexto(respuestaDeseo, 86), 112, 422);
            graficos.setFill(Color.CYAN);
            graficos.fillText("SHIFT+R: NUEVA AVENTURA  |  H: TOP 10", 112, 454);
            graficos.setFill(Color.rgb(200, 205, 214));
            graficos.fillText("PUNTOS: " + getPuntuacionTotal(), 112, 475);
        }
    }

    private static String acortarTexto(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 3) + "...";
    }

    /** El usuario puede escribir un deseo libremente, no solo elegir un numero. */
    private void abrirDialogoDeseo() {
        if (abriendoDeseo || deseoConcedido) return;
        abriendoDeseo = true;
        // Nunca abrir showAndWait dentro de AnimationTimer: usar runLater.
        Platform.runLater(() -> {
            try {
                TextInputDialog dialogo = new TextInputDialog("Quiero mas poder");
                dialogo.setTitle("Shenlong - Pide tu deseo");
                dialogo.setHeaderText("SHENLONG: Las 7 esferas estan reunidas. ¡Pide tu deseo!");
                dialogo.setContentText("Escribi tu deseo (vida / poder / riquezas / libre):");
                java.util.Optional<String> respuesta = dialogo.showAndWait();
                if (respuesta.isPresent() && !respuesta.get().trim().isEmpty()) {
                    concederDeseo(respuesta.get().trim());
                }
            } finally {
                abriendoDeseo = false;
            }
        });
    }

    /** Tres deseos tienen premio jugable; un deseo libre tambien se acepta. */
    private void concederDeseo(String texto) {
        deseoUsuario = texto.replace('\n', ' ').replace('\r', ' ').trim();
        String clave = java.text.Normalizer.normalize(
                deseoUsuario.toLowerCase(java.util.Locale.ROOT),
                java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        if (clave.contains("vida") || clave.contains("salud") ||
            clave.contains("reviv") || clave.contains("curar")) {
            bendicionVidaSiguiente = true;
            respuestaDeseo = "¡Concedido! Comenzaras tu siguiente aventura con 12 vidas.";
        } else if (clave.contains("ki") || clave.contains("poder") ||
                   clave.contains("saiyajin") || clave.contains("fuerza")) {
            bendicionKiSiguiente = true;
            respuestaDeseo = "¡Concedido! Tu KI se regenerara el doble de rapido.";
        } else if (clave.contains("riquez") || clave.contains("punto") ||
                   clave.contains("oro") || clave.contains("dinero") ||
                   clave.contains("fortuna")) {
            puntosDeseo += 3000;
            respuestaDeseo = "¡Concedido! +3000 puntos para tu record.";
        } else {
            // Todo deseo libre es aceptado como parte de la narracion.
            puntosDeseo += 1000;
            respuestaDeseo = "¡Deseo escuchado! +1000 puntos para tu aventura.";
        }
        deseoConcedido = true;
    }

    private void pintarMarcadores() {
        graficos.setFill(Color.rgb(0, 0, 0, 0.79));
        graficos.fillRoundRect(12, 10, 418, 125, 12, 12);
        graficos.setFill(Color.GOLD);
        graficos.fillText("DRAGON BALL: LAS 7 ESFERAS  " + jugador.getPuntuacion() + "/7", 24, 30);
        graficos.setFill(Color.WHITE);
        String mision = !radarObtenido ? "MISION: HABLAR CON BULMA [B]"
            : enemigos.contains(jefeFreezer) ? "SAGA 1: FUERZAS GINYU + FREEZER"
            : enemigos.contains(jefeCell) ? "SAGA 2: CELL JR. + CELL"
            : enemigos.contains(jefeFinal) ? "SAGA 3: DABURA + BUU"
            : "MISION: 7 ESFERAS + SANTUARIO";
        graficos.fillText(mision, 24, 47);
        // El HUD indica siempre la dificultad elegida.
        graficos.setFill(modoDificil ? Color.ORANGERED : Color.LIGHTGREEN);
        graficos.fillText(modoDificil ? "MODO HARD" : "MODO NORMAL", 325, 30);
        graficos.setFill(Color.WHITE);
        graficos.fillText("ZONA " + (zonaActual() + 1) + "/7: " + ZONAS[zonaActual()] +
                "   |   PUNTOS " + getPuntuacionTotal(), 24, 64);
        graficos.setFill(Color.rgb(72, 62, 62));
        graficos.fillRoundRect(23, 75, 180, 13, 5, 5);
        graficos.setFill(Color.rgb(231, 76, 87));
        graficos.fillRoundRect(23, 75, 180.0 * vida / vidaMaxActual, 13, 5, 5);
        graficos.setFill(Color.WHITE);
        graficos.fillText("VIDA " + vida + "/" + vidaMaxActual, 214, 86);
        graficos.setFill(Color.rgb(52, 73, 82));
        graficos.fillRoundRect(23, 96, 180, 12, 5, 5);
        graficos.setFill(Color.CYAN);
        graficos.fillRoundRect(23, 96, 180 * ki / KI_MAX, 12, 5, 5);
        graficos.setFill(Color.WHITE);
        graficos.fillText("KI " + (int)ki + "/120", 214, 107);
        if (transformado) {
            graficos.setFill(Color.GOLD);
            graficos.fillText("SSJ " + nivelSaiyajin + " - " + (int)Math.ceil(tiempoTransformacion) + "s", 295, 107);
        } else if (ki >= KI_MAX - 0.001) {
            graficos.setFill(Color.GOLD);
            graficos.fillText("T: SSJ " + nivelDesbloqueado + " DESBLOQUEADO", 275, 107);
        }
        graficos.setFill(Color.rgb(233, 240, 191));
        graficos.fillText("SEMILLAS: " + semillas + " [E]   BASTON: " + (baston ? "SI [Q]" : "NO")
                + "    CAMINOS: obligatorios", 24, 123);

        // Miniprogreso de la campana completa: 22 000 px.
        graficos.setFill(Color.rgb(0, 0, 0, 0.76));
        graficos.fillRoundRect(ANCHO - 180, 11, 166, 48, 8, 8);
        graficos.setFill(Color.WHITE);
        graficos.fillText("VIAJE: " + (int)(100 * (MUNDO_ALTO - jugador.getPosY()) / MUNDO_ALTO) + "%", ANCHO - 170, 29);
        graficos.setFill(Color.DARKGRAY);
        graficos.fillRect(ANCHO - 170, 37, 145, 9);
        graficos.setFill(Color.ORANGE);
        graficos.fillRect(ANCHO - 170, 37, 145 * limitar((MUNDO_ALTO - jugador.getPosY()) / MUNDO_ALTO, 0, 1), 9);

        graficos.setFill(Color.rgb(0, 0, 0, 0.78));
        graficos.fillRoundRect(8, ALTO - 32, ANCHO - 16, 25, 8, 8);
        graficos.setFill(Color.WHITE);
        graficos.fillText("WASD/FLECHAS mover | CLIC: KI | T: SSJ desbloqueado (120 KI) | K: KAME | G: GENKI | B: BULMA | M: RADAR | E: SEMILLA | P: PAUSA", 16, ALTO - 15);
    }


    private void pintarMensaje(String titulo, String subtitulo) {
        graficos.setFill(Color.rgb(0, 0, 0, 0.73));
        graficos.fillRect(0, 0, ANCHO, ALTO);
        graficos.setFill(Color.GOLD);
        graficos.fillText(titulo, ANCHO / 2.0 - titulo.length() * 4, 211);
        graficos.setFill(Color.WHITE);
        graficos.fillText(subtitulo, ANCHO / 2.0 - subtitulo.length() * 3, 248);
        graficos.fillText("PUNTUACION: " + getPuntuacionTotal(), ANCHO / 2.0 - 60, 275);
    }

    private int getPuntuacionTotal() {
        return jugador.getPuntuacion() * 250 + puntosEnemigos + puntosObjetos
                + puntosHistoria + (victoria ? 1500 : 0) + puntosDeseo;
    }

    private void mostrarRecords() {
        boolean pausaAnterior = pausado;
        pausado = true;
        // Un dialogo modal no debe abrirse directamente dentro de un pulso de animacion.
        Platform.runLater(() -> {
            try {
                List<RegistroPuntuaciones.Record> lista = records.leer();
                StringBuilder texto = new StringBuilder();
                if (lista.isEmpty()) texto.append("Sin puntuaciones guardadas todavia.");
                for (int i = 0; i < lista.size(); i++) {
                    RegistroPuntuaciones.Record r = lista.get(i);
                    texto.append(i + 1).append(". ").append(r.nombre)
                        .append(" - ").append(r.puntos).append(" puntos\n");
                }
                Alert dialogo = new Alert(Alert.AlertType.INFORMATION);
                dialogo.setTitle("Dragon Ball - Top 10");
                dialogo.setHeaderText("Mejores puntuaciones");
                dialogo.setContentText(texto.toString());
                dialogo.showAndWait();
            } catch (IOException ex) {
                mostrarError("No se pudo leer puntuaciones.txt: " + ex.getMessage());
            } finally {
                pausado = pausaAnterior;
            }
        });
    }

    private void procesarFinal() {
        if (menuDificultad) return;
        // Guardar el record DESPUES de que Shenlong conceda el deseo,
        // para incluir los puntos extra de fortuna en el marcador.
        if ((!perdio && !victoria) || (victoria && !deseoConcedido)
                || finalProcesado) return;
        finalProcesado = true;
        int puntos = getPuntuacionTotal();
        // Corregido: showAndWait nunca se invoca dentro de AnimationTimer.
        Platform.runLater(() -> {
            try {
                if (records.entraEnTop10(puntos)) {
                    TextInputDialog dialogo = new TextInputDialog("Goku");
                    dialogo.setTitle("Nuevo record");
                    dialogo.setHeaderText("¡Conseguiste " + puntos + " puntos!");
                    dialogo.setContentText("Escribi tu nombre:");
                    String nombre = dialogo.showAndWait().orElse("Jugador");
                    records.guardar(nombre, puntos);
                }
            } catch (IOException e) {
                mostrarError("No se pudo guardar el record: " + e.getMessage());
            }
        });
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Dragon Ball");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
