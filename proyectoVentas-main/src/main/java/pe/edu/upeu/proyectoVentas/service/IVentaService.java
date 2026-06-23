package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.model.Venta;
import pe.edu.upeu.proyectoVentas.model.DetalleVenta;

import java.util.List;
import java.util.Optional;

public interface IVentaService {
    Venta realizarVenta(Venta venta, List<DetalleVenta> detalles);
    List<Venta> listarVentas();
    List<DetalleVenta> listarDetallesPorVentaId(Long ventaId);
    Optional<Venta> buscarPorId(Long id);
    double calcularVentasTotales();
}
