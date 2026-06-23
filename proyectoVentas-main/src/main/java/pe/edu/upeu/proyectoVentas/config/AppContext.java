package pe.edu.upeu.proyectoVentas.config;

import pe.edu.upeu.proyectoVentas.controller.*;
import pe.edu.upeu.proyectoVentas.repository.*;
import pe.edu.upeu.proyectoVentas.service.*;
import pe.edu.upeu.proyectoVentas.service.impl.*;

import java.util.HashMap;
import java.util.Map;

public class AppContext {

    private static AppContext instance;
    private final Map<Class<?>, Object> contenedor = new HashMap<>();

    public static synchronized AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    private AppContext() {
        registrarRepositorios();
        registrarServicios();
        registrarControladores();
    }

    private void registrarRepositorios() {
        registrar(UsuarioRepository.class, new UsuarioRepository());
        registrar(ClienteRepository.class, new ClienteRepository());
        registrar(ProductoRepository.class, new ProductoRepository());
        registrar(VentaRepository.class, new VentaRepository());
        registrar(DetalleVentaRepository.class, new DetalleVentaRepository());
    }

    private void registrarServicios() {
        registrar(IUsuarioService.class, new UsuarioServiceImp(getBean(UsuarioRepository.class)));
        registrar(IClienteService.class, new ClienteServiceImp(getBean(ClienteRepository.class)) {
        });
        registrar(IProductoService.class, new ProductoServiceImp(getBean(ProductoRepository.class)));
        
        registrar(IVentaService.class, new VentaServiceImp(
                getBean(VentaRepository.class), 
                getBean(DetalleVentaRepository.class),
                getBean(ProductoRepository.class)
        ));
    }

    private void registrarControladores() {
        registrar(LoginController.class, new LoginController(getBean(IUsuarioService.class)));
        registrar(MainGuiController.class, new MainGuiController());
        registrar(DashboardController.class, new DashboardController(
            getBean(IVentaService.class), 
            getBean(IClienteService.class), 
            getBean(IProductoService.class)
        ));
        registrar(ClienteController.class, new ClienteController(getBean(IClienteService.class)));
        registrar(ProductoController.class, new ProductoController(getBean(IProductoService.class)));
        registrar(VentaController.class, new VentaController(
            getBean(IVentaService.class),
            getBean(IClienteService.class),
            getBean(IProductoService.class)
        ));
        registrar(HistorialVentaController.class, new HistorialVentaController(getBean(IVentaService.class)));
        registrar(ComprobanteController.class, new ComprobanteController(
            getBean(IVentaService.class),
            getBean(IClienteService.class),
            getBean(IProductoService.class)
        ));
    }

    private void registrar(Class<?> tipo, Object bean) {
        contenedor.put(tipo, bean);
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> tipo) {
        Object bean = contenedor.get(tipo);
        if (bean == null) {
            bean = contenedor.values().stream()
                    .filter(b -> tipo.isAssignableFrom(b.getClass()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Bean no encontrado: " + tipo.getName()));
        }
        return (T) bean;
    }
}
