package org.example;

import org.example.modelos.Tarea;
import org.example.services.GestorTareas;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static GestorTareas gestorTareas;
    private static Scanner scanner;

    public static void main(String[] args) {
        gestorTareas = new GestorTareas();
        scanner = new Scanner(System.in);

        System.out.println("=== SISTEMA DE GESTIÓN DE TAREAS ===");
        System.out.println("Desarrollado en Java - Trabajo Integrador");
        System.out.println("=====================================\n");

        if (gestorTareas.hayTareas()) {
            System.out.println("Se cargaron " + gestorTareas.obtenerCantidadTareas() + " tareas desde archivo.\n");
        }

        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                continuar = procesarOpcion(opcion);
            } catch (NumberFormatException e) {
                System.out.println("Error: Ingrese un número válido.\n");
            } catch (Exception e) {
                System.out.println("Error inesperado: " + e.getMessage() + "\n");
            }
        }

        if (gestorTareas.guardarTareas()) {
            System.out.println("Tareas guardadas exitosamente.");
        } else {
            System.out.println("Error al guardar tareas.");
        }

        System.out.println("¡Gracias por usar el Sistema de Gestión de Tareas!");
        scanner.close();
    }

    private static void mostrarMenu() {
        System.out.println("=============== MENÚ PRINCIPAL ===============");
        System.out.println("1. Agregar nueva tarea");
        System.out.println("2. Listar todas las tareas");
        System.out.println("3. Eliminar tarea por ID");
        System.out.println("4. Marcar tarea como completada");
        System.out.println("5. Filtrar tareas completadas");
        System.out.println("6. Filtrar tareas pendientes");
        System.out.println("7. Exportar a CSV");
        System.out.println("8. Mostrar tareas vencidas");
        System.out.println("0. Salir");
        System.out.println("============================================");
        System.out.print("Seleccione una opción: ");
    }

    private static boolean procesarOpcion(int opcion) {
        switch (opcion) {
            case 1:
                agregarTarea();
                break;
            case 2:
                listarTareas();
                break;
            case 3:
                eliminarTarea();
                break;
            case 4:
                marcarComoCompletada();
                break;
            case 5:
                filtrarTareasCompletadas();
                break;
            case 6:
                filtrarTareasPendientes();
                break;
            case 7:
                exportarACSV();
                break;
            case 8:
                mostrarTareasVencidas();
                break;
            case 0:
                return false;
            default:
                System.out.println("Opción inválida. Intente nuevamente.\n");
        }
        return true;
    }


    private static void agregarTarea() {
        System.out.println("\n=== AGREGAR NUEVA TAREA ===");

        System.out.print("Ingrese la descripción de la tarea: ");
        String descripcion = scanner.nextLine().trim();

        if (descripcion.isEmpty()) {
            System.out.println("Error: La descripción no puede estar vacía.\n");
            return;
        }

        System.out.print("¿Desea agregar fecha de vencimiento? (s/n): ");
        String respuesta = scanner.nextLine().trim().toLowerCase();

        LocalDate fechaVencimiento = null;
        if (respuesta.equals("s") || respuesta.equals("si")) {
            fechaVencimiento = pedirFechaVencimiento();
        }

        Tarea nuevaTarea = gestorTareas.agregarTarea(descripcion, fechaVencimiento);
        if (nuevaTarea != null) {
            System.out.println("Tarea agregada exitosamente con ID: " + nuevaTarea.getId() + "\n");
        } else {
            System.out.println("Error al agregar la tarea.\n");
        }
    }

    private static LocalDate pedirFechaVencimiento() {
        while (true) {
            System.out.print("Ingrese fecha de vencimiento (dd/MM/yyyy): ");
            String fechaStr = scanner.nextLine().trim();

            LocalDate fecha = GestorTareas.validarFecha(fechaStr);
            if (fecha != null) {
                return fecha;
            } else {
                System.out.println("Formato de fecha inválido. Use dd/MM/yyyy");
            }
        }
    }


    private static void listarTareas() {
        System.out.println("\n=== LISTA DE TAREAS ===");

        if (!gestorTareas.hayTareas()) {
            System.out.println("No hay tareas registradas.\n");
            return;
        }

        List<Tarea> tareasOrdenadas = gestorTareas.obtenerTareasOrdenadas();
        tareasOrdenadas.forEach(System.out::println);
        System.out.println();
    }


    private static void eliminarTarea() {
        System.out.println("\n=== ELIMINAR TAREA ===");

        if (!gestorTareas.hayTareas()) {
            System.out.println("No hay tareas para eliminar.\n");
            return;
        }

        listarTareas();
        System.out.print("Ingrese el ID de la tarea a eliminar: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());

            if (gestorTareas.eliminarTarea(id)) {
                System.out.println("Tarea eliminada exitosamente.\n");
            } else {
                System.out.println("No se encontró una tarea con ID: " + id + "\n");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Ingrese un ID válido.\n");
        }
    }

    private static void marcarComoCompletada() {
        System.out.println("\n=== MARCAR COMO COMPLETADA ===");

        if (!gestorTareas.hayTareas()) {
            System.out.println("No hay tareas para marcar.\n");
            return;
        }

        List<Tarea> tareasPendientes = gestorTareas.obtenerTareasPendientes();

        if (tareasPendientes.isEmpty()) {
            System.out.println("¡Todas las tareas están completadas!\n");
            return;
        }

        System.out.println("Tareas pendientes:");
        tareasPendientes.forEach(System.out::println);

        System.out.print("Ingrese el ID de la tarea a marcar como completada: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());

            Tarea tarea = gestorTareas.obtenerTareaPorId(id);
            if (tarea != null) {
                if (tarea.isCompletada()) {
                    System.out.println("La tarea ya estaba completada.\n");
                } else if (gestorTareas.marcarComoCompletada(id)) {
                    System.out.println("Tarea marcada como completada.\n");
                } else {
                    System.out.println("Error al marcar la tarea.\n");
                }
            } else {
                System.out.println("No se encontró una tarea con ID: " + id + "\n");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Ingrese un ID válido.\n");
        }
    }

    private static void filtrarTareasCompletadas() {
        System.out.println("\n=== TAREAS COMPLETADAS ===");

        List<Tarea> tareasCompletadas = gestorTareas.obtenerTareasCompletadas();

        if (tareasCompletadas.isEmpty()) {
            System.out.println("No hay tareas completadas.\n");
        } else {
            tareasCompletadas.forEach(System.out::println);
            System.out.println();
        }
    }

    private static void filtrarTareasPendientes() {
        System.out.println("\n=== TAREAS PENDIENTES ===");

        List<Tarea> tareasPendientes = gestorTareas.obtenerTareasPendientes();

        if (tareasPendientes.isEmpty()) {
            System.out.println("¡No hay tareas pendientes!\n");
        } else {
            tareasPendientes.forEach(System.out::println);
            System.out.println();
        }
    }

    private static void mostrarTareasVencidas() {
        System.out.println("\n=== TAREAS VENCIDAS ===");

        List<Tarea> tareasVencidas = gestorTareas.obtenerTareasVencidas();

        if (tareasVencidas.isEmpty()) {
            System.out.println("No hay tareas vencidas.\n");
        } else {
            tareasVencidas.forEach(System.out::println);
            System.out.println();
        }
    }

    private static void exportarACSV() {
        System.out.println("\n=== EXPORTAR A CSV ===");

        if (!gestorTareas.hayTareas()) {
            System.out.println("No hay tareas para exportar.\n");
            return;
        }

        if (gestorTareas.exportarACSV()) {
            System.out.println("Tareas exportadas exitosamente a: " + gestorTareas.getArchivoCSV() + "\n");
        } else {
            System.out.println("Error al exportar archivo CSV.\n");
        }
    }
}