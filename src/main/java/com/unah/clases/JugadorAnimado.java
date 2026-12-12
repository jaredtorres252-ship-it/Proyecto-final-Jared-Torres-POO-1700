package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

/** Personaje del proyecto base adaptado al mapa superior. */
public class JugadorAnimado {
    private double x;
    private double y;
    private String indiceImagen;
    private final int velocidad;
    private int puntuacion;

    public static final int ANCHO = 60;
    public static final int ALTO = 73;

    public JugadorAnimado(int x, int y, String indiceImagen, int velocidad, String animacion) {
        this.x = x;
        this.y = y;
        this.indiceImagen = indiceImagen;
        this.velocidad = velocidad;
    }

    public int getX() { return (int)Math.round(x); }
    public int getY() { return (int)Math.round(y); }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public double getPosX() { return x; }
    public double getPosY() { return y; }
    public void setPosX(double x) { this.x = x; }
    public void setPosY(double y) { this.y = y; }
    public int getPuntuacion() { return puntuacion; }
    public void setIndiceImagen(String nombre) { this.indiceImagen = nombre; }
    public String getIndiceImagen() { return indiceImagen; }
    public void ganarEsfera() { puntuacion++; }

    /** Desplazamiento en ocho direcciones sin acelerar en diagonal. */
    public void mover(double dt) {
        int dx = (App.derecha ? 1 : 0) - (App.izquierda ? 1 : 0);
        int dy = (App.abajo ? 1 : 0) - (App.arriba ? 1 : 0);
        double longitud = Math.hypot(dx, dy);
        if (longitud > 0) {
            double pixelesPorSegundo = velocidad * 55.0;
            x += dx / longitud * pixelesPorSegundo * dt;
            y += dy / longitud * pixelesPorSegundo * dt;
        }
    }

    public void pintar(GraphicsContext graficos) {
        javafx.scene.image.Image imagen = App.imagenes.get(indiceImagen);
        if (imagen == null || imagen.isError()) return;
        if ("goku_ss2".equals(indiceImagen) || "goku_ss3".equals(indiceImagen)) {
            // Centrar la nueva imagen con aura sobre la misma caja de colision.
            double anchoSprite = "goku_ss3".equals(indiceImagen) ? 100 : 89;
            double altoSprite = "goku_ss3".equals(indiceImagen) ? 143 : 125;
            graficos.drawImage(imagen, x + (ANCHO - anchoSprite) / 2.0,
                    y + ALTO - altoSprite, anchoSprite, altoSprite);
        } else {
            graficos.drawImage(imagen, x, y, ANCHO, ALTO);
        }
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x + 9, y + 7, ANCHO - 18, ALTO - 14);
    }

    public void verificarColisiones(Item item) {
        if (!item.isCapturado() &&
            obtenerRectangulo().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
            item.setCapturado(true);
            ganarEsfera();
        }
    }
}
