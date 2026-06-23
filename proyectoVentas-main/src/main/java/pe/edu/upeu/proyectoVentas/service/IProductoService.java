package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.model.Producto;
import java.util.List;
import java.util.Optional;

public interface IProductoService {
    Producto registrar(Producto producto);
    Producto actualizar(Producto producto);
    List<Producto> listarTodos();
    Optional<Producto> buscarPorId(Long id);
    void eliminarPorId(Long id);
    List<Producto> listarStockBajo(int minStock);
}
