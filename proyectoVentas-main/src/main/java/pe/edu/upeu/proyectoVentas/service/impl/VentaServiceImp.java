package pe.edu.upeu.proyectoVentas.service.impl;

import pe.edu.upeu.proyectoVentas.config.DatabaseConnection;
import pe.edu.upeu.proyectoVentas.model.DetalleVenta;
import pe.edu.upeu.proyectoVentas.model.Producto;
import pe.edu.upeu.proyectoVentas.model.Venta;
import pe.edu.upeu.proyectoVentas.repository.DetalleVentaRepository;
import pe.edu.upeu.proyectoVentas.repository.ProductoRepository;
import pe.edu.upeu.proyectoVentas.repository.VentaRepository;
import pe.edu.upeu.proyectoVentas.service.IVentaService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VentaServiceImp implements IVentaService {

    private final VentaRepository ventaRepo;
    private final DetalleVentaRepository detalleRepo;
    private final ProductoRepository prodRepo;

    public VentaServiceImp(VentaRepository ventaRepo, DetalleVentaRepository detalleRepo, ProductoRepository prodRepo) {
        this.ventaRepo = ventaRepo;
        this.detalleRepo = detalleRepo;
        this.prodRepo = prodRepo;
    }

    @Override
    public Venta realizarVenta(Venta venta, List<DetalleVenta> detalles) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try {
            conn.setAutoCommit(false);

            // Insertar Venta
            Venta guardada = ventaRepo.insert(conn, venta);

            // Insertar Detalles y actualizar Stock
            for (DetalleVenta det : detalles) {
                det.setVentaId(guardada.getId());
                detalleRepo.insert(conn, det);

                // Disminuir Stock
                Producto prod = prodRepo.findById(det.getProductoId())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: ID " + det.getProductoId()));

                if (prod.getStock() < det.getCantidad()) {
                    throw new RuntimeException("Stock insuficiente para: " + prod.getNombre() + " (Disponibles: " + prod.getStock() + ")");
                }

                prod.setStock(prod.getStock() - det.getCantidad());
                // Hacemos el update usando la misma conexion para mantener la transaccion
                // Como updateRow es protected, usaremos el metodo publico update que abre otra,
                // pero para mantener consistencia transaccional, actualizaremos a traves del metodo publico que definiremos en ProductoRepository.
                prodRepo.updateRow(conn, prod); 
            }

            conn.commit();
            conn.setAutoCommit(true);
            return guardada;
        } catch (Exception e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Error al registrar la venta: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Venta> listarVentas() {
        return ventaRepo.findAll();
    }

    @Override
    public List<DetalleVenta> listarDetallesPorVentaId(Long ventaId) {
        return detalleRepo.findByVentaId(ventaId);
    }

    @Override
    public Optional<Venta> buscarPorId(Long id) {
        return ventaRepo.findById(id);
    }

    @Override
    public double calcularVentasTotales() {
        List<Venta> ventas = ventaRepo.findAll();
        return ventas.stream().mapToDouble(Venta::getTotal).sum();
    }
}
