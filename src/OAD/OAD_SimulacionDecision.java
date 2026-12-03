package OAD;

import Conexion.Conexion;
import Modelo.SimulacionDisponible;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Consulta los periodos de información de demanda registrados en MySQL.
 * El nombre de la clase se conserva para no romper referencias existentes. */
public class OAD_SimulacionDecision {

    public List<SimulacionDisponible> obtenerSimulaciones() throws SQLException {
        String sql = "SELECT id, nombre, fecha_inicio, fecha_fin, origen "
                + "FROM satd_parametros_simulacion ORDER BY id DESC";
        List<SimulacionDisponible> resultado = new ArrayList<>();

        try (Connection cn = Conexion.conectar()) {
            if (cn == null) {
                throw new SQLException("No fue posible conectar con MySQL.");
            }
            try (PreparedStatement ps = cn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new SimulacionDisponible(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDate("fecha_inicio").toLocalDate(),
                            rs.getDate("fecha_fin").toLocalDate(),
                            rs.getString("origen")));
                }
            }
        }
        return resultado;
    }
}
