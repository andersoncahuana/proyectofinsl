package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface IUsuarioService {
    Optional<Usuario> loginUsuario(String nombre, String credenciales);
    Usuario registrarUsuario(Usuario usuario);
    Usuario actualizarUsuario(Usuario usuario);
    List<Usuario> listarTodos();
    Optional<Usuario> buscarPorId(Long id);
    void eliminarPorId(Long id);
}
