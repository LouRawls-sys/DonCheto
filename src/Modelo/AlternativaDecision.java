package Modelo;

import java.math.BigDecimal;

/** Alternativa de preparación del SATD. */
public class AlternativaDecision {
    private final String id;
    private final String nombre;
    private final BigDecimal factorPreparacion;

    public AlternativaDecision(String id, String nombre, BigDecimal factorPreparacion) {
        if (id == null || id.trim().isEmpty() || nombre == null || nombre.trim().isEmpty()
                || factorPreparacion == null || factorPreparacion.signum() <= 0) {
            throw new IllegalArgumentException("Datos de alternativa inválidos.");
        }
        this.id = id;
        this.nombre = nombre;
        this.factorPreparacion = factorPreparacion;
    }
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getFactorPreparacion() { return factorPreparacion; }

    public static java.util.List<AlternativaDecision> predeterminadas() {
        return java.util.Arrays.asList(
            new AlternativaDecision("A1", "Conservadora", new BigDecimal("0.80")),
            new AlternativaDecision("A2", "Equilibrada", new BigDecimal("1.00")),
            new AlternativaDecision("A3", "Intensiva", new BigDecimal("1.20"))
        );
    }
}
