package pe.edu.upeu.proyectoVentas.repository;

import pe.edu.upeu.proyectoVentas.model.DetalleVenta;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class DetalleVentaRepository extends AbstractJdbcRepository<DetalleVenta, Long> {

    @Override
    protected String getTableName() {
        return "detalle_venta";
    }

    @Override
    protected String getPkColumn() {
        return "id";
    }

    public List<DetalleVenta> findByVentaId(Long ventaId) {
        return executeQuery("SELECT * FROM detalle_venta WHERE venta_id = ?", ventaId);
    }

    @Override
    public DetalleVenta insert(Connection connection, DetalleVenta entity) throws SQLException {
        long id = executeInsertGetKey(connection,
                "INSERT INTO detalle_venta(venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES(?,?,?,?,?)",
                entity.getVentaId(),
                entity.getProductoId(),
                entity.getCantidad(),
                entity.getPrecioUnitario(),
                entity.getSubtotal()
        );
        entity.setId(id);
        return entity;
    }

    @Override
    protected DetalleVenta updateRow(Connection connection, DetalleVenta entity) throws SQLException {
        executeUpdate(connection,
                "UPDATE detalle_venta SET venta_id=?, producto_id=?, cantidad=?, precio_unitario=?, subtotal=? WHERE id=?",
                entity.getVentaId(),
                entity.getProductoId(),
                entity.getCantidad(),
                entity.getPrecioUnitario(),
                entity.getSubtotal(),
                entity.getId()
        );
        return entity;
    }

    @Override
    protected DetalleVenta mapRow(ResultSet rs) throws SQLException {
        return DetalleVenta.builder()
                .id(rs.getLong("id"))
                .ventaId(rs.getLong("venta_id"))
                .productoId(rs.getLong("producto_id"))
                .cantidad(rs.getInt("cantidad"))
                .precioUnitario(rs.getDouble("precio_unitario"))
                .subtotal(rs.getDouble("subtotal"))
                .build();
    }
}
