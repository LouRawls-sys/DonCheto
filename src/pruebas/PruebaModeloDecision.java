package pruebas;

import Modelo.AlternativaDecision;
import Modelo.EscenarioDemanda;
import Modelo.ProductoPronosticado;
import Modelo.ResultadoCriterioDecision;
import Modelo.ResultadoMatrizPago;
import servicio.EvaluadorCriteriosDecision;
import servicio.ServicioMatrizPagos;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Prueba matemática independiente: no requiere conexión con MySQL. */
public class PruebaModeloDecision {
    public static void main(String[] args) {
        probarMatrizEsperadaYCriterios();
        probarValidaciones();
        probarEmpates();
        probarDecimales();
        probarCalibracionDeEscenarios();
        System.out.println("\nTodas las pruebas matemáticas independientes finalizaron correctamente.");
    }

    private static void probarMatrizEsperadaYCriterios() {
        ProductoPronosticado producto=new ProductoPronosticado(1,"Producto de prueba",
                new BigDecimal("100"),new BigDecimal("50"),
                Collections.singletonList(new BigDecimal("100")));
        List<EscenarioDemanda> escenarios=Arrays.asList(
            new EscenarioDemanda("E1","Demanda baja",new BigDecimal("-0.20"),new BigDecimal("0.33"),1),
            new EscenarioDemanda("E2","Demanda media",BigDecimal.ZERO,new BigDecimal("0.34"),1),
            new EscenarioDemanda("E3","Demanda alta",new BigDecimal("0.20"),new BigDecimal("0.33"),1));
        ResultadoMatrizPago matriz=new ServicioMatrizPagos().calcular(
                Collections.singletonList(producto),AlternativaDecision.predeterminadas(),escenarios);
        BigDecimal[][] esperado={
            {new BigDecimal("4000"),new BigDecimal("4000"),new BigDecimal("4000")},
            {new BigDecimal("3000"),new BigDecimal("5000"),new BigDecimal("5000")},
            {new BigDecimal("2000"),new BigDecimal("4000"),new BigDecimal("6000")}
        };
        // La prueba de referencia es de una sola jornada; el modelo real agrega siete.
        // Se compara cada celda con la utilidad de la jornada multiplicada por el escenario.
        for(int a=0;a<3;a++) for(int e=0;e<3;e++)
            comprobar(matriz.getPago(a,e).compareTo(esperado[a][e])==0,
                    "Pago esperado "+a+","+e+" = "+esperado[a][e]+", obtenido "+matriz.getPago(a,e));

        List<ResultadoCriterioDecision> criterios=new EvaluadorCriteriosDecision()
                .evaluar(matriz,new BigDecimal("0.6"));
        comprobar(criterios.size()==6,"Deben evaluarse seis criterios.");
        comprobar(criterios.get(0).getAlternativasSeleccionadas().equals(Collections.singletonList("A1")),
                "Maximin debe seleccionar A1.");
        comprobar(criterios.get(1).getAlternativasSeleccionadas().equals(Collections.singletonList("A3")),
                "Maximax debe seleccionar A3.");
        comprobar(criterios.get(2).getAlternativasSeleccionadas().equals(Collections.singletonList("A2")),
                "Laplace debe seleccionar A2.");
        comprobar(criterios.get(3).getAlternativasSeleccionadas().equals(Collections.singletonList("A3")),
                "Hurwicz debe seleccionar A3.");
        comprobar(criterios.get(4).getAlternativasSeleccionadas().equals(Collections.singletonList("A2")),
                "Savage debe seleccionar A2.");
        comprobar(criterios.get(5).getAlternativasSeleccionadas().equals(Collections.singletonList("A2")),
                "VME debe seleccionar A2.");
        System.out.println("Matriz de pagos y seis criterios: OK");
        for(int a=0;a<3;a++)
            System.out.println(AlternativaDecision.predeterminadas().get(a).getId()+" | "
                    +matriz.getPago(a,0)+" | "+matriz.getPago(a,1)+" | "+matriz.getPago(a,2));
        for(ResultadoCriterioDecision c:criterios)
            System.out.println(c.getCriterio()+": "+c.getAlternativasSeleccionadas()+" valores="+c.getValores());
    }

