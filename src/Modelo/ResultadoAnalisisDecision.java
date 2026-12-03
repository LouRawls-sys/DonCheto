package Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoAnalisisDecision {
    private final List<EscenarioDemanda> escenarios;
    private final ResultadoMatrizPago matriz;
    private final List<ResultadoCriterioDecision> criterios;
    public ResultadoAnalisisDecision(List<EscenarioDemanda> escenarios,
            ResultadoMatrizPago matriz,List<ResultadoCriterioDecision> criterios){
        this.escenarios=Collections.unmodifiableList(new ArrayList<>(escenarios));
        this.matriz=matriz;
        this.criterios=Collections.unmodifiableList(new ArrayList<>(criterios));
    }
    public List<EscenarioDemanda> getEscenarios(){return escenarios;}
    public ResultadoMatrizPago getMatriz(){return matriz;}
    public List<ResultadoCriterioDecision> getCriterios(){return criterios;}
}
