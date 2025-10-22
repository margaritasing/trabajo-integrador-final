package org.example.modelos;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Tarea {
    private int id;
    private String descripcion;
    private boolean completada;
    private LocalDate fechaVencimiento;

    public Tarea(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
        this.completada = false;
        this.fechaVencimiento = null;
    }

    public Tarea(int id, String descripcion, LocalDate fechaVencimiento) {
        this.id = id;
        this.descripcion = descripcion;
        this.completada = false;
        this.fechaVencimiento = fechaVencimiento;
    }

    public Tarea(int id, String descripcion, boolean completada, LocalDate fechaVencimiento) {
        this.id = id;
        this.descripcion = descripcion;
        this.completada = completada;
        this.fechaVencimiento = fechaVencimiento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isCompletada() {
        return completada;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }


    public void marcarCompletada() {
        this.completada = true;
    }


    public boolean estaVencida() {
        if (fechaVencimiento == null) {
            return false;
        }
        return LocalDate.now().isAfter(fechaVencimiento) && !completada;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(id);
        sb.append(" | Descripción: ").append(descripcion);
        sb.append(" | Estado: ").append(completada ? "Completada" : "Pendiente");

        if (fechaVencimiento != null) {
            sb.append(" | Vence: ").append(fechaVencimiento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            if (estaVencida()) {
                sb.append("VENCIDA");
            }
        }

        return sb.toString();
    }


    public String toCSV() {
        return String.format("%d,\"%s\",%s,%s",
                id,
                descripcion.replace("\"", "\"\""),
                completada,
                fechaVencimiento != null ? fechaVencimiento.toString() : ""
        );
    }


    public static Tarea fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        int id = Integer.parseInt(parts[0]);
        String descripcion = parts[1].replaceAll("^\"|\"$", "").replace("\"\"", "\"");
        boolean completada = Boolean.parseBoolean(parts[2]);
        LocalDate fechaVencimiento = parts.length > 3 && !parts[3].isEmpty() ?
                LocalDate.parse(parts[3]) : null;

        return new Tarea(id, descripcion, completada, fechaVencimiento);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tarea tarea = (Tarea) o;
        return id == tarea.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}