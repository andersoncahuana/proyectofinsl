package pe.edu.upeu.proyectoVentas.service.impl;

import pe.edu.upeu.proyectoVentas.model.VentaDetalle;
import pe.edu.upeu.proyectoVentas.repository.ICrudGenericoRepository;
import pe.edu.upeu.proyectoVentas.repository.VentaDetalleRepository;
import pe.edu.upeu.proyectoVentas.service.IVentaDetalleService;

public class VentaDetalleServiceImp extends CrudGenericoServiceImp<VentaDetalle, Long>
        implements IVentaDetalleService {

    private final VentaDetalleRepository repository;

    public VentaDetalleServiceImp(VentaDetalleRepository repository) {
        this.repository = repository;
    }

    @Override
    protected ICrudGenericoRepository<VentaDetalle, Long> getRepo() {
        return repository;
    }
}

