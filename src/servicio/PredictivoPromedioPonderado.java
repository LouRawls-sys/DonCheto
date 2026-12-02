package servicio;

import Modelo.DemandaDiaria;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Pronostico mediante Promedio Movil Ponderado.
 * Los pesos se asignan de la observacion mas antigua a la mas reciente.
 */
public class PredictivoPromedioPonderado {

    private static final double[] PESOS = {1, 2, 3, 4, 5, 6, 7};
    private static final double SUMA_PESOS = 28.0;

    /**
     * Pronostica de forma recursiva los periodos siguientes.
     * La ventana inicial contiene las ultimas siete observaciones reales.
     */
    public List<Double> pronosticar(
            List<DemandaDiaria> historial,
            int horizonte) {

        validarHistorial(historial, horizonte);

        List<Double> ventana = new ArrayList<>();
        int inicio = historial.size() - PESOS.length;

        for (int i = inicio; i < historial.size(); i++) {
            ventana.add((double) historial.get(i).getUnidadesVendidas());
        }

        List<Double> pronosticos = new ArrayList<>();

        for (int periodo = 0; periodo < horizonte; periodo++) {
            double sumaPonderada = 0.0;

            for (int i = 0; i < PESOS.length; i++) {
                sumaPonderada += ventana.get(i) * PESOS[i];
            }

            double pronostico = sumaPonderada / SUMA_PESOS;
            pronosticos.add(pronostico);

            ventana.remove(0);
            ventana.add(pronostico);
        }

        return pronosticos;
    }

    private void validarHistorial(
            List<DemandaDiaria> historial,
            int horizonte) {

        if (historial == null) {
            throw new IllegalArgumentException("El historial no puede ser nulo.");
        }
        if (horizonte <= 0) {
            throw new IllegalArgumentException("El horizonte debe ser mayor que cero.");
        }
        if (historial.size() < PESOS.length) {
            throw new IllegalArgumentException("Se necesitan al menos siete registros diarios.");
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
                DemandaDiaria anterior = historial.get(i - 1);
                long dias = ChronoUnit.DAYS.between(anterior.getFecha(), actual.getFecha());

                if (dias != 1) {
                    throw new IllegalArgumentException(
                            "Las fechas deben estar ordenadas y ser consecutivas.");
                }
            }
        }
    }
}
