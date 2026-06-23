package pe.edu.upeu.proyectoVentas.service.impl;

import pe.edu.upeu.proyectoVentas.model.Usuario;
import pe.edu.upeu.proyectoVentas.repository.UsuarioRepository;
import pe.edu.upeu.proyectoVentas.service.IUsuarioService;

import java.util.List;
import java.util.Optional;

public class UsuarioServiceImp implements IUsuarioService {

    private final UsuarioRepository repo;

    public UsuarioServiceImp(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<Usuario> loginUsuario(String nombre, String credenciales) {
        return repo.findByCredenciales(nombre, credenciales);
    }

    @Override
    public Usuario registrarUsuario(Usuario usuario) {
        return repo.save(usuario);
    }

    @Override
    public Usuario actualizarUsuario(Usuario usuario) {
        return repo.update(usuario);
    }

    @Override
    public List<Usuario> listarTodos() {
        return repo.findAll();
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public void eliminarPorId(Long id) {
        repo.deleteById(id);
    }
}
