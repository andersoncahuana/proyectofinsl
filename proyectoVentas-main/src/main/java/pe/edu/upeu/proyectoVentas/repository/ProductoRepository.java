package pe.edu.upeu.proyectoVentas.repository;

import pe.edu.upeu.proyectoVentas.model.Producto;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProductoRepository extends AbstractJdbcRepository<Producto, Long> {

    @Override
    protected String getTableName() {
        return "producto";
    }

    @Override
    protected String getPkColumn() {
        return "id";
    }

    public List<Producto> findLowStock(int minStock) {
        return executeQuery("SELECT * FROM producto WHERE stock <= ?", minStock);
    }

    @Override
    protected Producto insert(Connection connection, Producto entity) throws SQLException {
        long id = executeInsertGetKey(connection,
                "INSERT INTO producto(nombre, descripcion, categoria, talla, precio, stock) VALUES(?,?,?,?,?,?)",
                entity.getNombre(),
                entity.getDescripcion(),
                entity.getCategoria(),
                entity.getTalla(),
                entity.getPrecio(),
                entity.getStock()
        );
        entity.setId(id);
        return entity;
    }

    @Override
    public Producto updateRow(Connection connection, Producto entity) throws SQLException {
        executeUpdate(connection,
                "UPDATE producto SET nombre=?, descripcion=?, categoria=?, talla=?, precio=?, stock=? WHERE id=?",
                entity.getNombre(),
                entity.getDescripcion(),
                entity.getCategoria(),
                entity.getTalla(),
                entity.getPrecio(),
                entity.getStock(),
                entity.getId()
        );
        return entity;
    }

    @Override
    protected Producto mapRow(ResultSet rs) throws SQLException {
        return Producto.builder()
                .id(rs.getLong("id"))
                .nombre(rs.getString("nombre"))
                .descripcion(rs.getString("descripcion"))
                .categoria(rs.getString("categoria"))
                .talla(rs.getString("talla"))
                .precio(rs.getDouble("precio"))
                .stock(rs.getInt("stock"))
                .build();
    }
}
