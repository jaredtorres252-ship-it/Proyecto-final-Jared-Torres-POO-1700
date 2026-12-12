package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/** Objetos extras del mundo, independientes de las siete esferas. */
public class Coleccionable {
    public enum Tipo { SEMILLA, BASTON, CRISTAL_KI }
    private final int x, y;
    private final Tipo tipo;
    private boolean recogido;

    public Coleccionable(Tipo tipo, int x, int y) {
        this.tipo = tipo;
        this.x = x;
        this.y = y;
    }

    public Tipo getTipo() { return tipo; }
    public boolean isRecogido() { return recogido; }
    public void recoger() { recogido = true; }
    public int getX() { return x; }
    public int getY() { return y; }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x + 6, y + 6, 32, 32);
    }

    public void pintar(GraphicsContext g, double segundos) {
        if (recogido) return;
        double pulso = 2 + Math.sin(segundos * 4 + x) * 2;
        g.setFill(tipo == Tipo.SEMILLA ? Color.rgb(90, 245, 70, 0.17) :
                tipo == Tipo.BASTON ? Color.rgb(255, 206, 73, 0.25) : Color.rgb(70, 205, 255, 0.24));
        g.fillOval(x - pulso, y - pulso, 46 + pulso * 2, 46 + pulso * 2);
        String clave = tipo == Tipo.SEMILLA ? "semilla" :
                tipo == Tipo.BASTON ? "baston" : "ki_cristal";
        Image imagen = App.imagenes.get(clave);
        if (imagen != null && !imagen.isError()) g.drawImage(imagen, x, y, 43, 43);
        else { g.setFill(Color.GOLD); g.fillOval(x, y, 30, 30); }
    }
}
