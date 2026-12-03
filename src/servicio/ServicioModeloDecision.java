package servicio;

import Modelo.AlternativaDecision;
import Modelo.DemandaDiaria;
import Modelo.EscenarioDemanda;
import Modelo.ProductoDecisionCatalogo;
import Modelo.ProductoPronosticado;
import Modelo.ResultadoAnalisisDecision;
import Modelo.ResultadoMatrizPago;
import OAD.OAD_Decision;
import OAD.OAD_Pronostico;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Orquesta datos predictivos, escenarios, matriz económica y criterios de decisión. */
public class ServicioModeloDecision {
    public static final int HORIZONTE_DIAS=7;
    public static final int ENTRENAMIENTO_INICIAL=304;
    private final OAD_Pronostico oadPronostico=new OAD_Pronostico();
    private final OAD_Decision oadDecision=new OAD_Decision();
    private final ServicioEscenariosDemanda servicioEscenarios=new ServicioEscenariosDemanda();
    private final ServicioMatrizPagos servicioMatriz=new ServicioMatrizPagos();
    private final EvaluadorCriteriosDecision evaluador=new EvaluadorCriteriosDecision();

    /**
     * modelo: PMS (promedio móvil simple), PMP (ponderado) o REGRESION.
     * Los precios y costos se toman del catálogo/costos actuales de la BD.
     */
    public ResultadoAnalisisDecision analizar(int simulacionId,String modelo,
            BigDecimal alfa) throws SQLException {
        return analizar(simulacionId,modelo,alfa,java.util.Collections.emptyMap(),
                AlternativaDecision.predeterminadas());
    }

    /** preciosAnalisis y alternativas permiten ajustar el análisis sin alterar el catálogo oficial. */
    public ResultadoAnalisisDecision analizar(int simulacionId,String modelo,
            BigDecimal alfa,Map<Integer,BigDecimal> preciosAnalisis) throws SQLException {
        return analizar(simulacionId,modelo,alfa,preciosAnalisis,
                AlternativaDecision.predeterminadas());
    }

    public ResultadoAnalisisDecision analizar(int simulacionId,String modelo,
            BigDecimal alfa,Map<Integer,BigDecimal> preciosAnalisis,
            List<AlternativaDecision> alternativas) throws SQLException {
        if(simulacionId<=0) throw new IllegalArgumentException("Simulación inválida.");
        if(alternativas==null || alternativas.size()!=3)
            throw new IllegalArgumentException("Se deben proporcionar tres alternativas.");
        if(preciosAnalisis==null) throw new IllegalArgumentException("El mapa de precios no puede ser nulo.");
        Function<List<DemandaDiaria>,List<Double>> predictor=crearPredictor(modelo);
        List<DemandaDiaria> demanda=oadPronostico.obtenerDemandaDiaria(simulacionId);
        if(demanda.isEmpty()) throw new IllegalArgumentException("La simulación no contiene demanda.");

        List<ProductoDecisionCatalogo> catalogo=oadDecision.obtenerCatalogoCostos();
        List<String> faltantes=new ArrayList<>();
        for(ProductoDecisionCatalogo p:catalogo)
            if(!p.tieneCosto()) faltantes.add(p.getNombre());
        if(!faltantes.isEmpty())
            throw new IllegalStateException("No se puede generar una matriz global: faltan costos unitarios para "
                    +String.join(", ",faltantes)+". Capture los costos estimados antes del análisis.");

        Map<Integer,List<DemandaDiaria>> series=new HashMap<>();
        for(DemandaDiaria d:demanda)
            series.computeIfAbsent(d.getProductoId(),k->new ArrayList<>()).add(d);

        List<ProductoPronosticado> productos=new ArrayList<>();
        for(ProductoDecisionCatalogo p:catalogo){
            List<DemandaDiaria> historial=series.get(p.getProductoId());
            if(historial==null || historial.size()<ENTRENAMIENTO_INICIAL+HORIZONTE_DIAS)
                throw new IllegalStateException("Historial insuficiente para pronosticar siete días del producto "
                        +p.getNombre()+".");
            List<Double> pronosticos=predictor.apply(historial);
            if(pronosticos==null || pronosticos.size()<HORIZONTE_DIAS)
                throw new IllegalStateException("El modelo no produjo siete días para "+p.getNombre()+".");
            List<BigDecimal> valores=new ArrayList<>();
            for(int i=0;i<HORIZONTE_DIAS;i++)
                valores.add(BigDecimal.valueOf(Math.max(0,pronosticos.get(i))));
            BigDecimal precio=preciosAnalisis.containsKey(p.getProductoId())
                    ? preciosAnalisis.get(p.getProductoId()) : p.getPrecioVenta();
            if(precio==null || precio.signum()<0)
                throw new IllegalArgumentException("Precio de análisis inválido para "+p.getNombre()+".");
            productos.add(new ProductoPronosticado(p.getProductoId(),p.getNombre(),
                    precio,p.getCostoUnitario(),valores));
        }

        List<EscenarioDemanda> escenarios=servicioEscenarios.generarDesdeWalkForward(
                demanda,predictor,ENTRENAMIENTO_INICIAL,HORIZONTE_DIAS,HORIZONTE_DIAS);
        ResultadoMatrizPago matriz=servicioMatriz.calcular(
                productos,alternativas,escenarios);
        return new ResultadoAnalisisDecision(escenarios,matriz,evaluador.evaluar(matriz,alfa));
    }

    private Function<List<DemandaDiaria>,List<Double>> crearPredictor(String modelo){
        if(modelo==null) throw new IllegalArgumentException("Seleccione un modelo predictivo.");
        switch(modelo.trim().toUpperCase()){
            case "PMS":
            case "PROMEDIO MOVIL SIMPLE":
                return h->new PredictivoPromedioMovil().pronosticar(h,HORIZONTE_DIAS);
            case "PMP":
            case "PROMEDIO MOVIL PONDERADO":
                return h->new PredictivoPromedioPonderado().pronosticar(h,HORIZONTE_DIAS);
            case "REGRESION":
            case "REGRESION MULTIPLE":
                return h->new PredictivoRegresionMultiple().pronosticar(h,HORIZONTE_DIAS);
            default: throw new IllegalArgumentException("Modelo no reconocido: "+modelo);
        }
    }
}
