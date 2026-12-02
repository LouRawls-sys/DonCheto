package servicio;

import Modelo.DemandaDiaria;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Evaluacion temporal walk-forward para comparar modelos predictivos.
 * En cada iteracion el modelo solo recibe observaciones anteriores
 * al bloque que se va a evaluar.
 */
public class EvaluadorModelosPredictivos {

    public ResultadoEvaluacion evaluar(
            List<DemandaDiaria> historial,
            Function<List<DemandaDiaria>, List<Double>> predictor,
            int registrosIniciales,
            int horizonte,
            int paso) {

        validarParametros(historial, predictor, registrosIniciales, horizonte, paso);

        double sumaErrorAbsoluto = 0.0;
        double sumaErrorPorcentual = 0.0;
        double sumaDemandaReal = 0.0;
        int cantidadErrores = 0;
        int cantidadPorcentajes = 0;
        int bloquesEvaluados = 0;

        for (int origen = registrosIniciales;
                origen + horizonte <= historial.size();
                origen += paso) {

            List<DemandaDiaria> entrenamiento =
                    new ArrayList<>(historial.subList(0, origen));

            List<Double> pronosticos = predictor.apply(entrenamiento);

            if (pronosticos == null || pronosticos.size() < horizonte) {
                throw new IllegalArgumentException(
                        "El predictor no devolvio suficientes pronosticos.");
            }

            for (int i = 0; i < horizonte; i++) {
                double real = historial.get(origen + i).getUnidadesVendidas();
                double estimado = pronosticos.get(i);

                if (!Double.isFinite(estimado)) {
                    throw new IllegalArgumentException(
                            "El predictor devolvio un valor no numerico.");
                }

                double error = Math.abs(real - estimado);
                sumaErrorAbsoluto += error;
                sumaDemandaReal += real;
                cantidadErrores++;

                if (real > 0.0) {
                    sumaErrorPorcentual += error / real;
                    cantidadPorcentajes++;
                }
            }

            bloquesEvaluados++;
        }

        if (cantidadErrores == 0) {
            throw new IllegalArgumentException(
                    "No hay bloques completos para evaluar con esos parametros.");
        }

        double mae = sumaErrorAbsoluto / cantidadErrores;
        double mape = cantidadPorcentajes == 0
                ? Double.NaN
                : (sumaErrorPorcentual / cantidadPorcentajes) * 100.0;
        double wape = sumaDemandaReal == 0.0
                ? Double.NaN
                : (sumaErrorAbsoluto / sumaDemandaReal) * 100.0;

        return new ResultadoEvaluacion(
                mae, mape, wape, cantidadErrores, bloquesEvaluados);
    }

    /**
     * Configuracion sugerida para datos diarios de 2025:
     * 304 registros de entrenamiento iniciales (enero-octubre),
     * bloques de siete dias y avance de siete dias.
     */
    public ResultadoEvaluacion evaluarPromedioMovilSimple(
            List<DemandaDiaria> historial) {
        PredictivoPromedioMovil modelo = new PredictivoPromedioMovil();
        return evaluar(historial,
                datos -> modelo.pronosticar(datos, 7), 304, 7, 7);
    }

    public ResultadoEvaluacion evaluarPromedioMovilPonderado(
            List<DemandaDiaria> historial) {
        PredictivoPromedioPonderado modelo = new PredictivoPromedioPonderado();
        return evaluar(historial,
                datos -> modelo.pronosticar(datos, 7), 304, 7, 7);
    }

    public ResultadoEvaluacion evaluarRegresionMultiple(
            List<DemandaDiaria> historial) {
        PredictivoRegresionMultiple modelo = new PredictivoRegresionMultiple();
        return evaluar(historial,
                datos -> modelo.pronosticar(datos, 7), 304, 7, 7);
    }

    private void validarParametros(
            List<DemandaDiaria> historial,
            Function<List<DemandaDiaria>, List<Double>> predictor,
            int registrosIniciales,
            int horizonte,
            int paso) {

        if (historial == null || predictor == null) {
            throw new IllegalArgumentException(
                    "El historial y el predictor son obligatorios.");
        }
        if (horizonte <= 0 || paso <= 0) {
            throw new IllegalArgumentException(
                    "El horizonte y el paso deben ser mayores que cero.");
        }
        if (registrosIniciales < 1 || registrosIniciales >= historial.size()) {
            throw new IllegalArgumentException(
                    "La cantidad inicial de entrenamiento no es valida.");
        }

        int productoId = historial.get(0).getProductoId();

        for (int i = 0; i < historial.size(); i++) {
            DemandaDiaria actual = historial.get(i);

            if (actual.getFecha() == null
                    || actual.getProductoId() != productoId
                    || actual.getUnidadesVendidas() < 0) {
                throw new IllegalArgumentException(
                        "El historial contiene datos invalidos o mas de un producto.");
            }

            if (i > 0) {
                long dias = ChronoUnit.DAYS.between(
                        historial.get(i - 1).getFecha(), actual.getFecha());

                if (dias != 1) {
                    throw new IllegalArgumentException(
                            "La evaluacion requiere fechas diarias consecutivas y ordenadas.");
                }
            }
        }
    }

    public static class ResultadoEvaluacion {

        private final double mae;
        private final double mape;
        private final double wape;
        private final int observacionesEvaluadas;
        private final int bloquesEvaluados;

        public ResultadoEvaluacion(
                double mae,
                double mape,
                double wape,
                int observacionesEvaluadas,
                int bloquesEvaluados) {
            this.mae = mae;
            this.mape = mape;
            this.wape = wape;
            this.observacionesEvaluadas = observacionesEvaluadas;
            this.bloquesEvaluados = bloquesEvaluados;
        }

        public double getMae() {
            return mae;
        }

        public double getMape() {
            return mape;
        }

        public double getWape() {
            return wape;
        }

        public int getObservacionesEvaluadas() {
            return observacionesEvaluadas;
        }

        public int getBloquesEvaluados() {
            return bloquesEvaluados;
        }
    }
}
