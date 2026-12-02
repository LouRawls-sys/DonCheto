package servicio;

import Modelo.DemandaDiaria;
import java.time.DayOfWeek;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Regresion lineal multiple por minimos cuadrados ordinarios.
 *
 * Variables independientes:
 * - Tendencia temporal (indice del dia).
 * - Variables dummy para lunes a sabado.
 * El domingo es la categoria de referencia.
 */
public class PredictivoRegresionMultiple {

    private static final int NUM_COEFICIENTES = 8;
    private static final int MINIMO_REGISTROS = 14;

    public List<Double> pronosticar(
            List<DemandaDiaria> historial,
            int horizonte) {

        validarHistorial(historial, horizonte);

        double[][] matrizNormal = new double[NUM_COEFICIENTES][NUM_COEFICIENTES];
        double[] vectorIndependiente = new double[NUM_COEFICIENTES];

        for (int i = 0; i < historial.size(); i++) {
            double[] x = construirVariables(i, historial.get(i).getFecha().getDayOfWeek());
            double y = historial.get(i).getUnidadesVendidas();

            for (int fila = 0; fila < NUM_COEFICIENTES; fila++) {
                vectorIndependiente[fila] += x[fila] * y;

                for (int columna = 0; columna < NUM_COEFICIENTES; columna++) {
                    matrizNormal[fila][columna] += x[fila] * x[columna];
                }
            }
        }

        double[] coeficientes = resolverSistema(matrizNormal, vectorIndependiente);
        List<Double> pronosticos = new ArrayList<>();

        for (int i = 0; i < horizonte; i++) {
            int indiceTemporal = historial.size() + i;
            DayOfWeek dia = historial.get(historial.size() - 1)
                    .getFecha().plusDays(i + 1).getDayOfWeek();

            double[] xFuturo = construirVariables(indiceTemporal, dia);
            double estimacion = 0.0;

            for (int j = 0; j < NUM_COEFICIENTES; j++) {
                estimacion += coeficientes[j] * xFuturo[j];
            }

            // La demanda no puede tomar valores negativos.
            pronosticos.add(Math.max(0.0, estimacion));
        }

        return pronosticos;
    }

    private double[] construirVariables(int indiceTemporal, DayOfWeek dia) {
        double[] x = new double[NUM_COEFICIENTES];
        x[0] = 1.0;                 // Intercepto
        x[1] = indiceTemporal;      // Tendencia

        // Domingo (7) es la categoria base; lunes-sabado usan dummy.
        int numeroDia = dia.getValue();
        if (numeroDia >= 1 && numeroDia <= 6) {
            x[1 + numeroDia] = 1.0;
        }

        return x;
    }

    /**
     * Resuelve A * beta = b mediante eliminacion de Gauss-Jordan
     * con pivoteo parcial para mejorar la estabilidad numerica.
     */
    private double[] resolverSistema(double[][] matriz, double[] vector) {
        int n = vector.length;
        double[][] aumentada = new double[n][n + 1];

        for (int i = 0; i < n; i++) {
            System.arraycopy(matriz[i], 0, aumentada[i], 0, n);
            aumentada[i][n] = vector[i];
        }

        for (int columna = 0; columna < n; columna++) {
            int pivote = columna;

            for (int fila = columna + 1; fila < n; fila++) {
                if (Math.abs(aumentada[fila][columna])
                        > Math.abs(aumentada[pivote][columna])) {
                    pivote = fila;
                }
            }

            if (Math.abs(aumentada[pivote][columna]) < 1.0e-10) {
                throw new IllegalArgumentException(
                        "No fue posible estimar la regresion: matriz singular.");
            }

            double[] temporal = aumentada[columna];
            aumentada[columna] = aumentada[pivote];
            aumentada[pivote] = temporal;

            double divisor = aumentada[columna][columna];
            for (int j = columna; j <= n; j++) {
                aumentada[columna][j] /= divisor;
            }

            for (int fila = 0; fila < n; fila++) {
                if (fila == columna) {
                    continue;
                }

                double factor = aumentada[fila][columna];
                for (int j = columna; j <= n; j++) {
                    aumentada[fila][j] -= factor * aumentada[columna][j];
                }
            }
        }

        double[] solucion = new double[n];
        for (int i = 0; i < n; i++) {
            solucion[i] = aumentada[i][n];
        }
        return solucion;
    }

    private void validarHistorial(List<DemandaDiaria> historial, int horizonte) {
        if (historial == null) {
            throw new IllegalArgumentException("El historial no puede ser nulo.");
        }
        if (horizonte <= 0) {
            throw new IllegalArgumentException("El horizonte debe ser mayor que cero.");
        }
        if (historial.size() < MINIMO_REGISTROS) {
            throw new IllegalArgumentException(
                    "Se necesitan al menos 14 registros diarios para la regresion.");
        }

        int productoId = historial.get(0).getProductoId();

        for (int i = 0; i < historial.size(); i++) {
            DemandaDiaria actual = historial.get(i);

            if (actual.getFecha() == null) {
                throw new IllegalArgumentException("El historial contiene una fecha nula.");
            }
            if (actual.getProductoId() != productoId) {
                throw new IllegalArgumentException("El historial contiene diferentes productos.");
            }
            if (actual.getUnidadesVendidas() < 0) {
                throw new IllegalArgumentException("La demanda no puede ser negativa.");
            }

            if (i > 0) {
                long dias = ChronoUnit.DAYS.between(
                        historial.get(i - 1).getFecha(), actual.getFecha());

                if (dias != 1) {
                    throw new IllegalArgumentException(
                            "Las fechas deben estar ordenadas y ser consecutivas.");
                }
            }
        }
    }
}
