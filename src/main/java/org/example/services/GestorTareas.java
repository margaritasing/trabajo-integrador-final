package org.example.services;

import org.example.modelos.Tarea;

import java.io.*;
import java.time.LocalDate;
import java.util.Locale;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class GestorTareas {
    private ArrayList<Tarea> tareas;
    private final String ARCHIVO_TAREAS = "tareas.txt";
    private final String ARCHIVO_CSV = "tareas.csv";
    private int proximoId = 1;


    public GestorTareas() {
        this.tareas = new ArrayList<>();
        cargarTareasDesdeArchivo();
    }

    public GestorTareas(ArrayList<Tarea> tareas) {
        this.tareas = tareas != null ? tareas : new ArrayList<>();
        actualizarProximoId();
    }


    public Tarea agregarTarea(String descripcion) {
        return agregarTarea(descripcion, null);
    }

    public Tarea agregarTarea(String descripcion, LocalDate fechaVencimiento) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            return null;
        }

        Tarea nuevaTarea = fechaVencimiento != null ?
                new Tarea(proximoId++, descripcion.trim(), fechaVencimiento) :
                new Tarea(proximoId++, descripcion.trim());

        tareas.add(nuevaTarea);
        return nuevaTarea;
    }

    public List<Tarea> obtenerTareasOrdenadas() {
        return tareas.stream()
                .sorted((t1, t2) -> {
                    if (t1.getFechaVencimiento() == null && t2.getFechaVencimiento() == null) return 0;
                    if (t1.getFechaVencimiento() == null) return 1;
                    if (t2.getFechaVencimiento() == null) return -1;
                    return t1.getFechaVencimiento().compareTo(t2.getFechaVencimiento());
                })
                .collect(Collectors.toList());
    }

    public List<Tarea> obtenerTodasLasTareas() {
        return new ArrayList<>(tareas);
    }


    public boolean eliminarTarea(int id) {
        return tareas.removeIf(tarea -> tarea.getId() == id);
    }

    public boolean marcarComoCompletada(int id) {
        Optional<Tarea> tareaOpt = tareas.stream()
                .filter(tarea -> tarea.getId() == id)
                .findFirst();

        if (tareaOpt.isPresent()) {
            Tarea tarea = tareaOpt.get();
            if (!tarea.isCompletada()) {
                tarea.marcarCompletada();
                return true;
            }
        }
        return false;
    }

    public Tarea obtenerTareaPorId(int id) {
        return tareas.stream()
                .filter(tarea -> tarea.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Tarea> obtenerTareasCompletadas() {
        Predicate<Tarea> esCompletada = Tarea::isCompletada;
        return tareas.stream()
                .filter(esCompletada)
                .collect(Collectors.toList());
    }


    public List<Tarea> obtenerTareasPendientes() {
        Predicate<Tarea> esPendiente = tarea -> !tarea.isCompletada();
        return tareas.stream()
                .filter(esPendiente)
                .collect(Collectors.toList());
    }

    public List<Tarea> obtenerTareasVencidas() {
        return tareas.stream()
                .filter(Tarea::estaVencida)
                .collect(Collectors.toList());
    }

    public boolean hayTareas() {
        return !tareas.isEmpty();
    }

    public int obtenerCantidadTareas() {
        return tareas.size();
    }

    public boolean exportarACSV() {
        return exportarACSV(ARCHIVO_CSV);
    }

    public boolean exportarACSV(String rutaArchivo) {
        if (tareas.isEmpty()) {
            return false;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(rutaArchivo))) {
            writer.println("ID,Descripcion,Completada,FechaVencimiento");

            Consumer<Tarea> escribirTarea = tarea -> writer.println(tarea.toCSV());
            tareas.forEach(escribirTarea);

            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean guardarTareas() {
        return guardarTareas(ARCHIVO_TAREAS);
    }

    public boolean guardarTareas(String rutaArchivo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(rutaArchivo))) {
            Consumer<Tarea> guardarTarea = tarea -> {
                writer.printf("%d|%s|%s|%s%n",
                        tarea.getId(),
                        tarea.getDescripcion(),
                        tarea.isCompletada(),
                        tarea.getFechaVencimiento());
            };

            tareas.forEach(guardarTarea);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static LocalDate validarFecha(String fechaStr) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);

            return LocalDate.parse(fechaStr.trim(), formatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void cargarTareasDesdeArchivo() {
        cargarTareasDesdeArchivo(ARCHIVO_TAREAS);
    }

    private void cargarTareasDesdeArchivo(String rutaArchivo) {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;

                String[] partes = linea.split("\\|");
                if (partes.length >= 3) {
                    int id = Integer.parseInt(partes[0]);
                    String descripcion = partes[1];
                    boolean completada = Boolean.parseBoolean(partes[2]);
                    LocalDate fechaVencimiento = null;

                    if (partes.length > 3 && !partes[3].equals("null")) {
                        fechaVencimiento = LocalDate.parse(partes[3]);
                    }

                    Tarea tarea = new Tarea(id, descripcion, completada, fechaVencimiento);
                    tareas.add(tarea);

                    if (id >= proximoId) {
                        proximoId = id + 1;
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {

        }
    }

    private void actualizarProximoId() {
        proximoId = tareas.stream()
                .mapToInt(Tarea::getId)
                .max()
                .orElse(0) + 1;
    }



    public int getProximoId() {
        return proximoId;
    }

    public String getArchivoTareas() {
        return ARCHIVO_TAREAS;
    }

    public String getArchivoCSV() {
        return ARCHIVO_CSV;
    }
}