    private static void probarValidaciones() {
        // Demanda cero y pronóstico cero deben producir utilidad cero.
        ProductoPronosticado cero=new ProductoPronosticado(1,"Cero",new BigDecimal("100"),
                new BigDecimal("50"),Collections.singletonList(BigDecimal.ZERO));
        List<EscenarioDemanda> escenarios=Arrays.asList(
            new EscenarioDemanda("E1","Baja",BigDecimal.ZERO,new BigDecimal("0.33"),1),
            new EscenarioDemanda("E2","Media",BigDecimal.ZERO,new BigDecimal("0.34"),1),
            new EscenarioDemanda("E3","Alta",BigDecimal.ZERO,new BigDecimal("0.33"),1));
        ResultadoMatrizPago mz=new ServicioMatrizPagos().calcular(
                Collections.singletonList(cero),AlternativaDecision.predeterminadas(),escenarios);
        for(BigDecimal[] fila:mz.getPagos()) for(BigDecimal p:fila)
            comprobar(p.compareTo(BigDecimal.ZERO)==0,"Pronóstico cero debe generar pagos cero.");

        esperarError(()->new ProductoPronosticado(1,"Costo negativo",BigDecimal.TEN,
                new BigDecimal("-1"),Collections.singletonList(BigDecimal.ONE)),"Costos inválidos");
        esperarError(()->new ProductoPronosticado(1,"Sin costo",BigDecimal.TEN,
                null,Collections.singletonList(BigDecimal.ONE)),"Producto sin costo");
        esperarError(()->new ProductoPronosticado(1,"Precio negativo",new BigDecimal("-1"),
                BigDecimal.ZERO,Collections.singletonList(BigDecimal.ONE)),"Precios inválidos");
        List<EscenarioDemanda> probabilidadesMal=Arrays.asList(
            new EscenarioDemanda("E1","B",BigDecimal.ZERO,new BigDecimal("0.2"),1),
            new EscenarioDemanda("E2","M",BigDecimal.ZERO,new BigDecimal("0.2"),1),
            new EscenarioDemanda("E3","A",BigDecimal.ZERO,new BigDecimal("0.2"),1));
        esperarError(()->new ServicioMatrizPagos().calcular(
                Collections.singletonList(cero),AlternativaDecision.predeterminadas(),probabilidadesMal),
                "Probabilidades inválidas");

        List<EscenarioDemanda> demandaNula=Arrays.asList(
            new EscenarioDemanda("E1","Baja",new BigDecimal("-1"),new BigDecimal("0.33"),1),
            new EscenarioDemanda("E2","Media",new BigDecimal("-1"),new BigDecimal("0.34"),1),
            new EscenarioDemanda("E3","Alta",new BigDecimal("-1"),new BigDecimal("0.33"),1));
        ProductoPronosticado forecast100=new ProductoPronosticado(1,"Demanda nula",
                new BigDecimal("100"),new BigDecimal("50"),Collections.singletonList(new BigDecimal("100")));
        ResultadoMatrizPago demandaCero=new ServicioMatrizPagos().calcular(
                Collections.singletonList(forecast100),AlternativaDecision.predeterminadas(),demandaNula);
        comprobar(demandaCero.getPago(1,0).compareTo(new BigDecimal("-5000"))==0,
                "Demanda cero debe vender cero y conservar el costo de preparación.");
        esperarError(()->new EvaluadorCriteriosDecision().evaluar(mz,new BigDecimal("1.1")),
                "Alfa fuera de rango");
        System.out.println("Demanda cero, pronóstico cero, costos, precios, probabilidades y alfa: OK");
    }

