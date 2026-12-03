package Modelo;

import java.math.BigDecimal;

/** Desglose económico de un producto en un día, alternativa y escenario. */
public class DetallePagoDecision {
    private final String alternativaId, escenarioId;
    private final int productoId, dia;
    private final String producto;
    private final int cantidadPreparada, demanda, unidadesVendidas;
    private final BigDecimal ingresos, costoPreparacion, utilidad;

    public DetallePagoDecision(String alternativaId, String escenarioId, int productoId,
            String producto, int dia, int cantidadPreparada, int demanda,
            int unidadesVendidas, BigDecimal ingresos, BigDecimal costoPreparacion,
            BigDecimal utilidad) {
        this.alternativaId=alternativaId; this.escenarioId=escenarioId;
        this.productoId=productoId; this.producto=producto; this.dia=dia;
        this.cantidadPreparada=cantidadPreparada; this.demanda=demanda;
        this.unidadesVendidas=unidadesVendidas; this.ingresos=ingresos;
        this.costoPreparacion=costoPreparacion; this.utilidad=utilidad;
    }
    public String getAlternativaId(){return alternativaId;}
    public String getEscenarioId(){return escenarioId;}
    public int getProductoId(){return productoId;}
    public String getProducto(){return producto;}
    public int getDia(){return dia;}
    public int getCantidadPreparada(){return cantidadPreparada;}
    public int getDemanda(){return demanda;}
    public int getUnidadesVendidas(){return unidadesVendidas;}
    public BigDecimal getIngresos(){return ingresos;}
    public BigDecimal getCostoPreparacion(){return costoPreparacion;}
    public BigDecimal getUtilidad(){return utilidad;}
}
