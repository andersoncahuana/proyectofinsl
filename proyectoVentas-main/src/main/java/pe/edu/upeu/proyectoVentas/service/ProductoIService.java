package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.dto.ModeloDataAutocomplet;
import pe.edu.upeu.proyectoVentas.model.Producto;

import java.util.List;

public interface ProductoIService extends ICrudGenericoService<Producto, Long> {
    List<ModeloDataAutocomplet> listAutoCompletProducto(String nombre);
    List<ModeloDataAutocomplet> listAutoCompletProducto();
}

