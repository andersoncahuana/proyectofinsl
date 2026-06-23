package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.dto.ComboBoxOption;
import pe.edu.upeu.proyectoVentas.model.Categoria;

import java.util.List;

public interface ICategoriaService extends ICrudGenericoService<Categoria, Long>{
     List<ComboBoxOption> listarCombobox();
}

