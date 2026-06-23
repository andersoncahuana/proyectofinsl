package pe.edu.upeu.proyectoVentas.service.impl;

import pe.edu.upeu.proyectoVentas.dto.ComboBoxOption;
import pe.edu.upeu.proyectoVentas.model.Marca;
import pe.edu.upeu.proyectoVentas.repository.ICrudGenericoRepository;
import pe.edu.upeu.proyectoVentas.repository.MarcaRepository;
import pe.edu.upeu.proyectoVentas.service.IMarcaService;

import java.util.ArrayList;
import java.util.List;

public class MarcaServiceImp extends CrudGenericoServiceImp<Marca, Long>
        implements IMarcaService {

    private final MarcaRepository marcaRepository;

    public MarcaServiceImp(MarcaRepository marcaRepository) {
        this.marcaRepository = marcaRepository;
    }

    @Override
    protected ICrudGenericoRepository<Marca, Long> getRepo() {
        return marcaRepository;
    }

    @Override
    public List<ComboBoxOption> listarCombobox() {
        List<ComboBoxOption> listar = new ArrayList<>();

        for (Marca m : marcaRepository.findAll()) {
            System.out.println("VER:"+m.getIdMarca());
            ComboBoxOption cb = new ComboBoxOption();
            cb.setKey(String.valueOf(m.getIdMarca()));
            cb.setValue(m.getNombre());
            listar.add(cb);
        }
        return listar;
    }
}

