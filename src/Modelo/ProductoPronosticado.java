package Modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pronóstico diario de siete días y datos económicos de un producto. */
public class ProductoPronosticado {
    private final int productoId;
    private final String nombre;
    private final BigDecimal precioVenta;
    private final BigDecimal costoUnitario;
    private final List<BigDecimal> pronosticosDiarios;

    public ProductoPronosticado(int productoId, String nombre, BigDecimal precioVenta,
            BigDecimal costoUnitario, List<BigDecimal> pronosticosDiarios) {
        if (productoId <= 0 || nombre == null || precioVenta == null
                || costoUnitario == null || precioVenta.signum() < 0
                || costoUnitario.signum() < 0 || pronosticosDiarios == null
                || pronosticosDiarios.isEmpty() || pronosticosDiarios.size() > 7) {
            throw new IllegalArgumentException("Producto pronosticado inválido; se requiere de uno a siete días y valores no negativos.");
        }
        for (BigDecimal p : pronosticosDiarios) {
            if (p == null || p.signum() < 0) throw new IllegalArgumentException("Pronóstico inválido.");
        }
        this.productoId = productoId; this.nombre = nombre;
        this.precioVenta = precioVenta; this.costoUnitario = costoUnitario;
        this.pronosticosDiarios = Collections.unmodifiableList(new ArrayList<>(pronosticosDiarios));
    }
    public int getProductoId() { return productoId; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public List<BigDecimal> getPronosticosDiarios() { return pronosticosDiarios; }
}
