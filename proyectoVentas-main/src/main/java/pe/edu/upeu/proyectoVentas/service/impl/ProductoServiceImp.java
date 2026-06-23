package pe.edu.upeu.proyectoVentas.service.impl;

import pe.edu.upeu.proyectoVentas.model.Producto;
import pe.edu.upeu.proyectoVentas.repository.ProductoRepository;
import pe.edu.upeu.proyectoVentas.service.IProductoService;

import java.util.List;
import java.util.Optional;

public class ProductoServiceImp implements IProductoService {

    private final ProductoRepository repo;

    public ProductoServiceImp(ProductoRepository repo) {
        this.repo = repo;
    }

    @Override
    public Producto registrar(Producto producto) {
        return repo.save(producto);
    }

    @Override
    public Producto actualizar(Producto producto) {
        return repo.update(producto);
    }

    @Override
    public List<Producto> listarTodos() {
        return repo.findAll();
    }

    @Override
    public Optional<Producto> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public void eliminarPorId(Long id) {
        repo.deleteById(id);
    }

    @Override
    public List<Producto> listarStockBajo(int minStock) {
        return repo.findLowStock(minStock);
    }
}
