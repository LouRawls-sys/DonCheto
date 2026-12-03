package servicio;

import Modelo.AlternativaDecision;
import Modelo.DetallePagoDecision;
import Modelo.EscenarioDemanda;
import Modelo.ProductoPronosticado;
import Modelo.ResultadoMatrizPago;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Construye la matriz económica agregada para todos los productos y siete días. */
public class ServicioMatrizPagos {
    private static final BigDecimal CERO=BigDecimal.ZERO;

    public ResultadoMatrizPago calcular(List<ProductoPronosticado> productos,
            List<AlternativaDecision> alternativas,List<EscenarioDemanda> escenarios) {
        if(productos==null || productos.isEmpty())
            throw new IllegalArgumentException("No hay productos para calcular la matriz.");
        if(alternativas==null || alternativas.size()!=3 || escenarios==null || escenarios.size()!=3)
            throw new IllegalArgumentException("La matriz requiere tres alternativas y tres escenarios.");
        validarProbabilidades(escenarios);
        int dias=productos.get(0).getPronosticosDiarios().size();
        for(ProductoPronosticado producto:productos)
            if(producto.getPronosticosDiarios().size()!=dias)
                throw new IllegalArgumentException("Todos los productos deben tener el mismo horizonte de pronóstico.");
        BigDecimal[][] pagos=new BigDecimal[3][3];
        List<DetallePagoDecision> detalles=new ArrayList<>();
        for(int a=0;a<3;a++){
            for(int s=0;s<3;s++){
                BigDecimal utilidadTotal=CERO;
                AlternativaDecision alternativa=alternativas.get(a);
                EscenarioDemanda escenario=escenarios.get(s);
                for(ProductoPronosticado producto:productos){
                    for(int dia=0;dia<dias;dia++){
                        BigDecimal pronostico=producto.getPronosticosDiarios().get(dia);
                        int preparada=pronostico.multiply(alternativa.getFactorPreparacion())
                                .setScale(0,RoundingMode.HALF_UP).intValueExact();
                        BigDecimal demandaDecimal=pronostico.multiply(BigDecimal.ONE.add(escenario.getDesviacion()));
                        int demanda=demandaDecimal.max(CERO).setScale(0,RoundingMode.HALF_UP).intValueExact();
                        int vendidas=Math.min(preparada,demanda);
                        BigDecimal ingresos=producto.getPrecioVenta().multiply(BigDecimal.valueOf(vendidas));
                        BigDecimal costo=producto.getCostoUnitario().multiply(BigDecimal.valueOf(preparada));
                        BigDecimal utilidad=ingresos.subtract(costo);
                        utilidadTotal=utilidadTotal.add(utilidad);
                        detalles.add(new DetallePagoDecision(alternativa.getId(),escenario.getId(),
                                producto.getProductoId(),producto.getNombre(),dia+1,preparada,
                                demanda,vendidas,ingresos,costo,utilidad));
                    }
                }
                pagos[a][s]=utilidadTotal.setScale(2,RoundingMode.HALF_UP);
            }
        }
        return new ResultadoMatrizPago(alternativas,escenarios,pagos,detalles);
    }

    private void validarProbabilidades(List<EscenarioDemanda> escenarios){
        BigDecimal suma=CERO;
        for(EscenarioDemanda e:escenarios){
            if(e.getProbabilidad()==null || e.getProbabilidad().signum()<0
                    || e.getProbabilidad().compareTo(BigDecimal.ONE)>0)
                throw new IllegalArgumentException("Probabilidad inválida.");
            suma=suma.add(e.getProbabilidad());
        }
        if(suma.subtract(BigDecimal.ONE).abs().compareTo(new BigDecimal("0.00000001"))>0)
            throw new IllegalArgumentException("Las probabilidades de los escenarios deben sumar 1.");
    }
}
