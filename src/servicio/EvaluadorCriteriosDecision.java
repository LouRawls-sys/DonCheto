package servicio;

import Modelo.AlternativaDecision;
import Modelo.EscenarioDemanda;
import Modelo.ResultadoCriterioDecision;
import Modelo.ResultadoMatrizPago;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Criterios clásicos de decisión bajo incertidumbre y riesgo. */
public class EvaluadorCriteriosDecision {
    private static final BigDecimal CERO=BigDecimal.ZERO;

    public List<ResultadoCriterioDecision> evaluar(ResultadoMatrizPago matriz,
            BigDecimal alfa) {
        if(matriz==null) throw new IllegalArgumentException("La matriz es obligatoria.");
        if(alfa==null || alfa.compareTo(CERO)<0 || alfa.compareTo(BigDecimal.ONE)>0)
            throw new IllegalArgumentException("Alfa debe estar entre cero y uno.");
        List<AlternativaDecision> alts=matriz.getAlternativas();
        List<EscenarioDemanda> escs=matriz.getEscenarios();
        if(alts.size()!=3 || escs.size()!=3) throw new IllegalArgumentException("Se requiere matriz 3x3.");

        Map<String,BigDecimal> minimos=new LinkedHashMap<>(), maximos=new LinkedHashMap<>();
        Map<String,BigDecimal> laplace=new LinkedHashMap<>(), hurwicz=new LinkedHashMap<>();
        Map<String,BigDecimal> vme=new LinkedHashMap<>(), arrepentimiento=new LinkedHashMap<>();
        BigDecimal[] maxPorEscenario=new BigDecimal[3];
        for(int s=0;s<3;s++){
            maxPorEscenario[s]=matriz.getPago(0,s);
            for(int a=1;a<3;a++) maxPorEscenario[s]=maxPorEscenario[s].max(matriz.getPago(a,s));
        }
        for(int a=0;a<3;a++){
            String id=alts.get(a).getId();
            BigDecimal min=matriz.getPago(a,0), max=min, suma=CERO, esperado=CERO;
            BigDecimal maxRegret=CERO;
            for(int s=0;s<3;s++){
                BigDecimal pago=matriz.getPago(a,s);
                min=min.min(pago); max=max.max(pago); suma=suma.add(pago);
                esperado=esperado.add(pago.multiply(escs.get(s).getProbabilidad()));
                maxRegret=maxRegret.max(maxPorEscenario[s].subtract(pago));
            }
            minimos.put(id,min); maximos.put(id,max);
            laplace.put(id,suma.divide(new BigDecimal("3"),8,RoundingMode.HALF_UP));
            hurwicz.put(id,alfa.multiply(max).add(BigDecimal.ONE.subtract(alfa).multiply(min)));
            vme.put(id,esperado.setScale(8,RoundingMode.HALF_UP));
            arrepentimiento.put(id,maxRegret);
        }
        List<ResultadoCriterioDecision> r=new ArrayList<>();
        r.add(maximizar("Maximin",minimos));
        r.add(maximizar("Maximax",maximos));
        r.add(maximizar("Laplace",laplace));
        r.add(maximizar("Hurwicz (alfa="+alfa.stripTrailingZeros().toPlainString()+")",hurwicz));
        r.add(minimizar("Savage",arrepentimiento));
        r.add(maximizar("VME",vme));
        return r;
    }

    private ResultadoCriterioDecision maximizar(String nombre,Map<String,BigDecimal> valores){
        BigDecimal mejor=null;
        for(BigDecimal v:valores.values()) mejor=mejor==null?v:mejor.max(v);
        return crear(nombre,valores,mejor,true);
    }
    private ResultadoCriterioDecision minimizar(String nombre,Map<String,BigDecimal> valores){
        BigDecimal mejor=null;
        for(BigDecimal v:valores.values()) mejor=mejor==null?v:mejor.min(v);
        return crear(nombre,valores,mejor,false);
    }
    private ResultadoCriterioDecision crear(String nombre,Map<String,BigDecimal> valores,
            BigDecimal mejor,boolean maximizar){
        List<String> seleccionadas=new ArrayList<>();
        for(Map.Entry<String,BigDecimal> e:valores.entrySet())
            if(e.getValue().compareTo(mejor)==0) seleccionadas.add(e.getKey());
        return new ResultadoCriterioDecision(nombre,valores,seleccionadas);
    }
}
