package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Proyectil de ki con rumbo normalizado, en coordenadas del mundo. */
public class Disparo {
    private double x, y;
    private final double vx, vy;
    public static final int TAMANO = 16;

    public Disparo(double x, double y, double rumboX, double rumboY) {
        this.x = x;
        this.y = y;
        double distancia = Math.hypot(rumboX, rumboY);
        if (distancia < 0.001) { rumboX = 0; rumboY = -1; distancia = 1; }
        double velocidad = 630;
        vx = rumboX / distancia * velocidad;
        vy = rumboY / distancia * velocidad;
    }

    public void mover(double dt) { x += vx * dt; y += vy * dt; }
    public double getX() { return x; }
    public double getY() { return y; }

    public void pintar(GraphicsContext g) {
        g.setFill(Color.rgb(0, 170, 255, 0.4));
        g.fillOval(x - 6, y - 6, 28, 28);
        g.setFill(Color.CYAN);
        g.fillOval(x - 1, y - 1, 18, 18);
        g.setFill(Color.WHITE);
        g.fillOval(x + 4, y + 4, 8, 8);
    }
}