    private static void probarEmpates() {
        List<EscenarioDemanda> escenarios=Arrays.asList(
            new EscenarioDemanda("E1","B",BigDecimal.ZERO,new BigDecimal("0.33"),1),
            new EscenarioDemanda("E2","M",BigDecimal.ZERO,new BigDecimal("0.34"),1),
            new EscenarioDemanda("E3","A",BigDecimal.ZERO,new BigDecimal("0.33"),1));
        ProductoPronosticado p=new ProductoPronosticado(1,"Empate",BigDecimal.ONE,BigDecimal.ZERO,
                Collections.singletonList(BigDecimal.ZERO));
        ResultadoMatrizPago m=new ServicioMatrizPagos().calcular(
                Collections.singletonList(p),AlternativaDecision.predeterminadas(),escenarios);
        List<ResultadoCriterioDecision> r=new EvaluadorCriteriosDecision().evaluar(m,new BigDecimal("0.6"));
        for(ResultadoCriterioDecision c:r)
            comprobar(c.getAlternativasSeleccionadas().size()==3,"Los empates deben conservarse.");
        System.out.println("Empates: OK");
    }

    private static void probarDecimales() {
        ProductoPronosticado p=new ProductoPronosticado(1,"Decimal",
                new BigDecimal("10.25"),new BigDecimal("3.10"),
                Collections.singletonList(new BigDecimal("2")));
        List<EscenarioDemanda> es=Arrays.asList(
            new EscenarioDemanda("E1","B",BigDecimal.ZERO,new BigDecimal("0.33"),1),
            new EscenarioDemanda("E2","M",BigDecimal.ZERO,new BigDecimal("0.34"),1),
            new EscenarioDemanda("E3","A",BigDecimal.ZERO,new BigDecimal("0.33"),1));
        ResultadoMatrizPago m=new ServicioMatrizPagos().calcular(
                Collections.singletonList(p),AlternativaDecision.predeterminadas(),es);
        // A2: 2 vendidas * 10.25 - 2 preparadas * 3.10 = 14.30
        comprobar(m.getPago(1,1).compareTo(new BigDecimal("14.30"))==0,
                "El cálculo monetario decimal debe ser exacto.");
        System.out.println("Valores monetarios decimales: OK");
    }

    private static void probarCalibracionDeEscenarios() {
        List<BigDecimal> errores=Arrays.asList(
                new BigDecimal("-0.50"),new BigDecimal("-0.40"),new BigDecimal("-0.30"),
                new BigDecimal("-0.20"),BigDecimal.ZERO,new BigDecimal("0.10"),
                new BigDecimal("0.20"),new BigDecimal("0.30"),new BigDecimal("0.40"));
        List<EscenarioDemanda> escenarios=new servicio.ServicioEscenariosDemanda()
                .generarDesdeErrores(errores);
        comprobar(escenarios.size()==3,"Deben generarse tres escenarios.");
        comprobar(escenarios.get(0).getDesviacion().compareTo(new BigDecimal("-0.40"))==0,
                "La mediana del tercil bajo debe ser -0.40.");
        comprobar(escenarios.get(1).getDesviacion().compareTo(BigDecimal.ZERO)==0,
                "La mediana del tercil medio debe ser 0.");
        comprobar(escenarios.get(2).getDesviacion().compareTo(new BigDecimal("0.30"))==0,
                "La mediana del tercil alto debe ser 0.30.");
        BigDecimal suma=escenarios.get(0).getProbabilidad()
                .add(escenarios.get(1).getProbabilidad()).add(escenarios.get(2).getProbabilidad());
        comprobar(suma.compareTo(BigDecimal.ONE)==0,"Las probabilidades deben sumar exactamente uno.");
        esperarError(()->new servicio.ServicioEscenariosDemanda()
                .generarDesdeErrores(Arrays.asList(BigDecimal.ZERO,BigDecimal.ONE)),
                "Muestra insuficiente para escenarios");
        System.out.println("Terciles, medianas, probabilidades y muestra insuficiente: OK");
    }

    private static void esperarError(Runnable r,String caso){
        try{r.run();throw new AssertionError(caso+" no fue rechazado.");}
        catch(IllegalArgumentException|IllegalStateException esperado){ }
    }
    private static void comprobar(boolean condicion,String mensaje){
        if(!condicion) throw new AssertionError(mensaje);
    }
}
