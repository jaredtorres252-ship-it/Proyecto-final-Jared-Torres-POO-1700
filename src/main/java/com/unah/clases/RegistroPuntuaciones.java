package com.unah.clases;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Guarda y recupera las diez mejores puntuaciones en archivo TXT. */
public class RegistroPuntuaciones {
    private static final Path ARCHIVO = Path.of("puntuaciones.txt");

    public static class Record {
        public final String nombre;
        public final int puntos;

        public Record(String nombre, int puntos) {
            this.nombre = nombre;
            this.puntos = puntos;
        }
    }

    public List<Record> leer() throws IOException {
        List<Record> records = new ArrayList<>();
        if (Files.exists(ARCHIVO)) {
            for (String linea : Files.readAllLines(ARCHIVO, StandardCharsets.UTF_8)) {
                int separador = linea.lastIndexOf(';');
                if (separador <= 0) continue;
                try {
                    int puntos = Integer.parseInt(linea.substring(separador + 1).trim());
                    records.add(new Record(linea.substring(0, separador), puntos));
                } catch (NumberFormatException ignorado) { }
            }
        }
        records.sort(Comparator.comparingInt((Record r) -> r.puntos).reversed());
        return new ArrayList<>(records.subList(0, Math.min(10, records.size())));
    }

    public boolean entraEnTop10(int puntos) throws IOException {
        List<Record> records = leer();
        return records.size() < 10 || puntos > records.get(records.size() - 1).puntos;
    }

    public void guardar(String nombre, int puntos) throws IOException {
        List<Record> records = leer();
        String limpio = nombre.replace(';', ' ').replace('\n', ' ').trim();
        if (limpio.isEmpty()) limpio = "Jugador";
        records.add(new Record(limpio, puntos));
        records.sort(Comparator.comparingInt((Record r) -> r.puntos).reversed());

        List<String> lineas = new ArrayList<>();
        for (int i = 0; i < Math.min(records.size(), 10); i++) {
            Record r = records.get(i);
            lineas.add(r.nombre + ";" + r.puntos);
        }
        Files.write(ARCHIVO, lineas, StandardCharsets.UTF_8);
    }
}
