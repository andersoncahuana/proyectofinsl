package pe.edu.upeu.proyectoVentas.service.impl;

import pe.edu.upeu.proyectoVentas.model.Cliente;
import pe.edu.upeu.proyectoVentas.repository.ClienteRepository;
import pe.edu.upeu.proyectoVentas.service.IClienteService;

import java.util.List;
import java.util.Optional;

public abstract class ClienteServiceImp implements IClienteService {

    private final ClienteRepository repo;

    public ClienteServiceImp(ClienteRepository repo) {
        this.repo = repo;
    }

    @Override
    public Cliente registrar(Cliente cliente) {
        return repo.save(cliente);
    }

    @Override
    public Cliente actualizar(Cliente cliente) {
        return repo.update(cliente);
    }

    @Override
    public List<Cliente> listarTodos() {
        return repo.findAll();
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public void eliminarPorId(Long id) {
        repo.deleteById(id);
    }

    public boolean existeDni(String text) {
        return false;
    }
}
