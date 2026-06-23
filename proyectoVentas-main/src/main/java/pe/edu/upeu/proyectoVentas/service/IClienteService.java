package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface IClienteService {
    Cliente registrar(Cliente cliente);
    Cliente actualizar(Cliente cliente);
    List<Cliente> listarTodos();
    Optional<Cliente> buscarPorId(Long id);
    void eliminarPorId(Long id);
}
