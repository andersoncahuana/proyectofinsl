package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.model.VentCarrito;

import java.util.List;

public interface IVentaCarritoService extends ICrudGenericoService<VentCarrito, Long>{
    List<VentCarrito> listaCarritoCliente(String dni);
    void deleteCarAll(String dniruc);
}

