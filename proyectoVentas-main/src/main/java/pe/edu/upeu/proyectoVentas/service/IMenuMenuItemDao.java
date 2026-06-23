package pe.edu.upeu.proyectoVentas.service;

import pe.edu.upeu.proyectoVentas.dto.MenuMenuItenTO;
import pe.edu.upeu.proyectoVentas.dto.MenuMenuItenTO;

import java.util.List;
import java.util.Map;
import java.util.Properties;

public interface IMenuMenuItemDao {
    List<MenuMenuItenTO> listaAccesos(String perfil, Properties idioma);
    Map<String, String[]> accesosAutorizados(List<MenuMenuItenTO> accesos);
}

