package OAD;

import Conexion.Conexion;
import Modelo.ProductoDecisionCatalogo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Acceso a catálogo y costos específicos del módulo de decisión. */
public class OAD_Decision {
    public List<ProductoDecisionCatalogo> obtenerCatalogoCostos() throws SQLException {
        String sql="SELECT p.id,p.nombre,p.categoria,p.precio,c.costo_unitario,"
                +"c.actualizado_en,c.observacion "
                +"FROM productos p LEFT JOIN satd_costos_producto c ON c.producto_id=p.id "
                +"WHERE p.activo=1 ORDER BY p.id";
        List<ProductoDecisionCatalogo> lista=new ArrayList<>();
        try(Connection cn=abrirConexion();
            PreparedStatement ps=cn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                Timestamp actualizado=rs.getTimestamp("actualizado_en");
                lista.add(new ProductoDecisionCatalogo(
                        rs.getInt("id"),rs.getString("nombre"),rs.getString("categoria"),
                        rs.getBigDecimal("precio"),rs.getBigDecimal("costo_unitario"),
                        actualizado==null?null:actualizado.toLocalDateTime(),
                        rs.getString("observacion")));
            }
        }
        return lista;
    }

    public void guardarCosto(int productoId, BigDecimal costo, String observacion)
            throws SQLException {
        if(productoId<=0 || costo==null || costo.signum()<0)
            throw new IllegalArgumentException("El producto y un costo mayor o igual a cero son obligatorios.");
        if(observacion==null || observacion.trim().isEmpty())
            throw new IllegalArgumentException("Indique la fuente u observación del costo estimado.");
        String sql="INSERT INTO satd_costos_producto "
                +"(producto_id,costo_unitario,observacion) VALUES (?,?,?) "
                +"ON DUPLICATE KEY UPDATE costo_unitario=VALUES(costo_unitario),"
                +"observacion=VALUES(observacion),actualizado_en=CURRENT_TIMESTAMP";
        try(Connection cn=abrirConexion();PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setInt(1,productoId); ps.setBigDecimal(2,costo.setScale(2,java.math.RoundingMode.HALF_UP));
            ps.setString(3,observacion.trim()); ps.executeUpdate();
        }
    }

    private Connection abrirConexion() throws SQLException {
        Connection cn=Conexion.conectar();
        if(cn==null) throw new SQLException("No fue posible conectar con MySQL.");
        return cn;
    }
}
