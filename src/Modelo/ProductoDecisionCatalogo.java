package Modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Datos de catálogo y costo capturado para el análisis de decisión. */
public class ProductoDecisionCatalogo {
    private final int productoId;
    private final String nombre;
    private final String categoria;
    private final BigDecimal precioVenta;
    private final BigDecimal costoUnitario;
    private final LocalDateTime actualizadoEn;
    private final String observacion;

    public ProductoDecisionCatalogo(int productoId, String nombre, String categoria,
            BigDecimal precioVenta, BigDecimal costoUnitario,
            LocalDateTime actualizadoEn, String observacion) {
        this.productoId = productoId; this.nombre = nombre; this.categoria = categoria;
        this.precioVenta = precioVenta; this.costoUnitario = costoUnitario;
        this.actualizadoEn = actualizadoEn; this.observacion = observacion;
    }
    public int getProductoId() { return productoId; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public String getObservacion() { return observacion; }
    public boolean tieneCosto() { return costoUnitario != null; }
}
