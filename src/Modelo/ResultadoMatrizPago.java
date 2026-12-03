package Modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoMatrizPago {
    private final List<AlternativaDecision> alternativas;
    private final List<EscenarioDemanda> escenarios;
    private final BigDecimal[][] pagos;
    private final List<DetallePagoDecision> detalles;

    public ResultadoMatrizPago(List<AlternativaDecision> alternativas,
            List<EscenarioDemanda> escenarios, BigDecimal[][] pagos,
            List<DetallePagoDecision> detalles) {
        this.alternativas=Collections.unmodifiableList(new ArrayList<>(alternativas));
        this.escenarios=Collections.unmodifiableList(new ArrayList<>(escenarios));
        this.pagos=new BigDecimal[pagos.length][];
        for(int i=0;i<pagos.length;i++) this.pagos[i]=pagos[i].clone();
        this.detalles=Collections.unmodifiableList(new ArrayList<>(detalles));
    }
    public List<AlternativaDecision> getAlternativas(){return alternativas;}
    public List<EscenarioDemanda> getEscenarios(){return escenarios;}
    public BigDecimal getPago(int alternativa, int escenario){return pagos[alternativa][escenario];}
    public BigDecimal[][] getPagos(){
        BigDecimal[][] copia=new BigDecimal[pagos.length][];
        for(int i=0;i<pagos.length;i++) copia[i]=pagos[i].clone();
        return copia;
    }
    public List<DetallePagoDecision> getDetalles(){return detalles;}
    public List<DetallePagoDecision> getDetalles(String alternativaId,String escenarioId){
        List<DetallePagoDecision> r=new ArrayList<>();
        for(DetallePagoDecision d:detalles)
            if(d.getAlternativaId().equals(alternativaId)&&d.getEscenarioId().equals(escenarioId)) r.add(d);
        return r;
    }
}
