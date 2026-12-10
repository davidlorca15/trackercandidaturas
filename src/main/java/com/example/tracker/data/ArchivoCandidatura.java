package com.example.tracker.data;

import com.example.tracker.model.Empresa;
import com.example.tracker.model.Oferta;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


/**
 * Clase encargada de gestionar la persistencia de las candidaturas utilizando un archivo CSV.
 * Se encarga de leer y escribir la información de las ofertas de empleo en el almacenamiento local.
 *
 * @author David Lorca y Rodrigo Franco
 * @version 1.0
 */

public class ArchivoCandidatura {
    private static final String FILE_PATH = "candidaturas.csv";
    private static final String SEPARATOR = ";";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    /**
     * Lee todas las ofertas de empleo almacenadas en el archivo CSV.
     * Si el archivo no existe todavía, devuelve una lista vacía.
     *
     * @return Una lista con todas las ofertas de empleo leídas del archivo.
     */


    public List<Oferta> leerTodas() {
        List<Oferta> ofertas = new ArrayList<>();
        Path path = Paths.get(FILE_PATH);

        if (!Files.exists(path)) return ofertas;

        try {
            List<String> lineas = Files.readAllLines(path);
            for (int i = 1; i < lineas.size(); i++) {
                String[] partes = lineas.get(i).split(SEPARATOR, -1);
                if (partes.length >= 7) {
                    Empresa empresa = new Empresa();
                    empresa.setNombre(partes[2]);

                    Oferta oferta = new Oferta();
                    oferta.setId(Long.parseLong(partes[0]));
                    oferta.setTitulo(partes[1]);
                    oferta.setEmpresa(empresa);
                    oferta.setEstado(partes[3]);
                    oferta.setFechaPostulacion(LocalDate.parse(partes[4], DATE_FORMATTER));
                    oferta.setEnlace(partes[5]);
                    oferta.setDescripcion(partes[6]);
                    ofertas.add(oferta);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo de candidaturas: " + e.getMessage());
        }
        return ofertas;
    }

    /**
     * Guarda una lista completa de ofertas de empleo en el archivo CSV,
     * sobrescribiendo el archivo previo y escribiendo la cabecera correspondiente.
     *
     * @param ofertas La lista de ofertas que se desea almacenar.
     */

    public void guardarTodas(List<Oferta> ofertas) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
            writer.println("id;titulo;empresa;estado;fechaPostulacion;enlace;notas");
            for (Oferta o : ofertas) {
                writer.printf("%d;%s;%s;%s;%s;%s;%s%n",
                        o.getId(), o.getTitulo(),
                        o.getEmpresa() != null ? o.getEmpresa().getNombre() : "",
                        o.getEstado(),
                        o.getFechaPostulacion().format(DATE_FORMATTER),
                        o.getEnlace() != null ? o.getEnlace() : "",
                        o.getDescripcion() != null ? o.getDescripcion() : "");
            }
        } catch (IOException e) {
            System.err.println("Error al guardar en el archivo: " + e.getMessage());
        }
    }
}