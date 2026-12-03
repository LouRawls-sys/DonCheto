package servicio;

import Modelo.DemandaDiaria;
import Modelo.EscenarioDemanda;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Calibra escenarios con errores porcentuales firmados de validación walk-forward.
 * Error = (real - pronóstico) / pronóstico. No utiliza errores de entrenamiento.
 */
public class ServicioEscenariosDemanda {
    public static final int MINIMO_ERRORES = 9;

    public List<EscenarioDemanda> generarDesdeErrores(List<BigDecimal> errores) {
        if (errores == null || errores.size() < MINIMO_ERRORES)
            throw new IllegalArgumentException("Se requieren al menos " + MINIMO_ERRORES
                    + " errores porcentuales fuera de muestra para estimar terciles.");
        List<BigDecimal> ordenados = new ArrayList<>();
        for (BigDecimal e : errores) {
            if (e == null) throw new IllegalArgumentException("La muestra contiene un error nulo.");
            ordenados.add(e);
        }
        Collections.sort(ordenados);
        int n=ordenados.size();
        int corte1=n/3, corte2=(2*n)/3;
        List<List<BigDecimal>> grupos=java.util.Arrays.asList(
                ordenados.subList(0,corte1),
                ordenados.subList(corte1,corte2),
                ordenados.subList(corte2,n));
        String[] ids={"E1","E2","E3"};
        String[] nombres={"Demanda baja","Demanda media","Demanda alta"};
        List<EscenarioDemanda> resultado=new ArrayList<>();
        for(int i=0;i<3;i++){
            List<BigDecimal> g=grupos.get(i);
            BigDecimal mediana=mediana(g);
            BigDecimal prob=BigDecimal.valueOf(g.size()).divide(BigDecimal.valueOf(n),10,RoundingMode.HALF_UP);
            resultado.add(new EscenarioDemanda(ids[i],nombres[i],mediana,prob,g.size()));
        }
        // Ajuste de redondeo en la última probabilidad para que la suma sea exactamente uno.
        BigDecimal suma=resultado.get(0).getProbabilidad().add(resultado.get(1).getProbabilidad());
        EscenarioDemanda ultimo=resultado.get(2);
        resultado.set(2,new EscenarioDemanda("E3","Demanda alta",ultimo.getDesviacion(),
                BigDecimal.ONE.subtract(suma),ultimo.getObservaciones()));
        return resultado;
    }

    /**
     * Calcula errores por producto con ventanas temporales sin fuga de información.
     * Los historiales deben venir completos, ordenados y con un solo producto por serie.
     */
    public List<BigDecimal> obtenerErroresWalkForward(
            List<DemandaDiaria> todos,
            Function<List<DemandaDiaria>,List<Double>> predictor,
            int registrosIniciales, int horizonte, int paso) {
        if(todos==null || todos.isEmpty() || predictor==null)
            throw new IllegalArgumentException("Se requiere historial y predictor.");
        if(registrosIniciales<1 || horizonte<1 || paso<1)
            throw new IllegalArgumentException("Parámetros walk-forward inválidos.");
        Map<Integer,List<DemandaDiaria>> porProducto=new TreeMap<>();
        for(DemandaDiaria d:todos){
            if(d==null || d.getFecha()==null || d.getUnidadesVendidas()<0)
                throw new IllegalArgumentException("El historial contiene datos inválidos.");
            porProducto.computeIfAbsent(d.getProductoId(),k->new ArrayList<>()).add(d);
        }
        List<BigDecimal> errores=new ArrayList<>();
        for(List<DemandaDiaria> serie:porProducto.values()){
            serie.sort(Comparator.comparing(DemandaDiaria::getFecha));
            for(int i=1;i<serie.size();i++){
                if(ChronoUnit.DAYS.between(serie.get(i-1).getFecha(),serie.get(i).getFecha())!=1)
                    throw new IllegalArgumentException("El historial del producto "+serie.get(0).getProductoId()
                            +" tiene fechas faltantes o no consecutivas.");
            }
            if(serie.size()<=registrosIniciales) continue;
            for(int origen=registrosIniciales; origen+horizonte<=serie.size(); origen+=paso){
                List<DemandaDiaria> entrenamiento=new ArrayList<>(serie.subList(0,origen));
                List<Double> predicciones=predictor.apply(entrenamiento);
                if(predicciones==null || predicciones.size()<horizonte)
                    throw new IllegalArgumentException("El predictor no devolvió siete pronósticos.");
                for(int j=0;j<horizonte;j++){
                    Double pronosticoObjeto=predicciones.get(j);
                    if(pronosticoObjeto==null)
                        throw new IllegalArgumentException("El predictor devolvió un pronóstico nulo.");
                    double pronostico=pronosticoObjeto;
                    double real=serie.get(origen+j).getUnidadesVendidas();
                    if(!Double.isFinite(pronostico) || pronostico<0)
                        throw new IllegalArgumentException("El predictor devolvió un valor inválido.");
                    // No existe error porcentual definido cuando el denominador es cero.
                    if(pronostico==0.0) continue;
                    BigDecimal error=BigDecimal.valueOf(real)
                            .subtract(BigDecimal.valueOf(pronostico))
                            .divide(BigDecimal.valueOf(pronostico),12,RoundingMode.HALF_UP);
                    errores.add(error);
                }
            }
        }
        if(errores.size()<MINIMO_ERRORES)
            throw new IllegalArgumentException("Solo se obtuvieron "+errores.size()
                    +" errores porcentuales válidos fuera de muestra; se requieren al menos "
                    +MINIMO_ERRORES+". Revise el historial, el modelo y los pronósticos cero.");
        return errores;
    }

    public List<EscenarioDemanda> generarDesdeWalkForward(List<DemandaDiaria> historial,
            Function<List<DemandaDiaria>,List<Double>> predictor,
            int registrosIniciales,int horizonte,int paso) {
        return generarDesdeErrores(obtenerErroresWalkForward(
                historial,predictor,registrosIniciales,horizonte,paso));
    }

    private BigDecimal mediana(List<BigDecimal> valores){
        int n=valores.size();
        if(n%2==1) return valores.get(n/2);
        return valores.get(n/2-1).add(valores.get(n/2))
                .divide(new BigDecimal("2"),12,RoundingMode.HALF_UP);
    }
}
