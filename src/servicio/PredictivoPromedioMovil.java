/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

/**
 *
 * @author luisg
 */
import java.util.List;
import Modelo.DemandaDiaria;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;


/**
 * Modelo de pronóstico mediante Promedio Móvil Simple.
 *
 * Utiliza las últimas siete observaciones para estimar
 * la demanda de los siguientes periodos.
 */
public class PredictivoPromedioMovil {

    private static final int VENTANA = 7;

    /**
     * Genera pronósticos para los siguientes periodos.
     *
     * @param historial registros diarios de un solo producto,
     *                  ordenados cronológicamente.
     * @param horizonte cantidad de días que se desean pronosticar.
     * @return lista de valores pronosticados.
     */
    public List<Double> pronosticar(
            List<DemandaDiaria> historial,
            int horizonte) {

        if (historial == null) {
            throw new IllegalArgumentException(
                    "El historial no puede ser nulo.");
        }

        if (horizonte <= 0) {
            throw new IllegalArgumentException(
                    "El horizonte debe ser mayor que cero.");
        }

        if (historial.size() < VENTANA) {
            throw new IllegalArgumentException(
                    "Se necesitan al menos siete registros diarios.");
        }

        validarHistorial(historial);

        // Tomamos las últimas siete observaciones reales.
        List<Double> ventana = new ArrayList<>();

        int inicio = historial.size() - VENTANA;

        for (int i = inicio; i < historial.size(); i++) {
            ventana.add(
                    (double) historial.get(i).getUnidadesVendidas()
            );
        }

        List<Double> pronosticos = new ArrayList<>();

        // Generamos los pronósticos de manera recursiva.
        for (int i = 0; i < horizonte; i++) {

            double suma = 0;

            for (double demanda : ventana) {
                suma += demanda;
            }

            double promedio = suma / VENTANA;

            pronosticos.add(promedio);

            // El pronóstico se incorpora a la siguiente ventana.
            ventana.remove(0);
            ventana.add(promedio);
        }

        return pronosticos;
    }

    /**
     * Comprueba que los registros pertenezcan al mismo producto
     * y estén ordenados por días consecutivos.
     */
    private void validarHistorial(
            List<DemandaDiaria> historial) {

        int productoId = historial.get(0).getProductoId();

        for (int i = 0; i < historial.size(); i++) {

            DemandaDiaria registro = historial.get(i);

            if (registro.getProductoId() != productoId) {
                throw new IllegalArgumentException(
                        "El historial contiene diferentes productos.");
            }

            if (registro.getFecha() == null) {
                throw new IllegalArgumentException(
                        "El historial contiene una fecha nula.");
            }

            if (i > 0) {

                DemandaDiaria anterior =
                        historial.get(i - 1);

                long diferencia = ChronoUnit.DAYS.between(
                        anterior.getFecha(),
                        registro.getFecha()
                );

                if (diferencia != 1) {
                    throw new IllegalArgumentException(
                            "Las fechas deben estar ordenadas "
                            + "y ser consecutivas.");
                }
            }
        }
    }
}

