package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.dto.ComboBoxOption;
import pe.edu.upeu.proyectoVentas.model.Marca;

import java.util.List;

public interface IMarcaService extends ICrudGenericoService<Marca, Long>{
    List<ComboBoxOption> listarCombobox();
}

