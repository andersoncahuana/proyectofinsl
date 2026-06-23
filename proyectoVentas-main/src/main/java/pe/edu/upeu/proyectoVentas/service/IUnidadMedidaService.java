package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.dto.ComboBoxOption;
import pe.edu.upeu.proyectoVentas.model.UnidMedida;

import java.util.List;

public interface IUnidadMedidaService extends ICrudGenericoService<UnidMedida, Long>{
    List<ComboBoxOption> listarCombobox();
}

