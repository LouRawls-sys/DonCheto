package Modelo;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ResultadoCriterioDecision {
    private final String criterio;
    private final Map<String,BigDecimal> valores;
    private final List<String> alternativasSeleccionadas;
    public ResultadoCriterioDecision(String criterio, Map<String,BigDecimal> valores,
            List<String> seleccionadas) {
        this.criterio=criterio;
        this.valores=Collections.unmodifiableMap(new LinkedHashMap<>(valores));
        this.alternativasSeleccionadas=Collections.unmodifiableList(new java.util.ArrayList<>(seleccionadas));
    }
    public String getCriterio(){return criterio;}
    public Map<String,BigDecimal> getValores(){return valores;}
    public List<String> getAlternativasSeleccionadas(){return alternativasSeleccionadas;}
}
