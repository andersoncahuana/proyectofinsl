package pe.edu.upeu.proyectoVentas.repository;

import pe.edu.upeu.proyectoVentas.model.Usuario;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioRepository extends AbstractJdbcRepository<Usuario, Long> {

    @Override
    protected String getTableName() {
        return "usuario";
    }

    @Override
    protected String getPkColumn() {
        return "id";
    }

    public Optional<Usuario> findByCredenciales(String nombre, String credenciales) {
        return executeQueryOne("SELECT * FROM usuario WHERE nombre = ? AND credenciales = ?", nombre, credenciales);
    }

    @Override
    protected Usuario insert(Connection connection, Usuario entity) throws SQLException {
        long id = executeInsertGetKey(connection,
                "INSERT INTO usuario(nombre, rol, credenciales) VALUES(?,?,?)",
                entity.getNombre(),
                entity.getRol(),
                entity.getCredenciales()
        );
        entity.setId(id);
        return entity;
    }

    @Override
    protected Usuario updateRow(Connection connection, Usuario entity) throws SQLException {
        executeUpdate(connection,
                "UPDATE usuario SET nombre=?, rol=?, credenciales=? WHERE id=?",
                entity.getNombre(),
                entity.getRol(),
                entity.getCredenciales(),
                entity.getId()
        );
        return entity;
    }

    @Override
    protected Usuario mapRow(ResultSet rs) throws SQLException {
        return Usuario.builder()
                .id(rs.getLong("id"))
                .nombre(rs.getString("nombre"))
                .rol(rs.getString("rol"))
                .credenciales(rs.getString("credenciales"))
                .build();
    }
}
