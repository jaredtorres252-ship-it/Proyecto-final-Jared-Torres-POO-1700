package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/** Clase padre abstracta: cada enemigo personaliza vida, velocidad y puntaje. */
public abstract class Enemigo {
    protected double x, y;
    private final double velocidad;
    private double velocidadEfectiva;
    private boolean modoDificil;
    private final int puntos;
    private final Color color;
    private final String nombre;
    private final String sprite;
    private int vida;
    private int vidaMax;

    protected Enemigo(double x, double y, double velocidad, int vida,
                      int puntos, Color color, String nombre, String sprite) {
        this.x = x;
        this.y = y;
        this.velocidad = velocidad;
        this.velocidadEfectiva = velocidad;
        this.vida = vida;
        this.vidaMax = vida;
        this.puntos = puntos;
        this.color = color;
        this.nombre = nombre;
        this.sprite = sprite;
    }

    public double getX() { return x; }
    public double getVelocidad() { return velocidadEfectiva; }

    /** Normal conserva V14. Hard recupera stats de V12 sin alterar los sprites ni rutas. */
    public void configurarDificultad(boolean dificil) {
        modoDificil = dificil;
        if (!dificil) {
            velocidadEfectiva = velocidad;
            return;
        }
        int nuevaVida = vidaMax;
        double nuevaVelocidad = velocidad * 1.23;
        if (this instanceof SoldadoRR) { nuevaVida = 5; nuevaVelocidad = 118; }
        else if (this instanceof Guldo) { nuevaVida = 13; nuevaVelocidad = 108; }
        else if (this instanceof Recoome) { nuevaVida = 20; nuevaVelocidad = 132; }
        else if (this instanceof Burter) { nuevaVida = 14; nuevaVelocidad = 178; }
        else if (this instanceof Jeice) { nuevaVida = 15; nuevaVelocidad = 135; }
        else if (this instanceof CapitanGinyu) { nuevaVida = 32; nuevaVelocidad = 147; }
        else if (this instanceof FreezerJefe) { nuevaVida = 160; nuevaVelocidad = 138; }
        else if (this instanceof CellJr) { nuevaVida = 10; nuevaVelocidad = 157; }
        else if (this instanceof CellJefe) { nuevaVida = 350; nuevaVelocidad = 155; }
        else if (this instanceof Spopovich) { nuevaVida = 12; nuevaVelocidad = 128; }
        else if (this instanceof Yamu) { nuevaVida = 13; nuevaVelocidad = 130; }
        else if (this instanceof PuiPui) { nuevaVida = 17; nuevaVelocidad = 142; }
        else if (this instanceof Yakon) { nuevaVida = 24; nuevaVelocidad = 100; }
        else if (this instanceof Babidi) { nuevaVida = 22; nuevaVelocidad = 100; }
        else if (this instanceof Dabura) { nuevaVida = 52; nuevaVelocidad = 160; }
        else if (this instanceof BuuFinal) { nuevaVida = 950; nuevaVelocidad = 160; }
        vidaMax = nuevaVida;
        vida = nuevaVida;
        velocidadEfectiva = nuevaVelocidad;
    }
    public void setPosicion(double nx, double ny) { x = nx; y = ny; }
    public double getY() { return y; }
    public int getPuntos() { return puntos; }
    public int getVida() { return vida; }
    public int getVidaMax() { return vidaMax; }
    public String getNombre() { return nombre; }
    /** El dano por contacto depende del tipo de enemigo. */
    public int getDanoContacto() {
        if (this instanceof BuuFinal) return modoDificil ? 3 : 2;
        if (this instanceof FreezerJefe || this instanceof CellJefe || this instanceof Dabura
                || this instanceof CapitanGinyu || (modoDificil && this instanceof Recoome)) return 2;
        return 1;
    }

    public boolean golpeado() { return golpeado(1); } // Sobrecarga
    public boolean golpeado(int dano) { vida -= dano; return vida <= 0; }

    public void perseguir(double objetivoX, double objetivoY, double dt) {
        double dx = objetivoX - x;
        double dy = objetivoY - y;
        double distancia = Math.hypot(dx, dy);
        if (distancia > 1) {
            x += dx / distancia * velocidadEfectiva * dt;
            y += dy / distancia * velocidadEfectiva * dt;
        }
    }

    public void pintar(GraphicsContext g) {
        Image img = App.imagenes.get(sprite);
        if (img != null && !img.isError()) {
            g.drawImage(img, x - 5, y - 10, 53, 57);
        } else {
            g.setFill(color);
            g.fillOval(x, y, 42, 42);
            g.setStroke(Color.BLACK);
            g.strokeOval(x, y, 42, 42);
        }
        g.setFill(Color.BLACK);
        g.fillRoundRect(x - 13, y - 23, 76, 12, 4, 4);
        g.setFill(Color.WHITE);
        g.fillText(nombre + " " + vida, x - 7, y - 13);
    }

    public static class Cell extends Enemigo {
        public Cell(double x, double y) {
            super(x, y, 125, 11, 140, Color.FORESTGREEN, "Cell", "cell");
        }
    }

