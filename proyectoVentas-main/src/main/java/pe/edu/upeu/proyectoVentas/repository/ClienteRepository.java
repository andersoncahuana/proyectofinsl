package pe.edu.upeu.proyectoVentas.repository;

import pe.edu.upeu.proyectoVentas.model.Cliente;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteRepository extends AbstractJdbcRepository<Cliente, Long> {

    @Override
    protected String getTableName() {
        return "cliente";
    }

    @Override
    protected String getPkColumn() {
        return "id";
    }

    @Override
    protected Cliente insert(Connection connection, Cliente entity) throws SQLException {
        long id = executeInsertGetKey(connection,
                "INSERT INTO cliente(nombre, dni, telefono, correo, direccion) VALUES(?,?,?,?,?)",
                entity.getNombre(),
                entity.getDni(),
                entity.getTelefono(),
                entity.getCorreo(),
                entity.getDireccion()
        );
        entity.setId(id);
        return entity;
    }

    @Override
    protected Cliente updateRow(Connection connection, Cliente entity) throws SQLException {
        executeUpdate(connection,
                "UPDATE cliente SET nombre=?, dni=?, telefono=?, correo=?, direccion=? WHERE id=?",
                entity.getNombre(),
                entity.getDni(),
                entity.getTelefono(),
                entity.getCorreo(),
                entity.getDireccion(),
                entity.getId()
        );
        return entity;
    }

    @Override
    protected Cliente mapRow(ResultSet rs) throws SQLException {
        return Cliente.builder()
                .id(rs.getLong("id"))
                .nombre(rs.getString("nombre"))
                .dni(rs.getString("dni"))
                .telefono(rs.getString("telefono"))
                .correo(rs.getString("correo"))
                .direccion(rs.getString("direccion"))
                .build();
    }
}
