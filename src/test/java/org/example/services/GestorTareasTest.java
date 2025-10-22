package org.example.services;

import org.example.modelos.Tarea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GestorTareasTest {

    private GestorTareas gestorTareas;

    @Mock
    private Tarea tareaMock1;
    @Mock
    private Tarea tareaMock2;
    @Mock
    private Tarea tareaMock3;

    private ArrayList<Tarea> listaDeTareasMock;

    @BeforeEach
    void setUp() {
        listaDeTareasMock = new ArrayList<>(Arrays.asList(tareaMock1, tareaMock2, tareaMock3));
        gestorTareas = new GestorTareas(listaDeTareasMock);
    }

    @Test
    @DisplayName("Debe agregar tarea si la descripción es válida")
    void agregarTarea_ConDescripcionValida_DebeAgregarla() {
        gestorTareas = new GestorTareas(new ArrayList<>());
        String descripcion = "Tarea de prueba";
        Tarea nuevaTarea = gestorTareas.agregarTarea(descripcion);
        assertNotNull(nuevaTarea);
        assertEquals(descripcion, nuevaTarea.getDescripcion());
        assertEquals(1, nuevaTarea.getId());
        assertEquals(1, gestorTareas.obtenerCantidadTareas());
        assertEquals(2, gestorTareas.getProximoId());
    }

    @Test
    @DisplayName("No debe agregar tarea si la descripción es nula o vacía")
    void agregarTarea_ConDescripcionInvalida_DebeRetornarNull() {
        gestorTareas = new GestorTareas(new ArrayList<>());

        Tarea tareaNula = gestorTareas.agregarTarea(null);
        Tarea tareaVacia = gestorTareas.agregarTarea("   ");

        assertNull(tareaNula);
        assertNull(tareaVacia);
        assertEquals(0, gestorTareas.obtenerCantidadTareas());
    }

    @Test
    @DisplayName("Debe eliminar tarea si el ID existe")
    void eliminarTarea_ConIdExistente_DebeRetornarTrue() {

        when(tareaMock1.getId()).thenReturn(1);
        boolean resultado = gestorTareas.eliminarTarea(1);
        assertTrue(resultado);
        assertEquals(2, gestorTareas.obtenerCantidadTareas());
    }

    @Test
    @DisplayName("No debe eliminar tarea si el ID no existe")
    void eliminarTarea_ConIdNoExistente_DebeRetornarFalse() {

        when(tareaMock1.getId()).thenReturn(1);
        when(tareaMock2.getId()).thenReturn(2);
        when(tareaMock3.getId()).thenReturn(3);
        boolean resultado = gestorTareas.eliminarTarea(99);
        assertFalse(resultado);
        assertEquals(3, gestorTareas.obtenerCantidadTareas());
    }

    @Test
    @DisplayName("Debe marcar como completada una tarea pendiente")
    void marcarComoCompletada_ConTareaPendiente_DebeRetornarTrue() {
        int idBuscado = 2;
        when(tareaMock2.getId()).thenReturn(idBuscado);
        when(tareaMock2.isCompletada()).thenReturn(false);
        boolean resultado = gestorTareas.marcarComoCompletada(idBuscado);
        assertTrue(resultado);
        verify(tareaMock2, times(1)).marcarCompletada();
    }

    @Test
    @DisplayName("No debe marcar como completada una tarea ya completada")
    void marcarComoCompletada_ConTareaYaCompletada_DebeRetornarFalse() {
        int idBuscado = 1;
        when(tareaMock1.getId()).thenReturn(idBuscado);
        when(tareaMock1.isCompletada()).thenReturn(true);
        boolean resultado = gestorTareas.marcarComoCompletada(idBuscado);
        assertFalse(resultado, "Debe retornar false");
        verify(tareaMock1, never()).marcarCompletada();
    }
    @Test
    @DisplayName("Debe obtener solo tareas completadas")
    void obtenerTareasCompletadas_DebeFiltrarCorrectamente() {

        when(tareaMock1.isCompletada()).thenReturn(true);
        when(tareaMock2.isCompletada()).thenReturn(false);
        when(tareaMock3.isCompletada()).thenReturn(true);
        List<Tarea> completadas = gestorTareas.obtenerTareasCompletadas();
        assertEquals(2, completadas.size());
        assertTrue(completadas.contains(tareaMock1));
        assertTrue(completadas.contains(tareaMock3));
        assertFalse(completadas.contains(tareaMock2));
    }

    @Test
    @DisplayName("Debe obtener solo tareas pendientes")
    void obtenerTareasPendientes_DebeFiltrarCorrectamente() {
        when(tareaMock1.isCompletada()).thenReturn(true);
        when(tareaMock2.isCompletada()).thenReturn(false);
        when(tareaMock3.isCompletada()).thenReturn(true);
        List<Tarea> pendientes = gestorTareas.obtenerTareasPendientes();
        assertEquals(1, pendientes.size());
        assertTrue(pendientes.contains(tareaMock2));
    }

    @Test
    @DisplayName("Debe obtener solo tareas vencidas")
    void obtenerTareasVencidas_DebeFiltrarCorrectamente() {
        when(tareaMock1.estaVencida()).thenReturn(true);
        when(tareaMock2.estaVencida()).thenReturn(false);
        when(tareaMock3.estaVencida()).thenReturn(true);
        List<Tarea> vencidas = gestorTareas.obtenerTareasVencidas();
        assertEquals(2, vencidas.size());
        assertTrue(vencidas.contains(tareaMock1));
        assertTrue(vencidas.contains(tareaMock3));
    }

    @Test
    @DisplayName("Debe ordenar tareas por fecha, con nulos al final")
    void obtenerTareasOrdenadas_DebeOrdenarPorFechaNullsUltimo() {
        LocalDate hoy = LocalDate.now();
        Tarea tareaTardia = new Tarea(1, "Tarde", hoy.plusDays(5));
        Tarea tareaTemprana = new Tarea(2, "Temprano", hoy.plusDays(1));
        Tarea tareaSinFecha = new Tarea(3, "Sin fecha", null);

        ArrayList<Tarea> listaDesordenada = new ArrayList<>(Arrays.asList(tareaTardia, tareaSinFecha, tareaTemprana));
        gestorTareas = new GestorTareas(listaDesordenada);
        List<Tarea> ordenadas = gestorTareas.obtenerTareasOrdenadas();
        assertEquals(3, ordenadas.size());
        assertSame(tareaTemprana, ordenadas.get(0));
        assertSame(tareaTardia, ordenadas.get(1));
        assertSame(tareaSinFecha, ordenadas.get(2));
    }

    @Test
    @DisplayName("ValidarFecha debe retornar null con formato incorrecto")
    void validarFecha_ConFormatoIncorrecto_DebeRetornarNull() {
        LocalDate fecha1 = GestorTareas.validarFecha("2025-10-22");
        LocalDate fecha2 = GestorTareas.validarFecha("texto invalido");
        LocalDate fecha3 = GestorTareas.validarFecha("30/02/2025");
        assertNull(fecha1);
        assertNull(fecha2);
        assertNull(fecha3);
    }

    @Test
    @DisplayName("ExportarACSV debe crear un archivo con cabecera y datos")
    void exportarACSV_ConTareas_DebeCrearArchivo(@TempDir Path tempDir) throws IOException {
        Path archivoSalida = tempDir.resolve("test_export.csv");
        when(tareaMock1.toCSV()).thenReturn("1,Tarea 1,false,null");
        gestorTareas = new GestorTareas(new ArrayList<>(List.of(tareaMock1)));
        boolean resultado = gestorTareas.exportarACSV(archivoSalida.toString());
        assertTrue(resultado);
        assertTrue(Files.exists(archivoSalida));
        List<String> lineas = Files.readAllLines(archivoSalida);
        assertEquals(2, lineas.size());
        assertEquals("ID,Descripcion,Completada,FechaVencimiento", lineas.get(0));
        assertEquals("1,Tarea 1,false,null", lineas.get(1));
    }
}