    public static class Freezer extends Enemigo {
        public Freezer(double x, double y) {
            super(x, y, 130, 8, 110, Color.MEDIUMPURPLE, "Freezer", "freezer");
        }
    }

    public static class Buu extends Enemigo {
        public Buu(double x, double y) {
            super(x, y, 115, 16, 200, Color.HOTPINK, "Buu", "buu");
        }

        @Override
        public void pintar(GraphicsContext g) {
            g.setFill(Color.rgb(255, 90, 190, 0.20));
            g.fillOval(x - 12, y - 15, 65, 65);
            super.pintar(g);
        }
    }

    // SAGA 1: Patrulla Roja y los cinco miembros de las Fuerzas Especiales Ginyu.
    public static class SoldadoRR extends Enemigo {
        public SoldadoRR(double x, double y) {
            super(x, y, 90, 3, 75, Color.rgb(165,42,42), "Patrulla RR", "rr");
        }
    }
    public static class Guldo extends Enemigo {
        public Guldo(double x, double y) {
            super(x, y, 90, 6, 280, Color.rgb(128,128,0), "Guldo", "guldo");
        }
    }
    public static class Recoome extends Enemigo {
        public Recoome(double x, double y) {
            super(x, y, 105, 10, 320, Color.ORANGE, "Recoome", "recoome");
        }
    }
    public static class Burter extends Enemigo {
        public Burter(double x, double y) {
            super(x, y, 125, 8, 310, Color.rgb(30,144,255), "Burter", "burter");
        }
    }
    public static class Jeice extends Enemigo {
        public Jeice(double x, double y) {
            super(x, y, 110, 8, 310, Color.rgb(255,99,71), "Jeice", "jeice");
        }
    }
    public static class CapitanGinyu extends Enemigo {
        public CapitanGinyu(double x, double y) {
            super(x, y, 115, 20, 500, Color.rgb(128,0,128), "Capitan Ginyu", "ginyu");
        }
    }
    public static class FreezerJefe extends Enemigo {
        public FreezerJefe(double x, double y) {
            super(x, y, 115, 85, 1200, Color.MEDIUMPURPLE, "FREEZER", "freezer");
        }
        @Override public void pintar(GraphicsContext g) {
            g.setFill(Color.rgb(146, 72, 242, 0.18));
            g.fillOval(x-16, y-18, 78, 78);
            super.pintar(g);
        }
    }

    // SAGA 2: el ejercito de Cell Jr. y el jefe Cell.
    public static class CellJr extends Enemigo {
        public CellJr(double x, double y) {
            super(x, y, 112, 5, 105, Color.rgb(64,224,208), "Cell Jr.", "celljr");
        }
    }
    public static class CellJefe extends Enemigo {
        public CellJefe(double x, double y) {
            super(x, y, 125, 145, 1700, Color.FORESTGREEN, "CELL PERFECTO", "cell");
        }
        @Override public void pintar(GraphicsContext g) {
            g.setFill(Color.rgb(45, 244, 94, 0.18));
            g.fillOval(x-16, y-18, 78, 78);
            super.pintar(g);
        }
    }

    // SAGA 3: villanos de la saga de Majin Buu.
    public static class Spopovich extends Enemigo {
        public Spopovich(double x, double y) {
            super(x, y, 100, 6, 160, Color.rgb(245,245,220), "Spopovich", "spopovich");
        }
    }
    public static class Yamu extends Enemigo {
        public Yamu(double x, double y) {
            super(x, y, 100, 7, 160, Color.rgb(165,42,42), "Yamu", "yamu");
        }
    }
    public static class PuiPui extends Enemigo {
        public PuiPui(double x, double y) {
            super(x, y, 110, 10, 215, Color.rgb(128,0,128), "Pui Pui", "puipui");
        }
    }
    public static class Yakon extends Enemigo {
        public Yakon(double x, double y) {
            super(x, y, 90, 13, 230, Color.DARKGREEN, "Yakon", "yakon");
        }
    }
    public static class Babidi extends Enemigo {
        public Babidi(double x, double y) {
            super(x, y, 90, 13, 370, Color.YELLOW, "Babidi", "babidi");
        }
    }
    public static class Dabura extends Enemigo {
        public Dabura(double x, double y) {
            super(x, y, 120, 22, 600, Color.rgb(139,0,0), "Dabura", "dabura");
        }
    }

    /** Jefe de la ultima region. Debe caer antes de acceder al santuario. */
    public static class BuuFinal extends Enemigo {
        public BuuFinal(double x, double y) {
            super(x, y, 120, 220, 1500, Color.DEEPPINK, "MAJIN BUU FINAL", "buu");
        }

        @Override
        public void pintar(GraphicsContext g) {
            g.setFill(Color.rgb(255, 52, 153, 0.24));
            g.fillOval(x - 19, y - 21, 82, 82);
            super.pintar(g);
            g.setStroke(Color.GOLD);
            g.setLineWidth(2);
            g.strokeOval(x - 11, y - 14, 64, 64);
            g.setLineWidth(1);
        }
    }

}
