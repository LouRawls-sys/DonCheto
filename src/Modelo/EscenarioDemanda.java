package Modelo;

import java.math.BigDecimal;

/** Estado de la naturaleza calibrado a partir de errores fuera de muestra. */
public class EscenarioDemanda {
    private final String id;
    private final String nombre;
    private final BigDecimal desviacion;
    private final BigDecimal probabilidad;
    private final int observaciones;

    public EscenarioDemanda(String id, String nombre, BigDecimal desviacion,
            BigDecimal probabilidad, int observaciones) {
        if (id == null || nombre == null || desviacion == null || probabilidad == null
                || probabilidad.signum() < 0 || probabilidad.compareTo(BigDecimal.ONE) > 0
                || observaciones < 0) {
            throw new IllegalArgumentException("Escenario inválido.");
        }
        this.id = id; this.nombre = nombre; this.desviacion = desviacion;
        this.probabilidad = probabilidad; this.observaciones = observaciones;
    }
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getDesviacion() { return desviacion; }
    public BigDecimal getProbabilidad() { return probabilidad; }
    public int getObservaciones() { return observaciones; }
}
