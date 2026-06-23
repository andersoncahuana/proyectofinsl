package pe.edu.upeu.proyectoVentas.repository;

import pe.edu.upeu.proyectoVentas.model.Venta;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class VentaRepository extends AbstractJdbcRepository<Venta, Long> {

    @Override
    protected String getTableName() {
        return "venta";
    }

    @Override
    protected String getPkColumn() {
        return "id";
    }

    @Override
    public Venta insert(Connection connection, Venta entity) throws SQLException {
        long id = executeInsertGetKey(connection,
                "INSERT INTO venta(fecha, comprobante, total, cliente_id, usuario_id) VALUES(?,?,?,?,?)",
                Timestamp.valueOf(entity.getFecha()),
                entity.getComprobante(),
                entity.getTotal(),
                entity.getClienteId(),
                entity.getUsuarioId()
        );
        entity.setId(id);
        return entity;
    }

    @Override
    protected Venta updateRow(Connection connection, Venta entity) throws SQLException {
        executeUpdate(connection,
                "UPDATE venta SET fecha=?, comprobante=?, total=?, cliente_id=?, usuario_id=? WHERE id=?",
                Timestamp.valueOf(entity.getFecha()),
                entity.getComprobante(),
                entity.getTotal(),
                entity.getClienteId(),
                entity.getUsuarioId(),
                entity.getId()
        );
        return entity;
    }

    @Override
    protected Venta mapRow(ResultSet rs) throws SQLException {
        return Venta.builder()
                .id(rs.getLong("id"))
                .fecha(rs.getTimestamp("fecha").toLocalDateTime())
                .comprobante(rs.getString("comprobante"))
                .total(rs.getDouble("total"))
                .clienteId(rs.getLong("cliente_id"))
                .usuarioId(rs.getLong("usuario_id"))
                .build();
    }
}
