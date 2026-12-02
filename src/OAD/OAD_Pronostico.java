/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package OAD;

import Modelo.DemandaDiaria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Conexion.Conexion;

/**
 *
 * @author luisg
 */
public class OAD_Pronostico {

    private Connection abrirConexion() throws SQLException {

        Connection cn = Conexion.conectar();

        if (cn == null) {
            throw new SQLException("No fue posible establecer la conexión con MySQL.");
        }

        return cn;
    }
    
   
    public List<DemandaDiaria> obtenerDemandaDiaria(
            int simulacionId) throws SQLException {

        String sql = "SELECT "
                + "d.producto_id, "
                + "p.nombre AS nombre_producto, "
                + "p.categoria, "
                + "d.fecha, "
                + "d.unidades_vendidas "
                + "FROM satd_hechos_demanda d "
                + "INNER JOIN productos p "
                + "ON p.id = d.producto_id "
                + "WHERE d.simulacion_id = ? "
                + "ORDER BY d.producto_id ASC, d.fecha ASC";

        return consultarDemanda(sql, simulacionId, null);
    }

    /**
     * Obtiene la demanda diaria de un producto específico.
     */
    public List<DemandaDiaria> obtenerDemandaDiariaPorProducto(
            int simulacionId, int productoId) throws SQLException {

        String sql = "SELECT "
                + "d.producto_id, "
                + "p.nombre AS nombre_producto, "
                + "p.categoria, "
                + "d.fecha, "
                + "d.unidades_vendidas "
                + "FROM satd_hechos_demanda d "
                + "INNER JOIN productos p "
                + "ON p.id = d.producto_id "
                + "WHERE d.simulacion_id = ? "
                + "AND d.producto_id = ? "
                + "ORDER BY d.fecha ASC";

        return consultarDemanda(sql, simulacionId, productoId);
    }

    /**
     * Ejecuta las consultas y convierte cada fila
     * de MySQL en un objeto RegistroDemandaDiario.
     */
    private List<DemandaDiaria> consultarDemanda(
            String sql,
            int simulacionId,
            Integer productoId) throws SQLException {

        List<DemandaDiaria> lista = new ArrayList<>();

        try (Connection cn = abrirConexion();
             PreparedStatement pst = cn.prepareStatement(sql)) {

            pst.setInt(1, simulacionId);

            if (productoId != null) {
                pst.setInt(2, productoId);
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    java.sql.Date fechaSQL = rs.getDate("fecha");

                    if (fechaSQL == null) {
                        throw new SQLException(
                                "Se encontró un registro sin fecha.");
                    }

                    DemandaDiaria registro =
                            new DemandaDiaria(
                                    rs.getInt("producto_id"),
                                    rs.getString("nombre_producto"),
                                    rs.getString("categoria"),
                                    fechaSQL.toLocalDate(),
                                    rs.getInt("unidades_vendidas")
                            );

                    lista.add(registro);
                }
            }
        }

        return lista;
    }

    /**
     * Establece la conexión con la base de datos.
     */
    
}
