
package pruebas;

import Modelo.DemandaDiaria;
import OAD.OAD_Pronostico;
import servicio.PredictivoPromedioMovil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PruebaModeloPromedioMovil {

    public static void main(String[] args) {

        OAD_Pronostico oad = new OAD_Pronostico();
        PredictivoPromedioMovil modelo = new PredictivoPromedioMovil();

        try {

            // Recuperamos todos los registros.
            List<DemandaDiaria> registros =
                    oad.obtenerDemandaDiaria(1);

            if (registros.isEmpty()) {
                System.out.println("No existen registros.");
                return;
            }

            // Seleccionamos el primer producto.
            int productoId = registros.get(0).getProductoId();

            String nombreProducto =
                    registros.get(0).getNombreProducto();

            // Filtramos su historial.
            List<DemandaDiaria> historial =
                    new ArrayList<>();

            for (DemandaDiaria registro : registros) {

                if (registro.getProductoId() == productoId) {
                    historial.add(registro);
                }
            }

            // Generamos los siete pronósticos.
            List<Double> pronosticos =
                    modelo.pronosticar(historial, 7);

            DemandaDiaria ultimo =
                    historial.get(historial.size() - 1);

            System.out.println(
                    "===== MODELO PROMEDIO MOVIL SIMPLE =====");

            System.out.println(
                    "Producto: " + nombreProducto);

            System.out.println(
                    "Registros utilizados: " + historial.size());

            System.out.println(
                    "\nUltimos siete dias:");

            for (int i = historial.size() - 7;
                    i < historial.size(); i++) {

                DemandaDiaria registro = historial.get(i);

                System.out.println(
                        registro.getFecha()
                        + " | "
                        + registro.getUnidadesVendidas()
                        + " unidades");
            }

            System.out.println("\nPronostico de los siguientes 7 dias:");

            for (int i = 0; i < pronosticos.size(); i++) {

                System.out.printf(
                        "%s | %.2f unidades%n",
                        ultimo.getFecha().plusDays(i + 1),
                        pronosticos.get(i)
                );
            }

            System.out.println(
                    "=========================================");

        } catch (SQLException | IllegalArgumentException e) {

            System.err.println(
                    "Error: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
