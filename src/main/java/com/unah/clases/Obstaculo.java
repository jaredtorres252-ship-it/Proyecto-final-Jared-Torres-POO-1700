package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/** Obstáculo dinámico generado aleatoriamente durante el ascenso. */
public class Obstaculo {
    private final double x, y;
    private final boolean roca;

    public Obstaculo(double x, double y, boolean roca) {
        this.x = x;
        this.y = y;
        this.roca = roca;
    }

    public double getY() { return y; }
    public Rectangle obtenerRectangulo() {
        return new Rectangle(x + 8, y + 8, 34, 34);
    }

    public void pintar(GraphicsContext g) {
        Image imagen = App.imagenes.get(roca ? "roca" : "arbol");
        if (imagen != null && !imagen.isError()) {
            g.drawImage(imagen, x, y, 50, 50);
        } else {
            g.setFill(roca ? Color.DIMGRAY : Color.DARKGREEN);
            g.fillOval(x + 4, y + 5, 42, 42);
        }
    }
}
