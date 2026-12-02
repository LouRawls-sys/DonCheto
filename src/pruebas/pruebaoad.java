/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package pruebas;

import Modelo.DemandaDiaria;
import OAD.OAD_Pronostico;

import java.sql.SQLException;
import java.util.List;

public class pruebaoad {

    public static void main(String[] args) {

        OAD_Pronostico oad = new OAD_Pronostico();

        try {

            List<DemandaDiaria> registros =
                    oad.obtenerDemandaDiaria(1);

            System.out.println("===== PRUEBA OAD PRONOSTICO =====");

            System.out.println(
                    "Registros recuperados: " + registros.size());

            if (!registros.isEmpty()) {

                System.out.println("\nPrimer registro:");

                DemandaDiaria primero = registros.get(0);

                System.out.println(
                        "Producto: " + primero.getNombreProducto());

                System.out.println(
                        "Fecha: " + primero.getFecha());

                System.out.println(
                        "Unidades: " + primero.getUnidadesVendidas());

                System.out.println("\nÚltimo registro:");

                DemandaDiaria ultimo =
                        registros.get(registros.size() - 1);

                System.out.println(
                        "Producto: " + ultimo.getNombreProducto());

                System.out.println(
                        "Fecha: " + ultimo.getFecha());

                System.out.println(
                        "Unidades: " + ultimo.getUnidadesVendidas());
            }

            System.out.println("===============================");

        } catch (SQLException e) {

            System.err.println(
                    "Error al recuperar la demanda: " + e.getMessage());

            e.printStackTrace();
        }
    }
}

