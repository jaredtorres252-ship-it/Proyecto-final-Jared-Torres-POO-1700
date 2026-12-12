package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Bola de energia lanzada por un jefe hacia la posicion de Goku. */
public class AtaqueJefe {
    private double x, y;
    private final double vx, vy;
    private final int dano;
    private final int radio;
    private final Color color;

    public AtaqueJefe(double x, double y, double rumboX, double rumboY,
                      double velocidad, int dano, int radio, Color color) {
        this.x = x;
        this.y = y;
        double longitud = Math.hypot(rumboX, rumboY);
        if (longitud < 0.001) longitud = 1;
        this.vx = rumboX / longitud * velocidad;
        this.vy = rumboY / longitud * velocidad;
        this.dano = dano;
        this.radio = radio;
        this.color = color;
    }

    public void mover(double dt) { x += vx * dt; y += vy * dt; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getDano() { return dano; }
    public int getRadio() { return radio; }

    public void pintar(GraphicsContext g) {
        g.setFill(Color.rgb(255, 255, 255, 0.25));
        g.fillOval(x - radio - 6, y - radio - 6, (radio + 6) * 2, (radio + 6) * 2);
        g.setFill(color);
        g.fillOval(x - radio, y - radio, radio * 2, radio * 2);
        g.setFill(Color.WHITE);
        g.fillOval(x - radio / 3.0, y - radio / 3.0, radio * 2 / 3.0, radio * 2 / 3.0);
    }
}
