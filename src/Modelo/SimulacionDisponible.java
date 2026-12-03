package Modelo;

import java.time.LocalDate;

/** Periodo de información histórica disponible para ejecutar el análisis de decisión.
 * Se conserva el nombre de la clase por compatibilidad con el módulo existente. */
public class SimulacionDisponible {
    private final int id;
    private final String nombre;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final String origen;

    public SimulacionDisponible(int id, String nombre, LocalDate fechaInicio,
            LocalDate fechaFin, String origen) {
        this.id = id;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.origen = origen;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public String getOrigen() { return origen; }

    @Override
    public String toString() {
        return id + " - " + nombre + " (" + origen + ")";
    }
}
