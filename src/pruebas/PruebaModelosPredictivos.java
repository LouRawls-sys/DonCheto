package pruebas;

import Modelo.DemandaDiaria;
import OAD.OAD_Pronostico;
import servicio.EvaluadorModelosPredictivos;
import servicio.EvaluadorModelosPredictivos.ResultadoEvaluacion;
import servicio.PredictivoPromedioMovil;
import servicio.PredictivoPromedioPonderado;
import servicio.PredictivoRegresionMultiple;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Prueba de los tres modelos y su evaluacion temporal.
 */
public class PruebaModelosPredictivos {

    private static final int SIMULACION_ID = 1;
    private static final int HORIZONTE = 7;

    public static void main(String[] args) {
        OAD_Pronostico oad = new OAD_Pronostico();

        try {
            List<DemandaDiaria> registros =
                    oad.obtenerDemandaDiaria(SIMULACION_ID);

            if (registros.isEmpty()) {
                System.out.println("No existen registros de demanda.");
                return;
            }

            List<DemandaDiaria> historial = obtenerHistorialPrimerProducto(registros);
            ejecutarPruebas(historial);

        } catch (SQLException | IllegalArgumentException ex) {
            System.err.println("Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private static List<DemandaDiaria> obtenerHistorialPrimerProducto(
            List<DemandaDiaria> registros) {

        int productoId = registros.get(0).getProductoId();
        List<DemandaDiaria> historial = new ArrayList<>();

        for (DemandaDiaria registro : registros) {
            if (registro.getProductoId() == productoId) {
                historial.add(registro);
            }
        }

        return historial;
    }

    private static void ejecutarPruebas(List<DemandaDiaria> historial) {
        PredictivoPromedioMovil pms = new PredictivoPromedioMovil();
        PredictivoPromedioPonderado pmp = new PredictivoPromedioPonderado();
        PredictivoRegresionMultiple regresion = new PredictivoRegresionMultiple();

        imprimirPronostico("PROMEDIO MOVIL SIMPLE",
                historial, pms.pronosticar(historial, HORIZONTE));
        imprimirPronostico("PROMEDIO MOVIL PONDERADO",
                historial, pmp.pronosticar(historial, HORIZONTE));
        imprimirPronostico("REGRESION LINEAL MULTIPLE",
                historial, regresion.pronosticar(historial, HORIZONTE));

        evaluarModelos(historial);
    }

    private static void imprimirPronostico(
            String nombreModelo,
            List<DemandaDiaria> historial,
            List<Double> pronosticos) {

        DemandaDiaria ultimo = historial.get(historial.size() - 1);

        System.out.println("\n===== " + nombreModelo + " =====");
        System.out.println("Producto: " + ultimo.getNombreProducto());
        System.out.println("Registros utilizados: " + historial.size());
        System.out.println("Pronostico de los siguientes " + pronosticos.size() + " dias:");

        for (int i = 0; i < pronosticos.size(); i++) {
            System.out.printf("%s | %.2f unidades%n",
                    ultimo.getFecha().plusDays(i + 1),
                    pronosticos.get(i));
        }
    }

    private static void evaluarModelos(List<DemandaDiaria> historial) {
        EvaluadorModelosPredictivos evaluador =
                new EvaluadorModelosPredictivos();

        System.out.println("\n===== EVALUACION TEMPORAL (WALK-FORWARD) =====");
        System.out.println("Entrenamiento inicial: 304 dias (enero-octubre).");
        System.out.println("Evaluacion: bloques de 7 dias durante noviembre-diciembre.");

        imprimirMetricas("Promedio movil simple",
                evaluador.evaluarPromedioMovilSimple(historial));
        imprimirMetricas("Promedio movil ponderado",
                evaluador.evaluarPromedioMovilPonderado(historial));
        imprimirMetricas("Regresion lineal multiple",
                evaluador.evaluarRegresionMultiple(historial));
    }

    private static void imprimirMetricas(
            String nombre,
            ResultadoEvaluacion resultado) {

        System.out.println("\n" + nombre);
        System.out.printf("MAE:  %.4f unidades%n", resultado.getMae());

        if (Double.isNaN(resultado.getMape())) {
            System.out.println("MAPE: No calculable (sin valores reales positivos).");
        } else {
            System.out.printf("MAPE: %.2f%%%n", resultado.getMape());
        }

        if (Double.isNaN(resultado.getWape())) {
            System.out.println("WAPE: No calculable (demanda real total igual a cero).");
        } else {
            System.out.printf("WAPE: %.2f%%%n", resultado.getWape());
        }

        System.out.println("Observaciones evaluadas: "
                + resultado.getObservacionesEvaluadas());
        System.out.println("Bloques evaluados: " + resultado.getBloquesEvaluados());
    }
}
